# Track Tree

A three-level drop-down that lists tracks by group and type, shows how many
tracks each type has, and tells the system which track the operator selects.

```
TRACK TREE                              V      <- closed at start
  SYSTEM TRACK                          V      <- opens the five types
    UNKNOWN                           [0]
    SURFACE                           [3]      <- click: opens the track list
      S-0201
      S-0202                                    <- click: selected, system notified
      S-0203
    SUB SURFACE                       [0]
    AIR                               [2]
    LAND                              [12]     <- more than 6 rows scroll
  TACTICAL TRACK                        V
    (same five types)
```

The package `com.ecs.display.tracktree` is self-contained. It uses only Swing
and does not import anything else from this project, so you can copy the
folder into another project and change the `package` line. It compiles with
`-source 1.6`: no lambdas, no `<>`, and no generic `JList`.

---

## Files

| File | What it is |
|---|---|
| `TrackTreePanel.java` | The component. Add it to a layout, fill the lists, and listen for selections. |
| `TrackTreeStyle.java` | Colours, fonts, sizes and texts. Change the fields before you build the panel. |
| `TrackTreeListener.java` | What the panel reports: a track selected, the selection cleared, a type opened or closed. |
| `TrackTreeAdapter.java` | An empty listener. Extend it and override only the calls you need. |
| `TrackTreeEvent.java` | One report: group, type, track, count, open. |
| `ChevronIcon.java` | The wide V drawn at the right of a bar. Package-private. |
| `TrackTreeDemo.java` | A stand-alone window with sample tracks that change every 2 s. |

Run the demo:

```
mvn -q package
java -cp target/classes com.ecs.display.tracktree.TrackTreeDemo
```

---

## How it behaves

The panel has three levels:

1. **TRACK TREE bar.** This bar is closed at start. A click opens or closes the group bars under it.
2. **Group bars.** `SYSTEM TRACK` and `TACTICAL TRACK`. A click opens or closes that group's type rows. The two groups open on their own: opening one does not close the other.
3. **Type rows.** `UNKNOWN`, `SURFACE`, `SUB SURFACE`, `AIR` and `LAND`. The black square shows how many tracks the list holds. It updates on every change. A click opens or closes the track list. An empty list shows *No tracks*.

Inside a track list:

* A click or the arrow keys select a track. Only one track is selected in the whole tree. Selecting a track in AIR clears the one selected in SURFACE.
* Ctrl-click on the selected track clears the selection.
* A list longer than `maxVisibleTracks` (6 by default) scrolls.

Opening and closing changes the panel's preferred height. `getMaximumSize()` returns that height, so in a `BoxLayout` column the panel takes only the space it needs. The components below it move down.

---

## Filling the lists (dynamic data)

Each list holds plain `Object`s. A row shows `toString()`. The same object comes back in the event when the operator selects it. Pass `String` ids, or your own track class.

```java
TrackTreePanel tree = new TrackTreePanel();

// Replace a whole list. Use this for a periodic refresh from the system.
tree.setTracks(TrackTreePanel.SYSTEM_TRACK, TrackTreePanel.AIR, airTracks);   // List or Object[]

// Incremental changes.
tree.addTrack(TrackTreePanel.TACTICAL_TRACK, TrackTreePanel.SURFACE, track);
tree.removeTrack(TrackTreePanel.TACTICAL_TRACK, TrackTreePanel.SURFACE, track);
tree.clearTracks(TrackTreePanel.SYSTEM_TRACK, TrackTreePanel.LAND);
tree.clearAllTracks();

// Reading.
int n = tree.getTrackCount(TrackTreePanel.SYSTEM_TRACK, TrackTreePanel.AIR);
List copy = tree.getTracks(TrackTreePanel.SYSTEM_TRACK, TrackTreePanel.AIR);
```

Rules:

* **Threads.** You can call `setTracks`, `addTrack`, `removeTrack`, `clearTracks`, `clearAllTracks`, `selectTrack` and `clearSelection` from any thread. Off the Swing thread, the call is queued with `SwingUtilities.invokeLater`. `setTracks` copies your list first. Call the getters on the Swing thread.
* **Names.** Group and type names ignore case and surrounding spaces, so `"air"`, `" AIR "` and `TrackTreePanel.AIR` are the same type. An unknown group or type is ignored.
* **Nulls.** `setTracks` skips null entries. A null list empties the type. `addTrack(..., null)` does nothing.
* **Equality.** `removeTrack`, `selectTrack` and selection keeping all use `equals()`. If your track class is rebuilt on every refresh, give it an `equals`/`hashCode` based on its id. Then the operator's selection survives a `setTracks` refresh. If the selected track is no longer in the new list, the selection is cleared without a notification.

---

## Telling the system (listeners)

```java
tree.addTrackTreeListener(new TrackTreeAdapter() {
    public void trackSelected(TrackTreeEvent e) {
        TrackModel.selectTrack(e.getGroup(), e.getType(), e.getTrack());
    }
    public void selectionCleared(TrackTreeEvent e) {
        TrackModel.clearSelection();
    }
    public void typeToggled(TrackTreeEvent e) {
        // e.isOpen(), e.getCount(): e.g. ask the system to refresh that list now
    }
});
```

| Call | When | `getTrack()` | `isOpen()` |
|---|---|---|---|
| `trackSelected` | The operator selects a track row, by mouse or keyboard | the selected track | whether its type list is open |
| `selectionCleared` | The operator ctrl-clicks the selected track | the track that was selected | whether its type list is open |
| `typeToggled` | The operator clicks a type row | `null` | `true` when the click opened the list |

`getCount()` is the number of tracks in that group and type when the event fired.

Only operator actions notify listeners. Code calls such as `setTracks`, `selectTrack`, `clearSelection` and `setTypeOpen` stay silent. When the system pushes a selection into the panel, the panel does not echo it back. Listeners always run on the Swing thread.

---

## Controlling it from code

```java
tree.setRootOpen(true);                                                  // open TRACK TREE
tree.setGroupOpen(TrackTreePanel.SYSTEM_TRACK, true);                    // open a group
tree.setTypeOpen(TrackTreePanel.SYSTEM_TRACK, TrackTreePanel.AIR, true); // open a list
tree.selectTrack(TrackTreePanel.SYSTEM_TRACK, TrackTreePanel.AIR, "S-0401");
tree.clearSelection();

tree.isRootOpen();  tree.isGroupOpen(g);  tree.isTypeOpen(g, t);
tree.getSelectedTrack();  tree.getSelectedGroup();  tree.getSelectedType();
tree.getGroupNames();     tree.getTypeNames(group);
```

`selectTrack` does not open the list. Call `setTypeOpen` (and the root and group) too if the operator should see the selected track.

---

## Customising

### Look: `TrackTreeStyle`

Build a style, change fields, and pass it to the constructor. The panel copies the style and reads it once, so later changes to your object have no effect on a panel that already exists.

```java
TrackTreeStyle style = new TrackTreeStyle();
style.barFill = new Color(0, 206, 209);          // cyan bars like the rest of the WG page
style.barText = new Color(16, 18, 20);
style.bodyFill = new Color(28, 28, 30);          // dark area behind the type rows
style.trackFill = new Color(28, 28, 30);
style.trackText = Color.WHITE;
style.maxVisibleTracks = 10;
style.flipChevronWhenOpen = true;                // V becomes ^ while open
style.emptyMessage = "-";
TrackTreePanel tree = new TrackTreePanel(style);
```

| Field(s) | Affects |
|---|---|
| `barFill`, `barBorder`, `barText`, `chevron` | TRACK TREE bar and group bars |
| `titleFont`, `groupFont`, `barHeight` | text and height of those bars |
| `flipChevronWhenOpen` | the V turns into ^ while that bar is open (off by default, to match the mockup) |
| `gap` | space between bars and between type rows |
| `bodyFill`, `bodyBorder`, `groupBodyInsets` | white area under an open group |
| `typeFill`, `typeBorder`, `typeText`, `typeFont`, `typeHeight` | type rows |
| `badgeFill`, `badgeText`, `badgeFont` | count square. It widens for 3+ digit counts |
| `trackFill`, `trackText`, `trackSelectedFill`, `trackSelectedText`, `trackFont`, `trackHeight`, `trackIndent` | track rows |
| `maxVisibleTracks` | rows shown before the list scrolls |
| `emptyMessage`, `emptyText` | text and colour of an empty open list |

### Title, groups and types

Use the four-argument constructor. Every group gets every type, in the order given:

```java
TrackTreePanel tree = new TrackTreePanel(
    "CONTACTS",
    new String[] {"SYSTEM TRACK", "TACTICAL TRACK", "LINK TRACK"},
    new String[] {"UNKNOWN", "LAND", "AIR", "SURFACE", "SUB SURFACE"},  // any order
    null);                                                                // default style
tree.setTracks("LINK TRACK", "AIR", linkAir);
```

### Track row text

A row shows `toString()` by default. For another text or an icon, set a renderer. Extend `DefaultListCellRenderer` and keep the selection colours:

```java
tree.setTrackRenderer(new DefaultListCellRenderer() {
    public Component getListCellRendererComponent(JList list, Object value, int index,
            boolean selected, boolean focus) {
        Track t = (Track) value;
        super.getListCellRendererComponent(list, t.getId() + "  " + t.getBearing() + "°",
            index, selected, false);
        setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 4));
        return this;
    }
});
tree.setTrackRenderer(null);   // back to the default rows
```

---

## Integrating into a panel

The panel is a plain `JPanel`. Its maximum height is its preferred height, so it works best in a vertical stack.

**BoxLayout column (how the WG page does it):**

```java
JPanel column = new JPanel();
column.setLayout(new BoxLayout(column, BoxLayout.Y_AXIS));
column.add(otherSection);
column.add(Box.createVerticalStrut(3));
column.add(trackTree);                    // alignmentX is already 0 (left)
column.add(Box.createVerticalGlue());     // extra height goes below, not into the tree
```

Every component in a `BoxLayout` column should use `setAlignmentX(0f)`, the same as the tree. Otherwise the column can shift sideways.

**BorderLayout:** put it in `NORTH`. In `CENTER` it is stretched to fill the space.

```java
panel.add(trackTree, BorderLayout.NORTH);
```

**Scrolling:** a slot with limited height can hold many open lists. Wrap the column, or the tree alone, in a scroll pane. The tree revalidates on every open or close, so the scroll range follows it.

```java
JScrollPane scroll = new JScrollPane(trackTree);
scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
```

**Width:** bars ask for 200 px and stretch to the width of the slot. Set a preferred width on the parent column, not on the tree.

### On the WG page (current wiring)

`WgView` adds the tree at the bottom of its right column, below LL TORPEDO DISTANCE:

* `wgView.getTrackTree()` returns the panel. Other code fills it with `setTracks` or `addTrack`.
* While the WG page is active, the 500 ms page refresh calls `refreshTracks()`. That calls `tracksFromAdapter(group, type)` for every list. The stub returns `null`, so the lists are left alone. Make it return the system's list, and the counts follow the system.
* `sendTrackSelection(event)` runs when the operator selects a track. It logs the selection. Replace the body with the call that tells the system.
* `SceneSimulator.loadDemoTracks()` puts sample tracks in the tree so the counts show while no system is connected. Remove that call when the adapter is wired.
