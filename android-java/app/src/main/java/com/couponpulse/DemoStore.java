package com.couponpulse;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.time.LocalDate;

public final class DemoStore {
    private static final String PREFS = "couponpulse_demo";
    private static final String KEY = "coupons";

    private DemoStore() {
    }

    public static JSONArray coupons(Context context) {
        SharedPreferences preferences = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        String saved = preferences.getString(KEY, null);
        if (saved != null) {
            try {
                return new JSONArray(saved);
            } catch (JSONException ignored) {
            }
        }
        JSONArray demo = new JSONArray();
        add(demo, 1, "Summer Fashion Sale", "StyleHub", "FASH20", "Fashion",
                20, 50, "2027-02-15", "20% off fashion favorites", "Valid on selected items");
        add(demo, 2, "Laptop Discount", "TechMart", "TECH500", "Electronics",
                500, 5000, "2027-01-15", "Save on laptops", "Limited period");
        add(demo, 3, "Food Festival", "TastyBites", "FOOD10", "Food",
                10, 25, "2027-02-05", "10% off meals", "Dine-in only");
        add(demo, 4, "Beauty Essentials", "GlowStore", "GLOW15", "Beauty",
                15, 40, "2027-03-20", "Beauty and skincare discount", "Selected products");
        add(demo, 5, "Travel Escape", "TripGo", "TRAVEL100", "Travel",
                100, 500, "2026-12-30", "Travel booking savings", "Terms apply");
        preferences.edit().putString(KEY, demo.toString()).apply();
        return demo;
    }

    public static JSONArray filtered(Context context, String search, String brand, String category) {
        JSONArray source = coupons(context);
        JSONArray result = new JSONArray();
        String searchValue = search.toLowerCase();
        String brandValue = brand.toLowerCase();
        String categoryValue = category.toLowerCase();
        for (int i = 0; i < source.length(); i++) {
            try {
                JSONObject coupon = source.getJSONObject(i);
                boolean matches = coupon.optString("title").toLowerCase().contains(searchValue)
                        && coupon.optString("brand").toLowerCase().contains(brandValue)
                        && coupon.optString("category").toLowerCase().contains(categoryValue);
                if (matches) result.put(coupon);
            } catch (JSONException ignored) {
            }
        }
        return result;
    }

    public static JSONObject get(Context context, int id) {
        JSONArray source = coupons(context);
        for (int i = 0; i < source.length(); i++) {
            try {
                JSONObject coupon = source.getJSONObject(i);
                if (coupon.optInt("id") == id) return coupon;
            } catch (JSONException ignored) {
            }
        }
        return null;
    }

    public static void save(Context context, JSONObject coupon) {
        JSONArray source = coupons(context);
        int id = coupon.optInt("id", 0);
        try {
            if (id == 0) {
                int next = 1;
                for (int i = 0; i < source.length(); i++) {
                    next = Math.max(next, source.getJSONObject(i).optInt("id") + 1);
                }
                coupon.put("id", next);
                coupon.put("favorite", false);
                coupon.put("used", false);
                source.put(coupon);
            } else {
                for (int i = 0; i < source.length(); i++) {
                    if (source.getJSONObject(i).optInt("id") == id) {
                        source.put(i, coupon);
                        break;
                    }
                }
            }
            persist(context, source);
        } catch (JSONException ignored) {
        }
    }

    public static void delete(Context context, int id) {
        JSONArray source = coupons(context);
        JSONArray updated = new JSONArray();
        for (int i = 0; i < source.length(); i++) {
            try {
                if (source.getJSONObject(i).optInt("id") != id) updated.put(source.getJSONObject(i));
            } catch (JSONException ignored) {
            }
        }
        persist(context, updated);
    }

    public static void favorite(Context context, int id, boolean favorite) {
        JSONObject coupon = get(context, id);
        if (coupon != null) {
            try {
                coupon.put("favorite", favorite);
                save(context, coupon);
            } catch (JSONException ignored) {
            }
        }
    }

    public static void markUsed(Context context, int id) {
        JSONObject coupon = get(context, id);
        if (coupon != null) {
            try {
                coupon.put("used", true);
                save(context, coupon);
            } catch (JSONException ignored) {
            }
        }
    }

    public static JSONObject statistics(Context context) {
        JSONArray source = coupons(context);
        JSONObject result = new JSONObject();
        int active = 0;
        int expiring = 0;
        int expired = 0;
        LocalDate today = LocalDate.now();
        try {
            for (int i = 0; i < source.length(); i++) {
                JSONObject coupon = source.getJSONObject(i);
                LocalDate expiry = LocalDate.parse(coupon.optString("expiry_date"));
                if (expiry.isBefore(today)) expired++;
                else if (expiry.isBefore(today.plusDays(30))) expiring++;
                else active++;
            }
            result.put("total", source.length());
            result.put("active", active);
            result.put("expiring_soon", expiring);
            result.put("expired", expired);
        } catch (Exception ignored) {
        }
        return result;
    }

    private static void persist(Context context, JSONArray coupons) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit().putString(KEY, coupons.toString()).apply();
    }

    private static void add(JSONArray list, int id, String title, String brand, String code,
                            String category, double discount, double minimum,
                            String expiry, String description, String terms) {
        try {
            JSONObject coupon = new JSONObject();
            coupon.put("id", id);
            coupon.put("title", title);
            coupon.put("brand", brand);
            coupon.put("code", code);
            coupon.put("category", category);
            coupon.put("discount", discount);
            coupon.put("minimum_purchase", minimum);
            coupon.put("expiry_date", expiry);
            coupon.put("description", description);
            coupon.put("terms", terms);
            coupon.put("favorite", false);
            coupon.put("used", false);
            list.put(coupon);
        } catch (JSONException ignored) {
        }
    }
}
