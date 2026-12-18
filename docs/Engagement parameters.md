# Engagement parameters

This is the form in the lower right when the window opens. The class is `EngagementParametersPanel`. List engagements (F5) is the same form with the fields locked (`ListEngagementPanel`). ENGM still chooses which stored engagement to show.

Two writes land on this form:

1. `applyWeapon` copies a saved weapon configuration onto the weapon and parameter boxes.
2. `apply` copies a saved engagement onto ENGM, the tube, and the target boxes.

The `get…` methods read the boxes back when you save. Their weapon-config type has getters and setters only. Copy those getters into the boxes. Leave `configNameText`, `toInitialSpeed`, `getKnots`, `getMeters`, and `Speed.parse` out. Those methods are on this sample, and a missing one blanks nothing else: one bad value clears that one box.

---

## Which get and set is which box

`Engagement` stores strings. `apply` calls the getter and writes the box. TRACK, TR, TCo, TSp, ATB, and Type use those names on `Engagement`. The older boxes still use the abstract names. A name that is not in this table is stored on `Engagement` and is not a box on this form: `p7`, `field4`, `field5`, `field6`.

| Form field | `Engagement` get and set | Data |
|---|---|---|
| ENGM | `getField2` / `setField2` | Whole-number text. `getEngmId` reads it back as `Integer`, or null. |
| ENGM Type | `getGroup1` / `setGroup1` | Text. |
| Tube | `getField3` / `setField3` | Number text. `apply` keeps a plain decimal and blanks anything else. |
| CONFIG NAME | `getGroup5` / `setGroup5` | Text. |
| TB | `getP1` / `setP1` | Number text. |
| RB | `getP2` / `setP2` | Number text. |
| Dp | `getP4` / `setP4` | Number text. |
| Lng | `getP8` / `setP8` | Number text. The panel reads it with `getLng` and writes it with `setLng`. |
| Lat | `getP9` / `setP9` | Number text. The panel reads it with `getLat` and writes it with `setLat`. |
| TRACK | `getTrack` / `setTrack` | Number text. The panel reads it with `getTrack` and writes it with `setTrack`. |
| TR | `getTr` / `setTr` | Number text. The panel reads it with `getTr` and writes it with `setTr`. |
| TCo | `getTCo` / `setTCo` | Number text. Target course. The panel reads it with `getTCo` and writes it with `setTCo`. |
| TSp | `getTSp` / `setTSp` | Number text. Target speed. The panel reads it with `getTSp` and writes it with `setTSp`. |
| ATB | `getAtb` / `setAtb` | Number text. The panel reads it with `getAtb` and writes it with `setAtb`. |
| Type | `getTargetType` / `setTargetType` | `Sub Surface` or `Surface`. `apply` selects that row. The panel `getTargetType` returns `TargetType`. `setTargetType` selects it. |
| WCse | `getField1` / `setField1` | Number text. |
| Prog CSe | `getGroup2` / `setGroup2` | Number text. |
| ITA | `getGroup3` / `setGroup3` | Number text. |
| Wake EAl | `getGroup4` / `setGroup4` | Number text. |
| WAKE EAL | `getP3` / `setP3` | Number text. |
| RT | `getP5` / `setP5` | Number text. |
| MAX. RT | `getP6` / `setP6` | Number text. |

Number text here is an unsigned decimal such as `12` or `12.5`. `apply` drops a value that is not that shape, and that one box stays blank.

`applyWeapon` fills the weapon boxes from `WeaponConfig`. The panel getter reads that same box back. The names are not always the same word.

| Form field | Panel getter | `WeaponConfig` getter that fills it | Data |
|---|---|---|---|
| EHWT WAR / EHWT EXE | `getWeapon` | `getWeapon` | `WeaponConfigState`: `EHWT_WAR` or `EHWT_EXE`. The buttons say `EHWT WAR` and `EHWT EXE`. |
| CONFIG NAME | none on the panel | `getConfigName` | `char[]`. |
| Initial Speed | `getInitialSpeed` | `getInitialSpeed` | `Double`, knots. Rows are `24`, `30`, `35`, `40`, `45`, `50`. |
| Ordered Speed | `getOrderedSpeed` | `getOrderedSpeed` | `Double`, knots, 24 through 50. |
| Ordered Depth | `getOrderedDepth` | `getOrderedDepth` | `Double`, metres, 0 through 600. |
| Search Speed | `getSearchSpeed` | `getSearchSpeed` | `Double`, knots, 24 through 50. |
| Enab dist (m) | `getEnbDist` | `getEnbDist` | `Float`, metres. |
| Saf dist (m) | `getSafDist` | none. The box is drawn and nothing writes it. | `Float`, metres, when the box has a number. |
| UDL ( M) | `getUdl` | `getUdl` | `Float`, metres, 0 through 600. |
| LDL (m) | `getLdl` | `getLdl` | `Float`, metres, 0 through 600, and greater than UDL. |
| MAX DIST | `getMaxDist` | `getMaxRd` | `Float`. |
| Sonar Range | `getSonarRange` | `getAttackSonarRange` | `Float`. |
| Acoustic head mode | `getAcousticHeadMode` | `getAcousticHeadMode` | `AcousticHeadMode`. Rows: `Passive`, `Simultaneous`, `Wake`. |
| Attack mode | `getAttackMode` | `getAttackMode` | `TargetType`. Rows: `Sub Surface`, `Surface`. |
| Wake Sensor | `getWakeSensor` | `getWakeGuidance` | `OnOff`. Rows: `OFF`, `ON`. |
| Guidance Mode | `getGuidanceMode` | `getGuidanceMode` | `GuidanceMode`. Rows: `Bg Rider Out`, `CCM`, `TCCM`. |
| Type | `getTargetType` | none. The drop-down starts blank. | `TargetType`. Rows: `Sub Surface`, `Surface`. |

`getAsh` and `WeaponConfig.getAsh` share a combo that is not placed on the form. ASH is not a visible field.

TB, RB, and Dp use the same panel get and set names: `getTb` / `setTb`, `getRb` / `setRb`, `getDp` / `setDp`.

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
| TRACK, TB, TR, TSp, ATB, Lng | text | Target parameters. Each has a panel get and set. |
| RB, Dp, TCo, Lat | text | Target parameters, right column. Each has a panel get and set. |
| Type | drop-down | Target parameters. `Sub Surface`, `Surface`. Starts blank. `apply` writes `Engagement.getTargetType`. |

ASH is not on this form. Sonar Range is the calculated box `applyWeapon` writes, from `getAttackSonarRange`. `apply` writes TRACK, TR, TCo, TSp, ATB, and Type from the engagement.

Choosing an id in the ENGM drop-down calls `clearDetails` before any other listener. That blanks every box except the selected id. `apply` clears the same way, then writes the engagement, so a box the new engagement does not fill stays blank.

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
