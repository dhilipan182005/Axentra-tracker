/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 */
package jjcet.attendance.dto.response;

import java.util.List;
import jjcet.attendance.dto.response.AttendanceResponse;
import jjcet.attendance.dto.response.SessionAnalyticsResponse;
import lombok.Generated;

public class StudentDashboardDetails {
    private double currentPercentage;
    private double requiredPercentage;
    private double shortagePercentage;
    private long presentCount;
    private long absentCount;
    private long leaveCount;
    private long totalCount;
    private List<SessionAnalyticsResponse> sessionBreakdown;
    private List<AttendanceResponse> history;

    @Generated
    public static StudentDashboardDetailsBuilder builder() {
        return new StudentDashboardDetailsBuilder();
    }

    @Generated
    public double getCurrentPercentage() {
        return this.currentPercentage;
    }

    @Generated
    public double getRequiredPercentage() {
        return this.requiredPercentage;
    }

    @Generated
    public double getShortagePercentage() {
        return this.shortagePercentage;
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
    public long getTotalCount() {
        return this.totalCount;
    }

    @Generated
    public List<SessionAnalyticsResponse> getSessionBreakdown() {
        return this.sessionBreakdown;
    }

    @Generated
    public List<AttendanceResponse> getHistory() {
        return this.history;
    }

    @Generated
    public void setCurrentPercentage(double currentPercentage) {
        this.currentPercentage = currentPercentage;
    }

    @Generated
    public void setRequiredPercentage(double requiredPercentage) {
        this.requiredPercentage = requiredPercentage;
    }

    @Generated
    public void setShortagePercentage(double shortagePercentage) {
        this.shortagePercentage = shortagePercentage;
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
    public void setTotalCount(long totalCount) {
        this.totalCount = totalCount;
    }

    @Generated
    public void setSessionBreakdown(List<SessionAnalyticsResponse> sessionBreakdown) {
        this.sessionBreakdown = sessionBreakdown;
    }

    @Generated
    public void setHistory(List<AttendanceResponse> history) {
        this.history = history;
    }

    @Generated
    public StudentDashboardDetails() {
    }

    @Generated
    public StudentDashboardDetails(double currentPercentage, double requiredPercentage, double shortagePercentage, long presentCount, long absentCount, long leaveCount, long totalCount, List<SessionAnalyticsResponse> sessionBreakdown, List<AttendanceResponse> history) {
        this.currentPercentage = currentPercentage;
        this.requiredPercentage = requiredPercentage;
        this.shortagePercentage = shortagePercentage;
        this.presentCount = presentCount;
        this.absentCount = absentCount;
        this.leaveCount = leaveCount;
        this.totalCount = totalCount;
        this.sessionBreakdown = sessionBreakdown;
        this.history = history;
    }

    @Generated
    public static class StudentDashboardDetailsBuilder {
        @Generated
        private double currentPercentage;
        @Generated
        private double requiredPercentage;
        @Generated
        private double shortagePercentage;
        @Generated
        private long presentCount;
        @Generated
        private long absentCount;
        @Generated
        private long leaveCount;
        @Generated
        private long totalCount;
        @Generated
        private List<SessionAnalyticsResponse> sessionBreakdown;
        @Generated
        private List<AttendanceResponse> history;

        @Generated
        StudentDashboardDetailsBuilder() {
        }

        @Generated
        public StudentDashboardDetailsBuilder currentPercentage(double currentPercentage) {
            this.currentPercentage = currentPercentage;
            return this;
        }

        @Generated
        public StudentDashboardDetailsBuilder requiredPercentage(double requiredPercentage) {
            this.requiredPercentage = requiredPercentage;
            return this;
        }

        @Generated
        public StudentDashboardDetailsBuilder shortagePercentage(double shortagePercentage) {
            this.shortagePercentage = shortagePercentage;
            return this;
        }

        @Generated
        public StudentDashboardDetailsBuilder presentCount(long presentCount) {
            this.presentCount = presentCount;
            return this;
        }

        @Generated
        public StudentDashboardDetailsBuilder absentCount(long absentCount) {
            this.absentCount = absentCount;
            return this;
        }

        @Generated
        public StudentDashboardDetailsBuilder leaveCount(long leaveCount) {
            this.leaveCount = leaveCount;
            return this;
        }

        @Generated
        public StudentDashboardDetailsBuilder totalCount(long totalCount) {
            this.totalCount = totalCount;
            return this;
        }

        @Generated
        public StudentDashboardDetailsBuilder sessionBreakdown(List<SessionAnalyticsResponse> sessionBreakdown) {
            this.sessionBreakdown = sessionBreakdown;
            return this;
        }

        @Generated
        public StudentDashboardDetailsBuilder history(List<AttendanceResponse> history) {
            this.history = history;
            return this;
        }

        @Generated
        public StudentDashboardDetails build() {
            return new StudentDashboardDetails(this.currentPercentage, this.requiredPercentage, this.shortagePercentage, this.presentCount, this.absentCount, this.leaveCount, this.totalCount, this.sessionBreakdown, this.history);
        }

        @Generated
        public String toString() {
            return "StudentDashboardDetails.StudentDashboardDetailsBuilder(currentPercentage=" + this.currentPercentage + ", requiredPercentage=" + this.requiredPercentage + ", shortagePercentage=" + this.shortagePercentage + ", presentCount=" + this.presentCount + ", absentCount=" + this.absentCount + ", leaveCount=" + this.leaveCount + ", totalCount=" + this.totalCount + ", sessionBreakdown=" + String.valueOf(this.sessionBreakdown) + ", history=" + String.valueOf(this.history) + ")";
        }
    }
}
