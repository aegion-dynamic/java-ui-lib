# Passing data to the PPI

The PPI does not read your engagement, weapon, or torpedo records. You copy the fields you want drawn into a small snapshot, then hand that snapshot to the plot. The layers paint the snapshot. They never open your list or your map.

The plot object is the one `GraphicsView` from `EngagementView.getPlot()`. On the wire-guidance page it is the same object, moved to the left side. Call the methods on that object. Do not build a second plot.

Targets, weapons, and engagements are three flat bags. Engagements soft-link members by opaque publisher ids. The plot does not nest targets or weapons inside an engagement, and it does not invent ids.

```text
your model          snapshot                 plot
Engagement    ->    EngagementData     ->    setEngagements
                    (id + targetIds + weaponIds)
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
            engagement.setTargetIds(new String[] { targetId });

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

`setVisibleEngagementIds` is stored and not used. Every engagement in the array is drawn. Soft-linked target or weapon ids that are blank or unmatched are skipped.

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
| Light-blue circle around a target | No position of its own. It uses the target position. | `EngagementData.setRRangeNm` is the radius. Membership is `setTargetIds`. |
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

Pass soft links on an `EngagementData`, as in the next section. `setOwnship` alone moves the ship and the grid. It does not move the target.

A new fix is a new `LatLon` and a new call. The plot does not watch the old object.

```java
ship.setPosition(new LatLon(15.01, 70.01));
plot.setOwnship(ship);
```

---

## What one engagement draws

`EngagementData` is one engagement on the picture. It holds a name, an opaque id, soft-linked target and weapon ids, and one R-range. The target and weapon objects live in the scene bags.

| You set | What appears |
|---|---|
| `setLabel` | The engagement name, once, beside the first resolved target that has a position. |
| `setTargetIds` | One blue square and yellow course arrow per resolved target id. |
| `setRRangeNm` | A light-blue circle around each of those resolved targets. |
| `setWeaponIds` | One trail, vision cone, ASH pair, and target box per resolved weapon id. |

A target with no position is skipped. A blank or unmatched id is skipped. A weapon with an empty trail draws no trail and no vision cone. The ASH lines still draw, using own-ship course until a trail point exists.

Targets and weapons are two separate soft-link lists. The first weapon id is not tied to the first target id. Put every target in `setTargets` with its publisher id. Put every torpedo in `setWeapons` with its publisher id. Put the membership ids on the engagement.

---

## 1. Draw one engagement

Build flat bags, then one `EngagementData` that soft-links them. Pass arrays of length 1.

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
engagement.setTargetIds(new String[] { "T1" });
engagement.setWeaponIds(new String[] { "W1" });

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

Make one `EngagementData` per engagement. Put every target and weapon once in the flat bags. Soft-link membership with ids. The plot walks engagements from the start and resolves each id.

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
first.setTargetIds(new String[] { "TA" });
first.setWeaponIds(new String[] { "WA" });

EngagementData second = new EngagementData();
second.setId("2");
second.setLabel("E2");
second.setRRangeNm(8.0);
second.setTargetIds(new String[] { "TB", "TC" });
second.setWeaponIds(new String[] { "WB" });

plot.setTargets(new TargetData[] { targetA, targetB, targetC });
plot.setWeapons(new WeaponData[] { weaponA, weaponB });
plot.setEngagements(new EngagementData[] { first, second });
```

That draws two engagement names, three targets, and two weapons. `E2` soft-links two targets, so it gets two blue squares and two R-range circles, both of radius 8 nautical miles.

A later call to `setEngagements` replaces the whole engagement list. `setTargets` and `setWeapons` replace those bags. To drop `E2`, pass an engagements array that contains only `first`. An empty engagements array clears the soft links used for paint. It does not clear own ship.

There is no add-one-engagement method. Build the full arrays each time.

---

## Connecting a backend list

This is the connection from the other system's lists to the PPI. The backend hands you an `ArrayList` of its own models. The plot does not take those models. The loop below copies each row into a `TargetData`, then `publishTracks` draws that list.

The first call can arrive before the list exists. The list is null for about a second. Do not sleep the thread that paints the window. `SceneSimulator` ticks on that thread. `Thread.sleep` there freezes the window, and the list can still be null when the sleep ends. Return when the list is null. The squares already drawn stay where they are. Call the same method again when the list has rows.

`Track` in the example stands for one track model from the other system. `"1"` is the engagement id, the same text as `EngagementData.setId`.

```java
final List tracks = backend.getTracks();
if (tracks == null) {
    return;
}
SwingUtilities.invokeLater(new Runnable() {
    public void run() {
        List drawn = new ArrayList();
        for (int i = 0; i < tracks.size(); i++) {
            Track track = (Track) tracks.get(i);
            if (track == null) {
                continue;
            }
            TargetData target = new TargetData();
            target.setLabel(track.getName());
            target.setPosition(new LatLon(track.getLat(), track.getLon()));
            target.setCourseDeg(track.getCourse());
            target.setSpeedKnots(track.getSpeed());
            drawn.add(target);
        }
        simulator.publishTracks("1", drawn);
    }
});
```

There is no fixed count. The `for` loop is every row in the list. Three tracks produce three squares. Twenty tracks produce twenty squares. A null row is skipped.

Call `simulator.stop()` before the first real list. The demo tick still writes its own target `T1` on every tick and would paint over these tracks.

### What each new function does

The list functions replace. The add functions append. Use replace when a fresh backend list has arrived. Use add only when one new track shows up and the others should stay.

| Function | Where | What it does |
|---|---|---|
| `publishTracks(engagementId, list)` | `SceneSimulator` | Draws that list as the targets on one engagement. This is the call in the example above. |
| `publishWeapons(engagementId, list)` | `SceneSimulator` | Same call for torpedoes. The list holds `WeaponData`, not track models. |
| `setTargets(engagementId, targets)` | `GraphicsView` | Replaces the targets on that engagement. `publishTracks` ends here. |
| `setWeapons(engagementId, weapons)` | `GraphicsView` | Replaces the weapons on that engagement. `publishWeapons` ends here. |
| `addTarget(engagementId, target)` | `GraphicsView` | Appends one target. Does not remove the ones already there. |
| `addWeapon(engagementId, weapon)` | `GraphicsView` | Appends one torpedo. |
| `addEngagement(engagement)` | `GraphicsView` | Appends one engagement. Does not remove the ones already there. |
| `addTarget(target)` | `EngagementData` | Appends one target onto the record in your hand, before you pass that record to the plot. |
| `addWeapon(weapon)` | `EngagementData` | Appends one torpedo onto that record. |

`publishTracks` keeps a row only when that row is already a `TargetData`. Passing the backend `ArrayList` straight in does not read your getters. Build `drawn` in the loop, then pass `drawn`. `publishWeapons` keeps only `WeaponData`.

A null list does nothing. The previous squares stay. An empty list clears that engagement's targets or weapons. A missing engagement id is created, so the first call with `"1"` still draws.

```java
simulator.publishTracks("1", null);
simulator.publishWeapons("1", drawnWeapons);
plot.setTargets("1", null);
plot.addTarget("1", oneNewTarget);
```

The first line and the third line leave the picture alone. The second line replaces the torpedoes on engagement `"1"`. The fourth line adds one square and leaves the other squares.

Call `addTarget` once per new track. Calling it again on the next refresh with the same track draws a second square. A refresh of the whole list belongs in `publishTracks` or `setTargets`, which throw away the previous squares for that engagement and draw the new list.

`setEngagements` is still the call that replaces every engagement at once. `publishTracks` does not do that. It changes the targets on one engagement and leaves own ship, the other engagements, and the other engagement's weapons as they are.

## 3. Draw more than one torpedo

Torpedoes are weapons in the flat weapons bag. Several weapons soft-linked from one engagement each keep their own trail, vision cone, ASH numbers, and target box.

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

engagement.setWeaponIds(new String[] { "W1", "W2" });
plot.setWeapons(new WeaponData[] { tubeOne, tubeTwo });
plot.setEngagements(new EngagementData[] { engagement });
```

Two weapons soft-linked on one engagement draw two orange trails, two names, two green cones, and two ASH pairs. They do not share a trail. Give each one its own `WeaponTrailPoint` array.

The same pattern works across engagements. `E1` can soft-link `W1` and `W2`. `E2` can soft-link `W3`. The plot does not care which tube number you use. The label is the text it paints. The id is what soft-links membership.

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
| Every target, replacing the previous bag | `setTargets(TargetData[])` |
| Every weapon, replacing the previous bag | `setWeapons(WeaponData[])` |
| First target's latitude and longitude only | `setTarget(LatLon)` |
| First target's position, course, and speed | `setTargetData(LatLon, double courseDeg, double speedKnots)` |
| Ring numbers. 48 paints 0, 12, 24, 36, 48. Does not resize the picture | `setDisplayRangeNm(double)` |
| How many nautical miles reach the edge of the PPI | `setRangeNm(double)` |
| Unit written on the range labels | `setDisplayUnit(DistanceUnit)` |
| Show or hide one layer | `setLayerVisible(String id, boolean on)` |
| Show or hide every layer at once | `setVisibility(LayerVisibility)` |

### On `SceneSimulator`

These two are the backend connection. Each takes the engagement id and a `List` you already filled with plot objects. The loop that copies your models sits in your code, as in "Connecting a backend list".

| What you are passing | Method |
|---|---|
| A list of `TargetData`, one per track. Replaces the targets on that engagement | `publishTracks(String engagementId, List tracks)` |
| A list of `WeaponData`, one per torpedo. Replaces the weapons on that engagement | `publishWeapons(String engagementId, List weapons)` |

A null list returns without drawing. Stop the demo with `stop()` before the first real list.

`zoomIn` and `zoomOut` change `setRangeNm` by 10 percent. The range button does not call them. It calls `setDisplayRangeNm`.

`setCentre`, `setCourseDeg`, `setSpeedKnots`, and `setSafetyNm` write the same own ship as `setOwnship`. `setTarget` and `setTargetData` write the first target in the flat targets bag. For a second target or a second engagement, use `setTargets`, `setWeapons`, and `setEngagements`.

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
| Soft-linked targets | `setTargetIds(String[])` | opaque target ids from the targets bag |
| Soft-linked weapons | `setWeaponIds(String[])` | opaque weapon ids from the weapons bag |
| Circle around each resolved target | `setRRangeNm(double)` | nautical miles |

### One target — `TargetData`, then `plot.setTargets`

| Field | Setter | Unit |
|---|---|---|
| Opaque publisher id | `setId(String)` | text. Soft-linked from engagements |
| Name | `setLabel(String)` | text |
| Latitude and longitude | `setPosition(LatLon)` | decimal degrees. Null skips the mark |
| Course | `setCourseDeg(double)` | degrees true |
| Speed | `setSpeedKnots(double)` | knots |

### One torpedo — `WeaponData`, then `plot.setWeapons`

| Field | Setter | Unit |
|---|---|---|
| Opaque publisher id | `setId(String)` | text. Soft-linked from engagements |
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
String[] targetIds = new String[targets.length];
for (int i = 0; i < targets.length; i++) {
    Track track = (Track) record.getTracks().get(i);
    TargetData one = new TargetData();
    one.setId(track.getId());
    one.setLabel(track.getName());
    one.setPosition(new LatLon(track.getLat(), track.getLon()));
    one.setCourseDeg(track.getCourseDeg());
    one.setSpeedKnots(track.getSpeedKnots());
    targets[i] = one;
    targetIds[i] = track.getId();
}

WeaponData[] weapons = new WeaponData[record.getTorpedoes().size()];
String[] weaponIds = new String[weapons.length];
for (int i = 0; i < weapons.length; i++) {
    Torpedo torpedo = (Torpedo) record.getTorpedoes().get(i);
    WeaponData one = new WeaponData();
    one.setId(torpedo.getId());
    one.setLabel(torpedo.getName());
    one.setTrailPoints(toTrail(torpedo.getSamples()));
    weapons[i] = one;
    weaponIds[i] = torpedo.getId();
}

EngagementData snap = new EngagementData();
snap.setId(record.getId());
snap.setLabel(record.getName());
snap.setRRangeNm(record.getRRangeNm());
snap.setTargetIds(targetIds);
snap.setWeaponIds(weaponIds);

plot.setTargets(targets);
plot.setWeapons(weapons);
plot.setEngagements(new EngagementData[] { snap });
```

`Track` and `Torpedo` here are stand-ins for the classes in the other system. Read them with their getters. Write the plot types with the setters above. Do not pass the record itself to `setEngagements`. Copy the publisher ids through as opaque strings.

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

The two lines of one weapon share one bearing. Two weapons soft-linked from the same engagement each use their own last trail point, so their ASH lines can point different ways.
