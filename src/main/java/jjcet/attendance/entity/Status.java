/*
 * Decompiled with CFR 0.152.
 */
package jjcet.attendance.entity;

public enum Status {
    P(true),
    A(false),
    OD(true);

    private final boolean present;

    private Status(boolean present) {
        this.present = present;
    }

    public boolean isPresent() {
        return this == P || this == OD;
    }

    public boolean isAbsent() {
        return this == A;
    }

    public boolean isOnDuty() {
        return this == OD;
    }

    public static Status fromBoolean(boolean present) {
        return present ? P : A;
    }
}
