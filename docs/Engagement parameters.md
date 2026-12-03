# Engagement parameters

This is the form in the lower right when the window opens. The class is `EngagementParametersPanel`. List engagements (F5) is the same form with the fields locked (`ListEngagementPanel`). ENGM still chooses which stored engagement to show.

Two writes land on this form:

1. `applyWeapon` copies a saved weapon configuration onto the weapon and parameter boxes.
2. `apply` copies a saved engagement onto ENGM, the tube, and the target boxes.

The `get…` methods read the boxes back when you save. Their weapon-config type has getters and setters only. Copy those getters into the boxes. Leave `configNameText`, `toInitialSpeed`, `getKnots`, `getMeters`, and `Speed.parse` out. Those methods are on this sample, and a missing one blanks nothing else: one bad value clears that one box.

---

## Components

| Control | Kind | What it holds |
|---|---|---|
| ENGM | drop-down | An integer id. `setEngmIds` keeps only whole numbers. `getEngmId` reads the selected id. `addEngmListener` runs when the id changes. |
| Tube, ENGM Type | text | Engagement identity. |
| EHWT WAR / EHWT EXE | radios | Weapon type. |
| CONFIG NAME | text | Config name. Their getter is a `char[]`. |
| Initial, Ordered, Search Speed, Ordered Depth | text | Torpedo trajectory. |
| Enab dist, Saf dist, UDL, LDL, MAX DIST | text | Safety parameters. |
| WCse, Prog CSe, ITA, Sonar Range, Wake EAl, WAKE EAL, RT, MAX. RT | text | Calculated engagement parameters. Sonar Range is the one `applyWeapon` writes. |
| Acoustic head mode | drop-down | Attack parameters. `Passive`, `Simultaneous`, `Wake`. |
| Attack mode | drop-down | `Sub Surface`, `Surface`. |
| Wake Sensor | drop-down | `OFF`, `ON`. |
| Guidance Mode | drop-down | `Bg Rider Out`, `CCM`, `TCCM`. |
| TRACK, TB, TR, TSp, ATB, Lng | text | Target parameters. |
| RB, Dp, TCo, Lat | text | Target parameters, right column. |
| Type | drop-down | Target parameters. `Sub Surface`, `Surface`. Starts blank. |

ASH is not on this form. WCse, Prog CSe, ITA, Wake EAl, WAKE EAL, RT, MAX. RT, TRACK, TR, TCo, TSp, and ATB are drawn and are not read or written by `apply` or `applyWeapon`.

List mode locks every field except ENGM and shows Cancel.

---

## Writing a value onto the form

Walk the saved object with its getters and put each result in the matching control.

| Getter | Becomes |
|---|---|
| `getWeapon()` | The EHWT radio. `EHWT_WAR` matches `EHWT WAR`. |
| `getConfigName()` | The name text, from the `char[]`. |
| speed, depth, distance getters | The number in that text box. A `Speed` or `Distance` is read from the number in its text, such as `24` or `24 kn`. |
| `getAsh()`, `getAcousticHeadMode()`, `getAttackMode()`, `getWakeGuidance()`, `getGuidanceMode()` | The matching row. `Choice.select` matches the letters, so `Passive` and `PASSIVE` both select `Passive`. |

`apply` writes an engagement: ENGM, ENGM Type, Tube, config name, TB, RB, Dp, Lat, Lng.

A bad value blanks that one box. The rest of the form still fills.

| What you see | What to change |
|---|---|
| `configNameText` or a `to…` method is undefined | Delete that call. Use the getter. |
| `getKnots` or `getMeters` is undefined | Pass the getter to `numberText`. Do not call those methods. |
| A speed or distance box stays blank | The getter's text has no number. Print `String.valueOf` of it. |
| A drop-down stays blank | The row letters differ from the getter. `ASH_ON` does not select `ON`. Guidance only has those three words. Do not use `setSelectedItem` with the enum. |
| A radio stays blank | Select it with the words on the button. |

Their setter receives the decimal the form read: `new Speed(getInitialSpeed().doubleValue())`, `new Distance(getEnbDist().floatValue())`.

---

## Reading the form

| Method | Returns |
|---|---|
| `getWeapon()` | `EHWT_WAR`, `EHWT_EXE`, or null. |
| `getInitialSpeed()`, `getOrderedSpeed()`, `getOrderedDepth()`, `getSearchSpeed()` | `Double`, or null when the box has no number. |
| `getEngmId()` | The selected ENGM id, or null. |
| `getEnbDist()`, `getSafDist()`, `getUdl()`, `getLdl()`, `getSonarRange()`, `getMaxDist()` | `Float`, or null. |
| `getAsh()`, `getAcousticHeadMode()`, `getAttackMode()`, `getWakeSensor()`, `getGuidanceMode()`, `getTargetType()` | The enum whose letters match the selected word, or null. |
| `getSelectedName()` | The ENGM row. |
