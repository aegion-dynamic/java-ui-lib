# Start, models, and the PPI

This note is the current layout. Java starts `com.ecs.display.EcsView`. The forms read models out of a list or a map. The PPI paints one snapshot, not the collection itself.

The language level is Java 6. `pom.xml` sets `maven.compiler.source` and `maven.compiler.target` to `1.6`. Write `new ArrayList()`, not `new ArrayList<>()`. Write an anonymous class, not a lambda. A local variable read by that class is `final`.

---

## How Java starts the window

The jar's manifest names one class. Maven writes that name from `pom.xml`:

```text
mainClass = com.ecs.display.EcsView
```

`java -jar target/java-ui-1.0.jar` and `make run` both ask the JVM for that class. The JVM looks for a method with this exact shape:

```java
public static void main(String[] args)
```

`EcsView.main` does not build the window on the thread that entered `main`. Swing drawing has to happen on the event thread. `main` hands a `Runnable` to `SwingUtilities.invokeLater`. When the event thread runs it, `new EcsView()` builds the header, the footer, the Eng page, and the wire-guidance page, then `setVisible(true)` shows the window.

```text
java -jar
    reads the manifest
    calls EcsView.main
        invokeLater
            new EcsView()
            setVisible(true)
```

`EcsView` is the parent. It does not own the records. `EngagementView` is the Eng child. `WgView` is the wire-guidance child. The parent only swaps which child is showing and moves the shared COG/SOG strip and the shared PPI onto the child that is visible.

There is no second main class. A class with a `main` method that is not named in the manifest does not start.

---

## A model is one record

A model is a plain object. It has fields and getters. It has no buttons and no text boxes.

| Model | One record of | Where it lives |
|---|---|---|
| `WeaponConfig` | One weapon configuration | A `Map` |
| `Engagement` | One engagement | An `ArrayList` |
| `Trajectory` | The trajectory boxes for one tube | The torpedo collection, per tube |
| `TorpedoParameters` | The torpedo-parameter boxes | The torpedo collection |

`WeaponConfigService` and `EngagementService` are stand-ins so the forms can be tried before the server folder is on the classpath. Their map and their list have the same shape as the server collections. When the server classes are linked, the view calls those collections and these stand-ins go away.

You do not copy the collection into a second store and treat the copy as the record. You take the model out, read it, and write back onto that same object.

```text
load
    model = the object already in the list or the map
    form.apply(model)

read
    form.readForm() writes a model
    put that model back with the same key, or set the fields on the object you already hold
```

---

## Reading a model directly

Ask the getter. Do not read the field from another class. The getter is the door.

A weapon configuration:

```java
WeaponConfig config = service.findByName("Alpha");
String name = config.configNameText();
Double knots = config.getOrderedSpeed();
Speed speed = config.toOrderedSpeed();
OnOff ash = config.getAsh();
```

| Getter | What you get | When it is null |
|---|---|---|
| `getWeapon()` | `EHWT_WAR` or `EHWT_EXE` | No radio was selected. |
| `getConfigName()` | A `char[]` copy of the name | The copy is empty, not null. Use `configNameText()` for a `String`. |
| `getInitialSpeed()`, `getOrderedSpeed()`, `getSearchSpeed()` | Knots as `Double` | The box was blank or not a number. |
| `getOrderedDepth()` | Metres as `Double` | Same. |
| `getEnbDist()`, `getUdl()`, `getLdl()`, `getMaxRd()`, `getAttackSonarRange()` | Metres as `Float` | Same. |
| `getAsh()`, `getWakeGuidance()` | `OnOff` | Nothing selected. |
| `getAcousticHeadMode()`, `getAttackMode()`, `getGuidanceMode()`, `getHomingMode()` | That enum | Nothing selected. |
| `getComments()` | The comment text | Empty string, not null. |

The `to…` methods wrap a number in `Speed`, `Depth`, or `Distance`. They return null when the getter is null. They do not throw.

An engagement is stored with the ENGM id in `getField2()` as text. `findByName` looks that text up. On the form, `getEngmId()` is the `Integer`. Pass `id.toString()` into `findByName`.

A trajectory or a torpedo-parameter object stores strings, because the boxes are strings. `Convert` turns a string into a number when you need the number. See the basic functions below.

Null means that one value was missing. Leave that box blank. Do not skip the rest of the model.

---

## A map

A `Map` stores a value under a key. Weapon configurations use a `HashMap`. The key is the weapon type, a slash, and the config name.

```text
EHWT_WAR/Alpha  ->  that WeaponConfig
EHWT_EXE/Alpha  ->  a different WeaponConfig
```

WAR and EXE with the same name are two entries. `create` and `update` both call `put`. `put` replaces whatever was already under that key.

Java 6 maps are raw in this project. Cast the value when you take it out.

```java
Map configs = new HashMap();
configs.put("EHWT_WAR/Alpha", config);

WeaponConfig stored = (WeaponConfig) configs.get("EHWT_WAR/Alpha");
boolean removed = configs.remove("EHWT_WAR/Alpha") != null;
```

| Call | What it does |
|---|---|
| `put(key, value)` | Stores the value. Replaces the old value for that key. |
| `get(key)` | The value, or null when the key is missing. |
| `remove(key)` | Drops that entry. Returns the old value, or null. |
| `containsKey(key)` | True when the key is present. |
| `size()` | How many entries. |
| `values()` | The models, without the keys. |
| `keySet()` | The keys, without the models. |

Walk the values with an `Iterator`. Do not assume an order. `HashMap` does not keep insertion order.

```java
Iterator it = configs.values().iterator();
while (it.hasNext()) {
    WeaponConfig stored = (WeaponConfig) it.next();
    String name = stored.configNameText();
}
```

`it.remove()` during that loop removes from the map. Removing any other way while the iterator is running throws.

`WeaponConfigService.getAllWc()` returns a new `LinkedList` of the values. That list is a copy for the form to filter. Changing the list does not change the map. `WeaponConfigLists.takenFrom` accepts either that collection or the map itself. If you pass the map, it copies `values()`.

`findByName` returns the first model whose name matches, of either weapon type. `deleteMatch(weapon, name)` removes only that type. `listByWeapon` keeps one type.

---

## An ArrayList

An `ArrayList` stores engagements in the order they were added. The index is the position, starting at 0. There is no key.

```java
List engagements = new ArrayList();
engagements.add(engagement);

Engagement first = (Engagement) engagements.get(0);
int count = engagements.size();
```

| Call | What it does |
|---|---|
| `add(model)` | Appends. The new index is `size() - 1`. |
| `add(index, model)` | Inserts and shifts later rows to the right. |
| `get(index)` | The model at that position. Throws when the index is out of range. |
| `set(index, model)` | Replaces that position. The size stays the same. |
| `remove(index)` | Drops that position and shifts later rows left. |
| `remove(model)` | Drops the first equal object. |
| `size()` | How many models. |
| `isEmpty()` | True when size is 0. |

`EngagementService.update` walks the list with a `for` loop, compares `getField2()`, and `set`s that index. If the name is new, it `add`s. `deleteByName` calls `remove(i)` and then returns, so the loop does not keep going after the shift.

```java
for (int i = 0; i < engagements.size(); i++) {
    Engagement stored = (Engagement) engagements.get(i);
    if (name.equals(stored.getField2())) {
        return stored;
    }
}
```

A `LinkedList` is also a `List`. Weapon-config filtering uses one because the page only walks it from the front. Do not use `get(i)` on that linked list. Use an iterator. `get(i)` on a linked list walks from the start every time.

| | `ArrayList` | `HashMap` | `LinkedList` |
|---|---|---|---|
| Look up | By index | By key | Walk from the front |
| Order | Insertion order | No order | Insertion order |
| Used here | Engagements | Weapon configurations | A copy of the weapon models for the drop-down |

The enhanced `for` loop is legal in Java 6. This project uses the index loop and the iterator so the cast stays visible.

---

## Basic functions

`Convert` is the set of conversions for text that came out of a box. Blank text and text that is not a number return null. Nothing here throws.

| Call | Result |
|---|---|
| `Convert.blank(text)` | True when the text is null or only spaces. |
| `Convert.toFloat(text)` | `Float`, or null. |
| `Convert.toDouble(text)` | `Double`, or null. |
| `Convert.toInt(text)` | `Integer`, or null. `24.5` is null. The whole string has to be an int. |
| `Convert.toLong(text)` | `Long`, or null. |
| `Convert.toFloat(char)` | The digit `0`–`9` as a float, or null. |
| `Convert.toDouble(char)` | The same digit as a double, or null. |
| `Convert.toInt(char)` | The digit as an `Integer`, or null. |
| `Convert.toChar(text)` | The first character, or null when the text is blank. |
| `Convert.toBoolean(text)` | `Boolean.TRUE` for `true`, `Boolean.FALSE` for `false`. Anything else is null. Case does not matter. |
| `Convert.chars(text)` | A `char[]`. Null becomes an empty array. |
| `Convert.text(chars)` | A `String`. Null becomes `""`. |
| `Convert.text(number)` | `0.##` with a US decimal point. Null becomes `""`. |
| `Convert.text(flag)` | `true` or `false`. A null `Boolean` becomes `""`. |

```java
Double knots = Convert.toDouble(orderedSpeed.getText());
if (knots != null && knots.doubleValue() >= 24.0 && knots.doubleValue() <= 50.0) {
    config.setOrderedSpeed(knots);
}
String shown = Convert.text(config.getOrderedSpeed());
```

The weapon form's own `decimal` method is looser than `Convert.toDouble`. It accepts `24 kn` by taking the first number in the text. `Convert.toDouble("24 kn")` is null, because the whole string has to be a number. Use `Convert` when you already isolated the number. Use the form's `readForm` when you want the box, units and all.

`Numbers.format` is what `Convert.text` calls for a float or a double.

---

## Weapon-config limits

The hint under Cancel and OK is the limit for the field that is focused. OK calls `withinLimits()` and does not save while a limit fails. The failing hint is drawn with a red border.

| Field | Allowed |
|---|---|
| Config name | Not empty. |
| Initial Speed | One of 24, 30, 35, 40, 45, 50. |
| Ordered Speed, Search Speed | 24 through 50 knots. |
| Ordered Depth, UDL, LDL | 0 through 600 metres. |
| LDL | Greater than UDL. |
| ASH, Acoustic Head Mode, Attack Mode, Wake Guidance, Guidance Mode, Homing Mode | A row has to be selected. |

The hint text is the sentence in `docs/Weapon configuration.md`.

---

How to fill one engagement, several engagements, and several torpedoes, and how the ASH lines are calculated, is in `docs/Passing data to the PPI.md`.

## How the PPI takes data

The PPI is one `GraphicsView`. Eng builds it. The parent keeps that same object. On Eng it sits in the centre. On wire guidance, `placePlot` moves it into the left centre of `WgView`, and `takePlot` moves it back. The plot is not built a second time.

`GraphicsView` does not read the engagement list from the forms. It paints a `GraphicsSceneState`. That object is a snapshot for one frame. It is not a record in the collection.

### Snapshot shape

| Field | Role |
|---|---|
| `ownship` (`OwnshipData`) | Position, course, speed, and safety radius (`safetyNm`, default **2** Nm). The PPI origin is always ownship. Legacy adapters: `getCentre` / `getCourseDeg` / `getSpeedKnots` / `getSafetyNm`. |
| `rangeNm` | Variable half-span in nautical miles to the nearer edge. A future external UI will call `GraphicsView.setRangeNm`. |
| `engagements` | `EngagementData[]`. Each engagement has an id, `rRangeNm` (default **5** Nm), `TargetData[]`, and `WeaponData[]`. |
| `visibleEngagementIds` | Selected ids considered visible. Stored now; paint does not filter on them yet. |

Each `TargetData` holds a lat/lon `position`, `courseDeg`, and `speedKnots`. Each `WeaponData` holds `trailPoints` plus ASH distances (`ashNominalDistanceM` default **100** m, `ashCriticalDistanceM` default **200** m — **100** m apart), a shared ASH bearing (`ashCriticalBearingDeg` / `ashNominalBearingDeg`, both default **0**° relative to ownship course — setters keep them equal), equal ASH chord widths (both default **8** Nm; PPI draws both chords the same length, perpendicular to the shared bearing, 100 m apart), `visionAngleDeg` (default **55**), and `visionRangeM` (default **10** m, drawn as Nm).

The geographic window is **ownship position + `rangeNm`**. Lat/lon extents for the grid are derived from `ViewTransform.bounds()` for that centre and span. Do not feed the window as a separate min/max lat/lon range. `latHalfSpanDeg()` and `lonHalfSpanDeg()` are readouts of the current Nm span.

Layers still paint the first engagement’s first target and first weapon trail through legacy adapters (`getTarget()`, `getTrailPoints()`). Multi-contact paint comes later.

```text
someone has the numbers
    scene.setOwnship(ownship)       // or setCentre / setCourseDeg / setSpeedKnots / setSafetyNm
    scene.setRangeNm(span)          // optional; future UI
    scene.setTargetData(pos, crs, spd)
    scene.setTrailPoints(points)
    // or scene.setEngagements(...) / setVisibleEngagementIds(...)
    view.setScene(scene)
        the view copies the snapshot
        markDirty
        the timer paints the layers
```

Fine-grained setters on `GraphicsView` (`setOwnship`, `setCentre`, `setSafetyNm`, `setRangeNm`, `setEngagements`, `setVisibleEngagementIds`, `setTargetData`, …) also call `markDirty`, so the PPI updates when inputs change.

`setScene` copies the snapshot. Changing the object you passed in after the call does not change the picture. Call `setScene` again with the new numbers.

`getScene()` returns a copy. The simulator does this: it takes the copy, writes the next ownship and contact numbers onto it, and gives it back with `setScene`. That is why an externally set `rangeNm` and the layer switches survive from tick to tick. Do not reset the span inside the tick.

Until the server writes the scene, `SceneSimulator` invents it. `EcsView` starts the simulator after the window exists. Every 200 ms the timer, which already runs on the event thread, does one step:

| Step | Number | Where it goes |
|---|---|---|
| Own-ship course | Starts at 30 degrees and S-turns by 0.35 degrees a tick, reversing every 50 ticks | `setCourseDeg` |
| Own-ship speed | About 12 knots, plus or minus 1.5 | `setSpeedKnots` |
| Ship position | Moves that course and speed from 15 N, 70 E | `setCentre` |
| Target | Starts 12 Nm ahead and 6 Nm to starboard, then steers near 110 degrees at 16 knots | `setTargetData` (position, course, speed) |
| Torpedo | Launches from the ship at 40 knots and turns at most 6 degrees a tick toward the target | The last point of `setTrailPoints` |
| Trail | Up to 64 torpedo positions, oldest first. Cleared after a hit | `setTrailPoints` |
| Depth | Dives toward 80 m, then a small wobble | `WgView.addDepthPoint`, not the PPI |

`trailPoints` is the torpedo run. The ship's wake is not drawn. `TorpedoTrailLayer` and `VisionConeLayer` are visible by default, so once those points exist the weapon trail and vision cone are on the PPI.

The depth sample is the Depth Window on the wire-guidance page. It is not part of `GraphicsSceneState`.

When the server is the writer, stop the simulator first. Two callers of `setScene` will fight. The server update arrives on the server thread. Copy the numbers out, then call `setScene` inside `SwingUtilities.invokeLater`, the same way `main` builds the window.

A backend `ArrayList` of tracks connects through `SceneSimulator.publishTracks`. A list of torpedoes connects through `publishWeapons`. Copy each model into a plot object in a loop first. A null list, which is what you get during the first second, does not clear the picture. `addTarget`, `setTargets`, and the rest of those calls are written out in `docs/Passing data to the PPI.md`, under "Connecting a backend list".

```text
server thread
    read own-ship and target off the engagement model
invokeLater
    fill a GraphicsSceneState
    engagement.getPlot().setScene(snapshot)
```

`getPlot()` still returns that view after it has been moved onto the wire-guidance page. The simulator keeps calling it. You do not look up a second plot.

The layers (grid, ship vector, trail, target, dial) read the snapshot during `paintComponent`. They do not store the engagement. The next `setScene` is the next picture.
