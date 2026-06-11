package com.smartbuspass.app.model;

import com.google.firebase.Timestamp;
import com.google.firebase.firestore.DocumentId;

/**
 * Model class for a User document stored in Firestore.
 * role = "student" (default) | "conductor"
 */
public class User {

    public static final String ROLE_STUDENT   = "student";
    public static final String ROLE_CONDUCTOR = "conductor";

    @DocumentId
    private String uid;
    private String fullName;
    private String email;
    private String phone;
    private String photoUrl;
    private String role;          // "student" or "conductor"
    private Timestamp createdAt;
    private int totalPasses;
    private int activePasses;
    private String fcmToken;

    /** Required empty constructor for Firestore */
    public User() {}

    public User(String uid, String fullName, String email) {
        this.uid          = uid;
        this.fullName     = fullName;
        this.email        = email;
        this.role         = ROLE_STUDENT;
        this.createdAt    = Timestamp.now();
        this.totalPasses  = 0;
        this.activePasses = 0;
    }

    // ── Getters & Setters ──────────────────────────────────────────────────

    public String getUid()        { return uid; }
    public void   setUid(String v){ this.uid = v; }

    public String getFullName()        { return fullName; }
    public void   setFullName(String v){ this.fullName = v; }

    public String getEmail()        { return email; }
    public void   setEmail(String v){ this.email = v; }

    public String getPhone()        { return phone; }
    public void   setPhone(String v){ this.phone = v; }

    public String getPhotoUrl()        { return photoUrl; }
    public void   setPhotoUrl(String v){ this.photoUrl = v; }

    public String  getRole()         { return role != null ? role : ROLE_STUDENT; }
    public void    setRole(String v)  { this.role = v; }
    public boolean isConductor()     { return ROLE_CONDUCTOR.equals(getRole()); }

    public Timestamp getCreatedAt()           { return createdAt; }
    public void      setCreatedAt(Timestamp v){ this.createdAt = v; }

    public int  getTotalPasses()     { return totalPasses; }
    public void setTotalPasses(int v){ this.totalPasses = v; }

    public int  getActivePasses()     { return activePasses; }
    public void setActivePasses(int v){ this.activePasses = v; }

    public String getFcmToken()       { return fcmToken; }
    public void   setFcmToken(String v){ this.fcmToken = v; }
}
