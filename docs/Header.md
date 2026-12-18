# Header

The black bar at the top is one `CommonHeader`. The window creates it once and places it at the top. Engagement and wire guidance both use that same bar. A view leaves it on the window, the same way it leaves the footer. See `docs/Footer.md`.

The header reports clicks. The window changes the centre page. `setPageName` only changes the word on the green chip.

---

## Components

Left to right: Home, the green page chip, Label, Vector, Trail, Trail time, Dial, Grid, Baffle, Map, RRing, SINGLE/MULTIPLE, North, the range slot, REL / TRU, MONIT, Clock, Calculator, Stopwatch.

| Control | What a click does |
|---|---|
| Home | Hover, not a click, opens the page list. `setPages` supplies the names. The sample uses `ENGM` and `WC`. Choosing a name sends `page:` plus that exact text, and the window calls `showPage`. A click on the house leaves the page as it is. The menu stays up while the pointer is over the house or the menu. |
| Green chip | Sends `page`. The window toggles engagement and wire guidance. |
| Cycling icons | Send the name, the state number, and `:ppi` when that icon changes the PPI. State 0 is the first picture. |
| Map | Map On / Map Off. Color Scheme lists the day and night schemes. Map Zoom and Display Group stay disabled. |
| Range slot | Empty. `getRangeSlot()` is where the range button is added later. `setRangeText` only stores the words, starting as `0.125 Nm`. |
| Clock, Calculator, Stopwatch | Each opens its own window. |

The pictures are `/icons/<name>.png` on the classpath.
