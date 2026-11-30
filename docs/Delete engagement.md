# Delete engagement

The class is `DeleteEngagementPanel`. The form is only an engagement number and the name that belongs to it. The rest of the engagement stays unloaded.

Give the numbers you already have to `setEngNumbers`. The first number is selected. When the user changes the number, look up that engagement and call `setEngName` with its name. OK then deletes `getEngNo()`.

---

## Components

| Control | Kind | What it holds |
|---|---|---|
| Eng No | drop-down | Starts as `1`, `2`, `3`. `setEngNumbers` replaces that list and selects the first number. An empty array leaves it empty. |
| Eng Name | text | The name for the selected number. |
| Cancel, OK | buttons | OK is wired by the page. |

---

## Reading and writing

| Method | What it does |
|---|---|
| `getEngNo()` | The selected number, or `""`. |
| `getEngName()` | The name text. |
| `setEngName(name)` | Writes the name. `""` clears it. |

There is no `apply`. When the number changes, the page looks up that engagement and calls `setEngName`.
