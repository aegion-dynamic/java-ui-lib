# Delete weapon configuration

F3 shows this form. The class is `DeleteWeaponConfigPanel`.

You pick a weapon type, then a config name. OK deletes that pair. Speeds and modes stay off this form, so there is nothing to `apply`. The name list is filled the same way as on Modify and List, and the steps are in `docs/Weapon configuration.md`.

---

## Components

| Control | Kind | What it holds |
|---|---|---|
| EHWT WAR / EHWT EXE | radios | Neither starts selected. A click asks for that type's names before OK. |
| Config name | drop-down | Starts empty. `setNames` replaces the rows and selects the first. |
| Cancel, OK | buttons | Cancel closes. OK is wired by the page. |

The name list is the same path as Modify and List: `getAllWc()`, `takenFrom`, `filter` for the selected radio, `names`, then `setNames`. See `docs/Weapon configuration.md` for the empty-box cases and the linked lists.

`setNames` sets a filling flag. `isFilling()` tells the name listener to ignore the rebuild.

---

## Reading the form

| Method | Returns |
|---|---|
| `getWeaponState()` | `EHWT_WAR`, `EHWT_EXE`, or null. `EHWT WAR` and `EHWT_WAR` match. |
| `getConfigName()` | The selected name, or `""`. |

There is no `apply`. The page looks up `getWeaponState()` and `getConfigName()` in the filtered list and deletes that model. A WAR named Alpha is not the EXE named Alpha.
