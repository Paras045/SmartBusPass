package com.smartbuspass.app.model;

import com.google.firebase.Timestamp;
import com.google.firebase.firestore.DocumentId;

/**
 * Model class for a Bus Pass document stored in Firestore.
 * All fields must have a no-arg constructor for Firestore deserialization.
 */
public class BusPass {

    public static final String TYPE_MONTHLY = "Monthly";
    public static final String TYPE_WEEKLY  = "Weekly";
    public static final String TYPE_DAILY   = "Daily";

    public static final String STATUS_ACTIVE  = "active";
    public static final String STATUS_EXPIRED = "expired";
    public static final String STATUS_PENDING = "pending";

    @DocumentId
    private String passId;
    private String userId;
    private String holderName;
    private String routeId;
    private String routeName;
    private String passType;          // Monthly / Weekly / Daily
    private String status;            // active / expired / pending
    private Timestamp validFrom;
    private Timestamp validTo;
    private double amount;
    private Timestamp purchasedAt;

    /** Required empty constructor for Firestore */
    public BusPass() {}

    public BusPass(String userId, String holderName, String routeId, String routeName,
                   String passType, Timestamp validFrom, Timestamp validTo, double amount) {
        this.userId      = userId;
        this.holderName  = holderName;
        this.routeId     = routeId;
        this.routeName   = routeName;
        this.passType    = passType;
        this.status      = STATUS_PENDING;
        this.validFrom   = validFrom;
        this.validTo     = validTo;
        this.amount      = amount;
        this.purchasedAt = Timestamp.now();
    }

    // ── Getters & Setters ──────────────────────────────────────────────────

    public String getPassId()        { return passId; }
    public void   setPassId(String v){ this.passId = v; }

    public String getUserId()        { return userId; }
    public void   setUserId(String v){ this.userId = v; }

    public String getHolderName()           { return holderName; }
    public void   setHolderName(String v)   { this.holderName = v; }

    public String getRouteId()       { return routeId; }
    public void   setRouteId(String v){ this.routeId = v; }

    public String getRouteName()          { return routeName; }
    public void   setRouteName(String v)  { this.routeName = v; }

    public String getPassType()      { return passType; }
    public void   setPassType(String v){ this.passType = v; }

    public String getStatus()        { return status; }
    public void   setStatus(String v){ this.status = v; }

    public Timestamp getValidFrom()         { return validFrom; }
    public void      setValidFrom(Timestamp v){ this.validFrom = v; }

    public Timestamp getValidTo()           { return validTo; }
    public void      setValidTo(Timestamp v){ this.validTo = v; }

    public double getAmount()        { return amount; }
    public void   setAmount(double v){ this.amount = v; }

    public Timestamp getPurchasedAt()         { return purchasedAt; }
    public void      setPurchasedAt(Timestamp v){ this.purchasedAt = v; }

    /** Returns true if this pass is currently active and not expired */
    public boolean isActive() {
        if (!STATUS_ACTIVE.equals(status)) return false;
        if (validTo == null) return false;
        return validTo.toDate().after(new java.util.Date());
    }
}
