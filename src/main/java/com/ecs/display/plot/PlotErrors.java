package com.ecs.display.plot;

import com.ecs.display.plot.log.PlotLog;

/**
 * Package-local aliases for {@link PlotLog}.
 * Prefer {@link PlotLog} / {@link com.ecs.display.plot.log.PlotFields} from new call sites
 * so the same helpers stay usable outside this package.
 */
final class PlotErrors {

    private PlotErrors() {
    }

    /** Print an invalid-input skip via {@link PlotLog#invalid(String, String)}. */
    static void invalid(String where, String detail) {
        PlotLog.invalid(where, detail);
    }

    /**
     * Print a missing required value via {@link PlotLog#missing(String, String)}
     * ("plot does not have data: …").
     */
    static void requiredNull(String where, String name) {
        PlotLog.missing(where, name);
    }
}
