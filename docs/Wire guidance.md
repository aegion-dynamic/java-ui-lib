# Wire guidance

Class: `WgView`. This is the centre of the window while wire guidance is showing. The header and the footer stay on the window. This page leaves them there. See `docs/Footer.md` for why that bar is built once.

COG / SOG / DSM is one `MotionReadout` (COG in degrees, SOG in knots, DSM in metres). The window calls `placeReadout` to put that strip at the top of this page, and `takeReadout` to take the same strip back to Eng. Load values with `setCog`, `setSog`, `setDsm`, or `setMotion` on the shared strip from `engagement.getReadout()`. `SystemBackendAdapter.loadMotionReadout` is the template pull that writes those three fields.

The PPI is the same `GraphicsView` Eng uses. The window calls `placePlot` to put it in the left centre, where the note used to sit, and `takePlot` to put it back beside the Eng forms. The Depth Window stays under that plot.

---

## What is on the page

The left side is a note and the Depth Window. The right side is a column of sections.

| Piece | What you see | How to replace it |
|---|---|---|
| PPI | The plot in the left centre. | `placePlot` / `takePlot` on the window. `setNote` still replaces that centre. |
| Depth Window strip | Under the PPI: blue drop-down picks Depth Window, Acoustic Panorama, or Torpedo Perception. | `showDepthPlot(name)`. Depth / panorama / perception data APIs below and in `docs/Depth window plots.md`. |
| Gauges | The coloured meters. | `setGauges` |
| Trajectory | The tube drop-down and the trajectory fields. `showTube` sets the tube, for example `"02"`. | `setTrajectory` |
| Torpedo parameters | A name, an output, and an input on each row. | `setTorpedoParameters` |
| Demon spectrum, LL torpedo distance | Sections that open and close. | `setDemonSpectrum`, `setLlTorpedoDistance` |

`setLeft` replaces the whole left side. `setSide` replaces the right column. The COG/SOG slot stays.

---

## Depth Window strip

The dark strip under the PPI hosts **three** graphs. The blue bar is a drop-down:

* **Depth Window** — time history + Depth Band (this section)
* **Acoustic Panorama** — bearing × elevation style hits (`docs/Depth window plots.md`)
* **Torpedo Perception** — contact list + plot (`docs/Depth window plots.md`)

```java
wc.showDepthPlot("Depth Window");
wc.showDepthPlot("Acoustic Panorama");
wc.showDepthPlot("Torpedo Perception");
```

### Depth Window (when selected)

Two plots side by side.

| Side | Class | Axes | What you see |
|---|---|---|---|
| Left | `DepthGraph` | X = time in seconds, Y = depth in metres | Green depth history. White ownship chevron at the latest sample. |
| Right | `DepthBand` | Depth only (no time) | Waterfall strip. Blue right-angled triangle = ownship. White reversed-rainbow = a separate marker. |

Depth increases **downward** on both (0 at the top). `WgView` builds both and keeps them. Send samples to the page; the page forwards them.

The left time axis starts at **0…1000 s**. When the latest sample reaches the current max, that max **doubles** and the graph redraws (1000 → 2000 → 4000, …). The depth axis starts at **0…600 m** and likewise doubles if a sample is deeper. Four boxes under the left plot (X min, X max, Y min, Y max) still let you set the visible range by hand.

### What the mouse does

Move the pointer across the **left** plot. A gold cross follows it.

The vertical line is the pointer's X. The horizontal line is the curve's Y at that X, worked out between the two samples on either side. The numbers beside the cross are that X and that Y. The cross does not sit on the pointer's Y.

The cross is drawn only while the pointer is over the plot and the curve passes that X. Leaving the plot removes the cross. Giving new samples does not move the cross. The mouse still owns it. The Depth Band has no mouse cross.

### How data gets onto the plots

The axes are there as soon as the page opens. A line on the left appears after you give at least two points. The Depth Band marks appear as soon as you set a depth.

Call these on the `WgView` you are showing:

| Call | What you pass | What happens |
|---|---|---|
| `loadAllDepthPoints(x, y)` / `setDepthBulk(x, y)` | Two `double` arrays of the same length | Replaces the left history. Ownship on the band moves to the latest depth. |
| `addOneDepthPoint(x, y)` / `addDepthPoint(x, y)` | Time (s) and depth (m) | Appends one left sample and moves band ownship to that depth. Time max may double. |
| `clearDepth()` | Nothing | Clears the left line. Axes stay. Band marks stay. |
| `setDepthOwnship(depthM)` | Depth in metres | Moves the blue triangle on the band. |
| `setDepthMarker(depthM)` | Depth in metres | Moves the reversed-rainbow mark on the band. |
| `setDepthCeiling(depthM)` / `setDepthFloor(depthM)` | Depth in metres | Red limit lines on the band. |
| `clearDepthBand()` | Nothing | Clears band marks. The depth axis stays. |
| `setDepthYRange(minM, maxM)` | Depth limits | Same visible depth scale on both plots. |
| `setDepthXRange(minS, maxS)` | Time limits | Visible time scale on the left plot. |
| `setDepthAutoGrowTime(on)` | `true` / `false` | Turns time-axis doubling on or off (default on). |

X is time in seconds. Y is depth in metres. This page does not turn them into `Depth` or `Distance`.

```java
double[] x = { 0, 2, 6, 14, 24 };
double[] y = { 0, 0.4, 4.2, 7.8, 8.6 };
wc.loadAllDepthPoints(x, y);

wc.addOneDepthPoint(28, 8.7);
wc.setDepthMarker(80.0);
```

After the first call the left line is those five pairs and band ownship sits at 8.6 m. After the second call a new segment runs to `(28, 8.7)` and ownship moves to 8.7 m. The rainbow mark sits at 80 m.

An empty bulk clears the left line. Pass two arrays of length 0. That matches `clearDepth()`. If the two arrays have different lengths, or either one is null, the call returns and the old line stays.

Points outside the axis boxes are still stored. Widen X max or Y max, or type a new limit and leave the field, and that part of the line comes into view. A max that is less than or equal to the min is ignored.

---

## Page scheduler (500 ms)

While WC is showing, `WgView` runs a Swing `Timer` every **500 ms**. Eng does not run this timer. The parent turns it on and off with the page card.

| Who | Call | When |
|---|---|---|
| `EcsView.showPage(true)` | `wire.setPageActive(true)` | WC opens. One refresh runs immediately, then every 500 ms. |
| `EcsView.showPage(false)` | `wire.setPageActive(false)` | Eng opens. The timer stops. |
| `EcsView.setWireGuidance(next)` | Stops the old view, starts the new one if WC is still showing | The whole WG panel was replaced. |

`isPageActive()` is true only while that timer is running.

### What one tick does

Each tick calls `refreshPage()` on the event thread:

```text
refreshPage
    loadSelectedTorpedo()    fill the one trajectory form + parameters for the selected tube
    refreshDepth()
        depthSeriesFromAdapter()     → loadAllDepthPoints(x, y)   if a full series is ready
        else nextDepthPointFromAdapter() → addOneDepthPoint(x, y) if one new sample is ready
        else leave the Depth Window as it is
```

`loadSelectedTorpedo()` (and `loadTorpedoes()`, which calls it) fills the single trajectory form for `getSelectedTube()`. There are not eight hidden tube forms. A null list from `torpedoesFromAdapter()` means the adapter is not wired yet; the boxes stay as they are. Details are under **Loading and reading the forms** below and in `docs/Loading a tube.md`.

### Depth load functions

The scheduler (and any other caller) uses these two entry points to put samples on the graph:

| Call | What you pass | What the plot does |
|---|---|---|
| `loadAllDepthPoints(x, y)` | Two `double` arrays of the same length: time (s) and depth (m) | Throws away the old line and draws this one. Band ownship moves to the latest depth. |
| `addOneDepthPoint(x, y)` | One time (s) and one depth (m) | Appends that point. Band ownship follows `y`. Time max may double. |

`setDepthBulk` and `addDepthPoint` are the older names for the same work. Prefer `loadAllDepthPoints` and `addOneDepthPoint` in new code.

```java
// Replace the whole history once (for example after opening the page).
double[] times = { 0, 10, 20, 40 };
double[] depths = { 0, 12, 40, 78 };
wc.loadAllDepthPoints(times, depths);

// Append as samples arrive.
wc.addOneDepthPoint(45, 80.5);
```

### Wiring the adapters

Three private methods on `WgView` return null until you fill them in. The scheduler is already calling them; you only change what they return.

| Stub | Return when ready | Scheduler uses it to |
|---|---|---|
| `torpedoesFromAdapter()` | `List` of tube / trajectory / parameters (see the sample in the source) | `loadSelectedTorpedo()` |
| `depthSeriesFromAdapter()` | `new double[][] { timesSeconds, depthsMetres }` | `loadAllDepthPoints` |
| `nextDepthPointFromAdapter()` | `new double[] { timeSeconds, depthMetres }` | `addOneDepthPoint` |

Prefer a full series when the model already has the history. Use the single-point poll when samples arrive one at a time. If both stubs stay null, the Depth Window only changes when something else calls `loadAllDepthPoints` or `addOneDepthPoint` (for example `SceneSimulator` while WC is showing).

### Demo depth from the simulator

Until the depth stubs are wired, `SceneSimulator` can still invent dive samples. It only pushes them while the WG page is active (`simulator.setWirePageActive(true)` from `EcsView`). On Eng, those depth ticks are skipped. Stop inventing depth when `depthSeriesFromAdapter` / `nextDepthPointFromAdapter` are live, or two writers will fight on the same graph.

## Loading and reading the forms

Torpedo Trajectory and Torpedo Parameters keep their boxes, the same way Engagement Parameters keeps its fields. `apply` writes a plain object onto the boxes. `read` copies the boxes back into a new object. The text stays text. `Convert` turns a number into that text, and the text back into a number.

Each tube has its own trajectory. Loading tube 02 does not change the tube on screen. `getSelectedTube` is the tube the drop-down is showing. `showTube` still changes that.

| Call | What it does |
|---|---|
| `applyTrajectory(tube, value)` | Writes that tube. `"02"` and `"2"` are the same tube. A tube outside 01–08, or a null value, leaves the form as it is. |
| `readTrajectory(tube)` | The text now in that tube's boxes. Null when the tube is not 01–08. |
| `applyTorpedoParameters(value)` | Writes every output and input. A null value leaves the table as it is. A null property blanks that one cell. |
| `readTorpedoParameters()` | The text now in those cells. |
| `getSelectedTube()` | `"01"` through `"08"`. |

Each field, the `String` it stores, and whether that string is a clock, a number, or one of a fixed word list, is in `docs/Wire guidance forms.md`.

Grey cells are the output. White cells and drop-downs are the input. Homing Contact and Battery Voltage have an output only. `P Mod A` and `P Mod B` are grey cells beside those rows. Motor Current, FOC Recap, Bin Pressure, and ACCHM Echo are grey on both sides. Wire Guidance Mode is the Send control and has no value.

```java
Trajectory tube = new Trajectory();
tube.setRt("0:1:12");
tube.setMaxRt(Convert.text(26.5f));
tube.setTgtId("T3");
wc.applyTrajectory("02", tube);

Trajectory loaded = wc.readTrajectory("02");
Float maxRt = Convert.toFloat(loaded.getMaxRt());

TorpedoParameters rows = new TorpedoParameters();
rows.setEnableDistOutput(Convert.text(500f));
rows.setSaPatternInput("SP2");
wc.applyTorpedoParameters(rows);

TorpedoParameters back = wc.readTorpedoParameters();
String pattern = back.getSaPatternInput();
```

A drop-down selects the row whose text matches. A word that is not in the list is added, so the loaded value still shows. A blank property clears the selection.

`setTrajectory` and `setTorpedoParameters` replace the panel on screen. `apply` and `read` keep using the boxes this page built.

### Replacing the panel

`setDepthWindow` takes the visible panel out and puts your component in its place. `loadAllDepthPoints`, `addOneDepthPoint`, `clearDepth`, and the Depth Band methods keep talking to the `DepthGraph` / `DepthBand` this page created. After a replacement, call those methods on the components you put in, or keep using the page methods and leave the original window in place. The 500 ms scheduler still talks to the graph this page built, not to a panel you swapped in.

The same split is why the footer stays on the window: the page that is showing can change, and the object that receives the data stays the one the window already holds.
