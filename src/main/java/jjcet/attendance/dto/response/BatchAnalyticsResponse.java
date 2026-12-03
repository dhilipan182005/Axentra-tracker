/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 */
package jjcet.attendance.dto.response;

import lombok.Generated;

public class BatchAnalyticsResponse {
    private String name;
    private long totalStudents;
    private long presentCount;
    private long absentCount;
    private long leaveCount;
    private double presentPercentage;
    private double absentPercentage;
    private double leavePercentage;

    @Generated
    public static BatchAnalyticsResponseBuilder builder() {
        return new BatchAnalyticsResponseBuilder();
    }

    @Generated
    public String getName() {
        return this.name;
    }

    @Generated
    public long getTotalStudents() {
        return this.totalStudents;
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
    public double getPresentPercentage() {
        return this.presentPercentage;
    }

    @Generated
    public double getAbsentPercentage() {
        return this.absentPercentage;
    }

    @Generated
    public double getLeavePercentage() {
        return this.leavePercentage;
    }

    @Generated
    public void setName(String name) {
        this.name = name;
    }

    @Generated
    public void setTotalStudents(long totalStudents) {
        this.totalStudents = totalStudents;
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
    public void setPresentPercentage(double presentPercentage) {
        this.presentPercentage = presentPercentage;
    }

    @Generated
    public void setAbsentPercentage(double absentPercentage) {
        this.absentPercentage = absentPercentage;
    }

    @Generated
    public void setLeavePercentage(double leavePercentage) {
        this.leavePercentage = leavePercentage;
    }

    @Generated
    public BatchAnalyticsResponse() {
    }

    @Generated
    public BatchAnalyticsResponse(String name, long totalStudents, long presentCount, long absentCount, long leaveCount, double presentPercentage, double absentPercentage, double leavePercentage) {
        this.name = name;
        this.totalStudents = totalStudents;
        this.presentCount = presentCount;
        this.absentCount = absentCount;
        this.leaveCount = leaveCount;
        this.presentPercentage = presentPercentage;
        this.absentPercentage = absentPercentage;
        this.leavePercentage = leavePercentage;
    }

    @Generated
    public static class BatchAnalyticsResponseBuilder {
        @Generated
        private String name;
        @Generated
        private long totalStudents;
        @Generated
        private long presentCount;
        @Generated
        private long absentCount;
        @Generated
        private long leaveCount;
        @Generated
        private double presentPercentage;
        @Generated
        private double absentPercentage;
        @Generated
        private double leavePercentage;

        @Generated
        BatchAnalyticsResponseBuilder() {
        }

        @Generated
        public BatchAnalyticsResponseBuilder name(String name) {
            this.name = name;
            return this;
        }

        @Generated
        public BatchAnalyticsResponseBuilder totalStudents(long totalStudents) {
            this.totalStudents = totalStudents;
            return this;
        }

        @Generated
        public BatchAnalyticsResponseBuilder presentCount(long presentCount) {
            this.presentCount = presentCount;
            return this;
        }

        @Generated
        public BatchAnalyticsResponseBuilder absentCount(long absentCount) {
            this.absentCount = absentCount;
            return this;
        }

        @Generated
        public BatchAnalyticsResponseBuilder leaveCount(long leaveCount) {
            this.leaveCount = leaveCount;
            return this;
        }

        @Generated
        public BatchAnalyticsResponseBuilder presentPercentage(double presentPercentage) {
            this.presentPercentage = presentPercentage;
            return this;
        }

        @Generated
        public BatchAnalyticsResponseBuilder absentPercentage(double absentPercentage) {
            this.absentPercentage = absentPercentage;
            return this;
        }

        @Generated
        public BatchAnalyticsResponseBuilder leavePercentage(double leavePercentage) {
            this.leavePercentage = leavePercentage;
            return this;
        }

        @Generated
        public BatchAnalyticsResponse build() {
            return new BatchAnalyticsResponse(this.name, this.totalStudents, this.presentCount, this.absentCount, this.leaveCount, this.presentPercentage, this.absentPercentage, this.leavePercentage);
        }

        @Generated
        public String toString() {
            return "BatchAnalyticsResponse.BatchAnalyticsResponseBuilder(name=" + this.name + ", totalStudents=" + this.totalStudents + ", presentCount=" + this.presentCount + ", absentCount=" + this.absentCount + ", leaveCount=" + this.leaveCount + ", presentPercentage=" + this.presentPercentage + ", absentPercentage=" + this.absentPercentage + ", leavePercentage=" + this.leavePercentage + ")";
        }
    }
}
