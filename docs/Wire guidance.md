# Wire guidance

Class: `WgView`. This is the centre of the window while wire guidance is showing. The header and the footer stay on the window. This page leaves them there. See `docs/Footer.md` for why that bar is built once.

COG/SOG is one `MotionReadout`. The window calls `placeReadout` to put that strip at the top of this page, and `takeReadout` to take the same strip back to Eng.

The PPI is the same `GraphicsView` Eng uses. The window calls `placePlot` to put it in the left centre, where the note used to sit, and `takePlot` to put it back beside the Eng forms. The Depth Window stays under that plot.

---

## What is on the page

The left side is a note and the Depth Window. The right side is a column of sections.

| Piece | What you see | How to replace it |
|---|---|---|
| PPI | The plot in the left centre. | `placePlot` / `takePlot` on the window. `setNote` still replaces that centre. |
| Depth Window | The dark plot under the note. | `setDepthWindow` replaces the panel. Depth data still goes through the methods below. |
| Gauges | The coloured meters. | `setGauges` |
| Trajectory | The tube drop-down and the trajectory fields. `showTube` sets the tube, for example `"02"`. | `setTrajectory` |
| Torpedo parameters | A name, an output, and an input on each row. | `setTorpedoParameters` |
| Demon spectrum, LL torpedo distance | Sections that open and close. | `setDemonSpectrum`, `setLlTorpedoDistance` |

`setLeft` replaces the whole left side. `setSide` replaces the right column. The COG/SOG slot stays.

---

## Depth Window

The Depth Window is the dark plot titled **Depth Window**. The class that draws it is `DepthGraph`. `WgView` builds one graph and keeps it. Send samples to the page. The page forwards them to that graph.

When WC opens you see the axes, the title, and four boxes along the bottom: X min, X max, Y min, Y max. They start at 0, 40, 0, and 10. Those boxes only change how much of the line is on screen. They do not change the samples.

### What the mouse does

Move the pointer across the plot. A gold cross follows it.

The vertical line is the pointer's X. The horizontal line is the curve's Y at that X, worked out between the two samples on either side. The numbers beside the cross are that X and that Y. The cross does not sit on the pointer's Y.

The cross is drawn only while the pointer is over the plot and the curve passes that X. Leaving the plot removes the cross. Giving new samples does not move the cross. The mouse still owns it.

### How a line gets onto the plot

The axes are there as soon as the page opens. A line appears after you give at least two points. One point is stored and draws nothing, because a line needs a start and an end. The line connects the points in the order you gave them.

Call these on the `WgView` you are showing:

| Call | What you pass | What the plot does |
|---|---|---|
| `setDepthBulk(x, y)` | Two `double` arrays of the same length | Throws away the old line and draws this one. A second call replaces the first. It does not add to it. |
| `addDepthPoint(x, y)` | One X and one Y | Adds that point at the end. Use this when samples keep arriving. |
| `clearDepth()` | Nothing | Removes the line. The axes and the four range boxes stay. |

X and Y are plain numbers. This page does not turn them into `Depth` or `Distance`. You decide what one unit means before you pass them.

```java
double[] x = { 0, 2, 6, 14, 24 };
double[] y = { 0, 0.4, 4.2, 7.8, 8.6 };
wc.setDepthBulk(x, y);

wc.addDepthPoint(28, 8.7);
```

After the first call the line is those five pairs. After the second call a new segment runs from `(24, 8.6)` to `(28, 8.7)`.

An empty bulk clears the line. Pass two arrays of length 0. That matches `clearDepth()`. If the two arrays have different lengths, or either one is null, the call returns and the old line stays.

Points outside the axis boxes are still stored. Widen X max or Y max, or type a new limit and leave the field, and that part of the line comes into view. A max that is less than or equal to the min is ignored.

### The sample line

`loadDummyDepth` runs when the Depth Window is built. It puts a 70-point curve on the graph so the cross has something to follow. Delete that call when your own samples are wired. The axes still show, and the cross still follows the mouse once your line has two points.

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

`setDepthWindow` takes the visible panel out and puts your component in its place. `setDepthBulk`, `addDepthPoint`, and `clearDepth` keep talking to the `DepthGraph` this page created. After a replacement, call `setBulk`, `addPoint`, and `clear` on the graph you put in, or keep using the page methods and leave the original graph in the window.

The same split is why the footer stays on the window: the page that is showing can change, and the object that receives the data stays the one the window already holds.
