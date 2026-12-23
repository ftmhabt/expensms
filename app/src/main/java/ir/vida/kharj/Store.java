package ir.vida.kharj;

import android.content.Context;
import android.content.SharedPreferences;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

class Store {
    private static SharedPreferences p(Context c) { return c.getSharedPreferences("kharj", Context.MODE_PRIVATE); }

    static JSONArray all(Context c) {
        try { return new JSONArray(p(c).getString("items", "[]")); }
        catch (JSONException e) { return new JSONArray(); }
    }

    static void add(Context c, String title, long amount) {
        try {
            JSONArray a = all(c);
            a.put(new JSONObject().put("t", title).put("a", amount).put("d", System.currentTimeMillis()));
            p(c).edit().putString("items", a.toString()).apply();
        } catch (JSONException e) { throw new RuntimeException(e); }
    }

    static void remove(Context c, int i) {
        JSONArray a = all(c);
        a.remove(i);
        p(c).edit().putString("items", a.toString()).apply();
    }
}
