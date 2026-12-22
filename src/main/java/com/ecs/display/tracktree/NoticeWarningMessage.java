package com.ecs.display.tracktree;

/**
 * One message entry for {@link NoticeWarningPanel}.
 * Holds a {@link Type} (WARNING or NOTICE) and the display text.
 */
public class NoticeWarningMessage {

    public enum Type {
        WARNING,
        NOTICE
    }

    private final Type type;
    private final String text;
    private final Object payload;

    public NoticeWarningMessage(Type type, String text) {
        this(type, text, null);
    }

    public NoticeWarningMessage(Type type, String text, Object payload) {
        if (type == null) {
            throw new IllegalArgumentException("type must not be null");
        }
        this.type = type;
        this.text = (text == null) ? "" : text;
        this.payload = payload;
    }

    public Type getType() {
        return type;
    }

    public String getText() {
        return text;
    }

    /** Optional backing object from your system, or null. */
    public Object getPayload() {
        return payload;
    }

    public String toString() {
        return text;
    }
}
