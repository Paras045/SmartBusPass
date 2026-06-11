package com.smartbuspass.app.model;

import com.google.firebase.firestore.DocumentId;

/**
 * Model class for a Route document stored in Firestore.
 */
public class Route {

    @DocumentId
    private String routeId;
    private String routeName;
    private String origin;
    private String destination;
    private double priceMonthly;
    private double priceWeekly;
    private double priceDaily;
    private boolean active;

    /** Required empty constructor for Firestore */
    public Route() {}

    public Route(String routeId, String routeName, String origin, String destination,
                 double monthly, double weekly, double daily) {
        this.routeId       = routeId;
        this.routeName     = routeName;
        this.origin        = origin;
        this.destination   = destination;
        this.priceMonthly  = monthly;
        this.priceWeekly   = weekly;
        this.priceDaily    = daily;
        this.active        = true;
    }

    /** Returns display name for spinner/dropdown */
    public String getDisplayName() {
        return routeName + " (" + origin + " → " + destination + ")";
    }

    /** Returns price based on pass type string */
    public double getPriceForType(String passType) {
        switch (passType) {
            case BusPass.TYPE_WEEKLY: return priceWeekly;
            case BusPass.TYPE_DAILY:  return priceDaily;
            default:                  return priceMonthly;
        }
    }

    // ── Getters & Setters ──────────────────────────────────────────────────

    public String getRouteId()       { return routeId; }
    public void   setRouteId(String v){ this.routeId = v; }

    public String getRouteName()       { return routeName; }
    public void   setRouteName(String v){ this.routeName = v; }

    public String getOrigin()       { return origin; }
    public void   setOrigin(String v){ this.origin = v; }

    public String getDestination()       { return destination; }
    public void   setDestination(String v){ this.destination = v; }

    public double getPriceMonthly()       { return priceMonthly; }
    public void   setPriceMonthly(double v){ this.priceMonthly = v; }

    public double getPriceWeekly()       { return priceWeekly; }
    public void   setPriceWeekly(double v){ this.priceWeekly = v; }

    public double getPriceDaily()       { return priceDaily; }
    public void   setPriceDaily(double v){ this.priceDaily = v; }

    public boolean isActive()       { return active; }
    public void    setActive(boolean v){ this.active = v; }
}
