/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 */
package jjcet.attendance.dto.response;

import lombok.Generated;

public class SessionAnalyticsResponse {
    private String sessionName;
    private long presentCount;
    private long absentCount;
    private long leaveCount;
    private double attendancePercentage;

    @Generated
    public static SessionAnalyticsResponseBuilder builder() {
        return new SessionAnalyticsResponseBuilder();
    }

    @Generated
    public String getSessionName() {
        return this.sessionName;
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
    public void setSessionName(String sessionName) {
        this.sessionName = sessionName;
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
    public SessionAnalyticsResponse() {
    }

    @Generated
    public SessionAnalyticsResponse(String sessionName, long presentCount, long absentCount, long leaveCount, double attendancePercentage) {
        this.sessionName = sessionName;
        this.presentCount = presentCount;
        this.absentCount = absentCount;
        this.leaveCount = leaveCount;
        this.attendancePercentage = attendancePercentage;
    }

    @Generated
    public static class SessionAnalyticsResponseBuilder {
        @Generated
        private String sessionName;
        @Generated
        private long presentCount;
        @Generated
        private long absentCount;
        @Generated
        private long leaveCount;
        @Generated
        private double attendancePercentage;

        @Generated
        SessionAnalyticsResponseBuilder() {
        }

        @Generated
        public SessionAnalyticsResponseBuilder sessionName(String sessionName) {
            this.sessionName = sessionName;
            return this;
        }

        @Generated
        public SessionAnalyticsResponseBuilder presentCount(long presentCount) {
            this.presentCount = presentCount;
            return this;
        }

        @Generated
        public SessionAnalyticsResponseBuilder absentCount(long absentCount) {
            this.absentCount = absentCount;
            return this;
        }

        @Generated
        public SessionAnalyticsResponseBuilder leaveCount(long leaveCount) {
            this.leaveCount = leaveCount;
            return this;
        }

        @Generated
        public SessionAnalyticsResponseBuilder attendancePercentage(double attendancePercentage) {
            this.attendancePercentage = attendancePercentage;
            return this;
        }

        @Generated
        public SessionAnalyticsResponse build() {
            return new SessionAnalyticsResponse(this.sessionName, this.presentCount, this.absentCount, this.leaveCount, this.attendancePercentage);
        }

        @Generated
        public String toString() {
            return "SessionAnalyticsResponse.SessionAnalyticsResponseBuilder(sessionName=" + this.sessionName + ", presentCount=" + this.presentCount + ", absentCount=" + this.absentCount + ", leaveCount=" + this.leaveCount + ", attendancePercentage=" + this.attendancePercentage + ")";
        }
    }
}
