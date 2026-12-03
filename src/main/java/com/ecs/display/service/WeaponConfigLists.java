package com.ecs.display.service;

import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.ecs.display.model.WeaponConfig;
import com.ecs.display.model.WeaponConfigState;

/**
 * Reads their model collection into a list the form can filter.
 * Their collection keeps weapon configs in a Map. {@code getAllWc()} returns the models.
 * These methods copy. They do not remove anything from that map.
 */
public final class WeaponConfigLists {

    private WeaponConfigLists() {
    }

    /**
     * Copy every model from their {@code getAllWc()} into a new list.
     * Pass the collection their loop walks. If what you have is the Map itself, the values are copied.
     */
    public static List takenFrom(Object allWc) {
        List models = new LinkedList();
        if (allWc instanceof Map) {
            allWc = ((Map) allWc).values();
        }
        if (allWc instanceof Collection) {
            Iterator it = ((Collection) allWc).iterator();
            while (it.hasNext()) {
                Object wc = it.next();
                if (wc != null) {
                    models.add(wc);
                }
            }
        } else if (allWc instanceof Object[]) {
            Object[] items = (Object[]) allWc;
            for (int i = 0; i < items.length; i++) {
                if (items[i] != null) {
                    models.add(items[i]);
                }
            }
        }
        return unique(models);
    }

    /**
     * One row per weapon type and config name. The first row is kept.
     * Call this on the list copied from {@code getAllWc()}. Their map is not changed.
     * Reading the collection again cannot put the same configuration in twice.
     */
    public static List unique(List configs) {
        List kept = new LinkedList();
        if (configs == null) {
            return kept;
        }
        Set seen = new HashSet();
        Iterator it = configs.iterator();
        while (it.hasNext()) {
            Object item = it.next();
            if (item == null) {
                continue;
            }
            if (seen.add(keyOf(item))) {
                kept.add(item);
            }
        }
        return kept;
    }

    /** WAR/Alpha and EXE/Alpha stay separate. A blank name still counts as one row. */
    private static String keyOf(Object config) {
        return letters(constantName(weaponOf(config))) + "/" + nameOf(config);
    }

    /**
     * The configurations of one weapon type.
     * Pass the list the backend returned, and EHWT_WAR or EHWT_EXE.
     * The result is a new LinkedList. An empty list means that type has no configurations.
     */
    public static List filter(List configs, WeaponConfigState weapon) {
        List found = new LinkedList();
        if (configs == null || weapon == null) {
            return found;
        }
        Iterator it = configs.iterator();
        while (it.hasNext()) {
            Object item = it.next();
            if (sameWeapon(weaponOf(item), weapon)) {
                found.add(item);
            }
        }
        return found;
    }

    /** The config names, in the same order, for the drop-down. Blank names are left out. */
    public static String[] names(List configs) {
        if (configs == null || configs.isEmpty()) {
            return new String[0];
        }
        List found = new LinkedList();
        Iterator it = configs.iterator();
        while (it.hasNext()) {
            String name = nameOf(it.next());
            if (name != null && name.length() > 0) {
                found.add(name);
            }
        }
        String[] names = new String[found.size()];
        int i = 0;
        Iterator namesIt = found.iterator();
        while (namesIt.hasNext()) {
            names[i] = (String) namesIt.next();
            i++;
        }
        return names;
    }

    /**
     * The configuration in this list whose name was chosen on the form.
     * Pass the filtered list, not the whole backend list.
     */
    public static WeaponConfig named(List configs, String name) {
        if (configs == null || name == null) {
            return null;
        }
        Iterator it = configs.iterator();
        while (it.hasNext()) {
            Object stored = it.next();
            if (name.equals(nameOf(stored)) && stored instanceof WeaponConfig) {
                return (WeaponConfig) stored;
            }
        }
        return null;
    }

    /** The first configuration in the list, or null when the list is empty or is not our model. */
    public static WeaponConfig first(List configs) {
        if (configs == null) {
            return null;
        }
        Iterator it = configs.iterator();
        while (it.hasNext()) {
            Object stored = it.next();
            if (stored instanceof WeaponConfig) {
                return (WeaponConfig) stored;
            }
        }
        return null;
    }

    /** EHWT_WAR matches EHWT WAR. The two enums do not have to be the same object. */
    private static boolean sameWeapon(Object got, WeaponConfigState want) {
        if (got == null || want == null) {
            return false;
        }
        if (got == want) {
            return true;
        }
        String wanted = letters(want.name());
        return wanted.equals(letters(constantName(got))) || wanted.equals(letters(String.valueOf(got)));
    }

    /** The weapon type on this model, read from getWeapon. */
    private static Object weaponOf(Object config) {
        if (config instanceof WeaponConfig) {
            return ((WeaponConfig) config).getWeapon();
        }
        return read(config, "getWeapon");
    }

    /** getConfigName() is a char[] on their struct. configNameText() is only on this sample. */
    private static String nameOf(Object config) {
        if (config instanceof WeaponConfig) {
            String text = ((WeaponConfig) config).configNameText();
            if (text != null && text.length() > 0) {
                return text;
            }
        }
        Object raw = read(config, "getConfigName");
        if (raw == null) {
            raw = read(config, "configNameText");
        }
        if (raw instanceof char[]) {
            return new String((char[]) raw);
        }
        if (raw == null) {
            return "";
        }
        return raw.toString();
    }

    /** Calls that getter, or returns null when the model has no such method. */
    private static Object read(Object config, String method) {
        if (config == null) {
            return null;
        }
        try {
            java.lang.reflect.Method getter = config.getClass().getMethod(method, new Class[0]);
            return getter.invoke(config, new Object[0]);
        } catch (Exception ex) {
            return null;
        }
    }

    /** The enum constant name, or the text of the value. */
    private static String constantName(Object value) {
        if (value instanceof Enum) {
            return ((Enum) value).name();
        }
        Object named = read(value, "name");
        return named == null ? "" : named.toString();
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
