package com.smartbuspass.app.utils;

/**
 * Application-wide constants — routes, prices, Firestore keys.
 */
public final class Constants {

    private Constants() {}

    // ── Firestore Collections ──────────────────────────────────────────────
    public static final String COLLECTION_USERS  = "users";
    public static final String COLLECTION_PASSES = "passes";
    public static final String COLLECTION_ROUTES = "routes";

    // ── SharedPreferences Keys ─────────────────────────────────────────────
    public static final String PREF_FILE           = "smartbuspass_prefs";
    public static final String KEY_ONBOARDING_DONE = "onboarding_done";
    public static final String KEY_DARK_MODE        = "dark_mode";
    public static final String KEY_PUSH_NOTIF       = "push_notifications";
    public static final String KEY_EXPIRY_REMINDER  = "expiry_reminder";
    public static final String KEY_USER_ID          = "user_id";

    // ── Intent Extras ──────────────────────────────────────────────────────
    public static final String EXTRA_PASS_ID  = "extra_pass_id";
    public static final String EXTRA_ROUTE_ID = "extra_route_id";

    // ── Student Pass Prices (₹) ────────────────────────────────────────────
    public static final double PRICE_MONTHLY = 650.0;
    public static final double PRICE_WEEKLY  = 200.0;
    public static final double PRICE_DAILY   = 40.0;

    // ── Pass Types ─────────────────────────────────────────────────────────
    public static final String[] PASS_TYPES = {"Monthly", "Weekly", "Daily"};

    // ── FCM ────────────────────────────────────────────────────────────────
    public static final String FCM_KEY_TITLE   = "title";
    public static final String FCM_KEY_BODY    = "body";
    public static final String FCM_KEY_TYPE    = "type";
    public static final String FCM_TYPE_EXPIRY = "expiry";

    // ══════════════════════════════════════════════════════════════════════
    //  JCEP Kille Machindragad — Official College Bus Routes
    // ══════════════════════════════════════════════════════════════════════

    /** Dropdown display names — index matches all ROUTE_* arrays below. */
    public static final String[] SAMPLE_ROUTES = {
        "Route 1 — Karad → JCEP  (North-West, ~37 km)",
        "Route 2 — Islampur → JCEP  (South-West, ~40 km)",
        "Route 3 — Vita → JCEP  (North-East, ~47 km)",
        "Route 4 — Tasgaon → JCEP  (South-East, ~42 km)"
    };

    /** Short origin → destination label for each route. */
    public static final String[] ROUTE_ORIGINS = {
        "Karad City (ST Stand / Kolhapur Naka)",
        "Islampur City (ST Stand / Main Chowk)",
        "Vita City (Main Bus Stand)",
        "Tasgaon (ST Stand)"
    };

    /** Corridor / direction name. */
    public static final String[] ROUTE_DIRECTIONS = {
        "North-West Corridor — Karad Highway",
        "South-West — Islampur–Sangli Core",
        "North-East — Vita–Kadegaon Belt",
        "South-East Belt — Tasgaon–Palus"
    };

    /** Approximate one-way distances. */
    public static final String[] ROUTE_DISTANCES = {
        "~35–40 km",
        "~30–45 km",
        "~45–50 km",
        "~40–45 km"
    };

    /**
     * All stops for each route (in order).
     * Last stop is always JCEP Campus.
     * Index matches SAMPLE_ROUTES.
     */
    public static final String[][] ROUTE_STOPS = {

        // Route 1 — Karad → JCEP (North-West)
        {
            "Karad City (ST Stand / Kolhapur Naka)",
            "Malkapur",
            "Ogalewadi / Karad Rly Station",
            "Saidapur",
            "Umbraj (optional ext.)",
            "Rethare Budruk",
            "JCEP Campus (Kille Machindragad)"
        },

        // Route 2 — Islampur → JCEP (South-West)
        {
            "Islampur City (ST Stand / Main Chowk)",
            "Peth Naka",
            "Borgaon",
            "Bahe / Bahe Borgaon",
            "Shenoli",
            "JCEP Campus (Kille Machindragad)"
        },

        // Route 3 — Vita → JCEP (North-East)
        {
            "Vita City (Main Bus Stand)",
            "Khanapur",
            "Kadegaon",
            "Wangi",
            "Shivnagar (Near Krishna Factory)",
            "JCEP Campus (Kille Machindragad)"
        },

        // Route 4 — Tasgaon → JCEP (South-East)
        {
            "Tasgaon (ST Stand)",
            "Bhilawadi",
            "Palus",
            "Kundal",
            "Kirloskarwadi",
            "JCEP Campus (Kille Machindragad)"
        }
    };
}
