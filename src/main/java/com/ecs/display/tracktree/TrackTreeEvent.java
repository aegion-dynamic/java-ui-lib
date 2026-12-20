package com.ecs.display.tracktree;

import java.util.EventObject;

/**
 * What changed on a {@link TrackTreePanel}: the group, the type, the track
 * (null when no track is involved) and the number of tracks in that type.
 */
public class TrackTreeEvent extends EventObject {

    private static final long serialVersionUID = 1L;

    private final String group;
    private final String type;
    private final Object track;
    private final int count;
    private final boolean open;

    public TrackTreeEvent(TrackTreePanel source, String group, String type, Object track,
            int count, boolean open) {
        super(source);
        this.group = group;
        this.type = type;
        this.track = track;
        this.count = count;
        this.open = open;
    }

    public TrackTreePanel getPanel() {
        return (TrackTreePanel) getSource();
    }

    /** {@link TrackTreePanel#SYSTEM_TRACK}, {@link TrackTreePanel#TACTICAL_TRACK}, or a custom group. */
    public String getGroup() {
        return group;
    }

    /** {@link TrackTreePanel#AIR} and the other types, or a custom type. */
    public String getType() {
        return type;
    }

    /** The track object that was passed in through setTracks or addTrack. Null for a toggle or a clear. */
    public Object getTrack() {
        return track;
    }

    /** Number of tracks in this group and type when the event fired. */
    public int getCount() {
        return count;
    }

    /** For a toggle: true when the type list was opened. False otherwise. */
    public boolean isOpen() {
        return open;
    }

    public String toString() {
        return "TrackTreeEvent[" + group + " / " + type + ", track=" + track
            + ", count=" + count + ", open=" + open + "]";
    }
}
