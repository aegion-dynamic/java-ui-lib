package com.ecs.display.tracktree;

import java.awt.Color;
import java.awt.Font;
import java.awt.Insets;

/**
 * Colours, fonts and sizes of a {@link TrackTreePanel}.
 * Change the fields before passing the style to the panel constructor;
 * the panel reads them once while it builds its rows.
 */
public class TrackTreeStyle {

    /** Fill of the TRACK TREE bar and of the group bars. */
    public Color barFill = new Color(166, 216, 255);
    /** Outline of the TRACK TREE bar and of the group bars. */
    public Color barBorder = new Color(96, 112, 128);
    /** Title text on the TRACK TREE bar and the group bars. */
    public Color barText = new Color(20, 24, 30);
    /** The V drawn at the right end of the TRACK TREE bar and the group bars. */
    public Color chevron = new Color(20, 24, 30);
    /** When true, the V turns into ^ while that bar is open. */
    public boolean flipChevronWhenOpen = false;
    public Font titleFont = new Font("Dialog", Font.PLAIN, 16);
    public Font groupFont = new Font("Dialog", Font.PLAIN, 15);
    public int barHeight = 30;
    /** Vertical space between two bars. */
    public int gap = 2;

    /** Area under an open group bar, around the type rows. */
    public Color bodyFill = Color.WHITE;
    public Color bodyBorder = new Color(150, 150, 150);
    public Insets groupBodyInsets = new Insets(4, 4, 4, 4);

    /** UNKNOWN, SURFACE, SUB SURFACE, AIR, LAND rows. */
    public Color typeFill = new Color(166, 216, 255);
    public Color typeBorder = new Color(40, 60, 90);
    public Color typeText = new Color(20, 24, 30);
    public Font typeFont = new Font("Dialog", Font.PLAIN, 11);
    public int typeHeight = 22;

    /** The square at the right of a type row that shows the track count. */
    public Color badgeFill = new Color(24, 24, 24);
    public Color badgeText = Color.WHITE;
    public Font badgeFont = new Font("Dialog", Font.BOLD, 11);

    /** Track rows inside an open type. */
    public Color trackFill = Color.WHITE;
    public Color trackText = new Color(20, 24, 30);
    public Color trackSelectedFill = new Color(32, 148, 232);
    public Color trackSelectedText = Color.WHITE;
    public Font trackFont = new Font("Dialog", Font.PLAIN, 11);
    public int trackHeight = 18;
    /** Left padding of a track row, so tracks sit under their type. */
    public int trackIndent = 14;
    /** A longer list scrolls inside its type. */
    public int maxVisibleTracks = 6;

    /** Shown under an open type that has no tracks. */
    public String emptyMessage = "No tracks";
    public Color emptyText = new Color(130, 130, 130);

    /** A new style with the same values. */
    public TrackTreeStyle copy() {
        TrackTreeStyle next = new TrackTreeStyle();
        next.barFill = barFill;
        next.barBorder = barBorder;
        next.barText = barText;
        next.chevron = chevron;
        next.flipChevronWhenOpen = flipChevronWhenOpen;
        next.titleFont = titleFont;
        next.groupFont = groupFont;
        next.barHeight = barHeight;
        next.gap = gap;
        next.bodyFill = bodyFill;
        next.bodyBorder = bodyBorder;
        next.groupBodyInsets = (Insets) groupBodyInsets.clone();
        next.typeFill = typeFill;
        next.typeBorder = typeBorder;
        next.typeText = typeText;
        next.typeFont = typeFont;
        next.typeHeight = typeHeight;
        next.badgeFill = badgeFill;
        next.badgeText = badgeText;
        next.badgeFont = badgeFont;
        next.trackFill = trackFill;
        next.trackText = trackText;
        next.trackSelectedFill = trackSelectedFill;
        next.trackSelectedText = trackSelectedText;
        next.trackFont = trackFont;
        next.trackHeight = trackHeight;
        next.trackIndent = trackIndent;
        next.maxVisibleTracks = maxVisibleTracks;
        next.emptyMessage = emptyMessage;
        next.emptyText = emptyText;
        return next;
    }
}
