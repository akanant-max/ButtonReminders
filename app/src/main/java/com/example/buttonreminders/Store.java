package com.example.buttonreminders;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;

import java.util.ArrayList;
import java.util.List;

/** Saves all buttons as one JSON string in SharedPreferences. */
public class Store {

    private static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences("buttons", Context.MODE_PRIVATE);
    }

    public static List<Item> load(Context c) {
        List<Item> list = new ArrayList<>();
        try {
            JSONArray arr = new JSONArray(prefs(c).getString("items", "[]"));
            for (int i = 0; i < arr.length(); i++) {
                list.add(Item.fromJson(arr.getJSONObject(i)));
            }
        } catch (JSONException ignored) {
        }
        return list;
    }

    private static void save(Context c, List<Item> items) {
        JSONArray arr = new JSONArray();
        for (Item item : items) {
            arr.put(item.toJson());
        }
        prefs(c).edit().putString("items", arr.toString()).apply();
    }

    public static Item get(Context c, int id) {
        for (Item item : load(c)) {
            if (item.id == id) return item;
        }
        return null;
    }

    /** Adds a new item (assigning an id) or replaces the existing one with the same id. */
    public static void put(Context c, Item item) {
        List<Item> items = load(c);
        if (item.id <= 0) {
            item.id = prefs(c).getInt("nextId", 1);
            prefs(c).edit().putInt("nextId", item.id + 1).apply();
            items.add(item);
        } else {
            boolean found = false;
            for (int i = 0; i < items.size(); i++) {
                if (items.get(i).id == item.id) {
                    items.set(i, item);
                    found = true;
                    break;
                }
            }
            if (!found) items.add(item);
        }
        save(c, items);
    }

    public static void remove(Context c, int id) {
        List<Item> items = load(c);
        for (int i = items.size() - 1; i >= 0; i--) {
            if (items.get(i).id == id) items.remove(i);
        }
        save(c, items);
    }
}
