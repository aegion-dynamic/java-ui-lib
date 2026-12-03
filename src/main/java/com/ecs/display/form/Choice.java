package com.ecs.display.form;

import javax.swing.JComboBox;

/**
 * Selects one row in a drop-down from a value stored on a weapon configuration.
 * The box may hold the enum itself, or the word the enum prints.
 * Passive, PASSIVE, and the row "Passive" are the same choice.
 */
public final class Choice {

    private Choice() {
    }

    /** Select the row for this value. No match clears the box. A null value clears it. */
    public static void select(JComboBox box, Object value) {
        if (box == null) {
            return;
        }
        if (value == null || "".equals(String.valueOf(value))) {
            box.setSelectedIndex(-1);
            return;
        }
        for (int i = 0; i < box.getItemCount(); i++) {
            Object item = box.getItemAt(i);
            if (item != null && same(value, item)) {
                box.setSelectedIndex(i);
                return;
            }
        }
        box.setSelectedIndex(-1);
    }

    /**
     * The value from {@code options} that is the same choice as {@code selected}.
     * Used when the box holds a word and the caller needs the enum.
     */
    public static Object pick(Object selected, Object[] options) {
        if (selected == null || options == null) {
            return null;
        }
        for (int i = 0; i < options.length; i++) {
            if (options[i] != null && same(options[i], selected)) {
                return options[i];
            }
        }
        return null;
    }

    /** True when both sides are the same object, the same word, or the same number. */
    public static boolean same(Object value, Object item) {
        if (value.equals(item)) {
            return true;
        }
        if (sameNumber(value, item)) {
            return true;
        }
        String valueText = letters(String.valueOf(value));
        String itemText = letters(String.valueOf(item));
        String valueName = letters(constantName(value));
        String itemName = letters(constantName(item));
        if (valueText.length() > 0 && (valueText.equals(itemText) || valueText.equals(itemName))) {
            return true;
        }
        return valueName.length() > 0 && (valueName.equals(itemText) || valueName.equals(itemName));
    }

    /** True when both sides contain the same decimal. */
    private static boolean sameNumber(Object value, Object item) {
        Double left = number(value);
        Double right = number(item);
        if (left == null || right == null) {
            return false;
        }
        return Double.doubleToLongBits(left.doubleValue()) == Double.doubleToLongBits(right.doubleValue());
    }

    /** The decimal on this value, or null. An enum is not a number. */
    private static Double number(Object value) {
        if (value instanceof Number) {
            return new Double(((Number) value).doubleValue());
        }
        if (value == null || value instanceof Enum) {
            return null;
        }
        String text = String.valueOf(value).trim();
        int start = -1;
        int end = text.length();
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if ((c >= '0' && c <= '9') || c == '.') {
                if (start < 0) {
                    start = i;
                }
            } else if (start >= 0) {
                end = i;
                break;
            }
        }
        if (start < 0) {
            return null;
        }
        try {
            return new Double(text.substring(start, end));
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    /** The enum constant name, or an empty string. */
    private static String constantName(Object value) {
        if (value instanceof Enum) {
            return ((Enum) value).name();
        }
        if (value == null) {
            return "";
        }
        try {
            java.lang.reflect.Method method = value.getClass().getMethod("name", new Class[0]);
            if (method.getReturnType() == String.class) {
                Object result = method.invoke(value, new Object[0]);
                return result == null ? "" : result.toString();
            }
        } catch (Exception ex) {
            return "";
        }
        return "";
    }

    /** Letters and digits only, in lower case. */
    private static String letters(String text) {
        if (text == null) {
            return "";
        }
        StringBuffer out = new StringBuffer();
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (Character.isLetterOrDigit(c)) {
                out.append(Character.toLowerCase(c));
            }
        }
        return out.toString();
    }
}
