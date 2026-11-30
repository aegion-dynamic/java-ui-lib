# Config name drop-down

Modify, List, and Delete use a Config name drop-down. Create does not. On Create the name is a text box you type.

The drop-down starts empty. It fills when **EHWT WAR** or **EHWT EXE** is selected. The names in the box are the config names of that weapon type only.

The class that turns their collection into those names is `src/main/java/page/backend/WeaponConfigLists.java`.

---

## 1. Values it expects

| Value | What it must be |
|---|---|
| The collection | A model collection reached from their static class. In this sample that is `WeaponConfigService.modelCollection`. |
| The models | `getAllWc()` returns every weapon-config model. Their store is a `Map`. `getAllWc()` returns the models, not the map. If you were given the map, pass `map.values()`. |
| The weapon type | The selected radio. `EHWT WAR` and `EHWT_WAR` are the same type. `EHWT EXE` and `EHWT_EXE` are the same type. |
| The config name | `getConfigName()`, a `char[]`, or the text of that name. A blank name is not put in the box. |
| One model | One entry in the map. A WAR named Alpha and an EXE named Alpha are two models. |

The page does not read the map itself. It copies the models into a linked list, keeps the ones for the selected radio, then copies the names into the combo box.

---

## 2. How the combo box works

Opening Modify (F2), Delete (F3), or List (F4) calls `setNames(new String[0])`. The box has no rows yet. The radio is not selected.

Selecting a radio runs this, before OK:

```text
getAllWc()
    takenFrom     copy every model into a new LinkedList
    filter        keep EHWT WAR or EHWT EXE
    names         the config-name strings
    setNames      those strings become the rows of the combo box
```

`setNames` removes the old rows, adds the new strings, and selects the first name. On Modify and List that first model is then written into the form with `apply`. On Delete the box only has the name.

Choosing another name looks up that name in the filtered linked list and writes that model into the form. The lookup uses the filtered list, not the whole map. Two types can share a name.

`setNames` sets a filling flag while it rebuilds the rows. Listeners ignore events during that rebuild, so filling the box does not ask the collection again.

---

## 3. If a value does not appear

Look at the step that lost it. The collection can hold the model while the combo box stays empty.

| What you see | What to think |
|---|---|
| The page just opened and the box is empty | That is correct. No radio has been selected. `setNames` was given no names. |
| The radio is selected and `getAllWc()` has models, but the box is empty | The copy or the filter dropped them. `takenFrom` keeps every model. `filter` keeps a model only when its weapon type is the selected radio. `EHWT_WAR` matches `EHWT WAR`. A different word does not match, and that model is left out. |
| `getWeaponState()` is null | The radio text is not EHWT WAR or EHWT EXE. The filter returns an empty linked list, and `setNames` clears the box. |
| The model is in the filtered list, but its name is not a row | `names` reads `getConfigName()`. A null or a blank `char[]` is skipped. If their name method has another name, change `nameOf` in `WeaponConfigLists`. |
| The rows exist, but the closed box looks blank | `setSelectedItem` did not find that exact string. The rows are still there. Open the list. The selected text must equal the string `names` put in. |
| Choosing a name does not fill the speeds and modes | The name was found, but the object is not the sample `WeaponConfig`. The drop-down can still show the name. `apply` writes fields only for that sample class. On their system, `apply` must call their getters. See `docs/If a value will not go on the form.md`. |
| WAR names show after you select EHWT EXE | The filter was skipped, or the weapon type on the model was not compared. Do not put `getAllWc()` straight into `setNames`. |

One bad name does not stop the others. A model with no name is omitted. The rest are still added.

---

## 4. The linked lists

Their collection is a map. The form does not walk that map with `get(i)`. A linked list is walked from the first item to the next. `get(i)` on a linked list starts again at the first item every time, so these methods use an iterator.

Each method returns a **new** `LinkedList`. Nothing is removed from their map.

| Linked list | Where | What it holds |
|---|---|---|
| `takenFrom` | `WeaponConfigLists` | Every model from `getAllWc()`, in a new `LinkedList`. |
| `filter` | `WeaponConfigLists` | Only the models for the selected weapon type. A new `LinkedList`. |
| `names` | `WeaponConfigLists` | Builds its name list in a `LinkedList`, then copies those strings into the `String[]` the combo box takes. |
| `getAllWc` | `WeaponConfigService` | `new LinkedList(map.values())`. The models, copied out of the map. |
| `modifyChoices` | `FunctionPage` | The filtered linked list for Modify. A name click reads this list. |
| `listChoices` | `FunctionPage` | The same for List. |
| `deleteChoices` | `FunctionPage` | The same for Delete. |
| The page opens | `onF2`, `onF3`, `onF4` | `new LinkedList()` and `setNames(new String[0])`. The box is cleared until a radio is selected. |

`modifyChoices`, `listChoices`, and `deleteChoices` are replaced each time the radio changes. They are the list `named` searches. Do not search the map again by name only.

The combo box itself is not a linked list. It is a `JComboBox`. It receives a `String[]` from `names`. `setNames` adds each string as one row.
