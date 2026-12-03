/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 */
package jjcet.attendance.dto.response;

import lombok.Generated;

public class AdminAnalyticsResponse {
    private long totalStudents;
    private long totalTeachers;
    private long totalDepartments;
    private long totalBatches;
    private long totalEveningEnabled;
    private long totalEveningDisabled;
    private long todayPresent;
    private long todayAbsent;
    private long todayLeave;
    private double todayAttendancePercentage;
    private double weeklyAttendancePercentage;
    private double totalPresentPct;
    private double totalAbsentPct;
    private double monthlyAttendancePercentage;
    private long totalPresent;
    private long totalAbsent;
    private long totalLeave;

    @Generated
    public static AdminAnalyticsResponseBuilder builder() {
        return new AdminAnalyticsResponseBuilder();
    }

    @Generated
    public long getTotalStudents() {
        return this.totalStudents;
    }

    @Generated
    public long getTotalTeachers() {
        return this.totalTeachers;
    }

    @Generated
    public long getTotalDepartments() {
        return this.totalDepartments;
    }

    @Generated
    public long getTotalBatches() {
        return this.totalBatches;
    }

    @Generated
    public long getTotalEveningEnabled() {
        return this.totalEveningEnabled;
    }

    @Generated
    public long getTotalEveningDisabled() {
        return this.totalEveningDisabled;
    }

    @Generated
    public long getTodayPresent() {
        return this.todayPresent;
    }

    @Generated
    public long getTodayAbsent() {
        return this.todayAbsent;
    }

    @Generated
    public long getTodayLeave() {
        return this.todayLeave;
    }

    @Generated
    public double getTodayAttendancePercentage() {
        return this.todayAttendancePercentage;
    }

    @Generated
    public double getWeeklyAttendancePercentage() {
        return this.weeklyAttendancePercentage;
    }

    @Generated
    public double getTotalPresentPct() {
        return this.totalPresentPct;
    }

    @Generated
    public double getTotalAbsentPct() {
        return this.totalAbsentPct;
    }

    @Generated
    public double getMonthlyAttendancePercentage() {
        return this.monthlyAttendancePercentage;
    }

    @Generated
    public long getTotalPresent() {
        return this.totalPresent;
    }

    @Generated
    public long getTotalAbsent() {
        return this.totalAbsent;
    }

    @Generated
    public long getTotalLeave() {
        return this.totalLeave;
    }

    @Generated
    public void setTotalStudents(long totalStudents) {
        this.totalStudents = totalStudents;
    }

    @Generated
    public void setTotalTeachers(long totalTeachers) {
        this.totalTeachers = totalTeachers;
    }

    @Generated
    public void setTotalDepartments(long totalDepartments) {
        this.totalDepartments = totalDepartments;
    }

    @Generated
    public void setTotalBatches(long totalBatches) {
        this.totalBatches = totalBatches;
    }

    @Generated
    public void setTotalEveningEnabled(long totalEveningEnabled) {
        this.totalEveningEnabled = totalEveningEnabled;
    }

    @Generated
    public void setTotalEveningDisabled(long totalEveningDisabled) {
        this.totalEveningDisabled = totalEveningDisabled;
    }

    @Generated
    public void setTodayPresent(long todayPresent) {
        this.todayPresent = todayPresent;
    }

    @Generated
    public void setTodayAbsent(long todayAbsent) {
        this.todayAbsent = todayAbsent;
    }

    @Generated
    public void setTodayLeave(long todayLeave) {
        this.todayLeave = todayLeave;
    }

    @Generated
    public void setTodayAttendancePercentage(double todayAttendancePercentage) {
        this.todayAttendancePercentage = todayAttendancePercentage;
    }

    @Generated
    public void setWeeklyAttendancePercentage(double weeklyAttendancePercentage) {
        this.weeklyAttendancePercentage = weeklyAttendancePercentage;
    }

    @Generated
    public void setTotalPresentPct(double totalPresentPct) {
        this.totalPresentPct = totalPresentPct;
    }

    @Generated
    public void setTotalAbsentPct(double totalAbsentPct) {
        this.totalAbsentPct = totalAbsentPct;
    }

    @Generated
    public void setMonthlyAttendancePercentage(double monthlyAttendancePercentage) {
        this.monthlyAttendancePercentage = monthlyAttendancePercentage;
    }

    @Generated
    public void setTotalPresent(long totalPresent) {
        this.totalPresent = totalPresent;
    }

    @Generated
    public void setTotalAbsent(long totalAbsent) {
        this.totalAbsent = totalAbsent;
    }

    @Generated
    public void setTotalLeave(long totalLeave) {
        this.totalLeave = totalLeave;
    }

    @Generated
    public AdminAnalyticsResponse() {
    }

    @Generated
    public AdminAnalyticsResponse(long totalStudents, long totalTeachers, long totalDepartments, long totalBatches, long totalEveningEnabled, long totalEveningDisabled, long todayPresent, long todayAbsent, long todayLeave, double todayAttendancePercentage, double weeklyAttendancePercentage, double totalPresentPct, double totalAbsentPct, double monthlyAttendancePercentage, long totalPresent, long totalAbsent, long totalLeave) {
        this.totalStudents = totalStudents;
        this.totalTeachers = totalTeachers;
        this.totalDepartments = totalDepartments;
        this.totalBatches = totalBatches;
        this.totalEveningEnabled = totalEveningEnabled;
        this.totalEveningDisabled = totalEveningDisabled;
        this.todayPresent = todayPresent;
        this.todayAbsent = todayAbsent;
        this.todayLeave = todayLeave;
        this.todayAttendancePercentage = todayAttendancePercentage;
        this.weeklyAttendancePercentage = weeklyAttendancePercentage;
        this.totalPresentPct = totalPresentPct;
        this.totalAbsentPct = totalAbsentPct;
        this.monthlyAttendancePercentage = monthlyAttendancePercentage;
        this.totalPresent = totalPresent;
        this.totalAbsent = totalAbsent;
        this.totalLeave = totalLeave;
    }

    @Generated
    public static class AdminAnalyticsResponseBuilder {
        @Generated
        private long totalStudents;
        @Generated
        private long totalTeachers;
        @Generated
        private long totalDepartments;
        @Generated
        private long totalBatches;
        @Generated
        private long totalEveningEnabled;
        @Generated
        private long totalEveningDisabled;
        @Generated
        private long todayPresent;
        @Generated
        private long todayAbsent;
        @Generated
        private long todayLeave;
        @Generated
        private double todayAttendancePercentage;
        @Generated
        private double weeklyAttendancePercentage;
        @Generated
        private double totalPresentPct;
        @Generated
        private double totalAbsentPct;
        @Generated
        private double monthlyAttendancePercentage;
        @Generated
        private long totalPresent;
        @Generated
        private long totalAbsent;
        @Generated
        private long totalLeave;

        @Generated
        AdminAnalyticsResponseBuilder() {
        }

        @Generated
        public AdminAnalyticsResponseBuilder totalStudents(long totalStudents) {
            this.totalStudents = totalStudents;
            return this;
        }

        @Generated
        public AdminAnalyticsResponseBuilder totalTeachers(long totalTeachers) {
            this.totalTeachers = totalTeachers;
            return this;
        }

        @Generated
        public AdminAnalyticsResponseBuilder totalDepartments(long totalDepartments) {
            this.totalDepartments = totalDepartments;
            return this;
        }

        @Generated
        public AdminAnalyticsResponseBuilder totalBatches(long totalBatches) {
            this.totalBatches = totalBatches;
            return this;
        }

        @Generated
        public AdminAnalyticsResponseBuilder totalEveningEnabled(long totalEveningEnabled) {
            this.totalEveningEnabled = totalEveningEnabled;
            return this;
        }

        @Generated
        public AdminAnalyticsResponseBuilder totalEveningDisabled(long totalEveningDisabled) {
            this.totalEveningDisabled = totalEveningDisabled;
            return this;
        }

        @Generated
        public AdminAnalyticsResponseBuilder todayPresent(long todayPresent) {
            this.todayPresent = todayPresent;
            return this;
        }

        @Generated
        public AdminAnalyticsResponseBuilder todayAbsent(long todayAbsent) {
            this.todayAbsent = todayAbsent;
            return this;
        }

        @Generated
        public AdminAnalyticsResponseBuilder todayLeave(long todayLeave) {
            this.todayLeave = todayLeave;
            return this;
        }

        @Generated
        public AdminAnalyticsResponseBuilder todayAttendancePercentage(double todayAttendancePercentage) {
            this.todayAttendancePercentage = todayAttendancePercentage;
            return this;
        }

        @Generated
        public AdminAnalyticsResponseBuilder weeklyAttendancePercentage(double weeklyAttendancePercentage) {
            this.weeklyAttendancePercentage = weeklyAttendancePercentage;
            return this;
        }

        @Generated
        public AdminAnalyticsResponseBuilder totalPresentPct(double totalPresentPct) {
            this.totalPresentPct = totalPresentPct;
            return this;
        }

        @Generated
        public AdminAnalyticsResponseBuilder totalAbsentPct(double totalAbsentPct) {
            this.totalAbsentPct = totalAbsentPct;
            return this;
        }

        @Generated
        public AdminAnalyticsResponseBuilder monthlyAttendancePercentage(double monthlyAttendancePercentage) {
            this.monthlyAttendancePercentage = monthlyAttendancePercentage;
            return this;
        }

        @Generated
        public AdminAnalyticsResponseBuilder totalPresent(long totalPresent) {
            this.totalPresent = totalPresent;
            return this;
        }

        @Generated
        public AdminAnalyticsResponseBuilder totalAbsent(long totalAbsent) {
            this.totalAbsent = totalAbsent;
            return this;
        }

        @Generated
        public AdminAnalyticsResponseBuilder totalLeave(long totalLeave) {
            this.totalLeave = totalLeave;
            return this;
        }

        @Generated
        public AdminAnalyticsResponse build() {
            return new AdminAnalyticsResponse(this.totalStudents, this.totalTeachers, this.totalDepartments, this.totalBatches, this.totalEveningEnabled, this.totalEveningDisabled, this.todayPresent, this.todayAbsent, this.todayLeave, this.todayAttendancePercentage, this.weeklyAttendancePercentage, this.totalPresentPct, this.totalAbsentPct, this.monthlyAttendancePercentage, this.totalPresent, this.totalAbsent, this.totalLeave);
        }

        @Generated
        public String toString() {
            return "AdminAnalyticsResponse.AdminAnalyticsResponseBuilder(totalStudents=" + this.totalStudents + ", totalTeachers=" + this.totalTeachers + ", totalDepartments=" + this.totalDepartments + ", totalBatches=" + this.totalBatches + ", totalEveningEnabled=" + this.totalEveningEnabled + ", totalEveningDisabled=" + this.totalEveningDisabled + ", todayPresent=" + this.todayPresent + ", todayAbsent=" + this.todayAbsent + ", todayLeave=" + this.todayLeave + ", todayAttendancePercentage=" + this.todayAttendancePercentage + ", weeklyAttendancePercentage=" + this.weeklyAttendancePercentage + ", totalPresentPct=" + this.totalPresentPct + ", totalAbsentPct=" + this.totalAbsentPct + ", monthlyAttendancePercentage=" + this.monthlyAttendancePercentage + ", totalPresent=" + this.totalPresent + ", totalAbsent=" + this.totalAbsent + ", totalLeave=" + this.totalLeave + ")";
        }
    }
}
