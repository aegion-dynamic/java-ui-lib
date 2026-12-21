# Moving the top panel icons into another widget

This note explains how the top panel (`com.ecs.display.common.CommonHeader`) builds
and wires its icons today. It also covers how to put the same icons into a new widget,
how big that widget needs to be, how to add a new icon, and how to connect each icon to
its logic.

All code here compiles with `-source 1.6`: anonymous classes, no lambdas, no `<>`.

---

## 1. How the top panel works today

There are three pieces, and a new widget only has to copy the first one.

```
 PNG files                 CommonHeader                         EcsView
 src/main/resources/icons  (builds icons, keeps each state)     (does the work)
 ─────────────────────     ─────────────────────────────────    ────────────────────────
 grid-light.png  ───────►  Tool "grid", frames[2], state=1  ──►  onHeader("grid:0:ppi")
 grid-blue.png             click → state = (state+1) % 2          └► onPpi → plot.setLayerVisible(GRID, false)
                           tell("grid:" + state + ":ppi")
```

1. **Loading.** `CommonHeader.icon("grid-blue.png")` reads `/icons/grid-blue.png` from the classpath and scales it to 28 × 28. A missing file gives an empty icon. It does not throw.
2. **State and command.** Each icon is a private `Tool` (a `JLabel`). It holds one picture per state. A click moves to the next state, shows that picture, and sends a **command string** to the single `ActionListener` passed to the constructor.
3. **Logic.** `EcsView` creates the header with a listener that calls `onHeader(command)`. `onHeader` routes the command: `page…` switches page, `…:ppi` goes to `onPpi()`, and anything else is only shown in the status line.

### The command format

```
<id>                 plain icon, one picture           e.g.  clock
<id>:<state>         cycling icon, state 0..n-1        e.g.  vector:2
<id>…:ppi            the icon changes the PPI plot     e.g.  grid:1:ppi, range:48:ppi
```

The state number is the **index of the picture now showing**, after the click. The meaning of each index belongs to that icon. For example, grid `1` = on, but dial `0` = on. Section 2 lists them all.

**The command strings are the contract between the icons and the logic.** If the new widget sends the same strings to the same listener, `EcsView` needs no changes.

---

## 2. Inventory of every top-panel control

Icon files are in `src/main/resources/icons/`. Most are 128 × 128 transparent PNGs. The Trail ones are 196 × 128.

### Picture icons (`Tool`)

| Id | Kind | Pictures by state (index: file) | Starts at | Sends | Handled in `EcsView` |
|---|---|---|---|---|---|
| `home` | hover popup | 0: `home.png` | 0 | nothing on click. Choosing from the hover list sends `page:ENGM` / `page:WC` | `onHeader` → `showPage` |
| `label` | cycle | 0: `label-mark.png`, 1: `label-degree.png` | 0 | `label:0`, `label:1` | status line only (not wired) |
| `vector` | cycle | 0: `vector-degree.png`, 1: `vector-15.png`, 2: `vector-30.png`, 3: `vector-60.png` | 0 | `vector:0..3` | status line only (not wired) |
| `trail` | cycle, PPI | 0: `trail-off-degree.png` (off), 1: `trail-off.png` (on) | 1 | `trail:0:ppi`, `trail:1:ppi` | `onPpi` → `trailOn`, `applyLayerGates()` |
| `trail-time` | cycle | 0: `trail-15.png`, 1: `trail-30.png`, 2: `trail-60.png`, 3: `trail-4h.png` | 0 | `trail-time:0..3` | status line only (not wired) |
| `dial` | cycle, PPI | 0: `dial-green.png` (on), 1: `dial-red.png` (off) | 0 | `dial:0:ppi`, `dial:1:ppi` | `onPpi` → `dialOn`, `applyLayerGates()` |
| `grid` | cycle, PPI | 0: `grid-light.png` (off), 1: `grid-blue.png` (on) | 1 | `grid:0:ppi`, `grid:1:ppi` | `onPpi` → `setLayerVisible(GRID, …)` |
| `baffle` | cycle, PPI | 0: `baffle-blue.png` (on), 1: `baffle-gray.png` (off) | 0 | `baffle:0:ppi`, `baffle:1:ppi` | `onPpi` → `baffleOn`, `applyLayerGates()` |
| `map` | plain + popup menu, PPI | 0: `diamond.png` | 0 | `map:ppi` on click. Menu: `map:on:ppi`, `map:off:ppi`, `color:<scheme>:ppi` | reaches `onPpi`, no branch yet (not wired) |
| `rring` | cycle, PPI | 0: `ring-blue.png` (on), 1: `ring-red.png` (off) | 0 | `rring:0:ppi`, `rring:1:ppi` | `onPpi` → `setLayerVisible(RANGE_CIRCLES, …)` |
| `north` | cycle | 0: `north-n.png`, 1: `north-c.png` | 0 | `north:0`, `north:1` | status line only (not wired) |
| `relative` | cycle | 0: `relative-rel.png`, 1: `relative-tru.png` | 0 | `relative:0`, `relative:1` | status line only (not wired) |
| `clock` | plain + popup | 0: `clock.png` | 0 | `clock` | the popup with the Mumbai / GMT+2 clocks is opened inside the header |
| `calculator` | plain + dialog | 0: `calendar.png` | 0 | `calculator` | the calculator dialog is opened inside the header |
| `stopwatch` | plain + dialog | 0: `stopwatch.png` | 0 | `stopwatch` | the stopwatch dialog is opened inside the header |

### Non-picture controls

| Control | What it is | Sends | Handled in `EcsView` |
|---|---|---|---|
| Page chip (`ENGM` / `WC`) | green text chip, 72 × 34 | `page` | `onHeader` → toggles page. `header.setPageName()` updates the text |
| Selection mode (`SINGLE ▼`) | blue chip, 108 × 28, popup menu | `select:SINGLE`, `select:MULTIPLE` | `onHeader` → status line |
| Range scale (`◄ 36 Nm ►`) | custom panel, 128 × 28 | `range:<nm>:ppi` (0.125 … 2048) | `onPpi` → `applyRange` → `plot.setDisplayRangeNm` |
| `MONIT` | yellow chip, toggles grey | `monit:on`, `monit:off` | status line only (not wired) |

That is **15 picture icons + 4 other controls = 19 controls**.

---

## 3. What the new widget needs to be

### 3.1 Behaviour requirements

The widget must do the following, or the icons will not behave as they do today:

1. **Keep a state per icon.** Store the current picture index for each cycling icon. A click moves to the next index, wrapping around, and swaps the picture.
2. **Honour the start state.** `trail` and `grid` start at state 1. Every other icon starts at 0.
3. **Send the same command strings** (section 1) to an `ActionListener`. Pass `EcsView`'s existing header listener, and no logic needs to change.
4. **Be showing on screen.** The map, clock, home, and selection-mode popups use `JPopupMenu.show(source, x, y)`. That only works when the clicked component is displayable and showing. The home hover list also checks the pointer with `MouseInfo`.
5. **Run on the Swing thread.** Build the widget and change states only on the event dispatch thread.
6. **Allow states to be set from code without sending a command.** `CommonHeader` cannot do this today. Without it, a second widget showing the same icon drifts out of step (section 6).

### 3.2 Size

Each icon is drawn at **28 × 28** inside a **36 × 36** cell (`Tool.setPreferredSize(36, 36)`). With the 6 px gaps that `CommonHeader.row()` uses, each icon takes **42 px**.

| Layout | Cells | Approx. size | Comment |
|---|---|---|---|
| One row, like today | 15 icons + chips + range | ~1010 × 52 | needs the full window width |
| Grid, 5 columns | 14 icons → 3 rows | **216 × 144** (measured, with padding) | good for a side panel. Put the chips and range scale in a row above |
| Grid, 4 columns | 14 icons → 4 rows | about **174 × 186** | fits the 400 px WG right column with room to spare |
| One column | 19 controls | ~110 × 840 | too tall for most panels. Avoid |

Rules of thumb:

* **Icons and chips have different shapes.** Chips are 72–128 px wide. Do not put them in the same `GridLayout` as the icons, because `GridLayout` makes every cell the size of the largest one. Use two parts: a `FlowLayout` row for the chips and the range scale, and a `GridLayout(0, columns, 6, 6)` for the icons.
* **Background.** The PNGs are transparent and were drawn for the dark bar (`new Color(16, 16, 18)`). On a light background some outlines disappear, so keep the widget dark.
* **Trail aspect ratio.** The Trail pictures are 196 × 128. `CommonHeader` squeezes them into 28 × 28. In the new widget, scale by height and keep the ratio (about 43 × 28). Give those cells extra width, or accept the squeeze to match today's header.
* **Tooltips.** The icons have no text. Give each one `setToolTipText(...)` so operators can tell them apart in a new layout.
* **Popups near the screen edge.** Swing moves a popup that would go off-screen, so a widget at the bottom or right edge is fine.

---

## 4. A reusable widget (skeleton)

Two small classes. The first describes one icon, so the full list lives in one table.
The second lays the icons out, keeps their states, and sends the commands.
Put them in `com.ecs.display.common`, next to `CommonHeader`.

### 4.1 `ToolSpec` — one icon, described

```java
package com.ecs.display.common;

/** One header icon: its id, its pictures (one per state), and how it reports. */
public final class ToolSpec {

    public final String id;
    /** True when the command should end in ":ppi". */
    public final boolean ppi;
    /** File names in /icons/, one per state. One file = a plain icon with no state. */
    public final String[] files;
    public final int start;
    public final String tip;

    public ToolSpec(String id, boolean ppi, String[] files, int start, String tip) {
        this.id = id;
        this.ppi = ppi;
        this.files = files;
        this.start = start;
        this.tip = tip;
    }

    public boolean cycles() {
        return files.length > 1;
    }
}
```

### 4.2 `IconToolPanel` — the widget

```java
package com.ecs.display.common;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.net.URL;
import java.util.LinkedHashMap;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Header icons in a grid, with an optional row of chips above.
 * Sends the same command strings as CommonHeader, so EcsView.onHeader handles them unchanged.
 */
public class IconToolPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private static final Color BAR = new Color(16, 16, 18);
    private static final int ICON = 28;
    private static final int CELL = 36;

    private final ActionListener listener;
    private final JPanel chips = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
    private final JPanel grid;
    private final Map<String, Tool> tools = new LinkedHashMap<String, Tool>();

    public IconToolPanel(int columns, ActionListener listener) {
        super(new BorderLayout(0, 4));
        this.listener = listener;
        setBackground(BAR);
        setOpaque(true);
        setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
        chips.setOpaque(false);
        grid = new JPanel(new GridLayout(0, columns, 6, 6));
        grid.setOpaque(false);
        add(chips, BorderLayout.NORTH);
        add(grid, BorderLayout.CENTER);
    }

    /** Add one icon to the grid. Returns it so a popup can be anchored to it. */
    public JComponent addTool(ToolSpec spec) {
        Tool tool = new Tool(spec);
        tools.put(spec.id, tool);
        grid.add(tool);
        return tool;
    }

    /** Add a chip, the range scale, or any other wide control to the row above the grid. */
    public void addChip(JComponent chip) {
        chips.add(chip);
    }

    /** Run extra work on click, before the command is sent (e.g. open a popup). */
    public void setExtra(String id, Runnable extra) {
        Tool tool = tools.get(id);
        if (tool != null) {
            tool.extra = extra;
        }
    }

    /** Show a state from code. No command is sent. */
    public void setState(String id, int state) {
        Tool tool = tools.get(id);
        if (tool != null && state >= 0 && state < tool.frames.length) {
            tool.state = state;
            tool.setIcon(tool.frames[state]);
        }
    }

    /** The picture index showing now, or -1 for an unknown id. */
    public int getState(String id) {
        Tool tool = tools.get(id);
        return tool == null ? -1 : tool.state;
    }

    /** Send a command to the listener, exactly as CommonHeader does. */
    public void tell(String command) {
        if (listener != null) {
            listener.actionPerformed(new ActionEvent(this, ActionEvent.ACTION_PERFORMED, command));
        }
    }

    /** Load /icons/<file> scaled to the icon height, keeping its width-to-height ratio. */
    static ImageIcon icon(String file) {
        URL url = IconToolPanel.class.getResource("/icons/" + file);
        if (url == null) {
            throw new IllegalStateException("Missing icon /icons/" + file);
        }
        ImageIcon raw = new ImageIcon(url);
        int width = Math.max(1, raw.getIconWidth() * ICON / Math.max(1, raw.getIconHeight()));
        return new ImageIcon(raw.getImage().getScaledInstance(width, ICON, Image.SCALE_SMOOTH));
    }

    private final class Tool extends JLabel {

        private static final long serialVersionUID = 1L;

        private final ToolSpec spec;
        private final ImageIcon[] frames;
        private int state;
        private Runnable extra;

        Tool(ToolSpec spec) {
            this.spec = spec;
            frames = new ImageIcon[spec.files.length];
            for (int i = 0; i < frames.length; i++) {
                frames[i] = icon(spec.files[i]);
            }
            state = spec.start >= 0 && spec.start < frames.length ? spec.start : 0;
            setIcon(frames[state]);
            setHorizontalAlignment(CENTER);
            setPreferredSize(new Dimension(CELL, CELL));
            setToolTipText(spec.tip);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                public void mousePressed(MouseEvent event) {
                    pressed();
                }
            });
        }

        private void pressed() {
            if (spec.cycles()) {
                state = (state + 1) % frames.length;
                setIcon(frames[state]);
            }
            if (extra != null) {
                extra.run();
            }
            String command = spec.cycles() ? spec.id + ":" + state : spec.id;
            if (spec.ppi) {
                command = command + ":ppi";
            }
            tell(command);
        }
    }
}
```

Two differences from `CommonHeader` are deliberate. A missing PNG **throws**, as
`ButtonIcons.load` does, instead of silently showing a blank cell. Icons also
**keep their width-to-height ratio**.

### 4.3 The full header icon set as one table

```java
public static final ToolSpec[] HEADER_TOOLS = new ToolSpec[] {
    new ToolSpec("label",      false, new String[] {"label-mark.png", "label-degree.png"}, 0, "Label"),
    new ToolSpec("vector",     false, new String[] {"vector-degree.png", "vector-15.png",
                                                    "vector-30.png", "vector-60.png"}, 0, "Vector"),
    new ToolSpec("trail",      true,  new String[] {"trail-off-degree.png", "trail-off.png"}, 1, "Trail on/off"),
    new ToolSpec("trail-time", false, new String[] {"trail-15.png", "trail-30.png",
                                                    "trail-60.png", "trail-4h.png"}, 0, "Trail time"),
    new ToolSpec("dial",       true,  new String[] {"dial-green.png", "dial-red.png"}, 0, "Dial"),
    new ToolSpec("grid",       true,  new String[] {"grid-light.png", "grid-blue.png"}, 1, "Grid"),
    new ToolSpec("baffle",     true,  new String[] {"baffle-blue.png", "baffle-gray.png"}, 0, "Baffle"),
    new ToolSpec("map",        true,  new String[] {"diamond.png"}, 0, "Map"),
    new ToolSpec("rring",      true,  new String[] {"ring-blue.png", "ring-red.png"}, 0, "Range rings"),
    new ToolSpec("north",      false, new String[] {"north-n.png", "north-c.png"}, 0, "North up / Course up"),
    new ToolSpec("relative",   false, new String[] {"relative-rel.png", "relative-tru.png"}, 0, "Relative / True"),
    new ToolSpec("clock",      false, new String[] {"clock.png"}, 0, "Clocks"),
    new ToolSpec("calculator", false, new String[] {"calendar.png"}, 0, "Calculator"),
    new ToolSpec("stopwatch",  false, new String[] {"stopwatch.png"}, 0, "Stopwatch"),
};
```

`home` is not in the table because it has no click command. It only opens the hover page list. Add it only if the new widget also has that list.

### 4.4 Building it

```java
final IconToolPanel palette = new IconToolPanel(5, headerListener);  // same listener EcsView gives CommonHeader
for (int i = 0; i < HEADER_TOOLS.length; i++) {
    palette.addTool(HEADER_TOOLS[i]);
}
palette.setExtra("map", new Runnable() {
    public void run() {
        HeaderPopups.showMapMenu(mapIcon, palette);   // see section 4.5
    }
});
somePanel.add(palette, BorderLayout.NORTH);
```

To get `headerListener`, `EcsView` already builds the listener inline. Store it in a
field so it can pass the same listener to both widgets:

```java
private final ActionListener headerListener = new ActionListener() {
    public void actionPerformed(ActionEvent event) {
        onHeader(event.getActionCommand());
    }
};
// header = new CommonHeader(headerListener);
// palette = new IconToolPanel(5, headerListener);
```

### 4.5 The popups and chips are private today

The map menu, clocks, calculator, stopwatch, home list, selection-mode menu, range scale
and MONIT chip are **private methods and classes inside `CommonHeader`**. A second widget cannot call them yet. Before you move them, do this one-time refactor:

1. Move `showMapMenu`, `showClocks`, `showCalculator`, `showStopwatch` and the selection-mode menu into a new `public final class HeaderPopups` in `com.ecs.display.common`. Make each one a `public static` method that takes the anchor `Component` and a way to send commands. `IconToolPanel.tell` or a plain `ActionListener` both work.
2. Move `RangeScale` into its own public class, constructed with an `ActionListener`. Keep it sending `range:<nm>:ppi`.
3. Have `CommonHeader` call those new classes, so both widgets share one copy.

`mapOn` and `selectionMode` are stored inside the header. After the move, keep each of them in one place, such as `EcsView` or a small shared state object. Otherwise the two widgets disagree (section 6).

---

## 5. Adding a new icon

Example: a **Measure** tool with two states, off and on, that switches a measuring mode on the PPI.

### Step 1 — the pictures

* Draw one PNG per state. Use a **transparent background**, 128 × 128 (or 196 × 128 for a wide word), and colours that read on the dark bar.
* Save them in `src/main/resources/icons/`, e.g. `measure-off.png` and `measure-on.png`. Use lowercase file names with hyphens. The classpath lookup is case-sensitive inside the jar.
* Rebuild (`mvn -q package` or `make`). The icons must be on the classpath at `/icons/<file>`, so files added outside `src/main/resources` are not found.

### Step 2 (optional) — a constant in `ButtonIcons`

If other code shows the picture, add it next to the others. A missing file then fails at start-up, not silently:

```java
/** Measure. Grey ruler. */
public static final ImageIcon MEASURE_OFF = load("measure-off.png");
/** Measure. Blue ruler. */
public static final ImageIcon MEASURE_ON = load("measure-on.png");
```

### Step 3 — register it

In the new widget, add one row to the table:

```java
new ToolSpec("measure", true, new String[] {"measure-off.png", "measure-on.png"}, 0, "Measure"),
```

To put the same icon in today's header too, add it in the `CommonHeader` constructor:

```java
tools.add(cycle("measure", true, new String[] {"measure-off.png", "measure-on.png"}));
```

Pick an id that no other icon uses, and that is not a prefix of one. `onPpi` matches with
`startsWith("<id>:")`, so `trail` and `trail-time` only work because of the colon.

Write down what each state means in the comment above the row. The state number is
the picture index, and the code cannot tell whether 0 means on or off.

---

## 6. Wiring an icon to its logic

### 6.1 Where to add the branch

Commands that end in `:ppi` go to `EcsView.onPpi`. Everything else goes to `EcsView.onHeader`.
Add one branch for the new id:

```java
// EcsView.onPpi
if (command.startsWith("measure:")) {
    boolean on = "measure:1:ppi".equals(command);   // state 1 = measure-on.png
    engagement.getPlot().setMeasureMode(on);
    return;
}
```

```java
// EcsView.onHeader, for a command without :ppi, e.g. vector
if (command.startsWith("vector:")) {
    int state = Integer.parseInt(command.substring("vector:".length()));
    int[] minutes = {0, 15, 30, 60};                // vector-degree, 15, 30, 60
    engagement.getPlot().setVectorMinutes(minutes[state]);
    return;
}
```

Put the branch **before** the final `engagement.setStatus(command)`. That line is the fallback for anything not handled yet. The icons marked *not wired* in section 2 (`label`, `vector`, `trail-time`, `north`, `relative`, `map`, `color`, `monit`) end up there today.

### 6.2 Rules for the logic side

* **Compare the exact string**, like `"grid:1:ppi".equals(command)`. Or parse the number after the colon. Do not rely on the picture.
* **Keep the logic out of the widget.** The widget only changes pictures and sends strings, so any layout (header, palette, side panel) can drive the same logic.
* **Heavy work** (network, files) must not run on the Swing thread inside `onHeader`. Start it in the background and return quickly.

### 6.3 Keeping two widgets in step

If an icon shows in **both** the header and the new widget, a click on one changes only that one's picture. You have two options:

* **Move, do not copy.** Take the icon out of `CommonHeader` and show it only in the new widget. This is the simplest option.
* **Mirror.** After handling a command, `EcsView` pushes the state to both widgets without sending a command again:

```java
// at the end of onHeader / onPpi, for cycling icons
String[] parts = command.split(":");
if (parts.length >= 2) {
    try {
        int state = Integer.parseInt(parts[1]);
        palette.setState(parts[0], state);
        // header.setState(parts[0], state);   // needs the same public method added to CommonHeader
    } catch (NumberFormatException ignored) {
        // map:on, select:SINGLE, page:WC, ... have no state index
    }
}
```

`setState` does not send a command, so this cannot loop.

---

## 7. Checklist

- [ ] Widget sends the **same command strings** to the **same listener** as `CommonHeader`.
- [ ] `trail` and `grid` start at **state 1**. Every other icon starts at 0.
- [ ] Icons are 28 px high in 36 px cells, with 6 px gaps. A 5-column grid is 216 × 144.
- [ ] Chips and the range scale are in their own `FlowLayout` row, not in the icon grid.
- [ ] Dark background (`16, 16, 18`), and a tooltip on every icon.
- [ ] Popups and chips moved out of `CommonHeader` into public classes before reuse (section 4.5).
- [ ] An icon shown in two widgets is either removed from one, or mirrored with `setState`.
- [ ] A new icon has PNGs in `src/main/resources/icons/`, a unique id, a documented state meaning, and a branch in `onHeader` or `onPpi`.
