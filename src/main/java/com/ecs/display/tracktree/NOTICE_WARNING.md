# Notice & Warning Component (`NoticeWarningPanel`)

A wide, 50 px-high Swing bar split into two equal drop-down sections:

```
+----+----------------------------------+----+----------------------------------+
| 1  | Some warning text appears here...| 3  | Some notice text appears here... |
+----+----------------------------------+----+----------------------------------+
 Red (WARNING)                            Green (NOTICE)
```

Each side shows the count of loaded messages in its coloured badge and the currently selected (or top) message in the dark bar. Clicking either side opens a scrollable drop-down of up to the **top 50** messages for that type.

Self-contained in `com.ecs.display.tracktree` (Swing only, Java 1.6 compatible).

---

## Files

| File | Role |
|---|---|
| `NoticeWarningPanel.java` | The 50 px-high bar with red (Warning) and green (Notice) drop-downs. |
| `NoticeWarningMessage.java` | Data object holding `Type` (`WARNING` or `NOTICE`), display `text`, and an optional `payload`. |
| `NoticeWarningListener.java` | Callback notified when the operator selects a message from either drop-down. |

---

## 1. Loading & filtering messages (top 50 per type)

Pass a mixed `List` of `NoticeWarningMessage` objects to `setMessages(List)`. The component filters by `message.getType()` into Warning vs. Notice and keeps the **first 50** (`NoticeWarningPanel.MAX_ITEMS`) of each:

```java
NoticeWarningPanel bar = new NoticeWarningPanel();

List incoming = new ArrayList();
incoming.add(new NoticeWarningMessage(NoticeWarningMessage.Type.WARNING, "Torpedo battery low"));
incoming.add(new NoticeWarningMessage(NoticeWarningMessage.Type.NOTICE,  "Tube 06 ready"));
incoming.add(new NoticeWarningMessage(NoticeWarningMessage.Type.NOTICE,  "Track S-0201 acquired"));
incoming.add(new NoticeWarningMessage(NoticeWarningMessage.Type.NOTICE,  "Wire link stable"));

bar.setMessages(incoming);
```

If your system already has separate lists of strings, you can also load them directly:

```java
bar.setWarnings(warningStrings);   // keeps top 50
bar.setNotices(noticeStrings);     // keeps top 50
bar.clear();                       // clears both
```

**Notes:**
- **Thread-safe:** `setMessages`, `setWarnings`, `setNotices`, and `clear` can be called from any thread (background updates are marshalled onto the Swing EDT automatically).
- **Order:** The first item in each filtered list is shown in the bar by default. Put newest messages first in your input list if you want the latest message on top.
- **Counts:** The red and green badges update automatically to the number of loaded items (0–50).

---

## 2. Listening for selection

Attach a `NoticeWarningListener` to be notified whenever the operator clicks a message in either drop-down:

```java
bar.addNoticeWarningListener(new NoticeWarningListener() {
    public void messageSelected(NoticeWarningMessage message) {
        System.out.println("[" + message.getType() + "] " + message.getText());
        // If you attached a backing object:
        // MyAlert alert = (MyAlert) message.getPayload();
    }
});
```

- The bar immediately displays the selected message text.
- Programmatic calls (`setMessages`, `setWarnings`, `setNotices`, `clear`) **do not** fire the listener.
- You can also query the current state at any time on the EDT:
  - `bar.getSelectedWarning()` / `bar.getSelectedNotice()`
  - `bar.getWarningCount()` / `bar.getNoticeCount()`

---

## 3. Integrating into a panel

The panel has a fixed preferred/maximum height of **50 px** and stretches horizontally to fill its container.

In a `BorderLayout` (for example, right under `CommonHeader`):

```java
JPanel topStack = new JPanel(new BorderLayout());
topStack.add(header, BorderLayout.NORTH);
topStack.add(noticeWarningBar, BorderLayout.SOUTH);
page.add(topStack, BorderLayout.NORTH);
```

In a vertical `BoxLayout`:

```java
column.add(noticeWarningBar); // stretches full width, stays 50 px tall
```
