# Display architecture

The display is one window. A parent view swaps two child views. The child views do not keep their own copies of the records. They read and write the collections the server already holds.

This project is the display. The server is a separate folder next to it. The server puts models into those collections. The display draws them.

```text
application
├─ server                 writes the collections
└─ display                this project
   ├─ EcsView             parent. Header, footer, and the page swap
   ├─ EngagementView      Eng page. Forms and the PPI
   └─ WgView              WG page. Trajectory, torpedo parameters, depth
```

`EcsView` is the parent. `EngagementView` and `WgView` are the children. The panels sit in the child that shows them.

---

## The parent

`EcsView` is the stand-in for their `EcsView`. It is the only class that swaps pages.

| It owns | It does not own |
|---|---|
| The window, the header, the footer | Weapon, engagement, or torpedo records |
| Which child is showing, Eng or WG | The text in a form box |
| The shared COG/SOG strip, moved onto the child that is showing | A second list of the same records |

The header already sends `page` or `page:` plus a name. The parent turns that into Eng or WG. The footer stays on the parent. Eng and WG only change the words on it.

```text
header click
    page:ENGM or page:WC
        EcsView shows that child
        the other child stays built and keeps its boxes
```

---

## The two children

| View | What the user sees | Where the data lives |
|---|---|---|
| `EngagementView` | Engagement Parameters, the weapon forms, the PPI on the dark area | The engagement collection and the weapon collection |
| `WgView` | Torpedo Trajectory, Torpedo Parameters, the Depth Window | The torpedo collection |

A child handles its own data. The parent does not fill forms and does not read them. When Eng is showing, only `EngagementView` talks to the engagement and weapon collections. When WG is showing, only `WgView` talks to the torpedo collection.

The panels stay what they are. `EngagementParametersPanel`, the weapon panels, `GraphicsView`, and `WgView` are the controls. The view is the code that connects those controls to a collection. The same `GraphicsView` is the PPI on Eng. While WG is showing, the parent moves that one plot into the left centre of `WgView`, above the Depth Window.

---

## Their collections

Use their model and their collection directly. A collection is a `Map` or an `ArrayList`. Do not copy it into a `LinkedList` of our own and treat that copy as the store.

| Records | Collection | Used by |
|---|---|---|
| Weapon configuration | `Map`. The key is the weapon type plus the config name. | `EngagementView` |
| Engagement | `ArrayList` of engagement models | `EngagementView` |
| Torpedo | Their torpedo collection, one entry per tube where the model is per tube | `WgView` |

`WeaponConfigService` and `EngagementService` in this project are stand-ins for those collections. They exist so the forms can be tried before the server folder is on the classpath. When their classes are linked, the view calls their collection. The stand-in is deleted. The form panels stay.

A form does not store the record. The collection does.

```text
load
    take the model out of their collection
    write its getters onto the boxes

read
    read the boxes
    write those values back onto that same model
```

Their backend saves the model. We do not keep a parallel `Engagement`, `Trajectory`, or `TorpedoParameters` as the stored copy. Those classes are only a shape to practise with until their model is the one in the collection.

One model object is shared. The server and the view hold the same reference. The view does not clone the collection on each read.

---

## Drawing data

Some pictures are not a row in a collection. They are a snapshot built so a panel can paint. Build the snapshot, hand it to the panel, and drop it. Do not save it beside their models.

| Picture | Snapshot | Where it comes from |
|---|---|---|
| PPI (grid, dial, ship, trail, target) | `GraphicsSceneState` | Own-ship and target fields on the engagement model, read by `EngagementView` |
| Depth Window | Points inside `DepthGraph` plus band marks in `DepthBand` | Depth samples on the torpedo model, read by `WgView` on its 500 ms page scheduler |

`GraphicsSceneState` holds the centre, the course, the speed, the trail, and the target for one paint. The next server update builds a new one and calls `setScene`. The old snapshot is not a record.

The depth graph already keeps the points it is drawing. `WgView` calls `loadAllDepthPoints` or `addOneDepthPoint`. It does not keep a second array of the same points.

If their torpedo model has no depth series, the depth points are the one drawing struct we add, and only the graph holds them. Nothing else stores them.

While WC is showing, `WgView` runs a 500 ms timer (`setPageActive`). Each tick reloads the selected tube with `loadSelectedTorpedo` and pulls depth from the adapter stubs into those two depth calls. Eng does not run that timer. See `docs/Wire guidance.md` (Page scheduler).

---

## What a tick looks like

The server updates a collection on its own thread. The view must touch Swing on the event thread. Copy the values out, then apply them with `SwingUtilities.invokeLater`.

```text
server
    puts a new engagement into the list
    puts a new weapon into the map
    puts tube 02 into the torpedo collection

EngagementView, on the event thread
    reads the selected engagement from their list
    writes it onto Engagement Parameters
    builds a GraphicsSceneState from that model
    graphics.setScene(snapshot)

WgView, on the event thread (500 ms page scheduler while WC is showing)
    loadSelectedTorpedo()
        reads the selected tube from their collection
        applyTrajectory / applyTorpedoParameters onto the one form
    refreshDepth()
        loadAllDepthPoints(x, y) when a full series is ready
        or addOneDepthPoint(x, y) for one new sample
```

Changing a box works the other way. The listener reads the box and sets the field on the model that is already in the collection. It does not call a second store.

---

## The simulator

Until the server folder is connected, nothing writes those collections and the PPI would sit still. `SceneSimulator` invents motion so the graphics can be checked.

It is started by the parent. It is not a collection and it is not a model. Each tick it builds a `GraphicsSceneState` and a depth sample and hands them to the panels the views already use.

| Every tick | What you see |
|---|---|
| Own ship holds a slow S-turn near 12 knots | The ship vector and the centre of the PPI move |
| The target steers on its own course and speed | The target mark is not glued to the ship's bow |
| A torpedo leaves the ship at 40 knots and turns toward the target | The orange trail is that run. The green line is from the torpedo to the target |
| After a hit, a new torpedo is launched | The trail clears and starts again |
| Depth dives toward 80 m, then wobbles | The Depth Window follows the torpedo, not the ship — only while WC is showing (`setWirePageActive`) |

The torpedo layers are already switched on. `TorpedoTrailLayer` paints `trailPoints`. `TargetTraversalHeadLayer` draws from the last of those points to the target. The simulator fills those points with the torpedo. It does not draw a second torpedo symbol.

Demo depth uses `addOneDepthPoint` and only runs while the WG page is active. Stop inventing depth when the `WgView` depth adapter stubs are wired, or stop the simulator when the server is the thing writing the scene. Two writers on `setScene` or on the Depth Window will fight.

The class is `com.ecs.display.SceneSimulator`. `start` begins the timer. `stop` ends it. `EcsView.main` is the class Java starts. See `docs/Start, models, and the PPI.md`.
