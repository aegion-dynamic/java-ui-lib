# Passing data to the PPI

The PPI does not read your engagement, weapon, or torpedo records. You copy the fields you want drawn into a small snapshot, then hand that snapshot to the plot. The layers paint the snapshot. They never open your list or your map.

The plot object is the one `GraphicsView` from `EngagementView.getPlot()`. On the wire-guidance page it is the same object, moved to the left side. Call the methods on that object. Do not build a second plot.

Targets and weapons are two flat bags. Every target and every weapon in those bags is painted. There are no id checks. An engagement is a scenario: it nests a copy of the target its R-range circle and label wrap. Ids are stored as text and are not matched; id-based painting comes in a later version.

```text
your model          snapshot                 plot
Engagement    ->    EngagementData     ->    setEngagements
                    (id + label + rRangeNm + nested TargetData[])
one target    ->    TargetData         ->    setTargets
one torpedo   ->    WeaponData         ->    setWeapons
own ship      ->    OwnshipData        ->    setOwnship
```

Do this on the Swing event thread. The server thread must not touch the plot. Copy the numbers into local variables first. Those variables have to be `final`, because the `Runnable` is allowed to read them. Then hand the plot call to `SwingUtilities.invokeLater`.

```java
public void onServerUpdate(final String targetId, final double lat, final double lon,
        final double course) {
    SwingUtilities.invokeLater(new Runnable() {
        public void run() {
            TargetData target = new TargetData();
            target.setId(targetId);
            target.setLabel("T1");
            target.setPosition(new LatLon(lat, lon));
            target.setCourseDeg(course);

            EngagementData engagement = new EngagementData();
            engagement.setId("1");
            engagement.setLabel("E1");
            engagement.setTargets(new TargetData[] { target });

            plot.setTargets(new TargetData[] { target });
            plot.setEngagements(new EngagementData[] { engagement });
        }
    });
}
```

`setScene`, `setEngagements`, `setTargets`, and `setWeapons` copy what you pass. The plot keeps that copy. Changing the object you still hold does not move the picture.

```java
target.setPosition(new LatLon(16.0, 71.0));
```

The square stays where the first call put it. Build the snapshot again and call the plot again.

```java
target.setPosition(new LatLon(16.0, 71.0));
plot.setTargets(new TargetData[] { target });
```

The same rule applies to `setOwnship` and `setScene`. A new position is a new call.

`setVisibleEngagementIds` is stored and not used. Every target in `setTargets` and every weapon in `setWeapons` is drawn. An engagement only adds its label and its R-range circle around the targets nested on it with `EngagementData.setTargets`. Nothing is matched by id.

---

## Passing each kind of data

You already have the numbers. Copy each kind into its own snapshot, then call the plot. A target and a target box are not the same object. The target is a contact. The target box is a mark on the torpedo.

Their engagement id is an `int`. Every id on the plot is a `String`. Turn the number into text once, at this copy, and use that text everywhere that id is stored.

```java
String engId = Integer.toString(theirEngId);
```

`12` becomes `"12"`. A null id is an empty string. Do not pass the `Integer` itself to `setId`.

A null record does not block the id. Read the id first. If the rest of the record is null, still pass the id, and leave the missing positions null. The plot skips a mark whose position is null. It still keeps the id.

The plot is `engagementView.getPlot()`. The examples below use that object as `plot`.

### Own ship

The ship is the centre of the picture. Its position also places the grid.

```java
OwnshipData ship = new OwnshipData();
ship.setLabel("OS");
ship.setPosition(new LatLon(shipLat, shipLon));
ship.setCourseDeg(shipCourseDeg);
ship.setSpeedKnots(shipKnots);
ship.setSafetyNm(safetyNm);
plot.setOwnship(ship);
```

`setPosition(null)` leaves the ship with no centre. The layers that need a centre skip that paint. Course and speed can still be set. They draw on the next call that has a position.

### Target

This is the blue square and the yellow course arrow. It is `TargetData`. It is not the gray target box.

```java
TargetData target = new TargetData();
target.setId(Integer.toString(theirTargetId));
target.setLabel(theirName);
target.setPosition(new LatLon(targetLat, targetLon));
target.setCourseDeg(targetCourseDeg);
target.setSpeedKnots(targetKnots);
plot.setTargets(new TargetData[] { target });
```

The engagement has to name that same id, or the square is not drawn:

```java
engagement.setTargetIds(new String[] { target.getId() });
plot.setEngagements(new EngagementData[] { engagement });
```

`setPosition(null)` skips that square and its arrow. The other targets in the array still draw. A second target is another `TargetData` in the same array, with its own id. `setTargets` replaces the whole bag. Pass every target you still want on screen.

### Multiple targets

One engagement can name several targets. Each target is its own `TargetData`, with its own id and its own position. Put them all in one array. Put the same ids, in any order, on `setTargetIds`. One `setRRangeNm` draws a circle of that radius around each of them. The engagement name is drawn once, beside the first target in that id list that has a position.

Their target ids are ints. Store each one as text, the same way as the engagement id.

```java
int[] theirTargetIds = new int[] { 101, 102, 103 };
double[] lat = new double[] { 15.20, 15.35, 15.10 };
double[] lon = new double[] { 70.15, 70.40, 70.05 };
double[] course = new double[] { 110.0, 80.0, 200.0 };
double[] knots = new double[] { 16.0, 12.0, 9.0 };

TargetData[] targets = new TargetData[theirTargetIds.length];
String[] targetIds = new String[theirTargetIds.length];
for (int i = 0; i < theirTargetIds.length; i++) {
    TargetData one = new TargetData();
    one.setId(Integer.toString(theirTargetIds[i]));
    one.setLabel("T" + one.getId());
    one.setPosition(new LatLon(lat[i], lon[i]));
    one.setCourseDeg(course[i]);
    one.setSpeedKnots(knots[i]);
    targets[i] = one;
    targetIds[i] = one.getId();
}

engagement.setTargetIds(targetIds);
engagement.setRRangeNm(5.0);
plot.setTargets(targets);
plot.setEngagements(new EngagementData[] { engagement });
```

That draws three blue squares, three yellow arrows, and three circles of 5 nautical miles. `"101"`, `"102"`, and `"103"` are the ids. A later fix builds the array again and calls `setTargets` again. There is no call that updates only target `"102"`.

Leave out an id to drop that target. The next `setTargets` and `setTargetIds` must both omit it. Passing the targets without the id on the engagement stores the target and does not draw it.

A target with a null position is skipped. The others in the same array still draw.

```java
targets[1].setPosition(null);
plot.setTargets(targets);
```

Two engagements can share the bag and name different ids. `E1` below draws `"101"` only. `E2` draws `"102"` and `"103"`, each with its own R-range.

```java
EngagementData first = new EngagementData();
first.setId(Integer.toString(1));
first.setLabel("E1");
first.setRRangeNm(5.0);
first.setTargetIds(new String[] { "101" });

EngagementData second = new EngagementData();
second.setId(Integer.toString(2));
second.setLabel("E2");
second.setRRangeNm(8.0);
second.setTargetIds(new String[] { "102", "103" });

plot.setTargets(targets);
plot.setEngagements(new EngagementData[] { first, second });
```

The same target id on two engagements draws that square twice and draws two circles, one for each engagement's R-range. Use an id once when the contact should appear once.

`setTargets(new TargetData[0])` clears every target. Targets that belonged to another engagement go with them, because there is one targets bag for the whole plot.

To replace the list on one engagement and leave the others, pass the engagement id:

```java
plot.setTargets(Integer.toString(theirEngId), targets);
```

`addTarget(engagementId, oneTarget)` adds one id, or replaces that id when it is already on the engagement. A refresh of the whole list belongs in `setTargets`, not in a loop of `addTarget`.

### Connecting a backend list

The other system hands you an `ArrayList` of its own models. The plot does not take those models. Copy each row into a `TargetData`, then `publishTracks` draws that list on one engagement.

The list can be null on the first calls. Return when it is null. Do not sleep the thread that paints the window. The squares already drawn stay. Call the same method again when the list has rows.

`Track` below stands for one track model from the other system. The engagement id is their int as text.

```java
final List tracks = backend.getTracks();
if (tracks == null) {
    return;
}
final String engId = Integer.toString(theirEngId);
SwingUtilities.invokeLater(new Runnable() {
    public void run() {
        List drawn = new ArrayList();
        for (int i = 0; i < tracks.size(); i++) {
            Track track = (Track) tracks.get(i);
            if (track == null) {
                continue;
            }
            TargetData target = new TargetData();
            target.setId(Integer.toString(track.getId()));
            target.setLabel(track.getName());
            target.setPosition(new LatLon(track.getLat(), track.getLon()));
            target.setCourseDeg(track.getCourse());
            target.setSpeedKnots(track.getSpeed());
            drawn.add(target);
        }
        simulator.publishTracks(engId, drawn);
    }
});
```

There is no fixed count. Three tracks produce three squares. A null row is skipped. `publishTracks` keeps a row only when that row is already a `TargetData`. Passing the backend list straight in does not read your getters.

Call `simulator.stop()` before the first real list. The demo tick still writes its own target `T1` on every tick and would paint over these tracks.

| Call | What it does |
|---|---|
| `publishTracks(engagementId, list)` | Replaces the targets on that engagement. A null list does nothing. An empty list clears them. |
| `publishWeapons(engagementId, list)` | Same call for torpedoes. The list holds `WeaponData`. |
| `setTargets(engagementId, targets)` | The plot call `publishTracks` ends on. |
| `setWeapons(engagementId, weapons)` | The plot call `publishWeapons` ends on. |
| `addTarget(engagementId, target)` | One target. The same id replaces it. |
| `addWeapon(engagementId, weapon)` | One torpedo. The same id replaces it. |
| `addEngagement(engagement)` | Appends one engagement. |

`SystemBackendAdapter` is the same shape, commented out. When that template is the writer, copy the list the same way and call `view.setTargets(engId, targets)` with the id selected on the Eng page. A null apply does not clear that id. The example is `publishSelectedTracks` in that file.

### Target box

The gray square with green and red arms belongs to the torpedo, not to the target. Set it on `WeaponData`, then pass the weapons bag. The engagement must soft-link that weapon id.

```java
WeaponData weapon = new WeaponData();
weapon.setId(Integer.toString(theirWeaponId));
weapon.setLabel("W1");
weapon.setTargetBoxPosition(new LatLon(boxLat, boxLon));
weapon.setTargetBoxState(WeaponTargetBoxState.HORIZONTAL_GREEN_VERTICAL_RED);

engagement.setWeaponIds(new String[] { weapon.getId() });
plot.setWeapons(new WeaponData[] { weapon });
plot.setEngagements(new EngagementData[] { engagement });
```

`setTargetBoxPosition(null)` hides that square. The trail, the cone, and the ASH lines are separate fields on the same weapon. Clearing the box does not clear them.

`setTargetBoxState` chooses the arms. Null uses both arms green.

| Value | Horizontal arm | Vertical arm |
|---|---|---|
| `HORIZONTAL_GREEN_VERTICAL_GREEN` | green | green |
| `HORIZONTAL_GREEN_VERTICAL_RED` | green | red |
| `HORIZONTAL_RED_VERTICAL_GREEN` | red | green |
| `HORIZONTAL_RED_VERTICAL_RED` | red | red |

You can pass a target and a target box in the same update. They stay two objects.

```java
plot.setTargets(new TargetData[] { target });
plot.setWeapons(new WeaponData[] { weapon });
plot.setEngagements(new EngagementData[] { engagement });
```

The target id goes in `setTargetIds`. The weapon id goes in `setWeaponIds`. The box does not take the target's id.

### Torpedo trail

The trail is the orange line. Each sample is a position and the bearing at that sample. Oldest first. The last sample is the tip. Its bearing aims the vision cone and the ASH lines.

```java
WeaponTrailPoint[] trail = new WeaponTrailPoint[] {
    new WeaponTrailPoint(new LatLon(lat0, lon0), bearing0),
    new WeaponTrailPoint(new LatLon(lat1, lon1), bearing1)
};
weapon.setTrailPoints(trail);
plot.setWeapons(new WeaponData[] { weapon });
```

Two points draw the line and the name. One point draws the name only. An empty array draws neither the line nor the cone. A null position on a sample is not a gap in the line. Leave that sample out of the array. The last sample should have a position, or the name and the cone are skipped.

### Vision cone

The cone starts at the last trail point. It has no position of its own.

```java
weapon.setVisionRangeNm(10.0);
weapon.setVisionAngleDeg(55.0);
```

A range of 0 or an angle of 0 hides the cone. The trail still draws.

### ASH lines

Both lines are drawn from own ship, not from the torpedo. Distances are metres. The chord width is nautical miles. The bearing is degrees added to the last trail bearing, or to own-ship course when the trail is empty.

```java
weapon.setAshNominalDistanceM(4.0 * 1852.0);
weapon.setAshCriticalDistanceM(3.0 * 1852.0);
weapon.setAshBearingDeg(0.0);
weapon.setAshNominalChordWidthNm(48.0);
```

A distance of 0 hides that line. A chord width of 0 hides both. The full bearing rule is in the ASH section below.

### Engagement

The engagement does not hold the target or the torpedo. It holds their ids, a name, and one R-range. The R-range is a light-blue circle around each resolved target. It uses the target's position.

```java
EngagementData engagement = new EngagementData();
engagement.setId(Integer.toString(theirEngId));
engagement.setLabel("E" + engagement.getId());
engagement.setRRangeNm(5.0);
engagement.setTargetIds(new String[] { target.getId() });
engagement.setWeaponIds(new String[] { weapon.getId() });
plot.setEngagements(new EngagementData[] { engagement });
```

An id that is not in the targets bag or the weapons bag is skipped. The other ids in the array still draw. `setRRangeNm(0)` draws no circle.

### Depth

Depth is not part of the PPI snapshot. On the wire-guidance page, pass one sample at a time.

```java
wire.addDepthPoint(timeIndex, depthMetres);
```

`clearDepth` drops the line. The axes stay.

### What a null does

| You pass | What the plot does |
|---|---|
| Null own-ship position | No centre. Layers that need a centre skip. |
| Null target position | That target is skipped. Other targets still draw. |
| Null target-box position | That gray square is hidden. |
| Empty trail | No orange line, no tip name, no vision cone. ASH uses own-ship course. |
| Null engagement array | No soft links, so no targets, trails, cones, ASH lines, or target boxes. Own ship stays. |
| Null id on a soft-link entry | That one entry is skipped. |

Pass the bags again after you fill the missing value. The plot does not go back and fill it for you.

---

## Setting and clearing the scene

The scene is the whole snapshot: own ship, the three bags, and the picture shape (range, grid, dial, baffles). One plot holds one scene. Setting replaces. Nothing on the plot adds to the previous array.

`getScene` returns a copy. Change that copy, then pass it back with `setScene`. Changing the copy and stopping there does not move the picture.

### Set the whole scene

Start from the scene the plot already has when the range, the grid, and the dial should stay. Write the new bags onto that copy, then set it.

```java
GraphicsSceneState scene = plot.getScene();
scene.setOwnship(ship);
scene.setTargets(new TargetData[] { target });
scene.setWeapons(new WeaponData[] { weapon });
scene.setEngagements(new EngagementData[] { engagement });
plot.setScene(scene);
```

That one call replaces own ship and all three bags. Layer switches are not in the scene. `setScene` does not turn a layer back on.

The same four writes can be four calls. Each call replaces only that part. `setTargets` does not clear weapons. `setOwnship` does not clear targets.

```java
plot.setOwnship(ship);
plot.setTargets(new TargetData[] { target });
plot.setWeapons(new WeaponData[] { weapon });
plot.setEngagements(new EngagementData[] { engagement });
```

A new `GraphicsSceneState()` is not empty. Its constructor puts back a target `T1`, a weapon `W1`, and an engagement `E1`, all with no position and no trail, and it resets the range to 60 nautical miles. Use it only when that reset is what you want.

```java
plot.setScene(new GraphicsSceneState());
```

`setScene(null)` does that same reset. The plot logs that the incoming scene was null, then keeps a new default scene.

### Clear one kind

Pass an empty array for the bag you want gone. `null` is the same as empty for these three calls. The other bags stay.

| Call | What leaves the picture | What stays |
|---|---|---|
| `plot.setTargets(new TargetData[0])` | Blue squares, yellow arrows, R-range circles | Ship, trails, cones, ASH lines, target boxes |
| `plot.setWeapons(new WeaponData[0])` | Trails, cones, ASH lines, target boxes | Ship and targets |
| `plot.setEngagements(new EngagementData[0])` | Every soft link, so targets, trails, cones, ASH lines, and target boxes stop | Own ship. The bags are still stored. They draw again when an engagement names their ids |
| `plot.setOwnship(new OwnshipData())` | Ship position, course arrow, safety circle, ship name | Targets, weapons, engagements, range |

`setOwnship(null)` is the same as `new OwnshipData()`. The label is blank, the position is null, course and speed and safety are 0.

To drop one target and keep the others, pass an array that no longer contains it, and take its id out of `setTargetIds`. Leaving the id on the engagement with no matching target skips that one mark. The engagement name and the other targets still draw.

To hide the target box and keep the trail, set that weapon's box position to null and pass the weapons bag again.

```java
weapon.setTargetBoxPosition(null);
plot.setWeapons(new WeaponData[] { weapon });
```

To drop the trail and keep the box, pass an empty trail on that weapon.

```java
weapon.setTrailPoints(new WeaponTrailPoint[0]);
plot.setWeapons(new WeaponData[] { weapon });
```

### Clear the marks and keep the picture shape

Empty the three bags and the ship. Read the scene first so the range, the grid, and the dial survive.

```java
GraphicsSceneState scene = plot.getScene();
scene.setOwnship(new OwnshipData());
scene.setTargets(new TargetData[0]);
scene.setWeapons(new WeaponData[0]);
scene.setEngagements(new EngagementData[0]);
scene.setVisibleEngagementIds(new String[0]);
plot.setScene(scene);
```

The checkerboard, the dial, and the layer switches stay. There is no centre, so the grid and the range rings skip until the next own-ship position.

### Depth

`wire.clearDepth()` removes the depth line. The axes stay. It does not change the PPI scene.

### While the simulator is running

`SceneSimulator` publishes a full snapshot every tick. A clear you make on the plot lasts until that next tick, then the simulator writes its own ship, target, weapon, and engagement again. Stop the simulator before a clear that should remain, or do the clear inside the publisher that owns the tick.

---

## Latitude, longitude, and the other numbers

A position is a `LatLon`. The first number is latitude in decimal degrees. The second is longitude. North and east are positive. South and west are negative. `15.25` is 15 degrees and 15 minutes, not 15 degrees 25 minutes.

```java
LatLon place = new LatLon(15.25, 70.50);
double lat = place.getLatDeg();
double lon = place.getLonDeg();
```

Every mark that sits on the chart takes its own `LatLon`. They do not share one position field.

| What you see | Where the latitude and longitude go | The other numbers |
|---|---|---|
| Own ship at the centre, and the grid around it | `OwnshipData.setPosition` | `setCourseDeg`, `setSpeedKnots`, `setLabel`, `setSafetyNm` |
| Blue target square and yellow arrow | `TargetData.setPosition` | `setCourseDeg`, `setSpeedKnots`, `setLabel`, opaque `setId` |
| Orange torpedo trail and the name at the tip | Each `WeaponTrailPoint` | The bearing on that same point. `WeaponData.setLabel` is the name. Opaque `setId` identifies the weapon. |
| Gray weapon square | `WeaponData.setTargetBoxPosition` | `setTargetBoxState` picks the green and red arms. |
| Light-blue circle around a target | The position of each target nested on the engagement. | `EngagementData.setRRangeNm` is the radius. `EngagementData.setTargets` says which targets. |
| Green vision cone | No position of its own. It starts at the last trail point. | `setVisionRangeNm`, `setVisionAngleDeg` |
| Mouse readout at the bottom right | Not passed in. It is worked out from own-ship position and the pointer. | Range and bearing from own ship to the pointer. |

Course is degrees true. 0 is north. 90 is east. Speed is knots. The white own-ship arrow is as long as the speed in nautical miles. The yellow target arrow uses that target's course and speed.

```java
OwnshipData ship = new OwnshipData();
ship.setLabel("OS");
ship.setPosition(new LatLon(15.00, 70.00));
ship.setCourseDeg(30.0);
ship.setSpeedKnots(12.0);
ship.setSafetyNm(2.0);

TargetData target = new TargetData();
target.setId("T1");
target.setLabel("T1");
target.setPosition(new LatLon(15.20, 70.15));
target.setCourseDeg(110.0);
target.setSpeedKnots(16.0);

WeaponTrailPoint start = new WeaponTrailPoint(new LatLon(15.00, 70.00), 30.0);
WeaponTrailPoint tip = new WeaponTrailPoint(new LatLon(15.08, 70.06), 48.0);

WeaponData weapon = new WeaponData();
weapon.setId("W1");
weapon.setLabel("W1");
weapon.setTrailPoints(new WeaponTrailPoint[] { start, tip });
weapon.setTargetBoxPosition(new LatLon(15.16, 70.12));

plot.setOwnship(ship);
plot.setTargets(new TargetData[] { target });
plot.setWeapons(new WeaponData[] { weapon });
```

That is enough for the target, the trail, the vision cone, the ASH pair, and the weapon box to draw. An `EngagementData` is only needed for the engagement label and the R-range circle, as in the next section. `setOwnship` alone moves the ship and the grid. It does not move the target.

A new fix is a new `LatLon` and a new call. The plot does not watch the old object.

```java
ship.setPosition(new LatLon(15.01, 70.01));
plot.setOwnship(ship);
```

---

## What one engagement draws

`EngagementData` is one engagement scenario on the picture. It holds a name, an opaque id, one R-range, and a nested copy of each target that scenario wraps. The targets and weapons of the picture itself live in the scene bags.

| You set | What appears |
|---|---|
| `setLabel` | The engagement name, once, beside the first nested target that has a position. |
| `setTargets` | A copy of each target this engagement wraps. Only the R-range circle and the label use it. |
| `setRRangeNm` | A light-blue circle around each nested target. |

The blue square and course arrow, the trail, the vision cone, the ASH pair, and the weapon box come from the bags, not from the engagement. A nested target with no position is skipped. A weapon with an empty trail draws no trail and no vision cone. The ASH lines still draw, using own-ship course until a trail point exists. Null samples inside a trail are dropped.

Weapons are never nested on an engagement. Put every target in `plot.setTargets` and every torpedo in `plot.setWeapons`. Nest a copy of a target on the engagement only when you want its R-range circle and label. A target that is only nested gets the circle and the label but no blue square; put it in the bag too for the square.

---

## 1. Draw one engagement

Build flat bags, then one `EngagementData` that nests a copy of the target it circles. Pass arrays of length 1.

```java
OwnshipData ship = new OwnshipData();
ship.setLabel("OS");
ship.setPosition(new LatLon(15.0, 70.0));
ship.setCourseDeg(30.0);
ship.setSpeedKnots(12.0);

TargetData target = new TargetData();
target.setId("T1");
target.setLabel("T1");
target.setPosition(new LatLon(15.2, 70.2));
target.setCourseDeg(110.0);
target.setSpeedKnots(16.0);

WeaponTrailPoint[] trail = new WeaponTrailPoint[] {
    new WeaponTrailPoint(new LatLon(15.00, 70.00), 40.0),
    new WeaponTrailPoint(new LatLon(15.05, 70.05), 45.0),
    new WeaponTrailPoint(new LatLon(15.10, 70.08), 50.0)
};

WeaponData weapon = new WeaponData();
weapon.setId("W1");
weapon.setLabel("W1");
weapon.setTrailPoints(trail);
weapon.setVisionRangeNm(10.0);
weapon.setVisionAngleDeg(55.0);
weapon.setTargetBoxPosition(new LatLon(15.18, 70.16));

EngagementData engagement = new EngagementData();
engagement.setId("1");
engagement.setLabel("E1");
engagement.setRRangeNm(5.0);
engagement.setTargets(new TargetData[] { target });

GraphicsView plot = engagementView.getPlot();
plot.setOwnship(ship);
plot.setTargets(new TargetData[] { target });
plot.setWeapons(new WeaponData[] { weapon });
plot.setEngagements(new EngagementData[] { engagement });
```

The trail is oldest first. The last point is the torpedo. Its bearing aims the vision cone. The orange line needs two points. One point draws the name only.

Own ship is the centre of the picture. `setOwnship` is what moves that centre. The engagement does not carry the ship.

---

## 2. Draw more than one engagement

Make one `EngagementData` per engagement. Put every target and weapon once in the flat bags. Nest on each engagement a copy of the targets its circle wraps. The plot walks every engagement and every nested target; nothing is resolved by id.

```java
targetA.setId("TA");
targetB.setId("TB");
targetC.setId("TC");
weaponA.setId("WA");
weaponB.setId("WB");

EngagementData first = new EngagementData();
first.setId("1");
first.setLabel("E1");
first.setRRangeNm(5.0);
first.setTargets(new TargetData[] { targetA });

EngagementData second = new EngagementData();
second.setId("2");
second.setLabel("E2");
second.setRRangeNm(8.0);
second.setTargets(new TargetData[] { targetB, targetC });

plot.setTargets(new TargetData[] { targetA, targetB, targetC });
plot.setWeapons(new WeaponData[] { weaponA, weaponB });
plot.setEngagements(new EngagementData[] { first, second });
```

That draws three blue squares, two weapons, two engagement names, and three R-range circles. `E2` nests two targets, so it gets two circles, both of radius 8 nautical miles.

A later call to `setEngagements` replaces the whole engagement list. `setTargets` and `setWeapons` replace those bags. To drop `E2`, pass an engagements array that contains only `first`. An empty engagements array removes every engagement label and R-range circle. The squares and weapons stay. It does not clear own ship.

`addEngagement` appends one engagement. It does not remove the ones already there. `setTargets(engagementId, targets)` and `setWeapons(engagementId, weapons)` replace the tracks or torpedoes on that one engagement and leave the other engagements alone. `addTarget` and `addWeapon` put one more on that engagement. The same id again replaces that mark. It does not draw a second square, because the plot finds a target by id.

```java
plot.addEngagement(second);
plot.setTargets("1", new TargetData[] { targetA, targetB });
plot.addTarget("2", targetC);
plot.setWeapons("1", new WeaponData[] { weaponA });
```

A null array does not clear the picture. An empty array clears that engagement's targets or weapons. A new id creates the engagement. The id is text, so their int `12` is `"12"`.

`setTargets(TargetData[])` with no engagement id is the other method. That one replaces the whole target bag. Use the form that takes an engagement id when only one engagement's list has arrived.

---

## 3. Draw more than one torpedo

Torpedoes are weapons in the flat weapons bag. Every weapon in the bag keeps its own trail, vision cone, ASH numbers, and target box. No engagement lists them.

```java
WeaponData tubeOne = new WeaponData();
tubeOne.setId("W1");
tubeOne.setLabel("W1");
tubeOne.setTrailPoints(trailForTube01);

WeaponData tubeTwo = new WeaponData();
tubeTwo.setId("W2");
tubeTwo.setLabel("W2");
tubeTwo.setTrailPoints(trailForTube02);
tubeTwo.setVisionRangeNm(8.0);
tubeTwo.setVisionAngleDeg(40.0);

plot.setWeapons(new WeaponData[] { tubeOne, tubeTwo });
```

Two weapons in the bag draw two orange trails, two names, two green cones, and two ASH pairs. They do not share a trail. Give each one its own `WeaponTrailPoint` array.

The plot does not care which tube number you use. The label is the text it paints. The id is stored text for a later id-based picture; nothing matches on it today.

| Weapon field | Drawn as |
|---|---|
| `setTrailPoints` | Orange trail. Last point is the tip. Last bearing aims the cone and the ASH lines. |
| `setLabel` | The name at the tip. |
| `setVisionRangeNm`, `setVisionAngleDeg` | Green cone from the tip. A range or angle of 0 hides that cone. |
| `setTargetBoxPosition` | Gray square. Null hides that square. |
| `setTargetBoxState` | Which arms of the square are green and which are red. |

`WeaponTargetBoxState` has four values. Each arm is chosen on its own:

| Value | Horizontal | Vertical |
|---|---|---|
| `HORIZONTAL_GREEN_VERTICAL_GREEN` | green | green |
| `HORIZONTAL_GREEN_VERTICAL_RED` | green | red |
| `HORIZONTAL_RED_VERTICAL_GREEN` | red | green |
| `HORIZONTAL_RED_VERTICAL_RED` | red | red |

That state is the target-box cross. It is not the ASH line color.

A trail point is a position plus the bearing at that moment.

```java
WeaponTrailPoint sample = new WeaponTrailPoint(new LatLon(lat, lon), bearingDeg);
```

Bearings are degrees true. 0 is north. Clockwise is positive.

---

## Every value, and the method that passes it

Call these on the `GraphicsView` from `getPlot()`. Fill the object first, then pass the object. One call copies it. The next update is another call.

### On the plot

| What you are passing | Method on `GraphicsView` |
|---|---|
| The whole picture in one object | `setScene(GraphicsSceneState)` |
| Own ship, all of its fields | `setOwnship(OwnshipData)` |
| Own-ship latitude and longitude only | `setCentre(LatLon)` |
| Own-ship course only, degrees true | `setCourseDeg(double)` |
| Own-ship speed only, knots | `setSpeedKnots(double)` |
| Safety-circle radius only, nautical miles | `setSafetyNm(double)` |
| Every engagement, replacing the previous array | `setEngagements(EngagementData[])` |
| One more engagement | `addEngagement(EngagementData)` |
| Targets on one engagement. A null array leaves the old tracks | `setTargets(String engagementId, TargetData[])` |
| One target on that engagement. The same id replaces it | `addTarget(String engagementId, TargetData)` |
| Weapons on one engagement. A null array leaves the old weapons | `setWeapons(String engagementId, WeaponData[])` |
| One weapon on that engagement. The same id replaces it | `addWeapon(String engagementId, WeaponData)` |
| Every target, replacing the previous bag | `setTargets(TargetData[])` |
| Every weapon, replacing the previous bag | `setWeapons(WeaponData[])` |
| First target's latitude and longitude only | `setTarget(LatLon)` |
| First target's position, course, and speed | `setTargetData(LatLon, double courseDeg, double speedKnots)` |
| Ring numbers. 48 paints 0, 12, 24, 36, 48. Does not resize the picture | `setDisplayRangeNm(double)` |
| How many nautical miles reach the edge of the PPI | `setRangeNm(double)` |
| Unit written on the range labels | `setDisplayUnit(DistanceUnit)` |
| Show or hide one layer | `setLayerVisible(String id, boolean on)` |
| Show or hide every layer at once | `setVisibility(LayerVisibility)` |

`zoomIn` and `zoomOut` change `setRangeNm` by 10 percent. The range button does not call them. It calls `setDisplayRangeNm`.

`setCentre`, `setCourseDeg`, `setSpeedKnots`, and `setSafetyNm` write the same own ship as `setOwnship`. `setTarget` and `setTargetData` write the first target in the flat targets bag. For a list of tracks on one engagement, use `setTargets(engagementId, targets)` or `SceneSimulator.publishTracks`. For another engagement use `addEngagement` or `setEngagements`.

### On `SceneSimulator`

Each takes the engagement id as text and a `List` you already filled with plot objects. The copy loop is in "Connecting a backend list".

| What you are passing | Method |
|---|---|
| A list of `TargetData`, one per track. Replaces the targets on that engagement | `publishTracks(String engagementId, List tracks)` |
| A list of `WeaponData`, one per torpedo. Replaces the weapons on that engagement | `publishWeapons(String engagementId, List weapons)` |

A null list returns without drawing. Stop the demo with `stop()` before the first real list.

Layer ids for `setLayerVisible`: `checkerboard`, `grid`, `rangeCircles`, `dial`, `baffle`, `torpedoTrail`, `ashLines`, `visionCone`, `safetyCircle`, `rRangeCircle`, `target`, `weaponTargetBox`, `shipVector`.

`DistanceUnit` is `NM`, `KM`, `M`, `YD`, or `MI`. The stored numbers stay in nautical miles. Only the text changes.

### Own ship — `OwnshipData`, then `plot.setOwnship`

| Field | Setter | Unit |
|---|---|---|
| Name at the centre | `setLabel(String)` | text |
| Latitude and longitude | `setPosition(LatLon)` | decimal degrees |
| Course | `setCourseDeg(double)` | degrees true, 0 is north |
| Speed | `setSpeedKnots(double)` | knots. The white arrow is this long in nautical miles |
| Safety circle | `setSafetyNm(double)` | nautical miles |

### One engagement — `EngagementData`, then `plot.setEngagements`

| Field | Setter | Unit |
|---|---|---|
| Id | `setId(String)` | opaque publisher text. Not drawn. Used to tell engagements apart |
| Name beside the first target | `setLabel(String)` | text |
| Targets this engagement wraps | `setTargets(TargetData[])` | copies; the circle and label use their positions |
| Circle around each nested target | `setRRangeNm(double)` | nautical miles |

### One target — `TargetData`, then `plot.setTargets`

| Field | Setter | Unit |
|---|---|---|
| Opaque publisher id | `setId(String)` | text. Stored, not matched |
| Name | `setLabel(String)` | text |
| Latitude and longitude | `setPosition(LatLon)` | decimal degrees. Null skips the mark |
| Course | `setCourseDeg(double)` | degrees true |
| Speed | `setSpeedKnots(double)` | knots |

### One torpedo — `WeaponData`, then `plot.setWeapons`

| Field | Setter | Unit |
|---|---|---|
| Opaque publisher id | `setId(String)` | text. Stored, not matched |
| Name at the tip | `setLabel(String)` | text |
| Trail, oldest point first | `setTrailPoints(WeaponTrailPoint[])` | each point is a position and a bearing |
| Gray square | `setTargetBoxPosition(LatLon)` | decimal degrees. Null hides it |
| Arms of that square | `setTargetBoxState(WeaponTargetBoxState)` | green or red, each arm |
| Green ASH distance | `setAshNominalDistanceM(double)` | metres from own ship |
| Red ASH distance | `setAshCriticalDistanceM(double)` | metres from own ship |
| ASH bearing offset | `setAshBearingDeg(double)` | degrees added to the last trail bearing |
| ASH line length | `setAshNominalChordWidthNm(double)` | nautical miles. Both lines use this |
| Vision cone length | `setVisionRangeNm(double)` | nautical miles. 0 hides the cone |
| Vision cone width | `setVisionAngleDeg(double)` | degrees. 0 hides the cone |

`setAshCriticalBearingDeg` and `setAshNominalBearingDeg` write the same offset as `setAshBearingDeg`. `setAshCriticalChordWidthNm` is stored and not drawn.

### One trail sample — `WeaponTrailPoint`

| Field | Setter | Unit |
|---|---|---|
| Latitude and longitude | `setPosition(LatLon)` or the constructor | decimal degrees |
| Bearing at that sample | `setBearingDeg(double)` or the constructor | degrees true. The last sample aims the cone and the ASH lines |

```java
new WeaponTrailPoint(new LatLon(lat, lon), bearingDeg);
```

### Picture shape — set on a `GraphicsSceneState`, then `plot.setScene`

These are not separate methods on `GraphicsView`. Set them on the scene the plot already has, or on a new scene, then pass that scene.

```java
GraphicsSceneState scene = plot.getScene();
scene.setGridStepDeg(0.25);
scene.setRangeRingsNm(new double[] {9, 18, 27});
scene.setDialInnerNm(36);
scene.setDialOuterNm(45);
scene.setBaffleDeltaDeg(30);
plot.setScene(scene);
```

| Field | Setter on `GraphicsSceneState` | What it changes |
|---|---|---|
| Grid spacing | `setGridStepDeg(double)` | Degrees between latitude and longitude lines |
| Where the range rings sit | `setRangeRingsNm(double[])` | Nautical miles from own ship. The painted numbers still come from `setDisplayRangeNm` |
| Inner edge of the gray ring | `setDialInnerNm(double)` | Nautical miles. This is where the selected range number is drawn |
| Outer edge of the gray ring | `setDialOuterNm(double)` | Nautical miles |
| Baffle wedges | `setBaffleDeltaDeg(double)` | Degrees either side of dead astern |
| First weapon's trail | `setWeaponTrailPoints(WeaponTrailPoint[])` | Same as `WeaponData.setTrailPoints` on the first weapon in the bag |
| First weapon's trail, positions only | `setTrailPoints(LatLon[])` | Bearings are 0. Prefer `setWeaponTrailPoints` when you have a bearing |

`getScene` returns a copy. Change that copy, then `setScene`, or the plot does not see it.

Your records stay your records. The snapshot is only the values the picture needs. A method that runs when the server sends a new engagement looks like this.

```java
TargetData[] targets = new TargetData[record.getTracks().size()];
for (int i = 0; i < targets.length; i++) {
    Track track = (Track) record.getTracks().get(i);
    TargetData one = new TargetData();
    one.setId(track.getId());
    one.setLabel(track.getName());
    one.setPosition(new LatLon(track.getLat(), track.getLon()));
    one.setCourseDeg(track.getCourseDeg());
    one.setSpeedKnots(track.getSpeedKnots());
    targets[i] = one;
}

WeaponData[] weapons = new WeaponData[record.getTorpedoes().size()];
for (int i = 0; i < weapons.length; i++) {
    Torpedo torpedo = (Torpedo) record.getTorpedoes().get(i);
    WeaponData one = new WeaponData();
    one.setId(torpedo.getId());
    one.setLabel(torpedo.getName());
    one.setTrailPoints(toTrail(torpedo.getSamples()));
    weapons[i] = one;
}

EngagementData snap = new EngagementData();
snap.setId(record.getId());
snap.setLabel(record.getName());
snap.setRRangeNm(record.getRRangeNm());
snap.setTargets(targets);

plot.setTargets(targets);
plot.setWeapons(weapons);
plot.setEngagements(new EngagementData[] { snap });
```

`Track` and `Torpedo` here are stand-ins for the classes in the other system. Read them with their getters. Write the plot types with the setters above. Do not pass the record itself to `setEngagements`. Copy the publisher ids through as opaque strings; they are stored, not matched.

Call `plot.setEngagements`, `plot.setTargets`, and `plot.setWeapons` with every entity you want on screen, not with the one record that just changed. Each call replaces the previous array.

---

## ASH lines

Each weapon draws two lines from own ship, not from the torpedo. The green line is the nominal ASH distance. The red line is the critical ASH distance. Both lines have the same bearing and the same length. They sit at different distances from the ship.

The colors are not on the weapon. They are fixed in `AshLinesLayer`:

```java
private static final Color NOMINAL = new Color(46, 168, 74);
private static final Color CRITICAL = new Color(210, 60, 60);
```

Change those two lines to change the colors. There is no setter for an ASH color. `setTargetBoxState` does not change these lines.

The numbers that do come from the weapon:

| Setter | Unit | What it changes |
|---|---|---|
| `setAshNominalDistanceM` | metres | How far from own ship the green line sits. |
| `setAshCriticalDistanceM` | metres | How far from own ship the red line sits. |
| `setAshBearingDeg` | degrees | Added to the torpedo bearing. Both lines use this one offset. |
| `setAshNominalChordWidthNm` | nautical miles | The length of both lines. |

`setAshCriticalBearingDeg` and `setAshNominalBearingDeg` write the same offset. The layer reads `getAshNominalBearingDeg` for both lines. `setAshCriticalChordWidthNm` is stored and not used. Both lines take `getAshNominalChordWidthNm`.

```java
weapon.setAshNominalDistanceM(4.0 * 1852.0);
weapon.setAshCriticalDistanceM(3.0 * 1852.0);
weapon.setAshBearingDeg(0.0);
weapon.setAshNominalChordWidthNm(48.0);
```

1852 metres is one nautical mile. The layer divides the metres by 1852 before it draws. A nominal distance of 0 hides the green line. A critical distance of 0 hides the red line. A chord width of 0 hides both.

The bearing is calculated like this:

```text
if the weapon has a trail point
    weapon bearing = bearing on the last trail point
else
    weapon bearing = own-ship course

line bearing = weapon bearing + ash bearing offset
```

The line is then drawn perpendicular to that bearing. Its midpoint is `nominal` or `critical` nautical miles from own ship along the bearing. Each end is half the chord width to the side.

```text
own ship
    \
     \  line bearing
      \
       +---- green line at the nominal distance
       |
       +---- red line at the critical distance
```

No trail yet means both lines follow own-ship course plus the offset. After the first trail point, they follow that point's bearing plus the offset. Put the bearing you want on every `WeaponTrailPoint`, not only on the weapon.

The two lines of one weapon share one bearing. Two weapons in the bag each use their own last trail point, so their ASH lines can point different ways.
