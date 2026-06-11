package com.smartbuspass.app.model;

/**
 * Model class for a local notification item shown in the notifications feed.
 */
public class NotificationItem {

    public static final String TYPE_EXPIRY    = "expiry";
    public static final String TYPE_PURCHASE  = "purchase";
    public static final String TYPE_GENERAL   = "general";

    private String notifId;
    private String title;
    private String message;
    private String type;
    private long   timestamp;
    private boolean read;

    public NotificationItem() {}

    public NotificationItem(String notifId, String title, String message,
                            String type, long timestamp) {
        this.notifId   = notifId;
        this.title     = title;
        this.message   = message;
        this.type      = type;
        this.timestamp = timestamp;
        this.read      = false;
    }

    // ── Getters & Setters ──────────────────────────────────────────────────

    public String getNotifId()       { return notifId; }
    public void   setNotifId(String v){ this.notifId = v; }

    public String getTitle()       { return title; }
    public void   setTitle(String v){ this.title = v; }

    public String getMessage()       { return message; }
    public void   setMessage(String v){ this.message = v; }

    public String getType()       { return type; }
    public void   setType(String v){ this.type = v; }

    public long  getTimestamp()    { return timestamp; }
    public void  setTimestamp(long v){ this.timestamp = v; }

    public boolean isRead()       { return read; }
    public void    setRead(boolean v){ this.read = v; }
}
