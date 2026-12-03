package com.bald.uriah.baldphone.databases.home_screen_pins;

import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import com.bald.uriah.baldphone.databases.contacts.MiniContact;

/**
 * Keeps pinned contacts in the order the user pinned them (first pinned = first shown).
 * The order is stored next to the existing pin set, as a newline-separated list of lookup keys.
 */
public final class PinOrder {
    private static final String SEP = "\n";

    private PinOrder() {
    }

    private static List<String> read(SharedPreferences prefs, String orderKey) {
        final String raw = prefs.getString(orderKey, "");
        final List<String> list = new ArrayList<>();
        if (!raw.isEmpty())
            list.addAll(Arrays.asList(raw.split(SEP)));
        return list;
    }

    private static void write(SharedPreferences prefs, String orderKey, List<String> list) {
        prefs.edit().putString(orderKey, android.text.TextUtils.join(SEP, list)).apply();
    }

    public static void append(SharedPreferences prefs, String orderKey, String lookupKey) {
        final List<String> list = read(prefs, orderKey);
        if (!list.contains(lookupKey)) {
            list.add(lookupKey);
            write(prefs, orderKey, list);
        }
    }

    public static void remove(SharedPreferences prefs, String orderKey, String lookupKey) {
        final List<String> list = read(prefs, orderKey);
        if (list.remove(lookupKey))
            write(prefs, orderKey, list);
    }

    /** Sorts by pin order; contacts pinned before ordering existed go last, alphabetically. */
    public static void sort(SharedPreferences prefs, String orderKey, List<MiniContact> contacts) {
        final List<String> order = read(prefs, orderKey);
        Collections.sort(contacts, (a, b) -> {
            int ia = order.indexOf(a.lookupKey), ib = order.indexOf(b.lookupKey);
            if (ia < 0) ia = Integer.MAX_VALUE;
            if (ib < 0) ib = Integer.MAX_VALUE;
            if (ia != ib) return Integer.compare(ia, ib);
            return String.valueOf(a.name).compareTo(String.valueOf(b.name));
        });
    }
}
