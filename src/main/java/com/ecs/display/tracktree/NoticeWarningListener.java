package com.ecs.display.tracktree;

import java.util.EventListener;

/**
 * Notifies the system when the operator selects a message in {@link NoticeWarningPanel}.
 * Always called on the Swing Event Dispatch Thread.
 */
public interface NoticeWarningListener extends EventListener {

    /** Called when the operator picks a warning or notice from its drop-down. */
    void messageSelected(NoticeWarningMessage message);
}
