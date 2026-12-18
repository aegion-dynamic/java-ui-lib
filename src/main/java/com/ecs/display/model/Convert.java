package com.ecs.display.model;

/**
 * Text in, numbers out, and the reverse.
 * A blank box or text that is not a number comes back as null. These methods do not throw.
 * A number going out uses the same 0.## text as the forms.
 */
public final class Convert {

    private Convert() {
    }

    /** True when the box is empty. */
    public static boolean blank(String text) {
        return Numbers.blank(text);
    }

    /** The float in the text, or null. */
    public static Float toFloat(String text) {
        if (Numbers.blank(text)) {
            return null;
        }
        try {
            return new Float(Float.parseFloat(text.trim()));
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    /** The double in the text, or null. */
    public static Double toDouble(String text) {
        if (Numbers.blank(text)) {
            return null;
        }
        try {
            return new Double(Double.parseDouble(text.trim()));
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    /**
     * The short in the text, or null.
     * "24.5" is not a short. A whole number outside the short range is null.
     */
    public static Short toShort(String text) {
        Integer value = toInt(text);
        if (value == null) {
            return null;
        }
        int number = value.intValue();
        if (number < Short.MIN_VALUE || number > Short.MAX_VALUE) {
            return null;
        }
        return new Short((short) number);
    }

    /** The int in the text, or null. "24.5" is not an int. */
    public static Integer toInt(String text) {
        if (Numbers.blank(text)) {
            return null;
        }
        try {
            return new Integer(Integer.parseInt(text.trim()));
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    /** The long in the text, or null. */
    public static Long toLong(String text) {
        if (Numbers.blank(text)) {
            return null;
        }
        try {
            return new Long(Long.parseLong(text.trim()));
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    /** The digit as a float, or null when the char is not 0–9. */
    public static Float toFloat(char c) {
        Integer digit = toInt(c);
        if (digit == null) {
            return null;
        }
        return new Float(digit.floatValue());
    }

    /** The digit as a double, or null when the char is not 0–9. */
    public static Double toDouble(char c) {
        Integer digit = toInt(c);
        if (digit == null) {
            return null;
        }
        return new Double(digit.doubleValue());
    }

    /** The digit as an int, or null when the char is not 0–9. */
    public static Integer toInt(char c) {
        int digit = Character.digit(c, 10);
        if (digit < 0) {
            return null;
        }
        return new Integer(digit);
    }

    /** The first character, or null when the text is blank. */
    public static Character toChar(String text) {
        if (Numbers.blank(text)) {
            return null;
        }
        return new Character(text.trim().charAt(0));
    }

    /** "true" or "false", ignoring case. Anything else is null. */
    public static Boolean toBoolean(String text) {
        if (Numbers.blank(text)) {
            return null;
        }
        String word = text.trim();
        if ("true".equalsIgnoreCase(word)) {
            return Boolean.TRUE;
        }
        if ("false".equalsIgnoreCase(word)) {
            return Boolean.FALSE;
        }
        return null;
    }

    /** The text for a float. Null stays a blank box. */
    public static String text(Float value) {
        if (value == null) {
            return "";
        }
        return Numbers.format(value.floatValue());
    }

    /** The text for a double. Null stays a blank box. */
    public static String text(Double value) {
        if (value == null) {
            return "";
        }
        return Numbers.format(value.doubleValue());
    }

    /** The text for a float. */
    public static String text(float value) {
        return Numbers.format(value);
    }

    /** The text for a double. */
    public static String text(double value) {
        return Numbers.format(value);
    }

    /** The text for a short. Null stays a blank box. */
    public static String text(Short value) {
        if (value == null) {
            return "";
        }
        return String.valueOf(value.shortValue());
    }

    /** The text for a short. */
    public static String text(short value) {
        return String.valueOf(value);
    }

    /** The text for an int. */
    public static String text(int value) {
        return String.valueOf(value);
    }

    /** The text for a long. */
    public static String text(long value) {
        return String.valueOf(value);
    }

    /** The text for one character. */
    public static String text(char value) {
        return String.valueOf(value);
    }

    /** The text for a boolean. Null stays blank. */
    public static String text(Boolean value) {
        if (value == null) {
            return "";
        }
        return value.booleanValue() ? "true" : "false";
    }

    /** char[] from a name field. Null becomes an empty string. */
    public static String text(char[] value) {
        return value == null ? "" : new String(value);
    }

    /** The characters of the text. Null becomes an empty array. */
    public static char[] chars(String text) {
        if (text == null) {
            return new char[0];
        }
        return text.toCharArray();
    }
}
