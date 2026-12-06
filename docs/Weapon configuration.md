# Weapon configuration

F1, F2, and F4 open this form. The class is `CreateWeaponConfigPanel`. Modify and List are the same layout with a different title.

The order on Modify and List is: click EHWT WAR or EHWT EXE, the page asks the collection for that type, the config-name drop-down fills, and choosing a name calls `apply` so the rest of the form shows that configuration. OK on Create and Modify reads the form with `readForm`. List has no OK.

| Screen | Class | Name control | Other fields |
|---|---|---|---|
| Create (F1) | `CreateWeaponConfigPanel` | Text you type | Editable. OK reads the form. |
| Modify (F2) | `ModifyWeaponConfigPanel` | Drop-down | Editable. A chosen name loads that config. |
| List (F4) | `ListWeaponConfigPanel` | Drop-down | Display only. The radios and the name drop-down stay usable. OK is hidden. |

---

## Components

| Control | Kind | What it holds |
|---|---|---|
| EHWT WAR / EHWT EXE | radios | Neither is selected when the form opens. |
| Config name | text on Create, drop-down on Modify and List | The drop-down starts empty. |
| Initial Speed | drop-down | `24`, `30`, `35`, `40`, `45`, `50`. |
| Ordered Speed, Ordered Depth, Search Speed | text | The number in the box. |
| Enb Dist | text | Starts at `500`. |
| UDL, LDL | text | |
| ASH | drop-down | Their `OnOff` values. Starts blank. |
| Max RD | text | Starts at `26.99`. |
| Acoustic Head Mode | drop-down | The enum values. Starts blank. |
| Sonar Range | text | Starts at `2000.00`. |
| Attack Mode, Wake Guidance, Guidance Mode, Homing Mode | drop-down | The enum values. Start blank. |
| WC Comments | text area | |

These drop-downs hold the enum, so `equals` selects the row when the getter returns that same enum. `Choice.select` also matches the printed word, so `Passive` selects `PASSIVE`.

| Form field | `WeaponConfig` get and set | Data |
|---|---|---|
| EHWT WAR / EHWT EXE | `getWeapon` / `setWeapon` | `WeaponConfigState`: `EHWT_WAR` or `EHWT_EXE`. Null when neither radio is selected. |
| Config name | `getConfigName` / `setConfigName` | `char[]`. Null is stored as an empty array. `configNameText()` is the same name as a `String`. |
| Initial Speed | `getInitialSpeed` / `setInitialSpeed` | `Double`, knots. One of `24`, `30`, `35`, `40`, `45`, `50`. Null when no row is selected. |
| Ordered Speed | `getOrderedSpeed` / `setOrderedSpeed` | `Double`, knots, 24 through 50. |
| Ordered Depth | `getOrderedDepth` / `setOrderedDepth` | `Double`, metres, 0 through 600. |
| Search Speed | `getSearchSpeed` / `setSearchSpeed` | `Double`, knots, 24 through 50. |
| Enb Dist | `getEnbDist` / `setEnbDist` | `Float`, metres. The box starts at `500`. |
| UDL | `getUdl` / `setUdl` | `Float`, metres, 0 through 600. |
| LDL | `getLdl` / `setLdl` | `Float`, metres, 0 through 600, and greater than UDL. |
| ASH | `getAsh` / `setAsh` | `OnOff`. The drop-down starts blank. |
| Max RD | `getMaxRd` / `setMaxRd` | `Float`. The box starts at `26.99`. |
| Acoustic Head Mode | `getAcousticHeadMode` / `setAcousticHeadMode` | `AcousticHeadMode`. Starts blank. |
| Sonar Range | `getAttackSonarRange` / `setAttackSonarRange` | `Float`. The box starts at `2000.00`. |
| Attack Mode | `getAttackMode` / `setAttackMode` | `TargetType`: `Sub Surface` or `Surface`. Starts blank. |
| Wake Guidance | `getWakeGuidance` / `setWakeGuidance` | `OnOff`. Starts blank. |
| Guidance Mode | `getGuidanceMode` / `setGuidanceMode` | `GuidanceMode`. Starts blank. |
| Homing Mode | `getHomingMode` / `setHomingMode` | `InternalGuidanceMode`. Starts blank. |
| WC Comments | `getComments` / `setComments` | `String`. Null becomes `""`. |

---

## How the config-name drop-down fills

Create uses a text box, so you type a new name. Modify, List, and Delete use a drop-down. It stays empty until a radio is clicked. The click runs before OK, and it only sends the weapon type, not the whole form.

```text
getAllWc()
    takenFrom    copy every model into a new LinkedList
    unique       drop a later row with the same weapon type and name
    filter       keep the selected weapon type
    names        the config-name strings
    setNames     those strings become the rows
```

`takenFrom` calls `unique` before it returns. The same weapon type and the same config name keep the first model. A later `getAllWc()` copies again and drops those repeats, so the drop-down does not grow a second copy. WAR and EXE with the same name both stay. Nothing is removed from their map.

`WeaponConfigService.modelCollection` is the sample collection. Their store is a map. `getAllWc()` returns the models, not the map. If you were given the map, pass `map.values()`.

`EHWT_WAR` matches `EHWT WAR`. A blank name is skipped. `setNames` selects the first name. Modify and List then call `apply` for that model. Choosing another name looks up that name in the filtered list, not in the whole map, so WAR and EXE can share a name.

`setNames` sets a filling flag while it rebuilds the rows. Listeners ignore events during that rebuild.

Each of `takenFrom`, `filter`, and `getAllWc` returns a new `LinkedList`. Nothing is removed from their map. Do not walk that list with `get(i)`.

| What you see | What to think |
|---|---|
| The page just opened and the box is empty | No radio is selected yet. |
| The radio is selected, `getAllWc()` has models, and the box is empty | The filter dropped them, or `getWeaponState()` is null because the radio text is not EHWT WAR or EHWT EXE. |
| The model is kept but its name is missing | `getConfigName()` is null or blank. |
| Choosing a name does not fill the fields | `apply` writes fields only through the getters. A missing getter is one deleted line. |

---

## Writing a value onto the form

`apply` uses getters only.

| Getter | Becomes |
|---|---|
| `getWeapon()` | The radio. |
| `getConfigName()` | The name text or the selected name. |
| `getInitialSpeed()` | The speed row. Pass `knotsOf` of the getter, which is `24`, not a `Speed`. |
| other speeds, depth, distances | The number text. |
| the mode getters | `Choice.select` on that box. |
| `getComments()` | The comment area. Null becomes `""`. |

A bad value blanks that one control.

| What you see | What to change |
|---|---|
| `configNameText` or a `to…` method is undefined | Use the getter. |
| `getKnots` or `getMeters` is undefined | Use `numberText` on the getter. |
| Initial Speed does not select 24 | The rows are the texts `24` through `50`. |
| A mode stays blank | Print the getter and each row. The letters must match. Do not call `setSelectedItem` with a different object. |

`clearDetails` clears the loaded fields and leaves the radios. `reset` also clears the radios. Which one to call on each form is in `docs/Clear and reset on modify.md`.

---

## Reading the form

`readForm` builds a `WeaponConfig`.

| Control | Stored as |
|---|---|
| Radio | `setWeapon`. `EHWT WAR` and `EHWT_WAR` are the same. |
| Name | `setConfigName` of the text as `char[]`. |
| Speeds and depth | `set…` of the decimal. Null when the box has no number. |
| Distances | `set…` of the decimal as `Float`. |
| Mode drop-downs | The selected enum. Their form should map the selected word back with `Choice.pick`. |
| Comments | The area text. |

`getWeaponState()` is the radio. `getConfigName()` is the typed name or the selected row. `isFilling()` is true while `setNames` or `apply` is rebuilding the form.

---

## Hints and limits

Create and Modify show a hint line under Cancel and OK. Focusing a box writes that box's hint. The numbers in the hint are the limits. OK calls `withinLimits()` before it saves. The first box outside its limit turns the hint border red and the form stays open.

| Box | Hint | Limit |
|---|---|---|
| Config name | Weapon Config Name Cannot Be Empty | The name has to contain something. |
| Initial Speed | Set Initial Order Spd (kts) | A speed row has to be selected. The rows are 24 to 50. |
| Ordered Speed | Set Approach Spd (kts): 24-50 | 24 through 50 knots. |
| Ordered Depth | Set Approach Depth (m): 0-600 | 0 through 600 metres. |
| Search Speed | Set Search Speed (kts): 24-50 | 24 through 50 knots. |
| UDL | Set Upper Dopth Limit (m): 0-600 | 0 through 600 metres. |
| LDL | Set Lower Dopth Limit (m): 0-600 | 0 through 600 metres, and the number has to be greater than UDL. |
| LDL above UDL | LDL must be greater than UDL. | Shown when both depths are in range and LDL is not greater. |
| ASH | Set Anti-Self-Homing State | A row has to be selected. |
| Acoustic Head Mode | Set ACC Head Mode | A row has to be selected. |
| Attack Mode | Set Attack Mode | A row has to be selected. |
| Wake Guidance, Guidance Mode | Set Guidance Mode | A row has to be selected. |
| Homing Mode | Set Homing Mode | A row has to be selected. |

Enb Dist, Max RD, Sonar Range, and the comments have no limit in that line. A blank speed or depth fails its range. `24`, `24.5`, and `24 kn` all count as the number 24.
