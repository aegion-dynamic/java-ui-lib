package com.ecs.display.plot.log;

import com.ecs.display.plot.EngagementData;
import com.ecs.display.plot.GraphicsSceneState;
import com.ecs.display.plot.OwnshipData;
import com.ecs.display.plot.TargetData;
import com.ecs.display.plot.WeaponData;
import com.ecs.display.plot.WeaponTrailPoint;
import com.ecs.display.plot.geo.LatLon;

/**
 * Public plot logging helpers for the PPI draw chain and producers.
 * Use these from layers, {@code SystemBackendAdapter}, tests, or any other
 * site that needs the same missing-data / field-dump messages.
 *
 * <p>Missing required paint inputs print as
 * {@code [plot] Where: plot does not have data: field} so a skipped mark is
 * obvious in stderr. Attach a {@link PlotFields} dump when useful.
 *
 * <p>{@link #debug(String, Object)} captures the call site from the stack and
 * prints the variable name plus a typed value dump. Java cannot recover local
 * variable names at runtime, so pass the name as a string:
 * {@code PlotLog.debug("centre", centre, "ownship position unset");}
 *
 * <p>Every line this class prints follows {@link #enabled}. It starts on.
 * Set it false to silence missing-data, invalid, field, info, and debug lines.
 */
public final class PlotLog {

    private static final String PREFIX = "[plot] ";
    private static final String SELF = PlotLog.class.getName();

    /**
     * When true, plot log lines are printed. When false, they are skipped.
     * Starts on.
     */
    public static volatile boolean enabled = true;

    private PlotLog() {
    }

    /** Turn plot logging on or off. {@code true} prints; {@code false} is silent. */
    public static void setEnabled(boolean enabled) {
        PlotLog.enabled = enabled;
    }

    /** Whether plot log lines are printed. */
    public static boolean isEnabled() {
        return enabled;
    }

    /**
     * Required paint input is absent — this plot point does not have the data.
     * Also emits {@link #debug(String, Object, String)} so the call site shows
     * {@code null value encountered; returning}.
     * Example: {@code [plot] TargetLayer: plot does not have data: target.position}
     */
    public static void missing(String where, String field) {
        debug(field, null, "null value encountered; returning");
        emit(where, "plot does not have data: " + field);
    }

    /**
     * Same as {@link #missing(String, String)} with a field dump appended.
     * Pass a {@link PlotFields} string (ownship, target, weapon, scene, …).
     */
    public static void missing(String where, String field, String fieldsDetail) {
        if (fieldsDetail == null || fieldsDetail.length() == 0) {
            missing(where, field);
            return;
        }
        debug(field, null, "null value encountered; returning");
        emit(where, "plot does not have data: " + field + "; " + fieldsDetail);
    }

    /**
     * Alias for {@link #missing(String, String)} kept for call sites that
     * already speak in terms of a required null.
     */
    public static void requiredNull(String where, String name) {
        missing(where, name);
    }

    /**
     * Alias for {@link #missing(String, String, String)}.
     */
    public static void requiredNull(String where, String name, String fieldsDetail) {
        missing(where, name, fieldsDetail);
    }

    /**
     * Invalid numeric / config value that should have been set by the producer.
     * Example: {@code [plot] DialLayer: invalid dial radii innerNm=0.0 outerNm=45.0}
     */
    public static void invalid(String where, String detail) {
        emit(where, detail == null ? "invalid" : detail.startsWith("invalid")
                ? detail
                : "invalid " + detail);
    }

    /**
     * Invalid value with an attached field dump.
     */
    public static void invalid(String where, String detail, String fieldsDetail) {
        if (fieldsDetail == null || fieldsDetail.length() == 0) {
            invalid(where, detail);
            return;
        }
        String body = detail == null ? "invalid" : detail.startsWith("invalid")
                ? detail
                : "invalid " + detail;
        emit(where, body + "; " + fieldsDetail);
    }

    /**
     * Log an inbound / intermediate field dump without treating it as an error.
     * Useful from producers ({@code SystemBackendAdapter.publish}) and debug sites.
     */
    public static void fields(String where, String fieldsDetail) {
        if (fieldsDetail == null || fieldsDetail.length() == 0) {
            emit(where, "fields=(empty)");
            return;
        }
        emit(where, "fields " + fieldsDetail);
    }

    /**
     * Free-form info line under the same {@code [plot]} prefix.
     */
    public static void info(String where, String detail) {
        emit(where, detail == null ? "" : detail);
    }

    /**
     * Debug dump of one value: auto call site + variable name + typed value.
     * Example:
     * {@code [plot] DEBUG -- TargetLayer.paint(TargetLayer.java:67): var=centre value=null}
     */
    public static void debug(String variableName, Object value) {
        debug(variableName, value, null);
    }

    /**
     * Same as {@link #debug(String, Object)} with an extra message explaining
     * why this site is interesting (missing data, bad handoff, etc.).
     * Example:
     * {@code [plot] DEBUG -- ShipVectorLayer.paint(ShipVectorLayer.java:33): var=centre value=null | ownship position unset}
     */
    public static void debug(String variableName, Object value, String message) {
        if (!enabled) {
            return;
        }
        StringBuilder body = new StringBuilder();
        body.append("var=").append(variableName == null || variableName.length() == 0
                ? "?" : variableName);
        body.append(" value=").append(describe(value));
        if (message != null && message.length() > 0) {
            body.append(" | ").append(message);
        }
        emitDebug(callSite(), body.toString());
    }

    /**
     * Debug dump when the variable name is not supplied — still prints value
     * and automatic call site. Prefer {@link #debug(String, Object)} so the
     * name appears in the log.
     */
    public static void debug(Object value) {
        debug("?", value, null);
    }

    /**
     * Returns {@code false} and logs {@link #missing(String, String)} when
     * {@code value} is null; otherwise {@code true}.
     */
    public static boolean requireNonNull(String where, String name, Object value) {
        if (value == null) {
            missing(where, name);
            return false;
        }
        return true;
    }

    /**
     * Same as {@link #requireNonNull(String, String, Object)} with a field dump.
     */
    public static boolean requireNonNull(String where, String name, Object value,
            String fieldsDetail) {
        if (value == null) {
            missing(where, name, fieldsDetail);
            return false;
        }
        return true;
    }

    /**
     * Returns {@code false} and logs {@link #invalid(String, String)} when
     * {@code ok} is false; otherwise {@code true}.
     */
    public static boolean requireValid(String where, boolean ok, String detail) {
        if (!ok) {
            invalid(where, detail);
            return false;
        }
        return true;
    }

    /**
     * Same as {@link #requireValid(String, boolean, String)} with a field dump.
     */
    public static boolean requireValid(String where, boolean ok, String detail,
            String fieldsDetail) {
        if (!ok) {
            invalid(where, detail, fieldsDetail);
            return false;
        }
        return true;
    }

    private static void emit(String where, String detail) {
        if (!enabled) {
            return;
        }
        String place = where == null || where.length() == 0 ? "?" : where;
        System.err.println(PREFIX + place + ": " + detail);
    }

    /** Same as {@link #emit} but tagged {@code DEBUG --} before the call site. */
    private static void emitDebug(String where, String detail) {
        if (!enabled) {
            return;
        }
        String place = where == null || where.length() == 0 ? "?" : where;
        System.err.println(PREFIX + "DEBUG -- " + place + ": " + detail);
    }

    /**
     * First stack frame outside {@link PlotLog}: {@code Class.method(File:line)}.
     * That is the place the debug/error call came from.
     */
    private static String callSite() {
        StackTraceElement[] stack = new Throwable().getStackTrace();
        for (int i = 0; i < stack.length; i++) {
            StackTraceElement frame = stack[i];
            if (frame == null) {
                continue;
            }
            if (SELF.equals(frame.getClassName())) {
                continue;
            }
            return formatCallSite(frame);
        }
        return "unknown";
    }

    private static String formatCallSite(StackTraceElement frame) {
        String className = frame.getClassName();
        int dot = className.lastIndexOf('.');
        String simple = dot >= 0 ? className.substring(dot + 1) : className;
        String file = frame.getFileName() == null ? "?" : frame.getFileName();
        int line = frame.getLineNumber();
        String lineText = line >= 0 ? String.valueOf(line) : "?";
        return simple + "." + frame.getMethodName() + "(" + file + ":" + lineText + ")";
    }

    /**
     * Typed value dump: known PPI types go through {@link PlotFields},
     * arrays report length, everything else uses {@code toString} + simple class name.
     */
    private static String describe(Object value) {
        if (value == null) {
            return "null";
        }
        if (value instanceof LatLon) {
            return "{" + PlotFields.latLon((LatLon) value) + "}";
        }
        if (value instanceof OwnshipData) {
            return "{" + PlotFields.ownship((OwnshipData) value) + "}";
        }
        if (value instanceof TargetData) {
            return "{" + PlotFields.target((TargetData) value) + "}";
        }
        if (value instanceof WeaponData) {
            return "{" + PlotFields.weapon((WeaponData) value) + "}";
        }
        if (value instanceof EngagementData) {
            return "{" + PlotFields.engagement((EngagementData) value) + "}";
        }
        if (value instanceof GraphicsSceneState) {
            return "{" + PlotFields.scene((GraphicsSceneState) value) + "}";
        }
        if (value instanceof WeaponTrailPoint) {
            return PlotFields.trailPoint((WeaponTrailPoint) value);
        }
        if (value instanceof WeaponTrailPoint[]) {
            return "{" + PlotFields.trail((WeaponTrailPoint[]) value) + "}";
        }
        if (value instanceof EngagementData[]) {
            return "{" + PlotFields.engagements((EngagementData[]) value) + "}";
        }
        if (value instanceof LatLon[]) {
            return "{" + PlotFields.trailPositions((LatLon[]) value) + "}";
        }
        if (value instanceof Object[]) {
            Object[] array = (Object[]) value;
            return "arrayLen=" + array.length + " (" + value.getClass().getSimpleName() + ")";
        }
        if (value instanceof double[]) {
            return "double[" + ((double[]) value).length + "]";
        }
        if (value instanceof int[]) {
            return "int[" + ((int[]) value).length + "]";
        }
        if (value instanceof Boolean || value instanceof Number
                || value instanceof CharSequence) {
            return String.valueOf(value) + " (" + value.getClass().getSimpleName() + ")";
        }
        return String.valueOf(value) + " (" + value.getClass().getSimpleName() + ")";
    }
}
