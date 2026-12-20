# Using `JComboBox` with Dynamic Lists

A practical guide to `JComboBox` in Swing (written for Java 1.6, where `JComboBox` and `DefaultComboBoxModel` are non-generic).

---

## 1. How `JComboBox` works

A `JComboBox` has three main parts:

1. **Model (`ComboBoxModel` / `DefaultComboBoxModel`)** — holds the list of items and tracks which item is currently selected.
2. **Renderer (`ListCellRenderer`)** — draws each item in the drop-down and in the closed box. By default it calls `item.toString()`.
3. **Listeners (`ItemListener` / `ActionListener`)** — notified when the selection changes.

```java
DefaultComboBoxModel model = new DefaultComboBoxModel();
JComboBox combo = new JComboBox(model);
```

You can put plain `String`s or your own objects (e.g. a `Track` object) into the model. Whatever object you put in is the exact object you get back from `combo.getSelectedItem()`.

---

## 2. Loading a list into a `JComboBox`

### Option A: Pass an array to the constructor (static list)

```java
String[] items = new String[] { "S-0101", "S-0102", "S-0103" };
JComboBox combo = new JComboBox(items);
```

### Option B: Load a `List` into a `DefaultComboBoxModel` (recommended for dynamic lists)

```java
DefaultComboBoxModel model = new DefaultComboBoxModel();
JComboBox combo = new JComboBox(model);

public void loadItems(List items) {
    model.removeAllElements();
    if (items != null) {
        for (int i = 0; i < items.size(); i++) {
            Object item = items.get(i);
            if (item != null) {
                model.addElement(item);
            }
        }
    }
}
```

To start with nothing selected:

```java
combo.setSelectedIndex(-1);
```

---

## 3. Refreshing a `JComboBox` when the list is dynamic

When your backing list changes (for example, on a timer or from a background thread), three things matter:

1. **Run on the Swing Event Dispatch Thread (EDT).** Always wrap updates from background threads in `SwingUtilities.invokeLater(...)`.
2. **Guard your listeners.** Calling `removeAllElements()` / `addElement()` / `setSelectedItem()` fires selection events. Use a `boolean filling` flag so your listener ignores programmatic reloads.
3. **Preserve the current selection** if the previously selected item is still in the new list.

```java
private final DefaultComboBoxModel model = new DefaultComboBoxModel();
private final JComboBox combo = new JComboBox(model);
private boolean filling = false;

public void refreshList(final List newItems) {
    // Copy the list if called from another thread so it cannot mutate mid-read.
    final List copy = (newItems == null) ? new ArrayList() : new ArrayList(newItems);

    if (!SwingUtilities.isEventDispatchThread()) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                refreshList(copy);
            }
        });
        return;
    }

    Object previous = combo.getSelectedItem();

    filling = true;
    try {
        model.removeAllElements();
        for (int i = 0; i < copy.size(); i++) {
            Object item = copy.get(i);
            if (item != null) {
                model.addElement(item);
            }
        }

        // Restore previous selection if it still exists (uses equals()).
        if (previous != null && model.getIndexOf(previous) >= 0) {
            combo.setSelectedItem(previous);
        } else {
            combo.setSelectedIndex(-1); // or 0 to select the first item
        }
    } finally {
        filling = false;
    }
}
```

> **Note on `equals()`:** If you store custom objects (like `Track`) that are recreated on every refresh, override `equals()` and `hashCode()` based on the track's ID so `model.getIndexOf(previous)` recognizes the same track.

### Incremental updates (add / remove one item)

If you only need to add or remove a single item without rebuilding the whole list:

```java
filling = true;
try {
    model.addElement(newTrack);
    // or:
    model.removeElement(oldTrack);
} finally {
    filling = false;
}
```

---

## 4. Adding a selection listener

Swing gives you two ways to listen for selection changes on a `JComboBox`: `ItemListener` and `ActionListener`.

### Option A: `ItemListener` (recommended when you only care about actual selection changes)

`ItemListener` fires twice when switching from item A to item B:
- once with `ItemEvent.DESELECTED` (for A)
- once with `ItemEvent.SELECTED` (for B)

Filter for `ItemEvent.SELECTED` and check `!filling`:

```java
combo.addItemListener(new ItemListener() {
    public void itemStateChanged(ItemEvent e) {
        if (filling) {
            return;
        }
        if (e.getStateChange() == ItemEvent.SELECTED) {
            Object selected = e.getItem();
            onTrackSelected(selected);
        }
    }
});
```

**Why `ItemListener` is often better:**
- It only fires when the selected item actually changes (clicking the already-selected item again does not fire it).
- `e.getItem()` gives you the newly selected object directly.

### Option B: `ActionListener` (fires even if the user re-selects the same item)

```java
combo.addActionListener(new ActionListener() {
    public void actionPerformed(ActionEvent e) {
        if (filling) {
            return;
        }
        Object selected = combo.getSelectedItem();
        if (selected != null) {
            onTrackSelected(selected);
        }
    }
});
```

---

## 5. Custom display text (optional)

If your `JComboBox` holds custom objects and you don't want to rely on `toString()`, attach a `ListCellRenderer`:

```java
combo.setRenderer(new DefaultListCellRenderer() {
    public Component getListCellRendererComponent(JList list, Object value, int index,
            boolean isSelected, boolean cellHasFocus) {
        super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
        if (value instanceof MyTrack) {
            MyTrack t = (MyTrack) value;
            setText(t.getId() + " (" + t.getType() + ")");
        }
        return this;
    }
});
```

---

## 6. Complete minimal example

```java
import java.awt.BorderLayout;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import javax.swing.DefaultComboBoxModel;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

public class DynamicComboExample extends JPanel {

    private final DefaultComboBoxModel model = new DefaultComboBoxModel();
    private final JComboBox combo = new JComboBox(model);
    private boolean filling = false;

    public DynamicComboExample() {
        super(new BorderLayout());
        add(combo, BorderLayout.NORTH);

        combo.addItemListener(new ItemListener() {
            public void itemStateChanged(ItemEvent e) {
                if (filling || e.getStateChange() != ItemEvent.SELECTED) {
                    return;
                }
                Object selected = e.getItem();
                System.out.println("User selected: " + selected);
            }
        });

        refreshList(Arrays.asList(new String[] { "S-0101", "S-0102", "S-0103" }));
    }

    public void refreshList(final List items) {
        final List copy = (items == null) ? new ArrayList() : new ArrayList(items);
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(new Runnable() {
                public void run() {
                    refreshList(copy);
                }
            });
            return;
        }

        Object previous = combo.getSelectedItem();
        filling = true;
        try {
            model.removeAllElements();
            for (int i = 0; i < copy.size(); i++) {
                if (copy.get(i) != null) {
                    model.addElement(copy.get(i));
                }
            }
            if (previous != null && model.getIndexOf(previous) >= 0) {
                combo.setSelectedItem(previous);
            } else {
                combo.setSelectedIndex(-1);
            }
        } finally {
            filling = false;
        }
    }
}
```
