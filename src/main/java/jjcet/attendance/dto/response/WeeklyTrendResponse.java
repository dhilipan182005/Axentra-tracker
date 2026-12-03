/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 */
package jjcet.attendance.dto.response;

import java.time.LocalDate;
import lombok.Generated;

public class WeeklyTrendResponse {
    private LocalDate date;
    private String dayOfWeek;
    private long presentCount;
    private long absentCount;
    private long leaveCount;
    private double attendancePercentage;

    @Generated
    public static WeeklyTrendResponseBuilder builder() {
        return new WeeklyTrendResponseBuilder();
    }

    @Generated
    public LocalDate getDate() {
        return this.date;
    }

    @Generated
    public String getDayOfWeek() {
        return this.dayOfWeek;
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
    public double getAttendancePercentage() {
        return this.attendancePercentage;
    }

    @Generated
    public void setDate(LocalDate date) {
        this.date = date;
    }

    @Generated
    public void setDayOfWeek(String dayOfWeek) {
        this.dayOfWeek = dayOfWeek;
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
    public void setAttendancePercentage(double attendancePercentage) {
        this.attendancePercentage = attendancePercentage;
    }

    @Generated
    public WeeklyTrendResponse() {
    }

    @Generated
    public WeeklyTrendResponse(LocalDate date, String dayOfWeek, long presentCount, long absentCount, long leaveCount, double attendancePercentage) {
        this.date = date;
        this.dayOfWeek = dayOfWeek;
        this.presentCount = presentCount;
        this.absentCount = absentCount;
        this.leaveCount = leaveCount;
        this.attendancePercentage = attendancePercentage;
    }

    @Generated
    public static class WeeklyTrendResponseBuilder {
        @Generated
        private LocalDate date;
        @Generated
        private String dayOfWeek;
        @Generated
        private long presentCount;
        @Generated
        private long absentCount;
        @Generated
        private long leaveCount;
        @Generated
        private double attendancePercentage;

        @Generated
        WeeklyTrendResponseBuilder() {
        }

        @Generated
        public WeeklyTrendResponseBuilder date(LocalDate date) {
            this.date = date;
            return this;
        }

        @Generated
        public WeeklyTrendResponseBuilder dayOfWeek(String dayOfWeek) {
            this.dayOfWeek = dayOfWeek;
            return this;
        }

        @Generated
        public WeeklyTrendResponseBuilder presentCount(long presentCount) {
            this.presentCount = presentCount;
            return this;
        }

        @Generated
        public WeeklyTrendResponseBuilder absentCount(long absentCount) {
            this.absentCount = absentCount;
            return this;
        }

        @Generated
        public WeeklyTrendResponseBuilder leaveCount(long leaveCount) {
            this.leaveCount = leaveCount;
            return this;
        }

        @Generated
        public WeeklyTrendResponseBuilder attendancePercentage(double attendancePercentage) {
            this.attendancePercentage = attendancePercentage;
            return this;
        }

        @Generated
        public WeeklyTrendResponse build() {
            return new WeeklyTrendResponse(this.date, this.dayOfWeek, this.presentCount, this.absentCount, this.leaveCount, this.attendancePercentage);
        }

        @Generated
        public String toString() {
            return "WeeklyTrendResponse.WeeklyTrendResponseBuilder(date=" + String.valueOf(this.date) + ", dayOfWeek=" + this.dayOfWeek + ", presentCount=" + this.presentCount + ", absentCount=" + this.absentCount + ", leaveCount=" + this.leaveCount + ", attendancePercentage=" + this.attendancePercentage + ")";
        }
    }
}
