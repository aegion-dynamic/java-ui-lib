# Trails on each page

The engagement page draws the engagement trail. The wire-guidance page draws the weapon trail. The same PPI is moved between the two pages, so both layers are on the plot and the page decides which one is showing.

`SystemBackendAdapter` is the reference for the real pull. It is commented out. `SceneSimulator` is the live writer and follows the same publish shape.

## Where the line is read

| Page | Layer | Reads |
|---|---|---|
| Eng | `EngagementTrailLayer` | `EngagementData.getTrailPositions()` |
| WC | `TorpedoTrailLayer` | `WeaponData.getTrailPositions()` |

A trail needs two positions. Samples are oldest first. A null position is dropped. The engagement trail is white. The weapon trail is the orange torpedo line, and the weapon name sits on the last sample.

`setTrailPoints` takes `WeaponTrailPoint[]`. Each point is a latitude, a longitude, and a bearing in degrees true.

## Passing the samples

Build the array the way `trailOf` does in `SystemBackendAdapter`: walk the torpedo samples, skip a null sample or a null position, and add a `WeaponTrailPoint`.

On the engagement page, put that array on the engagement and leave the weapon trail empty:

```java
engagement.setTrailPoints(trail);
weapon.setTrailPoints(new WeaponTrailPoint[0]);
view.setLayerVisible(LayerVisibility.ENGAGEMENT_TRAIL, true);
view.setLayerVisible(LayerVisibility.TORPEDO_TRAIL, false);
```

On the wire-guidance page, put that array on the weapon and leave the engagement trail empty:

```java
weapon.setTrailPoints(trail);
engagement.setTrailPoints(new WeaponTrailPoint[0]);
view.setLayerVisible(LayerVisibility.ENGAGEMENT_TRAIL, false);
view.setLayerVisible(LayerVisibility.TORPEDO_TRAIL, true);
```

Do this in `publish`, after the engagement and the weapon exist and before `view.setScene`. `SystemBackendAdapter.publish` already calls `scene.setEngagements` and `scene.setWeapons` there. The page flag is known to the window: `EcsView.showPage` calls `SceneSimulator.setEngagementPage`. True is Eng. False is WC.

`SceneSimulator.publish` currently copies one trail onto both objects and only flips the two layer flags. An empty array on the hidden object is the same picture, because the hidden layer does not paint. ASH, the vision cone, and the weapon box still read the weapon, so leave those fields filled on both pages. Only the trail line switches.
