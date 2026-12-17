# Loading a tube

`WgView.loadTube` writes one entry from the model array into that tube's trajectory boxes. Index 0 is tube 01. Tube `"02"` and `"2"` are the same tube. A missing tube, a short array, or a null entry leaves the form as it is.

While WC is showing, the 500 ms page scheduler calls `loadSelectedTorpedo()` every tick to refresh the selected tube’s trajectory form and parameters from `torpedoesFromAdapter()`. The form is one set of fields for whichever tube is selected. See `docs/Wire guidance.md` (Page scheduler).

```java
wire.loadTube("02", tubes);
```

Call it in both places that choose a tube. Use the same tube string and the same `Trajectory[]` in each call.

## Function keys

The footer listener in `EcsView` handles every function key. On the wire-guidance page, after F7 has switched the bar to the tube labels, that listener calls `onWireTube`. F1 through F6, F8, and F9 are tubes 01 through 08. F7 only swaps the bar.

Call `loadTube` in `onWireTube`, immediately after `showTube`, with the same tube string.

```java
wire.showTube("02");
wire.loadTube("02", tubes);
```

## Tube drop-down

The listener inside `WireGuidanceFormPanel` only shows the selected tube. Do not add `loadTube` there.

Register one listener with `wire.addTubeListener`. It runs when the user picks a tube from the list. The event command is not the tube number. Read the tube with `getSelectedTube`.

Return immediately when `wire.isFilling()` is true. `showTube` is still writing the form, and this same listener also fires when a function key changes the drop-down. Skipping that case keeps the function-key path from loading the tube twice.

```java
wire.addTubeListener(new ActionListener() {
    public void actionPerformed(ActionEvent event) {
        if (wire.isFilling()) {
            return;
        }
        wire.loadTube(wire.getSelectedTube(), tubes);
    }
});
```
