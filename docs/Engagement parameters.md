# Engagement parameters

This is the form in the lower right when the window opens. The class is `EngagementParametersPanel`. List engagements (F5) is the same form with the fields locked (`ListEngagementPanel`). ENGM still chooses which stored engagement to show.

Two writes land on this form:

1. `applyWeapon` copies a saved weapon configuration onto the weapon and parameter boxes.
2. `apply` copies a saved engagement onto ENGM, the tube, and the target boxes.

The `get…` methods read the boxes back when you save. Their weapon-config type has getters and setters only. Copy those getters into the boxes. Leave `configNameText`, `toInitialSpeed`, `getKnots`, `getMeters`, and `Speed.parse` out. Those methods are on this sample, and a missing one blanks nothing else: one bad value clears that one box.

---

## Which get and set is which box

`Engagement` stores strings under abstract names. Each get and set below is the same string. `apply` calls the getter and writes the box. No screen code calls these setters. A name that is not in this table is stored on `Engagement` and is not a box on this form: `p7`, `field4`, `field5`, `field6`.

| Form field | `Engagement` get and set |
|---|---|
| ENGM | `getField2` / `setField2` |
| ENGM Type | `getGroup1` / `setGroup1` |
| Tube | `getField3` / `setField3` |
| CONFIG NAME | `getGroup5` / `setGroup5` |
| TB | `getP1` / `setP1` |
| RB | `getP2` / `setP2` |
| Dp | `getP4` / `setP4` |
| Lng | `getP8` / `setP8` |
| Lat | `getP9` / `setP9` |
| WCse | `getField1` / `setField1` |
| Prog CSe | `getGroup2` / `setGroup2` |
| ITA | `getGroup3` / `setGroup3` |
| Wake EAl | `getGroup4` / `setGroup4` |
| WAKE EAL | `getP3` / `setP3` |
| RT | `getP5` / `setP5` |
| MAX. RT | `getP6` / `setP6` |

`applyWeapon` fills the weapon boxes from `WeaponConfig`. The panel getter reads that same box back. The names are not always the same word.

| Form field | Panel getter | `WeaponConfig` getter that fills it |
|---|---|---|
| EHWT WAR / EHWT EXE | `getWeapon` | `getWeapon` |
| CONFIG NAME | none on the panel | `getConfigName` |
| Initial Speed | `getInitialSpeed` | `getInitialSpeed` |
| Ordered Speed | `getOrderedSpeed` | `getOrderedSpeed` |
| Ordered Depth | `getOrderedDepth` | `getOrderedDepth` |
| Search Speed | `getSearchSpeed` | `getSearchSpeed` |
| Enab dist (m) | `getEnbDist` | `getEnbDist` |
| Saf dist (m) | `getSafDist` | none. The box is drawn and nothing writes it. |
| UDL ( M) | `getUdl` | `getUdl` |
| LDL (m) | `getLdl` | `getLdl` |
| MAX DIST | `getMaxDist` | `getMaxRd` |
| Sonar Range | `getSonarRange` | `getAttackSonarRange` |
| Acoustic head mode | `getAcousticHeadMode` | `getAcousticHeadMode` |
| Attack mode | `getAttackMode` | `getAttackMode` |
| Wake Sensor | `getWakeSensor` | `getWakeGuidance` |
| Guidance Mode | `getGuidanceMode` | `getGuidanceMode` |
| Type | `getTargetType` | none. The drop-down starts blank. |

`getAsh` and `WeaponConfig.getAsh` share a combo that is not placed on the form. ASH is not a visible field.

These labels are drawn and have no getter and no setter: TRACK, TR, TCo, TSp, ATB.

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
| WCse, Prog CSe, ITA, Wake EAl, WAKE EAL, RT, MAX. RT | text | Calculated engagement parameters. `apply` writes them from the engagement. |
| Acoustic head mode | drop-down | Attack parameters. `Passive`, `Simultaneous`, `Wake`. |
| Attack mode | drop-down | `Sub Surface`, `Surface`. |
| Wake Sensor | drop-down | `OFF`, `ON`. |
| Guidance Mode | drop-down | `Bg Rider Out`, `CCM`, `TCCM`. |
| TRACK, TB, TR, TSp, ATB, Lng | text | Target parameters. |
| RB, Dp, TCo, Lat | text | Target parameters, right column. |
| Type | drop-down | Target parameters. `Sub Surface`, `Surface`. Starts blank. |

ASH is not on this form. Sonar Range is the calculated box `applyWeapon` writes, from `getAttackSonarRange`. TRACK, TR, TCo, TSp, and ATB are drawn and are not read or written by `apply` or `applyWeapon`.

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

`apply` writes an engagement: ENGM, ENGM Type, Tube, config name, TB, RB, Dp, Lat, Lng, WCse, Prog CSe, ITA, Wake EAl, WAKE EAL, RT, and MAX. RT.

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
