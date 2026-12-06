# Plot logger

`PlotLog` prints PPI problems to stderr. It does not throw. A null position, a blank id, or a radius of 0 becomes a line you can read, and the caller returns. The picture skips that mark and keeps painting the rest.

The class is `com.ecs.display.plot.log.PlotLog`. Every line starts with `[plot] `.

`PlotFields` in the same package turns a ship, a target, a weapon, an engagement, or the whole scene into the text you attach to a line. It also does not throw. A null object is the word `null`.

---

## Turn it on and off

Logging starts on. One flag covers every line: missing data, invalid numbers, field dumps, info, and debug.

```java
PlotLog.enabled = false;
```

`PlotLog.setEnabled(false)` is the same call. `PlotLog.isEnabled()` reads the flag.

Set it once, in `EcsView.main`, before `new EcsView()`. The constructor starts the simulator and the first paint follows immediately. A flag set after that misses those first lines.

```java
public void run() {
    PlotLog.enabled = false;
    new EcsView().setVisible(true);
}
```

Leave it unset and the log stays on. `requireNonNull` and `requireValid` still return false when the value is bad. They only stop printing.

---

## A value is null

Check the reference before you use it. `requireNonNull` prints and returns `false` when the reference is null. It returns `true` when you may use the object. It never throws `NullPointerException`.

```java
if (!PlotLog.requireNonNull("TargetLayer", "centre", centre)) {
    return;
}
```

Stderr then has two lines. The first is the call site, the variable name, and the value. The second says the plot does not have that data.

```text
[plot] DEBUG -- TargetLayer.paint(TargetLayer.java:38): var=centre value=null | null value encountered; returning
[plot] TargetLayer: plot does not have data: centre
```

The first argument is the place, usually the class or `Class.method`. The second is the field name. The third is the reference.

Pass a `PlotFields` dump when the surrounding record explains the null.

```java
if (!PlotLog.requireNonNull("TargetLayer", "centre", centre, PlotFields.scene(scene))) {
    return;
}
```

The scene text is appended after the field name.

You already tested for null and only need the lines:

```java
if (target.getPosition() == null) {
    PlotLog.missing("TargetLayer", "target.position",
            PlotFields.join(new String[] {
                    PlotFields.engagement(engagement),
                    "target={" + PlotFields.target(target) + "}"
            }));
    continue;
}
```

`requiredNull` is the same method as `missing`. Use `missing` in new code.

A blank id is not a null reference. Test the string yourself, then call `missing`.

```java
if (targetId == null || targetId.length() == 0) {
    PlotLog.missing("TargetLayer", "targetIds[" + t + "]",
            PlotFields.engagement(engagement));
    continue;
}
```

`debug` prints one value and does not decide whether to return.

```java
PlotLog.debug("centre", centre);
PlotLog.debug("centre", centre, "ownship position unset");
```

Java cannot read the local variable's name, so the name is the string you pass. A null value prints `value=null`. A `LatLon`, `OwnshipData`, `TargetData`, `WeaponData`, `EngagementData`, `GraphicsSceneState`, or trail point is formatted. Anything else uses `toString`.

This does not catch a null you already dereferenced. `centre.getLatDeg()` throws before the logger runs. Call `requireNonNull` first, then use the object.

---

## A number is present but unusable

Zero, a negative radius, or an empty ring list is not a null. `requireValid` prints and returns `false` when the condition is false.

```java
if (!PlotLog.requireValid("VisionConeLayer", rangeNm > 0 && angleDeg > 0,
        "vision rangeNm=" + rangeNm + " angleDeg=" + angleDeg)) {
    return;
}
```

```text
[plot] VisionConeLayer: invalid vision rangeNm=0.0 angleDeg=55.0
```

The third argument is the detail. If it already starts with `invalid`, that word is not added twice. The four-argument form appends a field dump.

`invalid` is the print alone, for a test you already wrote.

```java
PlotLog.invalid("AshLinesLayer", "ash chord widthNm=" + chordWidthNm,
        PlotFields.weapon(weapon));
```

---

## Dump what you are about to publish

`fields` is not an error. Use it when a producer hands a snapshot to the plot and you want the numbers on stderr.

```java
PlotLog.fields("publish", PlotFields.join(new String[] {
        PlotFields.scene(scene),
        PlotFields.targets(scene.getTargets()),
        PlotFields.weapons(scene.getWeapons())
}));
```

```text
[plot] publish: fields rangeNm=60.0 ... targets=...
```

`info` is a free line under the same prefix.

```java
PlotLog.info("publish", "selected eng id " + engId);
```

---

## Field text

Build the dump with `PlotFields`, then pass that string to `missing`, `invalid`, `requireNonNull`, `requireValid`, or `fields`.

| You have | Call |
|---|---|
| One name and one value | `PlotFields.pair("rangeNm", rangeNm)` |
| Several fragments | `PlotFields.join(new String[] { a, b })` |
| A latitude and longitude | `PlotFields.latLon(position)` |
| Own ship | `PlotFields.ownship(ship)` |
| One target | `PlotFields.target(target)` |
| One weapon, including its trail and target box | `PlotFields.weapon(weapon)` |
| One engagement | `PlotFields.engagement(engagement)` |
| The whole scene | `PlotFields.scene(scene)` |
| The target bag | `PlotFields.targets(targets)` |
| The weapon bag | `PlotFields.weapons(weapons)` |
| The engagement bag | `PlotFields.engagements(engagements)` |
| A trail | `PlotFields.trail(points)` or `PlotFields.trailPositions(latLons)` |
| An id list | `PlotFields.ids("targetIds", ids)` |

A null argument becomes the text `null`. `join` skips a null or empty fragment.

---

## Which call for which case

| Case | Call | Then |
|---|---|---|
| The reference may be null, and you must not touch it | `requireNonNull` | `return` or `continue` when it returns false |
| You already know it is null | `missing` | skip that mark |
| A blank id in a soft-link list | `missing` | `continue` |
| A radius, angle, or chord of 0 | `requireValid` | skip that mark |
| You want one value, including a null, at this line | `debug` | keep going, or return yourself |
| You are publishing a snapshot and want it on stderr | `fields` | keep going |
| A note that is not an error | `info` | keep going |
| Silence every `[plot]` line | `PlotLog.enabled = false` | the checks still return false |

The layers use the first four rows. A producer that copies their ints into `TargetData` uses `fields` or `missing` when the list or the selected engagement id is null. Returning there leaves the previous picture on screen.
