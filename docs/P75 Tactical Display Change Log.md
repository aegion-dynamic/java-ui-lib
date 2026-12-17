# P75 Tactical Display Change Log

Integration and rework items for delivery into the **new system**. Previously discussed features have been completely altered; the work below is what now has to be done in the new system.

**Integration note (applies across items):** Much of this is not UI-only. It includes rewriting how forms take data in and out, adjusting or rewriting the models those forms use, wiring load/save and selection pathways, resolving XML / properties for dynamic field values, and manual integration against the new system’s existing APIs (create-field, managers, notifications). That integration effort is included in the estimates below.

---

## Part A — New change requests

Not previously informed as scoped changes. These are additional to what was already agreed or left open.

| ID | Change | Description | Est. (man-hours) |
|---|---|---|---|
| CL-01 | XML-driven form fields | Define form fields in XML (name, type, min/max, enable/disable). Rebuild forms using the new system’s existing create-field functions. Includes rewriting form data in/out, model pathways, and XML/properties resolution for dynamic values. | 36 |
| CL-02 | Two new widgets | Add **Torpedo Testing 1** and **Torpedo Testing 2**. | 16 |
| CL-04 | PPI draw capabilities (incl. dial) | Hand over drawing capabilities already built (dial and related plot draw helpers—not a full PPI rewrite). Wire into the new system PPI via its coordinate, layout, and selection managers. | 28 |
| CL-05 | Depth graph on new-system draw path | Switch depth graph painting onto the new system’s draw functions / managers. | 12 |
| CL-06 | Notice alert / warning | Finish the notice alert / warning panel; connect to a model, load data, and pass combo / combined selections into the new system. | 18 |
| CL-07 | UPS user profile | Profile icon opens a dropdown; each selection is reported to the new system. | 6 |
| CL-08 | Relocate top-panel icons | Move the top-panel icon set into another widget and rewire all required connections. | 10 |
| CL-09 | Widget colours via XML | Drive widget colours (and related look values) from an XML file. | 8 |

**Part A subtotal: 134 man-hours**

---

## Part B — Previously deferred or incomplete

| ID | Change | Status | Description | Est. (man-hours) |
|---|---|---|---|---|
| CL-03 | Presentation model binding | Deferred — left for future discussion | Stop binding forms directly to the domain model. Connect forms to a presentation model; drive UI from field-change events. | 16 |
| CL-10 | Gauge panel (wire guidance) | Incomplete — left in implementation | Finish and connect the existing incomplete gauge panel on the wire-guidance page. | 12 |

**Part B subtotal: 28 man-hours**

---

**Grand total: 162 man-hours**  
*(Part A new requests: 134 · Part B deferred / incomplete: 28)*

---

## CL-01 — XML-driven form fields

**Request**

- Represent current form fields in XML (field name, type, min/max, enable/disable).
- Rebuild existing forms using the new system’s **existing** create-field functions (no parallel field stack).
- Rewrite how data is taken **into** the forms and **out of** the forms (not only the widget shell).
- Adjust / rewrite the models and pathways the forms use so load, edit, and read-back work on the new system.
- Resolve dynamic field values from the XML file and from properties (location of the XML, property-driven values, and related wiring).

**Scope notes**

- XML field catalogue and loader
- Map XML → existing create-field functions in the new system
- Form data-in / data-out rewrite and model pathway changes
- Properties → XML / dynamic value resolution
- Manual integration in the new system for each migrated form
- Migrate existing forms (engagement, weapon configuration, wire guidance, related panels)

---

## CL-02 — Two new widgets

**Request**

- Deliver two widgets not yet in the new system:
  1. **Torpedo Testing 1**
  2. **Torpedo Testing 2**

**Scope notes**

- Build on the new system’s existing create-field / widget stack
- Wire into the forms / pages that use them (including data pathways as for other fields)

---

## CL-03 — Presentation model binding

**Status:** Previously left for future discussion; now included as a change item.

**Request**

- Forms currently use the model directly.
- Insert a presentation model between form and domain model.
- Field changes on the presentation model drive form updates (values, enable/disable, related reactions).

**Scope notes**

- Presentation-model layer for affected screens
- Field-change listeners and refresh paths
- Remove direct model binding from form panels
- Aligns with the form data-path rewrite under CL-01 where both apply

---

## CL-04 — PPI draw capabilities (including dial)

**Request**

- Do **not** replace the whole PPI in the new system.
- Provide the drawing capabilities already built (dial layer and other plot draw helpers used for targets, weapons, trails, range/dial geometry, and similar).
- Integrate those draw paths into the new system’s PPI.
- Pass scene / plot inputs through the new system’s coordinate manager, layout manager, and selection managers.

**Scope notes**

- Package / expose draw helpers for use in the new system
- Dial draw in the new system’s PPI layer stack
- Adapt call sites to the new system’s coordinate, layout, and selection APIs
- Manual integration and pathway wiring into the new system’s plot stack
- Keep behaviour aligned with existing PPI visibility and range controls

---

## CL-05 — Depth graph on new-system draw path

**Request**

- Depth graph painting today uses our draw functions.
- Retarget it to the new system’s draw path and managers so it matches the rest of that plot stack.

**Scope notes**

- Depth graph / depth window draw integration
- Data feed and draw/layout pathways through the new system’s APIs

---

## CL-06 — Notice alert / warning

**Request**

- Finish the incomplete notice alert / warning panel (UI and behaviour) in the new system.
- Connect the existing notice form to a model and load data into it.
- When combo fields (including combined selections) change, pass the selected values into the new system.

**Scope notes**

- Complete panel UI and behaviour
- Model bind, load path, and form data in/out
- Selection / combo change notifications into the new system
- Manual integration with the new system’s notice / warning stack

---

## CL-07 — UPS user profile

**Request**

- UPS user-profile control: icon opens a dropdown.
- On each selection, report the chosen profile / option to the new system.

**Scope notes**

- Dropdown UI on the profile icon
- Selection event → new-system notification every time it changes
- Wiring into the new system’s notification / profile pathway

---

## CL-08 — Relocate top-panel icons

**Request**

- Move the icons that currently live in the top panel into another widget.
- Re-establish all connections those icons depend on (commands, listeners, PPI-related tools as applicable).

**Scope notes**

- Widget move plus full rewire of command / listener pathways in the new system

---

## CL-09 — Widget colours via XML

**Request**

- Define widget colours and related appearance values in XML.
- Apply that file so look-and-feel is data-driven rather than hard-coded.

**Scope notes**

- Colour / look XML and loader
- Apply across widgets; resolve file location / properties as needed
- Manual pass to verify widgets pick up the XML-driven values

---

## CL-10 — Gauge panel (wire guidance)

**Status:** Already started; left incomplete in implementation. Not a new request—finish and connect what exists.

**Request**

- Gauge panel on the wire-guidance page already exists but is incomplete.
- Finish the panel and connect it in the new system.

---

*End of requested change list.*
