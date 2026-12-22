# Painting the Dial and the Measuring Cursor on another system

This guide covers how to draw the PPI **dial** (the grey compass ring with degree
ticks) and the **measuring cursor** (the cyan circle, radius line and lat/long/range readout)
on a different display, as one of its layers. There are two ways to do it:

* **With coordinates.** Give the painters a scene: centre lat/lon and range. They work out
  the screen geometry and the cursor's lat/long/range readout, exactly as the PPI does today.
* **Drawing only.** You give pixel positions and sizes. No lat/lon, no scene, no PPI.

Every function named here is in the current code. Each recipe was rendered and checked.

| With coordinates (scene path) | Drawing only (pixel path) |
|---|---|
| ![scene](dial-cursor-scene.png) | ![pixels](dial-cursor-pixels.png) |

---

## 1. Where the code lives

| What | Class | File |
|---|---|---|
| Dial layer | `com.ecs.display.plot.DialLayer` | `src/main/java/com/ecs/display/plot/DialLayer.java` |
| Measuring cursor | `com.ecs.display.plot.CursorHud` | `src/main/java/com/ecs/display/plot/CursorHud.java` |
| Scene data (centre, range, dial radii, unit) | `com.ecs.display.plot.GraphicsSceneState` | `…/plot/GraphicsSceneState.java` |
| Nm ⇄ pixel mapping | `com.ecs.display.plot.geo.ViewTransform` | `…/plot/geo/ViewTransform.java` |
| Bearing/range → pixel | `com.ecs.display.plot.geom.Geom` | `…/plot/geom/Geom.java` |
| Layer contract | `com.ecs.display.plot.Layer` | `…/plot/Layer.java` |
| Who calls them today | `com.ecs.display.plot.GraphicsView.paintComponent` | `…/plot/GraphicsView.java` |

How the PPI uses them today (`GraphicsView.paintComponent`):

```java
for (Layer layer : layers) {                 // Checkerboard, Cartography, Grid, RangeCircles,
    if (visibility.isVisible(layer.getId())) //   **Dial**, Baffle, trails, ..., ShipVector
        layer.paint(g, width, height, scene);
}
if (cursorOn) {
    CursorHud.paint(g, width, height, scene, cursorX, cursorY);  // always last, on top
}
```

* The dial is drawn 5th: above the chart, grid and range rings, below the contacts.
* The cursor is drawn after every layer, so it is always on top.
* The dial is turned on and off by the header *Dial* icon: `LayerVisibility.DIAL`, `dial:0:ppi` = on. The cursor turns on with a double-click on the PPI, follows the mouse, and turns off with **Esc**.

---

## 2. The functions to call

### Dial

| Function | Kind | Use it when |
|---|---|---|
| `new DialLayer().paint(Graphics2D g, int width, int height, GraphicsSceneState scene)` | layer entry | You have a scene and want the dial placed exactly as on the PPI. |
| `DialLayer.paintDial(Graphics2D g, ViewTransform tx, double innerNm, double outerNm, double displayRangeNm)` | **pure static** | You want to choose the centre, scale and radii yourself. This is the drawing function; `paint()` only builds `tx` and calls it. |
| `DialLayer.greyInnerNm(double innerNm, double outerNm)` | pure static | Gives the radius of the inner edge of the grey band, for example to stop a course needle exactly at the ring. |

### Cursor

| Function | Kind | Use it when |
|---|---|---|
| `CursorHud.paint(Graphics2D g, int width, int height, GraphicsSceneState scene, int px, int py)` | full entry | You have a scene. It draws the circle, line and tip, then the lat/long and range/bearing readout computed from the scene. |
| `CursorHud.paintMeasure(Graphics2D g, int cx, int cy, int px, int py)` | **pure static, pixels** | Draws only the circle centred on `(cx, cy)` through `(px, py)`, the radius line, and the + tip. |
| `CursorHud.paintReadout(Graphics2D g, int width, int height, String top, String bottom)` | **pure static, pixels** | Draws only the two grey right-aligned lines in the bottom-right corner, with any text you choose. Pass `null` to skip a line. |

`paintMeasure` and `paintReadout` were split out of `CursorHud.paint` for this purpose.
`paint` now calls them, so the PPI looks the same as before.

---

## 3. Path A — painting with coordinates (scene path)

### 3.1 The data you need

Fill a `GraphicsSceneState` with these fields. Nothing else is read.

| Field (setter) | Type / unit | Default | Read by | Meaning |
|---|---|---|---|---|
| `setCentre(LatLon)` | lat/lon degrees | `null` | Dial **and** Cursor | Ownship position = centre of the view. **Required.** With `null`, both painters log and draw nothing. |
| `setRangeNm(double)` | Nm | `60` | Dial, Cursor | Nm from the view centre to the **nearer** edge (width or height). Sets the scale: `pixelsPerNm = min(width, height) / 2 / rangeNm`. Clamped to 0.05 … 500. |
| `setDialInnerNm(double)` | Nm | `36` | Dial | Inner radius of the dial band. Must be `> 0`. |
| `setDialOuterNm(double)` | Nm | `45` | Dial | Outer radius of the dial band. Must be `> inner`. |
| `setDisplayRangeNm(double)` | Nm | `36` | Dial label, Cursor | The range chosen on the header. The dial prints it at 090 on the inner edge. The cursor uses it to work out true distances (below). |
| `setDisplayUnit(DistanceUnit)` | `NM`, `KM`, `M`, `YD`, `MI` | `NM` | Cursor | Unit of the range in the readout. |

For the cursor you also pass the **pointer position** `(px, py)` in pixels on the same component.

**Scale used by each painter.** The two do not use the same scale:

* The **dial** uses `getRangeNm()`. It always sits at a fixed size on screen and does not zoom with the header range.
* The **cursor readout** uses `worldRangeNm() = rangeNm × displayRangeNm / 36`. With header range 48, a point drawn 36 Nm out reads as 48 Nm. With the default (display range 36), both scales match.

### 3.2 Code — the dial and cursor as one layer in your system

```java
import java.awt.Graphics2D;
import com.ecs.display.plot.CursorHud;
import com.ecs.display.plot.DialLayer;
import com.ecs.display.plot.GraphicsSceneState;
import com.ecs.display.plot.geo.DistanceUnit;
import com.ecs.display.plot.geo.LatLon;

/** Adapt to your own layer interface: anything that hands you a Graphics2D and a size. */
public class DialCursorLayer {

    private final DialLayer dial = new DialLayer();
    private final GraphicsSceneState scene = new GraphicsSceneState();
    private boolean dialOn = true;
    private boolean cursorOn;
    private int cursorX;
    private int cursorY;

    /** Call whenever your system's own-ship or range changes. */
    public void update(double latDeg, double lonDeg, double rangeNm, double headerRangeNm) {
        scene.setCentre(new LatLon(latDeg, lonDeg));
        scene.setRangeNm(rangeNm);              // scale: Nm from centre to nearer edge
        scene.setDisplayRangeNm(headerRangeNm); // label at 090 + cursor true distance
        scene.setDialInnerNm(36.0);
        scene.setDialOuterNm(45.0);
        scene.setDisplayUnit(DistanceUnit.NM);
    }

    public void setCursor(boolean on, int x, int y) {
        cursorOn = on;
        cursorX = x;
        cursorY = y;
    }

    /** Your system's paint call for this layer. */
    public void paint(Graphics2D g, int width, int height) {
        if (dialOn) {
            dial.paint(g, width, height, scene);  // sets its own antialiasing and disposes its copy
        }
        if (cursorOn) {
            Graphics2D c = (Graphics2D) g.create();
            CursorHud.paint(c, width, height, scene, cursorX, cursorY);
            c.dispose();
        }
    }
}
```

Points to keep:

* **The centre is always the middle of `width × height`.** Both painters put own-ship at `(width/2, height/2)`. To centre the dial elsewhere in a bigger panel, `translate` a copy of `g` and pass the size of the area the dial should be centred in. Section 4.2 shows how.
* **Use a copy of `g` for `CursorHud.paint`.** It changes the colour, stroke and font of the `Graphics2D` you pass and does not restore them. `DialLayer.paint` makes its own copy.
* **The cursor needs a `GraphicsSceneState`,** because the lat/long in the readout comes from `scene.getCentre()`.
* **`width` and `height` must be the size the dial was laid out for.** If they differ between two calls, the ring jumps.

### 3.3 Or plug it into this project's `Layer` interface

If your system already uses `com.ecs.display.plot.Layer`, `DialLayer` is ready to use:

```java
Layer[] layers = { /* your layers */, new DialLayer(), /* contacts on top */ };
for (int i = 0; i < layers.length; i++) {
    layers[i].paint(g, width, height, scene);
}
```

`collectSelectables` on the dial adds nothing, because the dial cannot be clicked.

---

## 4. Path B — drawing only (no coordinates)

Use this when your system already knows **where in pixels** the dial and cursor should go, and has no lat/lon.

### 4.1 Cursor: pixels in, drawing out

```java
// circle around (cx, cy) through the pointer, radius line, + tip at the pointer
CursorHud.paintMeasure(g, cx, cy, pointerX, pointerY);

// optional: your own two-line readout, bottom-right of a width × height area
CursorHud.paintReadout(g, width, height, "lat 15.36, long 70.33", "range 28.9 Nm, bearing 41.6°");
```

| Argument | Meaning |
|---|---|
| `cx, cy` | Circle centre in pixels (normally own-ship on your display). |
| `px, py` | Pointer / tip in pixels. Radius = distance from `(cx, cy)` to `(px, py)`. |
| `width, height` | The area whose bottom-right corner gets the readout: 10 px from the right, 28 px from the bottom, 14 px between the lines. |
| `top, bottom` | Any text. `null` skips that line. |

If you need range and bearing for the readout without any lat/lon, compute them from the pixels:

```java
double dx = px - cx, dy = cy - py;                         // screen y grows downward
double rangePx = Math.sqrt(dx * dx + dy * dy);
double bearingDeg = (Math.toDegrees(Math.atan2(dx, dy)) + 360.0) % 360.0;  // 0 = up, clockwise
double rangeNm = rangePx / yourPixelsPerNm;                // only if your system has a scale
```

### 4.2 Dial: pixels in, drawing out — the "1 Nm = 1 pixel" trick

`DialLayer.paintDial` takes a `ViewTransform` and radii in "Nm". The transform turns those
Nm into pixels. If you build the transform so that **1 unit = 1 pixel**, the radii
become plain pixel radii. The centre is not needed for drawing, so pass `null`:

```java
import com.ecs.display.plot.DialLayer;
import com.ecs.display.plot.geo.ViewTransform;

/** Draw the dial centred at (cx, cy) with pixel radii. */
public static void paintDialAt(Graphics2D g, int cx, int cy,
                               double innerPx, double outerPx, double labelRange) {
    int size = 2 * Math.max(cx, cy) + 2;                           // any EVEN size works
    Graphics2D d = (Graphics2D) g.create();
    d.translate(cx - size / 2, cy - size / 2);                     // put the transform centre on (cx, cy)
    ViewTransform px = new ViewTransform(null, size / 2.0, size, size);  // pixelsPerNm == 1.0
    DialLayer.paintDial(d, px, innerPx, outerPx, labelRange);
    d.dispose();
}

// e.g. dial centred at (300, 170), band from 112 px to 140 px, label "36" at 090
paintDialAt(g, 300, 170, 112, 140, 36);
```

Why this works:

* `new ViewTransform(centre, rangeNm, width, height)` puts its centre at `(width/2, height/2)` and uses `pixelsPerNm = min(width, height) / 2 / rangeNm`.
* With `width = height = size` and `rangeNm = size / 2`, `pixelsPerNm` is **exactly 1.0**.
* `translate(cx − size/2, cy − size/2)` moves that centre onto `(cx, cy)`.
* `paintDial` only uses `tx.centreX()`, `tx.centreY()` and `tx.getPixelsPerNm()`, so the `null` lat/lon is never read.

Rules for `paintDial`:

| Rule | Why |
|---|---|
| `outer > inner > 0` | Otherwise it logs `invalid` and draws nothing. |
| `outer × pixelsPerNm ≥ 20 px` | A smaller dial is skipped as unreadable. |
| Leave about **30 px** outside `outer` | The 0 / 90 / 180 / 270 labels are drawn 16 px outside the outer radius. |
| `labelRange` is always printed | It shows as a number (e.g. `36`) at 090, just inside the inner edge. There is no flag to hide it. To hide it, set the clip to a ring that leaves that spot out, or copy `paintDial` and remove the last `drawString`. |
| Turn on antialiasing yourself | `paintDial` does not set rendering hints. `DialLayer.paint` does. Set `KEY_ANTIALIASING` and `KEY_TEXT_ANTIALIASING` on `g` first. |

What `paintDial` draws, measured from `inner` to `outer` (band = `outer − inner`):

| Element | Where | Look |
|---|---|---|
| Grey band | centred on `(inner + outer) / 2`, `0.7 × band` thick | `RGB(110, 110, 114)` |
| 1° ticks | from the band's inner edge, `0.28` of its thickness | `RGB(230, 230, 234)`, 1.0 px |
| 5° ticks | same start, `0.42` | 1.2 px |
| 10° ticks | same start, `0.55` | 1.6 px |
| `000`…`350` | every 10°, `0.78` across the band | Dialog 10 plain |
| `0`, `90`, `180`, `270` | 16 px outside `outer` | Dialog 12 bold, white |
| range label | at 090 on `inner`, +4 px right, −4 px up | Dialog 12 bold, white |

Bearings are true, 0° straight up, increasing clockwise:
`x = cx + r·sin(bearing)`, `y = cy − r·cos(bearing)`
(`PolarMath.toCartesian` with `ViewTransform.toScreenX/Y`).

### 4.3 Matching the dial and the cursor on a real scale

If your system has its own scale in pixels per Nm (`ppn`), you can keep the radii in Nm. Build the transform from your own pixel size:

```java
double rangeNm = (Math.min(w, h) / 2.0) / ppn;   // so that tx.getPixelsPerNm() == ppn
ViewTransform tx = new ViewTransform(null, rangeNm, w, h);
DialLayer.paintDial(g2, tx, 36.0, 45.0, 36.0);   // radii in Nm on your scale
CursorHud.paintMeasure(g2, w / 2, h / 2, px, py);
```

---

## 5. Using the code from another project

**Recommended: use this project's jar.** Run `mvn -q package`, then put
`target/java-ui-1.0.jar` (or `target/classes`) on the other system's classpath. Everything above works as written.
The code targets Java 1.6 bytecode, so it runs on Java 6 and newer.

**Copying the source files** is possible but pulls in more than it seems. `DialLayer` and
`CursorHud` use `PlotLog` for warnings, and `PlotLog` / `PlotFields` refer to the scene and data classes
(`GraphicsSceneState`, `OwnshipData`, `TargetData`, `WeaponData`, `EngagementData`,
`WeaponTrailPoint`). In practice that is most of `com.ecs.display.plot`, plus
`plot.geo`, `plot.geom` and `plot.log`.

**Porting to a non-Java display** (C++, Qt, web canvas, …): nothing to link. Recreate the drawing from the tables in section 4.2 and these formulas:

```
pixelsPerNm   = min(width, height) / 2 / rangeNm
screen(r, b)  = (cx + r·ppn·sin b,  cy − r·ppn·cos b)            b in degrees true, clockwise from up
greyInner     = (inner+outer)/2 − 0.7·(outer−inner)/2
greyOuter     = (inner+outer)/2 + 0.7·(outer−inner)/2
cursor radius = hypot(px − cx, py − cy)
cursor bearing= atan2(px − cx, cy − py)  → degrees, +360 if negative
cursor range  = radius / ppn   (× displayRange / 36 to match the PPI's true distance)
```

**Drawing into an image** (for a system that takes images rather than a `Graphics2D`):

```java
BufferedImage layer = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);  // transparent
Graphics2D g = layer.createGraphics();
dialCursorLayer.paint(g, w, h);
g.dispose();
// hand `layer` to the other system and draw it over its picture
```

This runs headless (`-Djava.awt.headless=true`). It is the method used to make the two images at the top of this page.

---

## 6. Changing the look

The colours, fonts and tick proportions are `private static final` constants at the top of each class. To change them, edit them there. That changes the PPI too.

| Class | Constants |
|---|---|
| `DialLayer` | `RING` (band), `TICK`, `MARK` (labels), `FONT` (cardinals and range label), `DEGREE_FONT`, `GREY_THICKNESS` (0.7) and the tick lengths (`0.28 / 0.42 / 0.55`) in `paintDegreeTicks` |
| `CursorHud` | `CURSOR` (cyan `#00E8D8`), `LABEL` (readout grey), `FONT`, `MARGIN`, `BOTTOM_PAD`, `LINE_GAP`, `TIP` (half-size of the + mark) |

To give the other system its own colours without changing the PPI, copy `paintDial` or
`paintMeasure` into the other system's code and change the constants in the copy. Both are self-contained static methods.

---

## 7. Checklist

- [ ] Choose a path: **scene** (lat/lon, automatic readout) or **pixels** (`paintDial` with a 1-px-per-unit transform, `paintMeasure`, `paintReadout`).
- [ ] Scene path: `centre` is set and not null; `rangeNm`, `dialInnerNm < dialOuterNm` and `displayRangeNm` are set.
- [ ] Dial is drawn after background, chart, grid and range rings, and before contacts. Cursor is drawn last.
- [ ] Give the painters a copy of `Graphics2D` (`g.create()`), and turn on antialiasing for `paintDial`.
- [ ] Outer radius is at least 20 px, with about 30 px of space outside it for the cardinal numbers.
- [ ] Repaint whenever centre, range or pointer changes. The PPI uses a 30 ms timer that redraws only when something changed.
- [ ] Cursor interaction to copy: double-click turns it on at the pointer, mouse move or drag updates `(px, py)`, Esc turns it off.
