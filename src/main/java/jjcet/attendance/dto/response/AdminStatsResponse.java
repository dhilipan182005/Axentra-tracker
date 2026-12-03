/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 */
package jjcet.attendance.dto.response;

import lombok.Generated;

public class AdminStatsResponse {
    private long totalStudents;
    private long totalTeachers;
    private long totalDepartments;
    private long totalBatches;
    private long totalEveningEnabled;
    private long totalEveningDisabled;

    @Generated
    public static AdminStatsResponseBuilder builder() {
        return new AdminStatsResponseBuilder();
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
    public AdminStatsResponse() {
    }

    @Generated
    public AdminStatsResponse(long totalStudents, long totalTeachers, long totalDepartments, long totalBatches, long totalEveningEnabled, long totalEveningDisabled) {
        this.totalStudents = totalStudents;
        this.totalTeachers = totalTeachers;
        this.totalDepartments = totalDepartments;
        this.totalBatches = totalBatches;
        this.totalEveningEnabled = totalEveningEnabled;
        this.totalEveningDisabled = totalEveningDisabled;
    }

    @Generated
    public static class AdminStatsResponseBuilder {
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
        AdminStatsResponseBuilder() {
        }

        @Generated
        public AdminStatsResponseBuilder totalStudents(long totalStudents) {
            this.totalStudents = totalStudents;
            return this;
        }

        @Generated
        public AdminStatsResponseBuilder totalTeachers(long totalTeachers) {
            this.totalTeachers = totalTeachers;
            return this;
        }

        @Generated
        public AdminStatsResponseBuilder totalDepartments(long totalDepartments) {
            this.totalDepartments = totalDepartments;
            return this;
        }

        @Generated
        public AdminStatsResponseBuilder totalBatches(long totalBatches) {
            this.totalBatches = totalBatches;
            return this;
        }

        @Generated
        public AdminStatsResponseBuilder totalEveningEnabled(long totalEveningEnabled) {
            this.totalEveningEnabled = totalEveningEnabled;
            return this;
        }

        @Generated
        public AdminStatsResponseBuilder totalEveningDisabled(long totalEveningDisabled) {
            this.totalEveningDisabled = totalEveningDisabled;
            return this;
        }

        @Generated
        public AdminStatsResponse build() {
            return new AdminStatsResponse(this.totalStudents, this.totalTeachers, this.totalDepartments, this.totalBatches, this.totalEveningEnabled, this.totalEveningDisabled);
        }

        @Generated
        public String toString() {
            return "AdminStatsResponse.AdminStatsResponseBuilder(totalStudents=" + this.totalStudents + ", totalTeachers=" + this.totalTeachers + ", totalDepartments=" + this.totalDepartments + ", totalBatches=" + this.totalBatches + ", totalEveningEnabled=" + this.totalEveningEnabled + ", totalEveningDisabled=" + this.totalEveningDisabled + ")";
        }
    }
}
