# Trails on each page

The engagement trail and the weapon trail are separate lines. They are not copies of each other, and a page does not move one trail's samples onto the other object.

`EngagementTrailLayer` reads `EngagementData.getEngagementTrail()`, a lat/lon path. It draws a light-gray polyline from ownship through those points. `EcsView` shows that layer in engagement mode and hides it in wire-guidance mode.

`TorpedoTrailLayer` reads `WeaponData.getTrailPositions()`. It draws the orange weapon trail and puts the weapon name on the last sample. That layer stays on its own visibility flag. Switching pages does not clear it or fill it from the engagement trail.

`setEngagementTrail` takes `LatLon[]`. `setTrailPoints` on a weapon takes `WeaponTrailPoint[]`. Each weapon point is a latitude, a longitude, and a bearing in degrees true. A trail needs positions. Samples are oldest first. A null position is dropped.

```java
engagement.setEngagementTrail(engagementPath);
weapon.setTrailPoints(weaponTrail);
```

ASH chords are on the engagement (`setAshBearingDeg` and the distance and chord-width setters), not on the weapon.
