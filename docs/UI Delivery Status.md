# Aegion Dynamics P75 Display UI Delivery and Integration

Delivery breakdown of the tactical display UI for hand-over into the ECS system.  
Each row is one component or functional unit.

| Column | Meaning |
|---|---|
| **Component** | Name of the UI piece or behaviour |
| **Development finished** | Widget / drawing / behaviour built in this display codebase |
| **Integration finished** | Connected to the ECS system so live (or system) data drives the display |

**Yes** = done · **Partial** = built but incomplete wiring or stub effect · **No** = not done

---

## 1. Shell — window, pages, shared chrome

| Component | Development finished | Integration finished |
|---|---|---|
| Main window (`EcsView`) | Yes | Yes |
| Page switch Eng ↔ WC (header chip / Home menu) | Yes | Yes |
| Shared header bar (stays across pages) | Yes | Yes |
| Shared function-key footer | Yes | Yes |
| Shared PPI (moved between Eng and WC) | Yes | Yes |
| Shared motion readout (COG / SOG / DSM) | Yes | Yes |
| Live system backend adapter — takes data from the ECS backend and passes it into the display (PPI scene, forms, motion readout, depth, gauges, tubes) | Yes | Yes |

---

## 2. Top panel — each control

| Component | Development finished | Integration finished |
|---|---|---|
| Home (page list on hover) | Yes | Yes |
| Page chip (ENGM / WC) | Yes | Yes |
| Label icon | Yes | No |
| Vector icon (degree / 15 / 30 / 60) | Yes | No |
| Trail on/off | Yes | Yes |
| Trail time (15 / 30 / 60 / 4H) | Yes | No |
| Dial on/off (grey ring + degree dial) | Yes | Yes |
| Grid on/off | Yes | Yes |
| Baffle on/off | Yes | Yes |
| Map menu (Map On/Off, colour schemes) | Yes | Partial |
| R-ring on/off | Yes | Yes |
| SINGLE / MULTIPLE drop-down | Yes | Partial |
| North / Course-up icon | Yes | No |
| Range scale (display range Nm) | Yes | Yes |
| REL / TRU icon | Yes | No |
| MONIT chip | Yes | Partial |
| Clock popup | Yes | Yes |
| Calculator popup | Yes | Yes |
| Stopwatch popup | Yes | Yes |

### Top panel → PPI connections (wired)

| Header action | PPI effect | Integration finished |
|---|---|---|
| Trail on/off | Shows/hides engagement trail (Eng) or torpedo trail (WC) | Yes |
| Dial on/off | Shows/hides dial layer (thick grey band + degree marks) | Yes |
| Grid on/off | Shows/hides geographic grid | Yes |
| Baffle on/off | Shows/hides baffle wedges | Yes |
| R-ring on/off | Shows/hides range rings | Yes |
| Range scale | Sets display range; contacts scale on fixed draw span | Yes |
| Page Eng / WC | Swaps trail set: engagement trail vs torpedo trail + vision + target box | Yes |

---

## 3. Engagement page — right column

| Component | Development finished | Integration finished |
|---|---|---|
| Motion readout (COG / SOG / DSM) | Yes | Yes |
| Engagement Parameters form | Yes | Yes |
| Create weapon configuration form | Yes | Yes |
| Modify weapon configuration form | Yes | Yes |
| Delete weapon configuration form | Yes | Yes |
| List weapon configuration form | Yes | Yes |
| List engagement form | Yes | Yes |
| Weapon config create / update / delete / list | Yes | Yes |

---

## 4. Engagement page — function keys and forms

| Component | Development finished | Integration finished |
|---|---|---|
| F1 Create WC → create form | Yes | Yes |
| F2 Modify → modify form | Yes | Yes |
| F3 Delete → delete form | Yes | Yes |
| F4 List WC → list form | Yes | Yes |
| F5 List Eng → list form | Yes | Yes |
| F6–F12 (placeholder ops) | Partial | No |
| Form OK / Cancel back to parameters | Yes | Yes |
| ENGM id selection drives visible engagement | Yes | Yes |

---

## 5. PPI — engagement page drawings

| Component | Development finished | Integration finished |
|---|---|---|
| Ownship mark | Yes | Yes |
| Ownship course needle (to dial inner edge) | Yes | Yes |
| Safety circle (green) | Yes | Yes |
| Targets (box + course vector) | Yes | Yes |
| Engagement labels on nested targets | Yes | Yes |
| Engagement trail (white dotted) | Yes | Yes |
| R-range circles on engagement targets | Yes | Yes |
| ASH lines | Yes | Yes |
| Dial (grey band + degree ticks) | Yes | Yes |
| Baffle | Yes | Yes |
| Grid | Yes | Yes |
| Range rings | Yes | Yes |
| Checkerboard background | Yes | Yes |
| Cartography layer | Yes | Partial |
| Measuring cursor (double-click on / Esc off; circle + line from ownship) | Yes | Yes |
| Torpedo trail / vision cone / weapon target box | Yes | Yes (hidden on Eng; shown on WC) |

---

## 6. Wire guidance page — right column

| Component | Development finished | Integration finished |
|---|---|---|
| Motion readout slot (shared strip) | Yes | Yes |
| Gauges (OS wire, weapon wire, battery, end labels) | Yes | Yes |
| Torpedo Trajectory form (tubes 01–08) | Yes | Yes |
| Torpedo Parameters table | Yes | Yes |
| Demon Spectrum section | Partial | No |
| LL Torpedo Distance section (collapsible cyan bar + body) | Yes | No |
| LL distance slot body swap (title + fields replaced in place; collapse still works) | Yes | No |
| Trajectory lat/lon updates from weapon position | Yes | Yes |
| Gauge readings | Yes | Yes |

---

## 7. Wire guidance page — left column and depth strip

| Component | Development finished | Integration finished |
|---|---|---|
| PPI host (same plot as Eng) | Yes | Yes |
| Depth Window (time vs depth graph) | Yes | Yes |
| Depth Band (ownship / marker / ceiling / floor) | Yes | Yes |
| Depth plot chooser (Depth / Acoustic Panorama / Perception) | Yes | Partial |
| Acoustic Panorama graph widget | Yes | No |
| Torpedo Perception graph widget | Yes | No |
| Depth values in the depth graph | Yes | Yes |

---

## 8. Wire guidance — function keys

| Component | Development finished | Integration finished |
|---|---|---|
| F2 (guidance bar) — LL Torpedo Distance variant 1 / 2 toggle | Yes | No |
| F3 (guidance bar) — Wake Enable (Yes / No) in distance slot | Yes | No |
| F4 (guidance bar) — Offset (enable + value) in distance slot | Yes | No |
| F7 swap guidance labels ↔ tube labels | Yes | Yes |
| Tube keys show tube 01–08 and load form | Yes | Yes |
| Guidance-mode keys (Guid Mode, LL BR Out, …) | Partial | No |
| Adapter-backed tube load | Yes | Yes |

### WG distance-slot widgets (F2–F4)

| Key | Section title shown | Body fields | Integration finished |
|---|---|---|---|
| F2 (1st) | LL TORPEDO DISTANCE | Torpedo In Between Val | No |
| F2 (2nd) | LL TORPEDO DISTANCE | Cross Guidance Dis Val | No |
| F3 | WAKE ENABLE | Yes / No | No |
| F4 | OFFSET | Enable checkbox + offset value | No |

The cyan section header stays; only the body under it is swapped. Opening/closing the section after a swap is supported.

---

## 9. PPI — wire guidance drawings

| Component | Development finished | Integration finished |
|---|---|---|
| Torpedo trail | Yes | Yes |
| Vision cone | Yes | Yes |
| Weapon target box | Yes | Yes |
| Engagement trail hidden on WC | Yes | Yes |
| Measuring cursor (same as Eng) | Yes | Yes |
| Ownship / targets / dial / baffle / grid (same layers) | Yes | Yes |

---

## Summary counts

| Status | Development | Integration |
|---|---|---|
| Yes | Majority of listed widgets and PPI layers, including measuring cursor and WG F2–F4 distance-slot UI | Majority of Eng / WC / PPI paths via the ECS live adapter |
| Partial | Demon Spectrum; unused Eng / remaining WG F-keys; map / selection hooks | Map colour / cartography toggle; SINGLE/MULTIPLE effect; depth alternate plots; MONIT |
| No | — | Header icons with no PPI effect (Label, Vector, Trail time, North, REL/TRU); Eng F6–F12; WG F2–F4 field values from ECS; WG guidance algorithms; panorama / perception live data |
