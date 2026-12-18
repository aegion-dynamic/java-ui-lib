# Engagement, target, and weapon paint

A target mark comes from the flat target bag. An empty engagement list does not stop it. The engagement only adds a circle and a label, from its own nested copies, and it never carries a weapon.

| Question | Answer |
|---|---|
| Can a target mark draw with no `EngagementData`? | Yes |
| Does `EngagementData` have a weapon field? | No |
| How many id matches happen at paint time? | 0 |

`TargetLayer` walks `scene.getTargets()` first. A null engagement array is stored as empty by `copyEngagements`, and the second loop only places the engagement label. The blue box and the yellow course arrow still draw for every bag entry that has a position, a centre, and the target layer visible.

This is the picture after the logic-gate strip (`e7a7942`), now on `origin/main`.

## What is written before paint

`SceneSimulator.publish` is the live writer. It fills three bags on one `GraphicsSceneState` and hands that snapshot to `GraphicsView`. `setScene` copies it. Layers then read the bags they own. There is no lookup from an engagement id to a target id or a weapon id.

```mermaid
flowchart TD
  publish["publish()"] --> targets["targets[]"]
  publish --> weapons["weapons[]"]
  publish --> engagements["engagements[]"]
  targets --> marks["target mark"]
  weapons --> weaponPaint["weapon paint"]
  engagements --> nested["nested copies"]
  nested --> rrange["R-range circle"]
  nested --> label["engagement label"]
```

The engagement path is `engagements[]`, the nested copies, the R-range circle, and the engagement label. Everything else reads its own bag.

Source: `SceneSimulator.publish`, `GraphicsSceneState`, `TargetLayer`, `RRangeCircleLayer`, and the four weapon layers.

## Where each mark comes from

| Drawn mark | Read at paint | Engagement required |
|---|---|---|
| Target box and course arrow | `targets[]` with a position | No |
| Engagement label | First nested target on that engagement with a position, and a non-empty label | Yes |
| R-range circle | Every nested target with a position, and `rRangeNm` greater than 0 | Yes |
| Torpedo trail and weapon label | `weapons[]` | No |
| ASH chords | `engagements[]` | No |
| Vision cone | `weapons[]` | No |
| Weapon target box | `weapons[]` | No |

Paint order in `GraphicsView`: trail, ASH, vision cone, safety circle, R-range, target, weapon box, ship vector. Visibility can hide a layer. A null ownship centre makes `TargetLayer` return before any mark.

The light blue circle is not tied to a selected engagement. `RRangeCircleLayer` walks every engagement on the scene. `visibleEngagementIds` is stored and no layer filters on it.

## EngagementData fields

| Field | Used before draw |
|---|---|
| `id` | Stored text. `findEngagementById` can read it. No layer calls that. |
| `label` | Drawn offset from the first nested target that has a position. |
| `rRangeNm` | Circle radius in nautical miles. Zero or less skips the circle. |
| `targets[]` | Deep copies. Circle and label only. Not the target mark. |
| weapons | No such field. |

Also stored, and unused at paint:

- `visibleEngagementIds` defaults to `"1"` and is copied with the scene. No layer filters on it.
- `findEngagementById` returns a copy or null. Producers may call it. The picture does not.
- `SystemBackendAdapter` describes the same three bags. The class is commented out.

## No EngagementData

| `engagements[]` | `targets[]` | What the PPI draws |
|---|---|---|
| Null or empty | Entries with a position | Target marks. No circle. No engagement label. Weapons still follow `weapons[]`. |
| Null or empty | Empty, or every position null | No target mark. A null position is logged and skipped. |
| Present, nested targets empty | Bag entries with a position | Target marks only. The circle is logged missing and skipped. |
| Present, nested copy has a position | Bag empty | Circle and label can draw. The target mark does not, because `TargetLayer` never walks the nested list for the box. |

Nested copies are not a fallback source for the mark. `setEngagements(null)` does not clear `targets[]`.

## The simulator copy is not a join

Each tick, `publish` copies the current target into `engagement.setTargets`. `setTargets` deep-copies, so the circle and the mark share values from that instant and then diverge if only one bag is updated. The demo looks linked because the writer copies. The layers never match T1 to E1.

One engagement nests one track. `getTargetId()` is an int on the system record. The writer turns that int into text, finds that one `TargetData` in the bag already pulled, and nests the whole object. Several weapons can belong to that engagement in the system, and they stay separate entries in `weapons[]`.

A fresh `GraphicsSceneState` seeds both bags, with the target position left null until something publishes it, so the seed engagement alone draws neither a mark nor a circle.
