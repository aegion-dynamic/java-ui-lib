# Wire guidance forms

This page is the wire-guidance view. The class is `WgView`. Two forms on it hold values you can load and read:

* **Torpedo Trajectory.** One form for the selected tube. The drop-down chooses among `01` through `08`; load refreshes that same form.
* **Torpedo Parameters.** One table for the whole page. It is not split by tube.

A box holds text. A number is still text while it is on the form. `Convert` turns text into a number, and a number back into text.

The page opens with tube `06` showing. Tubes `07` and `08` are in the drop-down. They start empty, the same as the other tubes.

---

## Same shape as engagement and weapon config

You build one record and call one apply method. The engagement form and the weapon-config form work that way. The wire-guidance forms do too. The extra piece on trajectory is the tube name.

| Screen | How many records | Call |
|---|---|---|
| Engagement Parameters | One engagement on screen | `apply(engagement)` writes every box. `applyWeapon(config)` writes the weapon boxes. |
| Weapon configuration | One config on the create or modify form | The panel takes one `WeaponConfig` and writes the boxes. OK checks the limits. |
| Torpedo Parameters | One table for the whole page | `applyTorpedoParameters(value)` |
| Torpedo Trajectory | One form for the selected tube (`01`–`08`) | `applyTrajectory("02", value)` writes that shared form |

Torpedo parameters is one apply, the same as one engagement. Build a `TorpedoParameters`, set the strings, call apply once. A null property blanks that cell.

Trajectory is the same apply, once per tube. `"02"` and `"2"` are the same tube. Writing tube 02 leaves tube 03 as it was, and it does not change which tube is showing. Call `showTube("02")` when that tube should be on screen. Load all eight in a loop, then show the one the operator should see.

```java
Trajectory value = new Trajectory();
value.setRt(record.getRunTime());
value.setMaxRt(Convert.text(record.getMaxRt()));
value.setLat(Convert.text(record.getLat()));
value.setLon(Convert.text(record.getLon()));
value.setTgtId(record.getTargetId());
wg.applyTrajectory(record.getTube(), value);
```

Every setter takes a `String`. The form does not store a `Float`, an enum, or a unit. `Convert.text` turns a number into that string. `Convert.toFloat` reads a number string back. A clock such as `0:1:12` stays text: `toFloat` on it is null. A drop-down word that is not already in the list is added, so the load still shows. `""` clears a box. Null on a property is stored as `""`.

`isFilling()`, `addTubeListener`, `readTrajectory`, and `clearTrajectory` match the engagement form: `isFilling()`, `addEngmListener`, the getters, and a clear. Inside the tube listener, return when `isFilling()` is true, then call `getSelectedTube()`.

---

## The two kinds of cell

Each trajectory row has a left cell and a right cell. The parameter table is the same idea: grey on the left of the value pair, white on the right.

| What you see | Who fills it | What you call it in code |
|---|---|---|
| Grey cell | The program, from a stored record | output |
| White box | The person at the keyboard, or the program | input |
| Drop-down | The person, or the program | input. The value is the selected words. |

You can write both. You can read both. Grey cells do not take typing. White boxes do.

Homing Contact and Battery Voltage have a grey cell only. `P Mod A` and `P Mod B` are grey cells beside them. Motor Current, FOC Recap, Bin Pressure, and ACCHM Echo are grey on both sides and are not filled from the other system. Wire Guidance Mode is the Send button. It has no value.

---

## Tubes

A tube name is the text `"01"` through `"08"`. `"2"` is the same tube as `"02"`. `"9"` is not a tube. A missing tube does not change the form, and a read of it returns null.

Showing a tube and loading a tube are different.

| What you want | Call | What changes |
|---|---|---|
| Change which tube is on screen | `showTube("08")` | The drop-down, the title, and which set of boxes is visible |
| Put values into a tube | `applyTrajectory("08", value)` | That tube's boxes, even when another tube is on screen |
| See which tube is on screen | `getSelectedTube()` | Returns `"01"` through `"08"` |
| Copy a tube's boxes out | `readTrajectory("08")` | A new `Trajectory`. The screen stays as it is. |

On the WC footer, F7 swaps the button words to the tube row. F1 through F6 show tubes 01 through 06. F8 shows tube 07. F9 shows tube 08. F7 on that row is labelled TORPS and swaps the words back. See `docs/Footer.md`.

Each tube remembers its own boxes. Loading tube 02 leaves tube 03 as it was.

The same calls exist on `WgView` and on `WireGuidanceFormPanel`. `getForms()` returns the panel. The examples below use `wg`, a `WgView`.

| Support call | What it does |
|---|---|
| `applyTrajectory(tube, value)` | Write that tube. Same idea as `apply` on Engagement Parameters. |
| `readTrajectory(tube)` | Copy that tube out. Same idea as the engagement getters. |
| `clearTrajectory(tube)` | Blank that tube. |
| `showTube(tube)` | Show that tube. Does not load it. |
| `getSelectedTube()` | The tube on screen, `"01"` through `"08"`. |
| `addTubeListener(listener)` | Runs when the user picks a tube. The event text is not the tube. Call `getSelectedTube`. |
| `isFilling()` | True while `showTube` or `apply` is writing. Return from the listener. |
| `applyTorpedoParameters(value)` | Write the one parameter table. |
| `readTorpedoParameters()` | Copy that table out. |
| `clearTorpedoParameters()` | Blank that table. |

```java
wg.addTubeListener(new ActionListener() {
    public void actionPerformed(ActionEvent event) {
        if (wg.isFilling()) {
            return;
        }
        String tube = wg.getSelectedTube();
        Trajectory shown = wg.readTrajectory(tube);
    }
});
```

Load every tube from a list. The tube on screen does not change unless you call `showTube`.

```java
for (int i = 0; i < tubes.size(); i++) {
    TubeRecord record = (TubeRecord) tubes.get(i);
    Trajectory value = new Trajectory();
    value.setRt(record.getRunTime());
    value.setMaxRt(Convert.text(record.getMaxRt()));
    value.setLat(Convert.text(record.getLat()));
    value.setLon(Convert.text(record.getLon()));
    value.setTgtId(record.getTargetId());
    wg.applyTrajectory(record.getTube(), value);
}
wg.showTube("06");
```

`TubeRecord` stands for the torpedo record in the other system. `getTube()` is `"01"` through `"08"`.

---

## Trajectory boxes

The class is `Trajectory`. One object is one tube. The names match the labels on the form.

| Grey output | White input |
|---|---|
| RT | Max RT |
| WTB | |
| TTHB | TTVB |
| WR | ApfDtn |
| Achm | |
| NDB | |
| Lat | Lon |
| TTR | WTR |
| WCo | WCo |
| WSp | WSp |
| WDp | WDp |
| TGT ID, a drop-down | |

RT often looks like a clock, `0:1:12`. Leave that as text. Do not pass it through `Convert`.

### Put values on a tube

```java
Trajectory tube = new Trajectory();
tube.setRt("0:1:12");
tube.setMaxRt(Convert.text(26.5f));
tube.setLat(Convert.text(12.25f));
tube.setLon(Convert.text(78.5f));
tube.setTgtId("T3");
wc.applyTrajectory("02", tube);
```

`applyTrajectory` writes every box from the object. A property you never set is `""`, so that box is cleared. Fill the whole object, or read the tube first and change the fields you care about:

```java
Trajectory tube = wc.readTrajectory("02");
tube.setMaxRt(Convert.text(30f));
wc.applyTrajectory("02", tube);
```

Pass null as the value and the call does nothing. The boxes stay as they are.

### Read a tube

```java
Trajectory loaded = wc.readTrajectory("02");
String clock = loaded.getRt();
Float maxRt = Convert.toFloat(loaded.getMaxRt());
String target = loaded.getTgtId();
```

`toFloat` returns null when the box is blank or the text is not a number. `0:1:12` is not a number, so `toFloat` on RT is null. Read RT with `getRt()`.

A blank box comes back as `""`. A drop-down with nothing selected comes back as `""`.

---

## Torpedo parameters

The class is `TorpedoParameters`. There is one table. `applyTorpedoParameters` writes it. `readTorpedoParameters` copies it.

Every row has an output getter and, except the two rows below, an input getter. The output name ends in `Output`. The input name ends in `Input`.

| Row | Output | Input |
|---|---|---|
| Enable Dist | `short` as text | `short` as text |
| SA Pattern | drop-down: `TorpedoSearchPattern` — Auto, SP1, SP2, SP3, SP4, SP5, SP6 | drop-down: same rows. Starts on Auto |
| SA Width | `float` as text | `float` as text |
| SA Length | `short` as text | `short` as text |
| ASH | drop-down: `OnOff` — OFF, ON | drop-down: same rows. Starts on OFF |
| UDL | `float` as text | `float` as text |
| LDL | `float` as text | `float` as text |
| ACHM | drop-down: `AcousticHeadMode` — Passive, Simultaneous, Wake | drop-down: same rows. Starts on Simultaneous |
| Acoustic Mode | drop-down: `AcousticMode` — Active, Wake | drop-down: same rows. Starts on Active |
| Attack Mode | drop-down: `TargetType` — Sub Surface, Surface | drop-down: same rows. Starts on Sub Surface |
| Wake Sens | drop-down: `OnOff` — OFF, ON | drop-down: same rows. Starts on OFF |
| Fuse | drop-down: `OnOff` — OFF, ON | drop-down: same rows. Starts on OFF |
| Home Enab | drop-down: `OnOff` — OFF, ON | drop-down: same rows. Starts on ON |
| Int Guide Mode | drop-down: Auto, Pursuit, PN | drop-down: same rows. Starts on Auto |
| Torpedo Stop | drop-down: Running, E Stop, Stop | drop-down: same rows. Starts on Stop |
| Homing Contact | text | none. The cell beside it is the grey field `P Mod A` |
| Battery Voltage | text | none. The cell beside it is the grey field `P Mod B` |
| Motor Current | grey | grey. Not an integration value |
| FOC Recap | grey | grey. Not an integration value |
| Bin Pressure | grey | grey. Not an integration value |
| ACCHM Echo | grey | grey. Not an integration value |

```java
TorpedoParameters rows = new TorpedoParameters();
rows.setEnableDistOutput(Convert.text(500f));
rows.setEnableDistInput(Convert.text(480f));
rows.setSaPatternInput("SP2");
wc.applyTorpedoParameters(rows);

TorpedoParameters back = wc.readTorpedoParameters();
Float distance = Convert.toFloat(back.getEnableDistOutput());
String pattern = back.getSaPatternInput();
```

A drop-down selects the row with the same words. `SP2` selects SP2. A word that is not in the list clears that drop-down. `""` clears the selection. The output drop-down is disabled. It shows the same rows and does not take a click.

The same rule as trajectory applies: a property left at `""` clears that cell. Read the table first when you only want to change one row.

---

## Convert

`Convert` is `com.ecs.display.model.Convert`. It parses the whole box. It does not throw. Blank text and text that is not a number come back as null.

### Trajectory reference

One `Trajectory` is one tube. Every getter and setter takes a `String`. Grey cells are output. White cells are input. The form attaches no unit.

| Form label | Cell | Getter and setter | Data |
|---|---|---|---|
| RT | grey | `getRt` / `setRt` | Clock text. The box starts at `0:0:0`. Example `0:1:12`. Do not pass it through `Convert`. |
| Max RT | white | `getMaxRt` / `setMaxRt` | Number as text. `Convert.text` in, `Convert.toFloat` out. |
| WTB | grey | `getWtb` / `setWtb` | Text. No white box on this row. |
| TTHB | grey | `getTthb` / `setTthb` | Text. |
| TTVB | white | `getTtvb` / `setTtvb` | Number as text. |
| WR | grey | `getWr` / `setWr` | Text. |
| ApfDtn | white | `getApfDtn` / `setApfDtn` | Number as text. |
| Achm | grey | `getAchm` / `setAchm` | Text. No white box on this row. |
| NDB | grey | `getNdb` / `setNdb` | Text. No white box on this row. |
| Lat | grey | `getLat` / `setLat` | Number as text. Decimal degrees if you are handing a latitude. |
| Lon | white | `getLon` / `setLon` | Number as text. Decimal degrees if you are handing a longitude. |
| TTR | grey | `getTtr` / `setTtr` | Number as text. |
| WTR | white | `getWtr` / `setWtr` | Number as text. |
| WCo | grey | `getWCoOutput` / `setWCoOutput` | Number as text. |
| WCo | white | `getWCo` / `setWCo` | Number as text. The operator can type it. |
| WSp | grey | `getWSpOutput` / `setWSpOutput` | Number as text. |
| WSp | white | `getWSp` / `setWSp` | Number as text. The operator can type it. |
| WDp | grey | `getWDpOutput` / `setWDpOutput` | Number as text. |
| WDp | white | `getWDp` / `setWDp` | Number as text. The operator can type it. |
| TGT ID | drop-down | `getTgtId` / `setTgtId` | Text id. The list starts with one blank row. Any other word is added and selected. |
| Send | button | none | No value. It sits beside TGT ID. |

### Torpedo-parameter reference

One `TorpedoParameters` is the whole table. Output is the grey cell. Input is the white cell or the drop-down. Both are `String`. Call `get` and `set` with the name in the table, for example `getEnableDistOutput` / `setEnableDistOutput`.

A number cell is number-as-text: `Convert.text` in, `Convert.toFloat` out. A drop-down must use these words, including case. An unknown word clears that drop-down. `""` clears the selection. The output drop-down is disabled and uses the same rows as the input.

| Row | Output | Output data | Input | Input data |
|---|---|---|---|---|
| Enable Dist | `EnableDistOutput` | `short`. `Convert.text` in, `Convert.toShort` out | `EnableDistInput` | `short` |
| SA Pattern | `SaPatternOutput` | drop-down, same rows as the input, disabled | `SaPatternInput` | `TorpedoSearchPattern`: `Auto`, `SP1`, `SP2`, `SP3`, `SP4`, `SP5`, `SP6`. Starts on `Auto`. |
| SA Width | `SaWidthOutput` | `float`. `Convert.text` in, `Convert.toFloat` out | `SaWidthInput` | `float` |
| SA Length | `SaLengthOutput` | `short`. `Convert.toShort` out | `SaLengthInput` | `short` |
| ASH | `AshOutput` | drop-down, same rows as the input, disabled | `AshInput` | `OnOff`: `OFF`, `ON`. Starts on `OFF`. |
| UDL | `UdlOutput` | `float` | `UdlInput` | `float` |
| LDL | `LdlOutput` | `float` | `LdlInput` | `float` |
| ACHM | `AchmOutput` | drop-down, same rows as the input, disabled | `AchmInput` | `AcousticHeadMode`: `Passive`, `Simultaneous`, `Wake`. Starts on `Simultaneous`. |
| Acoustic Mode | `AcousticModeOutput` | drop-down, same rows as the input, disabled | `AcousticModeInput` | `AcousticMode`: `Active`, `Wake`. Starts on `Active`. |
| Attack Mode | `AttackModeOutput` | drop-down, same rows as the input, disabled | `AttackModeInput` | `TargetType`: `Sub Surface`, `Surface`. Starts on `Sub Surface`. |
| Wake Sens | `WakeSensOutput` | drop-down, same rows as the input, disabled | `WakeSensInput` | `OnOff`: `OFF`, `ON`. Starts on `OFF`. |
| Fuse | `FuseOutput` | drop-down, same rows as the input, disabled | `FuseInput` | `OnOff`: `OFF`, `ON`. Starts on `OFF`. |
| Home Enab | `HomeEnabOutput` | drop-down, same rows as the input, disabled | `HomeEnabInput` | `OnOff`: `OFF`, `ON`. Starts on `ON`. |
| Int Guide Mode | `IntGuideModeOutput` | drop-down, same rows as the input, disabled | `IntGuideModeInput` | `Auto`, `Pursuit`, `PN`. Starts on `Auto`. |
| Torpedo Stop | `TorpedoStopOutput` | drop-down, same rows as the input, disabled | `TorpedoStopInput` | `Running`, `E Stop`, `Stop`. Starts on `Stop`. |
| Homing Contact | `HomingContactOutput` | text | none | `P Mod A` is a grey field beside this row. |
| Battery Voltage | `BatteryVoltageOutput` | text | none | `P Mod B` is a grey field beside this row. |
| Motor Current | `MotorCurrentOutput` | grey, not filled from the other system | `MotorCurrentInput` | grey |
| FOC Recap | `FocRecapOutput` | grey, not filled from the other system | `FocRecapInput` | grey |
| Bin Pressure | `BinPressureOutput` | grey, not filled from the other system | `BinPressureInput` | grey |
| ACCHM Echo | `AcchmEchoOutput` | grey, not filled from the other system | `AcchmEchoInput` | grey |

| You have | Call | You get |
|---|---|---|
| Text from a box | `Convert.toFloat(text)` | A `Float`, or null |
| Text from a short box, such as Enable Dist or SA Length | `Convert.toShort(text)` | A `Short`, or null. A decimal is null |
| A short you want to show | `Convert.text(distance)` | The digits. A null `Short` becomes `""` |
| Text from a box | `Convert.toDouble(text)`, `toInt`, `toLong` | That number, or null |
| A digit character, such as `'6'` | `Convert.toFloat('6')` | `6.0`, or null when it is not a digit |
| A float you want to show | `Convert.text(26.5f)` | `"26.5"` |
| A null number | `Convert.text((Float) null)` | `""` |
| A `char[]` name | `Convert.text(chars)` | The string. Null becomes `""` |
| A string you need as `char[]` | `Convert.chars(text)` | The characters. Null becomes an empty array |

`toInt("24.5")` is null. An int box has to be a whole number. `"24 kn"` is null as well. This class does not pull a number out of a longer sentence.

`text` writes a float or a double with the same `0.##` form as the weapon forms, so `26.99` stays `26.99`.

---

## What these calls do not touch

* The depth plot. Use `loadAllDepthPoints`, `addOneDepthPoint`, `clearDepth`, and the Depth Band methods (`setDepthOwnship`, `setDepthMarker`, …). While WC is showing, the 500 ms page scheduler also reloads forms and depth; see `docs/Wire guidance.md`.
* The gauges, the note, Demon Spectrum, and LL Torpedo Distance.
* Which tube is visible. Use `showTube` for that.
* The Send buttons.

`setTrajectory` and `setTorpedoParameters` replace the panel on screen. After that, `apply` and `read` still talk to the boxes this page built, which are no longer the ones the user sees. Leave those two replace methods unused when you are loading and reading the forms.
