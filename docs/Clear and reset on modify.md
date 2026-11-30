# Clear and reset

Opening a screen clears the selector and the fields. Changing a name or a number clears the fields only, then loads the new record. A full reset on that change puts the selector back and the form stays on the first record.

Do not clear inside `setNames`. That method only replaces the drop-down rows. The load runs after it.

| Form | Open the screen | Change the selection |
|---|---|---|
| Create weapon configuration | `reset` | No name list. |
| Modify weapon configuration | `reset`, then `setNames` of an empty list | `clearDetails`, then `apply` |
| List weapon configurations | `reset`, then `setNames` of an empty list | `clearDetails`, then `apply` |
| Delete weapon configuration | `reset` | Nothing else to clear. |
| Engagement parameters | No reset. The screen stays up. | Before `applyWeapon`, blank the boxes that method does not write. |
| List engagements | `setNames`, then `apply` of the first name | Blank the boxes `apply` does not write, then `apply` |

A selection change clears from the listener that handles that change, and then loads the new record. `reset` stays on the open-screen path. If the listener is running because `setNames` or `apply` is still writing, `isFilling()` is true and the listener returns without clearing.

| Selection | Listener | What the listener calls |
|---|---|---|
| Config name on Modify | `modifyWeaponForm.addNameListener` | `clearDetails`, then `apply` |
| Config name on List weapon configurations | `listWeaponForm.addNameListener` | `clearDetails`, then `apply` |
| ENGM on List engagements | `listEngagementForm.addNameListener` | Blank the boxes `apply` does not write, then `apply` |

Delete weapon configuration has no other fields, so its name listener does not clear.

---

## Create weapon configuration

F1. The class is `CreateWeaponConfigPanel`. The name is typed, so a second record is not chosen on this form.

`onF1` calls `reset`. That clears the radios and the fields. Enb Dist, Max RD, and Sonar Range go back to `500`, `26.99`, and `2000.00`.

Do not call `clearDetails` here. That method leaves the radios selected.

---

## Modify weapon configuration

F2. The class is `ModifyWeaponConfigPanel`. The first chosen config fills the fields. Another config name must clear those fields before the next config is written.

| Method | What it clears |
|---|---|
| `reset` | The weapon radios and every field. The three starting numbers come back. |
| `clearDetails` | The parameter fields only. The radios and the config-name drop-down stay. |

`reset` on a name change clears the radio. That click runs `loadModifyChoices`, which refills the drop-down and applies the first config again.

### Opening Modify

```text
onF2
    modifyChoices = empty list
    reset          radios and fields blank
    setNames       drop-down empty
```

### Changing the config name

The listener is `modifyWeaponForm.addNameListener`. It calls `apply` only when `WeaponConfigLists.named` finds the selected name. A name that is not found leaves the previous fields on screen.

```text
name listener
    isFilling          true means setNames or apply is still writing; ignore this event
    named              the selected name in the filtered list, not the whole map
    no match           clearDetails, then return
    match              clearDetails, then apply
```

`clearDetails` can sit at the start of `apply` instead. The first fill (`showChoiceNames`) and every later name change both go through `apply`. `clearDetails` sets the filling flag, so the name listener does not run again while the fields are being cleared.

```text
showChoiceNames
    setNames           rows from the filtered list; the first name is selected
    first is null      clearDetails
    first is a config  apply
```

---

## List weapon configurations

F4. The class is `ListWeaponConfigPanel`. It is the Modify form with the fields locked. The radios and the config-name drop-down still change.

`onF4` calls `reset`, then `setNames` of an empty list. After a radio is chosen, `showChoiceNames` loads the first config.

The name listener is `listWeaponForm.addNameListener`. Use the same pair as Modify: `clearDetails`, then `apply`. `reset` here clears the radio and sends the list back to the first config.

---

## Delete weapon configuration

F3. The class is `DeleteWeaponConfigPanel`. The form is the radios and the config name. There is no `apply` and no parameter block to clear.

`onF3` calls `reset`. That clears the radios and the name list. `setNames` then fills the names for the chosen radio.

A name change only changes the selected row. Do not call `reset` from that change. It clears the radio and the list reloads from the first name.

---

## Engagement parameters

The class is `EngagementParametersPanel`. This screen stays up. It has no `reset`.

`applyWeapon` runs from OK on Create weapon configuration and OK on Modify. It writes the weapon boxes and does not write ENGM, the tube, Saf dist, or the target boxes (TB, RB, Dp, Lat, Lng). A second config leaves the first config in every box `applyWeapon` skips.

The clear belongs in those two OK listeners, immediately before `applyWeapon`. Clear only the boxes that method writes. Clearing the whole screen would wipe the engagement that is already showing.

---

## List engagements

F5. The class is `ListEngagementPanel`, Engagement Parameters with the fields locked. ENGM still changes.

`onF5` calls `setNames`, then `apply` of the first name. The name listener is `listEngagementForm.addNameListener`. It calls `apply` when `findByName` finds the selected name.

`apply` writes ENGM, ENGM Type, the tube, CONFIG NAME, and TB, RB, Dp, Lat, Lng. It does not write the weapon speeds and modes. Those stay on the previous engagement until something blanks them.

In that listener, before `apply`, blank the boxes `apply` does not write. If the name is not found, blank them and return. Do not call a weapon-form `reset` here. This form has no `reset`, and the weapon reset would not touch these fields.

`setNames` only rebuilds ENGM. The load stays in `onF5` and in the listener.
