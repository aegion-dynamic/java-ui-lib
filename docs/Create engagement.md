# Create engagement

This is a separate form from Engagement Parameters. The class is `CreateEngagementPanel`. Modify uses the same class with the title MODIFY ENGAGEMENT and a name drop-down (`ModifyEngagementPanel`).

On Create you type the name and press OK. `readForm` copies every control into one `Engagement`, and that object goes to the backend. On Modify you pick a name. The page loads that engagement and calls `apply`, which writes it back onto these same controls. `resetForCreate` restores the starting values listed below.

---

## Components

| Control | Kind | What it holds |
|---|---|---|
| Eng No | text | `getField1` / `setField1`. |
| Engagement Name | text on Create, drop-down on Modify | `getField2`. `setNames` fills the drop-down and selects the first name. |
| Engagement State | radios | `getGroup1`. Starts at Prosp Eng. |
| Weapon Select | radios | `getGroup2`. Starts at ETH WVR. |
| Linked Launch | radios | `getGroup3`. Starts at No. |
| Torpedo Distance | text and an OK button | `getField3`. Starts at 0. |
| Tube Select | radios | `getGroup4`. Starts at Tube 1. |
| Weapon Configuration Selection | drop-down | `getGroup5`. |
| TB, RB, TP, Dp, Tpe, TCa, ATg | text | `getParameter` with that label. |
| Surface / type beside ATg | drop-down | `getField4`. |
| Long, Lat | text | `getParameter("Long")`, `getParameter("Lat")`. |
| Track | drop-down | `getField5`. |
| Comments | text area | `getField6`. |

`isFilling()` is true while `apply` or `setNames` is changing the controls, so a name listener does not load the same engagement again.

---

## Writing a value onto the form

`apply` copies one `Engagement` onto the controls and scrolls to the top. `resetForCreate` puts back the starting values above.

A name chosen on Modify is `getSelectedName()`. The page loads that engagement and calls `apply`.

---

## Reading the form

`readForm` copies every control into one `Engagement`. Call it from the OK listener and pass that object to the backend.

| Method | Control |
|---|---|
| `getField1` | Eng No |
| `getField2` | Engagement Name, typed or selected |
| `getGroup1` … `getGroup4` | The four radio groups |
| `getParameter(name)` | The named target field, or `""` |
| `getField6` | Comments |
