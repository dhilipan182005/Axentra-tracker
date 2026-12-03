/*
 * Decompiled with CFR 0.152.
 */
package jjcet.attendance.entity;

public enum Session {
    FN("Forenoon"),
    AN("Afternoon"),
    EV("Evening");

    private final String description;

    private Session(String description) {
        this.description = description;
    }

    public String getDescription() {
        return this.description;
    }
}
