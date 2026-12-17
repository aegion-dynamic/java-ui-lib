# Depth window plots

Under the PPI on the WG page, one strip hosts three graphs. The **blue bar** is a drop-down that picks which graph is showing:

| Choice | What you see |
|---|---|
| Depth Window | Time × depth history + Depth Band (existing) |
| Acoustic Panorama | Bearing × elevation style grid with detection hits |
| Torpedo Perception | Contact list (`B.… R.…` + Set placeholder) + Cartesian plot |

Only one graph is visible at a time. Data for each graph is independent. Each graph shows **one torpedo at a time** (the selected tube); you clear and reload when the tube changes.

```java
wc.showDepthPlot("Acoustic Panorama");
wc.showDepthPlot("Torpedo Perception");
wc.showDepthPlot("Depth Window");
```

---

## Acoustic Panorama

Class: `AcousticPanoramaGraph`. Calls go through `WgView`.

### Fields (general)

| Field | Meaning | Default / notes |
|---|---|---|
| **x** | Horizontal axis value | Default visible range **−60…60**. Typically relative bearing in degrees, but you may use any unit. |
| **y** | Vertical axis value | Default **top=30, bottom=−30** (higher value toward the top of the plot). Typically elevation in degrees. |
| **level** | Hit strength | **0…1**. Controls highlight size/opacity. Omit or pass null on bulk → treated as 1.0. Clamped when painted. |

Pass the numbers your model already has; rename meaning later without changing the API.

### APIs

| Call | What it does |
|---|---|
| `loadAllPanoramaHits(x, y, level)` | Replace every hit. `x`/`y` same length; `level` optional. |
| `loadAllPanoramaHits(PanoramaHit[])` | Same with objects. |
| `addPanoramaHit(x, y, level)` / `addPanoramaHit(hit)` | Append one hit. |
| `clearPanorama()` | Clear hits; axes stay. |
| `setPanoramaXRange(min, max)` | Override X window. |
| `setPanoramaYRange(top, bottom)` | Override Y window (`top` drawn at top). |

```java
double[] bearing = { -48, -42 };
double[] elev = { 18, 6 };
double[] level = { 1.0, 0.7 };
wc.loadAllPanoramaHits(bearing, elev, level);

wc.addPanoramaHit(-30, 0, 0.5);
wc.clearPanorama();
```

Axes grow if a hit falls outside the current window.

---

## Torpedo Perception

Class: `TorpedoPerceptionGraph`. Two data sets on one panel:

1. **Contacts** — left list rows  
2. **Plot points** — right Cartesian line  

### Contact fields

| Field | Meaning | Notes |
|---|---|---|
| **id** | Opaque row label | Optional. If missing, the panel uses 1-based row numbers. |
| **bearing** | Number shown after `B.` | Typically degrees; unit is yours. |
| **range** | Number shown after `R` | Typically nm (or your range unit). |

**Set** is a placeholder button with no action yet.

### Plot fields

| Field | Meaning | Default |
|---|---|---|
| **x** | Horizontal plot value | Visible **0…6** (units yours) |
| **y** | Vertical plot value | Visible **0…600**, **increases downward** (depth-like) |

### APIs

| Call | What it does |
|---|---|
| `loadAllPerceptionContacts(bearings, ranges, ids)` | Replace list. `ids` optional. |
| `loadAllPerceptionContacts(PerceptionContact[])` | Same with objects. |
| `addPerceptionContact(bearing, range)` / `addPerceptionContact(contact)` | Append one row. |
| `clearPerceptionContacts()` | Clear list only. |
| `loadAllPerceptionPlotPoints(x, y)` | Replace plot line. |
| `addPerceptionPlotPoint(x, y)` | Append one plot sample. |
| `clearPerceptionPlot()` | Clear plot only. |
| `clearPerception()` | Clear list and plot. |
| `setPerceptionPlotXRange` / `setPerceptionPlotYRange` | Override plot windows. |

```java
double[] b = { 55, 55, 55 };
double[] r = { 5, 5, 5 };
String[] ids = { "1", "2", "3" };
wc.loadAllPerceptionContacts(b, r, ids);

wc.loadAllPerceptionPlotPoints(
    new double[] { 0, 2, 4 },
    new double[] { 0, 100, 250 });

wc.addPerceptionContact(40.5, 3.2);
wc.addPerceptionPlotPoint(5, 300);
wc.clearPerception();
```

---

## Depth Window (unchanged)

Still `loadAllDepthPoints` / `addOneDepthPoint` / `clearDepth` and the Depth Band helpers. See `docs/Wire guidance.md`.
