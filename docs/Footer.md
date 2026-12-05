# Footer

The blue bar along the bottom is one `FunctionKeyBar`. Engagement and wire guidance both use that same bar.

Read this before wiring F1–F12. The usual mistake is to build a second bar inside a view. The keys then look right and do nothing after the view changes.

---

## One bar, two views

The window is the parent. It builds the bar once and places it at the bottom:

```text
window
  header          top, stays
  centre          Eng page, or the WC page
  footer          bottom, stays
```

`showPage` changes only the centre. The footer object stays where the window put it. Switching to WC changes the words on the buttons. Switching back to Eng puts the Eng words back. It is still the same twelve buttons.

A Swing component has one parent. If a view calls `add` on this bar, the bar leaves the window and becomes part of that view. Hiding the view hides the bar. The next page has an empty bottom, or a copy that was never given the key bindings. GTK also paints a disabled button as if it were enabled, so a bar that was disabled looks alive and ignores clicks.

Leave the bar on the window. A view may read which key was pressed. It leaves `setVisible`, `setEnabled`, and `removeAll` alone.

The header follows the same rule. It stays at the top. COG/SOG is a third shared strip: it sits on Eng, and the window moves that one strip onto WC while WC is showing, then moves it back.

---

## What a button is

Each button is black. A blue square on the left shows `F1` through `F12`. The words to the right are the operation. `setLabels` changes those words and the command the button sends. The blue squares stay `F1`–`F12`.

```java
footer.setLabels(FunctionKeyBar.KEYS, texts);
```

`texts` is twelve strings, one per slot. The listener receives the command for that slot. In this window the command is the key name, `F1` through `F12`, and the words are what the user reads.

A click and the physical key do the same thing. The keys are bound on the bar with `WHEN_IN_FOCUSED_WINDOW`, so F1 works while the window is focused even when the cursor is in a text field. A later `setLabels` replaces the old binding for that key.

The bar only draws and reports the key. One listener on the window decides what the key means. On Eng, `F1` opens Create Weapon Configuration. On WC, the same `F1` is a different operation, because the listener checks which page is showing.

---

## The words on each page

Eng, from the left:

| Key | Words |
|---|---|
| F1 | Create WC |
| F2 | Modify |
| F3 | Delete |
| F4 | List WC |
| F5 | List Eng |
| F6–F12 | Op 6 through Op 12 |

WC starts as:

| Key | Words |
|---|---|
| F1 | Guid Mode |
| F2 | LL BR Out |
| F3 | BR In |
| F4 | CCM |
| F5 | TCCM |
| F6 | Self Guidance |
| F7 | Manu |
| F8 | WG End |
| F9 | Avoid Target |
| F10 | LLCHM |
| F11 | -------- |
| F12 | Stop |

F7 on WC swaps that row for the tube row. Pressing F7 again restores the first WC row. Eng has one row and does not swap.

| Key | Words on the tube row | What the key does |
|---|---|---|
| F1 | Tube 1 | Shows tube 01 |
| F2 | LL Tube 2 | Shows tube 02 |
| F3 | Tube 3 | Shows tube 03 |
| F4 | Tube 4 | Shows tube 04 |
| F5 | Tube 5 | Shows tube 05 |
| F6 | Tube 6 | Shows tube 06 |
| F7 | TORPS | Swaps back to the first WC row |
| F8 | Tube 7 | Shows tube 07 |
| F9 | Tube 8 | Shows tube 08 |
| F10 | LLCHM | The words only. This key does not change the tube. |
| F11 | -------- | The words only. |
| F12 | Stop | The words only. |

There is no second footer class for Eng and another for WC. Both rows are `setLabels` on this bar.

---

## If the keys go dead after a page change

Look at the parent of the bar.

| What you see | What happened |
|---|---|
| The bottom is empty on one page | The bar was added to the other page, and that page is hidden. |
| The buttons are visible and clicks do nothing | A second bar was built inside the view. The window's listener is still on the first bar. |
| The buttons look normal and stay dead | The view called `setEnabled(false)`. On GTK a disabled button still looks enabled. |
| F1 does the Eng action while WC is showing | `showPage` did not call `setLabels` for the WC words, so the listener still treats the key as Eng. |

Build the bar in the window, add it once to the window, and call `setLabels` when the centre page changes.
