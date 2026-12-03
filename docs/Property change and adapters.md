# Property change and adapters

A property is a value a control holds. The text in a field, the selected radio, the selected config name, and whether a section is open are properties. A property change is that value becoming something else.

This screen does not use `PropertyChangeListener` or `PropertyChangeEvent`. Nothing calls `firePropertyChange`. An adapter hears the click or the focus move. The new value leaves in one of two ways.

| Way | What the adapter sends | Who reads the value |
|---|---|---|
| Command string | An `ActionEvent` built by hand. The command is the data. | `EcsView` and `EngagementView`, from `getActionCommand()` |
| Read the form | Nothing about the new value. The event only says the control was used. | The same listener, by calling `readForm`, `getSelectedName`, or `getWeaponState` |

An adapter is not the object that stores the value. The field, the radio, or the drop-down still holds it. The adapter is the small class that runs when Swing reports the change.

---

## What an adapter is

A listener interface lists every method Swing might call. `MouseListener` has five. `FocusListener` has two. An adapter class implements that interface with empty methods. A subclass writes only the method it needs. The others stay empty and do nothing.

| Adapter | The method this screen writes | Where |
|---|---|---|
| `MouseAdapter` | `mousePressed` or `mouseClicked` | Header, footer keys, section titles, home menu |
| `FocusAdapter` | `focusGained` and `focusLost` | Hint fields. The depth graph also uses `focusLost`. |
| `MouseMotionAdapter` | `mouseMoved` and `mouseDragged` | The depth-graph plot |

`ActionListener` has one method, `actionPerformed`, so it has no adapter class. A radio, a drop-down, an OK button, and a depth-graph axis field use `ActionListener` directly.

The adapter is written inline, at the `addMouseListener` or `addFocusListener` call. It has no name of its own. It can read fields of the class that created it. A local variable it reads must be `final`. That is a Java 6 rule. `WgView.section` marks `block` final for that reason.

```text
addMouseListener(new MouseAdapter() {
    public void mousePressed(MouseEvent event) {
        tell("page");
    }
});
```

`MouseEvent` describes the pointer. Most adapters in this screen ignore it. The depth graph is the one that reads `getX()` and `getY()`.

---

## The command string

The header and the footer turn a click into a string, then hand that string to the window as an `ActionEvent`. Swing did not create this event. The adapter, or the method the adapter calls, builds it.

```text
new ActionEvent(source, ActionEvent.ACTION_PERFORMED, command)
```

`source` is the header or the footer, not the icon that was clicked. `command` is the only data. The window reads it with `getActionCommand()`.

### Header

`CommonHeader` keeps the window's `ActionListener`. A `MouseAdapter` does not call that listener itself. It calls `tell`. `tell` builds the event.

```text
mousePressed
    tell(command)
        listener.actionPerformed(new ActionEvent(header, ACTION_PERFORMED, command))
            onHeader(command)
```

| Control | Command |
|---|---|
| Green chip | `page` |
| A name on the home list | `page:` plus that name, from `choosePage` |
| A cycling icon | the name, a colon, and the state number. `:ppi` is added when that icon changes the PPI. |
| MONIT | `monit:on` or `monit:off` |
| Clock, Calculator, Stopwatch | the control name. `pressed` runs the extra action first, which opens that tool's window, then `tell`. |
| Map | `map:ppi`. The extra action opens the map menu before `tell`. |
| Home | No command. `pressed` returns before `tell`. |

`onHeader` splits the string. `page:` plus a name calls `showPage`. A bare `page` toggles engagement and wire guidance. Any other command is written on the blue result label.

`Tool.pressed` is the method the icon's `MouseAdapter` calls. It advances the picture, runs an optional `Runnable` (`extra`), then builds the command and calls `tell`. The picture change stays inside the header. Only the command string leaves.

### Footer

A click and a real function key build the same event. The command is the key name stored by `setLabels`, such as `F1`.

```text
KeyButton mousePressed
    listener.actionPerformed(new ActionEvent(footer, ACTION_PERFORMED, command))

bindKey, the real F key
    AbstractAction.actionPerformed
    listener.actionPerformed(new ActionEvent(footer, ACTION_PERFORMED, command))
```

`AbstractAction` is the keyboard side of the same idea. It is not a mouse adapter. It implements `actionPerformed`, and it builds a second `ActionEvent` so the window's one `functionListener` cannot tell a click from a key. That listener switches on the command and calls `onF1`, `onF2`, and the rest.

The key's `MouseAdapter` is added to the black button, the blue badge, the badge slot, and the caption. A click on any of those four sends the same command. The command lives on the `KeyButton`, in `setCommand`. The adapter reads that field. It does not read the caption text.

---

## Read the form after the event

A weapon form does not put the new value into the event. The listener runs, then asks the form.

`OptionGroup.addListener` puts the same `ActionListener` on every radio. `addNameListener` puts it on the config-name drop-down. `getOkButton().addActionListener` puts it on OK. The event's command is the button text or the combo's selected item. The listeners do not read that command. `OptionGroup` says so: the event text is not the label. Call `getSelected`.

| Listener | What it reads | What it passes on |
|---|---|---|
| Weapon radio on Modify, List, Delete | `getWeaponState()` | The filtered list, then `setNames` and `apply` of the first config |
| Config name on Modify and List | `getSelectedName()` | The `WeaponConfig` from `WeaponConfigLists.named`, into `apply` |
| ENGM on List engagements | `getSelectedName()` | The `Engagement` from `findByName`, into `apply` |
| OK on Create and Modify | `readForm()` | The `WeaponConfig` into `create` or `update`, then the same object into `applyWeapon` |
| OK on Delete | `getConfigName()` and `getWeaponState()` | Those two into `deleteMatch` |

```text
OK on Create
    readForm           a WeaponConfig copied from the fields
    create             the backend stores that object
    applyWeapon        the same object is written onto Engagement Parameters
```

`readForm` is the copy. The listener does not pass the text fields. `apply` and `applyWeapon` are the other direction: a saved object is written back onto the controls with `setText`, `setSelected`, and `setSelectedItem`.

```text
name listener
    isFilling          true means setNames or apply is still writing; ignore this event
    getSelectedName    the name now showing in the drop-down
    named              that name in the filtered list
    apply              the matching WeaponConfig onto the fields
```

The `ActionEvent` is gone by the time `apply` runs. The data that moves is the `WeaponConfig` or the `Engagement` the listener looked up.

### A write is also a change

`setNames` and `apply` change the drop-down and the radios. Swing reports those writes to the same listeners a click would. `filling` is set true before the writes and false after them. `isFilling()` lets the listener tell a user change from a write the program just made. See `docs/Clear and reset on modify.md`.

`setSelected` on a radio and `setSelectedItem` on the name list are property writes. They fire the listeners. They do not build a command string.

---

## Adapters that keep the change inside the control

Some adapters never call the window. The new value stays on the component, and a later read sees it.

| Adapter | What it changes | How a later read sees it |
|---|---|---|
| `HintField` focus | Clears the grey hint on `focusGained`. Puts the hint back on `focusLost` when the field is empty. | `getValue()` returns `""` while the hint is showing, and the typed text otherwise. |
| `HintArea` focus | The same, for the comments box. | `getValue()` |
| `SectionPanel` mouse | `mouseClicked` calls `setOpen`. | `isOpen()`, and the body is visible or hidden. |
| `WgView` section mouse | `mousePressed` flips `setVisible` on the block under the title. | The block's visibility. The same adapter is added to the title and to every child of the title, so a click on the label still toggles. |
| Depth graph focus and action | `focusLost` and Enter call `applyRanges`. | The axis fields are read into `xMin`, `xMax`, `yMin`, `yMax`, then the plot repaints. |
| Depth graph mouse motion | `mouseMoved` and `mouseDragged` call `track(event)`. | `getX()` and `getY()` become the cross. `mouseExited` turns the cross off. |

`HintField` is the plain case. The adapter changes the field's own text and colour. No `ActionEvent` is built. `readForm` later calls `getValue()`, and that method is what drops the hint so the hint is not saved as a weapon value.

The depth graph is the one adapter that uses the event as data. `track` takes the `MouseEvent` and reads the pointer position. It does not send that position to `EcsView`.
