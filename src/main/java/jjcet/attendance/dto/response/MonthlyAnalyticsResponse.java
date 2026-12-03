/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 */
package jjcet.attendance.dto.response;

import lombok.Generated;

public class MonthlyAnalyticsResponse {
    private double averageAttendancePercentage;
    private long presentCount;
    private long absentCount;
    private long leaveCount;

    @Generated
    public static MonthlyAnalyticsResponseBuilder builder() {
        return new MonthlyAnalyticsResponseBuilder();
    }

    @Generated
    public double getAverageAttendancePercentage() {
        return this.averageAttendancePercentage;
    }

    @Generated
    public long getPresentCount() {
        return this.presentCount;
    }

    @Generated
    public long getAbsentCount() {
        return this.absentCount;
    }

    @Generated
    public long getLeaveCount() {
        return this.leaveCount;
    }

    @Generated
    public void setAverageAttendancePercentage(double averageAttendancePercentage) {
        this.averageAttendancePercentage = averageAttendancePercentage;
    }

    @Generated
    public void setPresentCount(long presentCount) {
        this.presentCount = presentCount;
    }

    @Generated
    public void setAbsentCount(long absentCount) {
        this.absentCount = absentCount;
    }

    @Generated
    public void setLeaveCount(long leaveCount) {
        this.leaveCount = leaveCount;
    }

    @Generated
    public MonthlyAnalyticsResponse() {
    }

    @Generated
    public MonthlyAnalyticsResponse(double averageAttendancePercentage, long presentCount, long absentCount, long leaveCount) {
        this.averageAttendancePercentage = averageAttendancePercentage;
        this.presentCount = presentCount;
        this.absentCount = absentCount;
        this.leaveCount = leaveCount;
    }

    @Generated
    public static class MonthlyAnalyticsResponseBuilder {
        @Generated
        private double averageAttendancePercentage;
        @Generated
        private long presentCount;
        @Generated
        private long absentCount;
        @Generated
        private long leaveCount;

        @Generated
        MonthlyAnalyticsResponseBuilder() {
        }

        @Generated
        public MonthlyAnalyticsResponseBuilder averageAttendancePercentage(double averageAttendancePercentage) {
            this.averageAttendancePercentage = averageAttendancePercentage;
            return this;
        }

        @Generated
        public MonthlyAnalyticsResponseBuilder presentCount(long presentCount) {
            this.presentCount = presentCount;
            return this;
        }

        @Generated
        public MonthlyAnalyticsResponseBuilder absentCount(long absentCount) {
            this.absentCount = absentCount;
            return this;
        }

        @Generated
        public MonthlyAnalyticsResponseBuilder leaveCount(long leaveCount) {
            this.leaveCount = leaveCount;
            return this;
        }

        @Generated
        public MonthlyAnalyticsResponse build() {
            return new MonthlyAnalyticsResponse(this.averageAttendancePercentage, this.presentCount, this.absentCount, this.leaveCount);
        }

        @Generated
        public String toString() {
            return "MonthlyAnalyticsResponse.MonthlyAnalyticsResponseBuilder(averageAttendancePercentage=" + this.averageAttendancePercentage + ", presentCount=" + this.presentCount + ", absentCount=" + this.absentCount + ", leaveCount=" + this.leaveCount + ")";
        }
    }
}
