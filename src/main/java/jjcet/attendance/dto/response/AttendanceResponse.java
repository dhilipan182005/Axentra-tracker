/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 */
package jjcet.attendance.dto.response;

import java.time.LocalDate;
import jjcet.attendance.entity.Session;
import jjcet.attendance.entity.Status;
import lombok.Generated;

public class AttendanceResponse {
    private Long id;
    private Long studentId;
    private String registerNumber;
    private String studentName;
    private LocalDate date;
    private Session session;
    private Status status;
    private Boolean eveningClassEnabled;
    private String markedBy;
    private String message;

    @Generated
    public static AttendanceResponseBuilder builder() {
        return new AttendanceResponseBuilder();
    }

    @Generated
    public Long getId() {
        return this.id;
    }

    @Generated
    public Long getStudentId() {
        return this.studentId;
    }

    @Generated
    public String getRegisterNumber() {
        return this.registerNumber;
    }

    @Generated
    public String getStudentName() {
        return this.studentName;
    }

    @Generated
    public LocalDate getDate() {
        return this.date;
    }

    @Generated
    public Session getSession() {
        return this.session;
    }

    @Generated
    public Status getStatus() {
        return this.status;
    }

    @Generated
    public Boolean getEveningClassEnabled() {
        return this.eveningClassEnabled;
    }

    @Generated
    public String getMarkedBy() {
        return this.markedBy;
    }

    @Generated
    public String getMessage() {
        return this.message;
    }

    @Generated
    public void setId(Long id) {
        this.id = id;
    }

    @Generated
    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    @Generated
    public void setRegisterNumber(String registerNumber) {
        this.registerNumber = registerNumber;
    }

    @Generated
    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    @Generated
    public void setDate(LocalDate date) {
        this.date = date;
    }

    @Generated
    public void setSession(Session session) {
        this.session = session;
    }

    @Generated
    public void setStatus(Status status) {
        this.status = status;
    }

    @Generated
    public void setEveningClassEnabled(Boolean eveningClassEnabled) {
        this.eveningClassEnabled = eveningClassEnabled;
    }

    @Generated
    public void setMarkedBy(String markedBy) {
        this.markedBy = markedBy;
    }

    @Generated
    public void setMessage(String message) {
        this.message = message;
    }

    @Generated
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof AttendanceResponse)) {
            return false;
        }
        AttendanceResponse other = (AttendanceResponse)o;
        if (!other.canEqual(this)) {
            return false;
        }
        Long this$id = this.getId();
        Long other$id = other.getId();
        if (this$id == null ? other$id != null : !((Object)this$id).equals(other$id)) {
            return false;
        }
        Long this$studentId = this.getStudentId();
        Long other$studentId = other.getStudentId();
        if (this$studentId == null ? other$studentId != null : !((Object)this$studentId).equals(other$studentId)) {
            return false;
        }
        Boolean this$eveningClassEnabled = this.getEveningClassEnabled();
        Boolean other$eveningClassEnabled = other.getEveningClassEnabled();
        if (this$eveningClassEnabled == null ? other$eveningClassEnabled != null : !((Object)this$eveningClassEnabled).equals(other$eveningClassEnabled)) {
            return false;
        }
        String this$registerNumber = this.getRegisterNumber();
        String other$registerNumber = other.getRegisterNumber();
        if (this$registerNumber == null ? other$registerNumber != null : !this$registerNumber.equals(other$registerNumber)) {
            return false;
        }
        String this$studentName = this.getStudentName();
        String other$studentName = other.getStudentName();
        if (this$studentName == null ? other$studentName != null : !this$studentName.equals(other$studentName)) {
            return false;
        }
        LocalDate this$date = this.getDate();
        LocalDate other$date = other.getDate();
        if (this$date == null ? other$date != null : !((Object)this$date).equals(other$date)) {
            return false;
        }
        Session this$session = this.getSession();
        Session other$session = other.getSession();
        if (this$session == null ? other$session != null : !((Object)((Object)this$session)).equals((Object)other$session)) {
            return false;
        }
        Status this$status = this.getStatus();
        Status other$status = other.getStatus();
        if (this$status == null ? other$status != null : !((Object)((Object)this$status)).equals((Object)other$status)) {
            return false;
        }
        String this$markedBy = this.getMarkedBy();
        String other$markedBy = other.getMarkedBy();
        if (this$markedBy == null ? other$markedBy != null : !this$markedBy.equals(other$markedBy)) {
            return false;
        }
        String this$message = this.getMessage();
        String other$message = other.getMessage();
        return !(this$message == null ? other$message != null : !this$message.equals(other$message));
    }

    @Generated
    protected boolean canEqual(Object other) {
        return other instanceof AttendanceResponse;
    }

    @Generated
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        Long $id = this.getId();
        result = result * 59 + ($id == null ? 43 : ((Object)$id).hashCode());
        Long $studentId = this.getStudentId();
        result = result * 59 + ($studentId == null ? 43 : ((Object)$studentId).hashCode());
        Boolean $eveningClassEnabled = this.getEveningClassEnabled();
        result = result * 59 + ($eveningClassEnabled == null ? 43 : ((Object)$eveningClassEnabled).hashCode());
        String $registerNumber = this.getRegisterNumber();
        result = result * 59 + ($registerNumber == null ? 43 : $registerNumber.hashCode());
        String $studentName = this.getStudentName();
        result = result * 59 + ($studentName == null ? 43 : $studentName.hashCode());
        LocalDate $date = this.getDate();
        result = result * 59 + ($date == null ? 43 : ((Object)$date).hashCode());
        Session $session = this.getSession();
        result = result * 59 + ($session == null ? 43 : ((Object)((Object)$session)).hashCode());
        Status $status = this.getStatus();
        result = result * 59 + ($status == null ? 43 : ((Object)((Object)$status)).hashCode());
        String $markedBy = this.getMarkedBy();
        result = result * 59 + ($markedBy == null ? 43 : $markedBy.hashCode());
        String $message = this.getMessage();
        result = result * 59 + ($message == null ? 43 : $message.hashCode());
        return result;
    }

    @Generated
    public String toString() {
        return "AttendanceResponse(id=" + this.getId() + ", studentId=" + this.getStudentId() + ", registerNumber=" + this.getRegisterNumber() + ", studentName=" + this.getStudentName() + ", date=" + String.valueOf(this.getDate()) + ", session=" + String.valueOf((Object)this.getSession()) + ", status=" + String.valueOf((Object)this.getStatus()) + ", eveningClassEnabled=" + this.getEveningClassEnabled() + ", markedBy=" + this.getMarkedBy() + ", message=" + this.getMessage() + ")";
    }

    @Generated
    public AttendanceResponse() {
    }

    @Generated
    public AttendanceResponse(Long id, Long studentId, String registerNumber, String studentName, LocalDate date, Session session, Status status, Boolean eveningClassEnabled, String markedBy, String message) {
        this.id = id;
        this.studentId = studentId;
        this.registerNumber = registerNumber;
        this.studentName = studentName;
        this.date = date;
        this.session = session;
        this.status = status;
        this.eveningClassEnabled = eveningClassEnabled;
        this.markedBy = markedBy;
        this.message = message;
    }

    @Generated
    public static class AttendanceResponseBuilder {
        @Generated
        private Long id;
        @Generated
        private Long studentId;
        @Generated
        private String registerNumber;
        @Generated
        private String studentName;
        @Generated
        private LocalDate date;
        @Generated
        private Session session;
        @Generated
        private Status status;
        @Generated
        private Boolean eveningClassEnabled;
        @Generated
        private String markedBy;
        @Generated
        private String message;

        @Generated
        AttendanceResponseBuilder() {
        }

        @Generated
        public AttendanceResponseBuilder id(Long id) {
            this.id = id;
            return this;
        }

        @Generated
        public AttendanceResponseBuilder studentId(Long studentId) {
            this.studentId = studentId;
            return this;
        }

        @Generated
        public AttendanceResponseBuilder registerNumber(String registerNumber) {
            this.registerNumber = registerNumber;
            return this;
        }

        @Generated
        public AttendanceResponseBuilder studentName(String studentName) {
            this.studentName = studentName;
            return this;
        }

        @Generated
        public AttendanceResponseBuilder date(LocalDate date) {
            this.date = date;
            return this;
        }

        @Generated
        public AttendanceResponseBuilder session(Session session) {
            this.session = session;
            return this;
        }

        @Generated
        public AttendanceResponseBuilder status(Status status) {
            this.status = status;
            return this;
        }

        @Generated
        public AttendanceResponseBuilder eveningClassEnabled(Boolean eveningClassEnabled) {
            this.eveningClassEnabled = eveningClassEnabled;
            return this;
        }

        @Generated
        public AttendanceResponseBuilder markedBy(String markedBy) {
            this.markedBy = markedBy;
            return this;
        }

        @Generated
        public AttendanceResponseBuilder message(String message) {
            this.message = message;
            return this;
        }

        @Generated
        public AttendanceResponse build() {
            return new AttendanceResponse(this.id, this.studentId, this.registerNumber, this.studentName, this.date, this.session, this.status, this.eveningClassEnabled, this.markedBy, this.message);
        }

        @Generated
        public String toString() {
            return "AttendanceResponse.AttendanceResponseBuilder(id=" + this.id + ", studentId=" + this.studentId + ", registerNumber=" + this.registerNumber + ", studentName=" + this.studentName + ", date=" + String.valueOf(this.date) + ", session=" + String.valueOf((Object)this.session) + ", status=" + String.valueOf((Object)this.status) + ", eveningClassEnabled=" + this.eveningClassEnabled + ", markedBy=" + this.markedBy + ", message=" + this.message + ")";
        }
    }
}
