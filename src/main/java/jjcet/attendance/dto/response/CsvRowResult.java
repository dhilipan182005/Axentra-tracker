/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 */
package jjcet.attendance.dto.response;

import lombok.Generated;

public class CsvRowResult {
    private int rowNumber;
    private String registerNumber;
    private String studentName;
    private String departmentCode;
    private String departmentName;
    private String status;
    private String errorCode;
    private String field;
    private String message;

    public static CsvRowResultBuilder builder() {
        return new CsvRowResultBuilder();
    }

    @Generated
    public int getRowNumber() {
        return this.rowNumber;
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
    public String getDepartmentCode() {
        return this.departmentCode;
    }

    @Generated
    public String getDepartmentName() {
        return this.departmentName;
    }

    @Generated
    public String getStatus() {
        return this.status;
    }

    @Generated
    public String getErrorCode() {
        return this.errorCode;
    }

    @Generated
    public String getField() {
        return this.field;
    }

    @Generated
    public String getMessage() {
        return this.message;
    }

    @Generated
    public void setRowNumber(int rowNumber) {
        this.rowNumber = rowNumber;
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
    public void setDepartmentCode(String departmentCode) {
        this.departmentCode = departmentCode;
    }

    @Generated
    public void setDepartmentName(String departmentName) {
        this.departmentName = departmentName;
    }

    @Generated
    public void setStatus(String status) {
        this.status = status;
    }

    @Generated
    public void setErrorCode(String errorCode) {
        this.errorCode = errorCode;
    }

    @Generated
    public void setField(String field) {
        this.field = field;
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
        if (!(o instanceof CsvRowResult)) {
            return false;
        }
        CsvRowResult other = (CsvRowResult)o;
        if (!other.canEqual(this)) {
            return false;
        }
        if (this.getRowNumber() != other.getRowNumber()) {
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
        String this$departmentCode = this.getDepartmentCode();
        String other$departmentCode = other.getDepartmentCode();
        if (this$departmentCode == null ? other$departmentCode != null : !this$departmentCode.equals(other$departmentCode)) {
            return false;
        }
        String this$departmentName = this.getDepartmentName();
        String other$departmentName = other.getDepartmentName();
        if (this$departmentName == null ? other$departmentName != null : !this$departmentName.equals(other$departmentName)) {
            return false;
        }
        String this$status = this.getStatus();
        String other$status = other.getStatus();
        if (this$status == null ? other$status != null : !this$status.equals(other$status)) {
            return false;
        }
        String this$errorCode = this.getErrorCode();
        String other$errorCode = other.getErrorCode();
        if (this$errorCode == null ? other$errorCode != null : !this$errorCode.equals(other$errorCode)) {
            return false;
        }
        String this$field = this.getField();
        String other$field = other.getField();
        if (this$field == null ? other$field != null : !this$field.equals(other$field)) {
            return false;
        }
        String this$message = this.getMessage();
        String other$message = other.getMessage();
        return !(this$message == null ? other$message != null : !this$message.equals(other$message));
    }

    @Generated
    protected boolean canEqual(Object other) {
        return other instanceof CsvRowResult;
    }

    @Generated
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        result = result * 59 + this.getRowNumber();
        String $registerNumber = this.getRegisterNumber();
        result = result * 59 + ($registerNumber == null ? 43 : $registerNumber.hashCode());
        String $studentName = this.getStudentName();
        result = result * 59 + ($studentName == null ? 43 : $studentName.hashCode());
        String $departmentCode = this.getDepartmentCode();
        result = result * 59 + ($departmentCode == null ? 43 : $departmentCode.hashCode());
        String $departmentName = this.getDepartmentName();
        result = result * 59 + ($departmentName == null ? 43 : $departmentName.hashCode());
        String $status = this.getStatus();
        result = result * 59 + ($status == null ? 43 : $status.hashCode());
        String $errorCode = this.getErrorCode();
        result = result * 59 + ($errorCode == null ? 43 : $errorCode.hashCode());
        String $field = this.getField();
        result = result * 59 + ($field == null ? 43 : $field.hashCode());
        String $message = this.getMessage();
        result = result * 59 + ($message == null ? 43 : $message.hashCode());
        return result;
    }

    @Generated
    public String toString() {
        return "CsvRowResult(rowNumber=" + this.getRowNumber() + ", registerNumber=" + this.getRegisterNumber() + ", studentName=" + this.getStudentName() + ", departmentCode=" + this.getDepartmentCode() + ", departmentName=" + this.getDepartmentName() + ", status=" + this.getStatus() + ", errorCode=" + this.getErrorCode() + ", field=" + this.getField() + ", message=" + this.getMessage() + ")";
    }

    @Generated
    public CsvRowResult() {
    }

    @Generated
    public CsvRowResult(int rowNumber, String registerNumber, String studentName, String departmentCode, String departmentName, String status, String errorCode, String field, String message) {
        this.rowNumber = rowNumber;
        this.registerNumber = registerNumber;
        this.studentName = studentName;
        this.departmentCode = departmentCode;
        this.departmentName = departmentName;
        this.status = status;
        this.errorCode = errorCode;
        this.field = field;
        this.message = message;
    }

    public static class CsvRowResultBuilder {
        private int rowNumber;
        private String registerNumber;
        private String studentName;
        private String departmentCode;
        private String departmentName;
        private String status;
        private String errorCode;
        private String field;
        private String message;

        public CsvRowResultBuilder rowNumber(int rowNumber) {
            this.rowNumber = rowNumber;
            return this;
        }

        public CsvRowResultBuilder registerNumber(String registerNumber) {
            this.registerNumber = registerNumber;
            return this;
        }

        public CsvRowResultBuilder studentName(String studentName) {
            this.studentName = studentName;
            return this;
        }

        public CsvRowResultBuilder departmentCode(String departmentCode) {
            this.departmentCode = departmentCode;
            return this;
        }

        public CsvRowResultBuilder departmentName(String departmentName) {
            this.departmentName = departmentName;
            return this;
        }

        public CsvRowResultBuilder status(String status) {
            this.status = status;
            return this;
        }

        public CsvRowResultBuilder errorCode(String errorCode) {
            this.errorCode = errorCode;
            return this;
        }

        public CsvRowResultBuilder field(String field) {
            this.field = field;
            return this;
        }

        public CsvRowResultBuilder message(String message) {
            this.message = message;
            return this;
        }

        public CsvRowResult build() {
            return new CsvRowResult(this.rowNumber, this.registerNumber, this.studentName, this.departmentCode, this.departmentName, this.status, this.errorCode, this.field, this.message);
        }
    }
}
