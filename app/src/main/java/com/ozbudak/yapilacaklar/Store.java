package com.ozbudak.yapilacaklar;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/** Liste telefonda saklanir. Isaretlenen is silinir; yalnizca sonuncusu geri alinabilir. */
final class Store {
    static final class Item {
        final long id;
        final String text;
        Item(long id, String text) { this.id = id; this.text = text; }
    }

    private Store() { }

    private static SharedPreferences prefs(Context c) {
        return c.getApplicationContext().getSharedPreferences("todo", Context.MODE_PRIVATE);
    }

    static synchronized List<Item> all(Context c) {
        List<Item> out = new ArrayList<>();
        try {
            JSONArray a = new JSONArray(prefs(c).getString("items", "[]"));
            for (int i = 0; i < a.length(); i++) {
                JSONObject o = a.getJSONObject(i);
                out.add(new Item(o.getLong("id"), o.getString("text")));
            }
        } catch (JSONException e) {
            throw new IllegalStateException(e);
        }
        return out;
    }

    private static void save(Context c, List<Item> items, Item last, int lastAt) {
        JSONArray a = new JSONArray();
        try {
            for (Item i : items) a.put(new JSONObject().put("id", i.id).put("text", i.text));
        } catch (JSONException e) {
            throw new IllegalStateException(e);
        }
        SharedPreferences.Editor e = prefs(c).edit().putString("items", a.toString());
        if (last == null) e.remove("lastText").remove("lastAt");
        else e.putString("lastText", last.text).putInt("lastAt", lastAt);
        e.commit();
        TodoWidget.refresh(c);
    }

    private static long newId(Context c) {
        long id = prefs(c).getLong("nextId", 1);
        prefs(c).edit().putLong("nextId", id + 1).commit();
        return id;
    }

    static synchronized boolean add(Context c, String raw) {
        String text = raw.trim().replaceAll("\\s+", " ");
        if (text.isEmpty()) return false;
        List<Item> items = all(c);
        items.add(new Item(newId(c), text));
        save(c, items, null, 0);
        return true;
    }

    static synchronized void done(Context c, long id) {
        List<Item> items = all(c);
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).id == id) {
                Item gone = items.remove(i);
                save(c, items, gone, i);
                return;
            }
        }
    }

    static String lastDone(Context c) { return prefs(c).getString("lastText", null); }

    static synchronized void undo(Context c) {
        String text = lastDone(c);
        if (text == null) return;
        List<Item> items = all(c);
        items.add(Math.min(prefs(c).getInt("lastAt", 0), items.size()), new Item(newId(c), text));
        save(c, items, null, 0);
    }
}
