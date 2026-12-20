# P75 Tactical Display — Work Notice

## Work Planned for the Next 3 Days


**Period:** Monday, 21 December 2026 – Tuesday, 23 December 2026 (next 3 days)


---

This is to inform that we will be working on the following two tasks from the P75 Change Log over the next 3 days:

### 1. PPI draw capabilities (including dial)

- Hand over the drawing capabilities already built (dial layer and related plot draw helpers — not a full PPI rewrite).
- Wire them into the new system PPI via its coordinate, layout, and selection managers.
- Adapt call sites to the new system's coordinate, layout, and selection APIs.
- Manual integration and pathway wiring into the new system's plot stack.
- Keep behaviour aligned with the existing PPI visibility and range controls.



### 2. Relocate top-panel icons

- Move the icons that currently live in the top panel into another widget.
- Re-establish all connections those icons depend on (commands, listeners, PPI-related tools as applicable).
- Rewire the full command / listener pathways in the new system.



---

**Plan for the next 3 days**

| Day | Work |
|---|---|
| Day 1 — Mon, 21 Dec 2026 | CL-04: package / expose the draw helpers, dial draw integration in the new system's PPI layer stack, and adaptation to the coordinate, layout, and selection managers. |
| Day 2 — Tue, 22 Dec 2026 | CL-04: manual integration into the new system's plot stack; CL-08: relocate the top-panel icons into the other widget and rewire all required connections. |

Any remaining work beyond this period will be carried forward and updated accordingly.

---

