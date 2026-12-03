/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 */
package jjcet.attendance.dto.response;

import java.math.BigDecimal;
import java.math.RoundingMode;
import lombok.Generated;

public class AttendanceSummary {
    private final long present;
    private final long absent;
    private final long leave;
    private final long total;
    private final double percentage;

    private AttendanceSummary(long present, long absent, long leave) {
        if (present < 0L || absent < 0L || leave < 0L) {
            throw new IllegalArgumentException("Attendance values cannot be negative");
        }
        this.present = present;
        this.absent = absent;
        this.leave = leave;
        this.total = present + absent + leave;
        this.percentage = this.calculatePercentage();
    }

    public static AttendanceSummary of(long present, long absent, long leave) {
        return new AttendanceSummary(present, absent, leave);
    }

    private double calculatePercentage() {
        long effectiveTotal = this.present + this.absent;
        if (effectiveTotal == 0L) {
            return 0.0;
        }
        return BigDecimal.valueOf((double)this.present / (double)effectiveTotal * 100.0).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }

    @Generated
    public long getPresent() {
        return this.present;
    }

    @Generated
    public long getAbsent() {
        return this.absent;
    }

    @Generated
    public long getLeave() {
        return this.leave;
    }

    @Generated
    public long getTotal() {
        return this.total;
    }

    @Generated
    public double getPercentage() {
        return this.percentage;
    }
}
