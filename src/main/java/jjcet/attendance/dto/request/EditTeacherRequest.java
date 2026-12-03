/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  jakarta.validation.constraints.Email
 *  jakarta.validation.constraints.NotBlank
 *  jakarta.validation.constraints.Pattern
 *  jakarta.validation.constraints.Size
 *  lombok.Generated
 */
package jjcet.attendance.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Generated;

public class EditTeacherRequest {
    @NotBlank(message="Name is required")
    @Size(max=100)
    private @NotBlank(message="Name is required") @Size(max=100) String name;
    @NotBlank(message="Email is required")
    @Email(message="Valid email is required")
    private @NotBlank(message="Email is required") @Email(message="Valid email is required") String email;
    private String employeeId;
    private String accessType;
    private String gender;
    private boolean active;
    private Long departmentId;
    private String newPassword;

    @Generated
    public EditTeacherRequest() {
    }

    @Generated
    public String getName() {
        return this.name;
    }

    @Generated
    public String getEmail() {
        return this.email;
    }

    @Generated
    public String getEmployeeId() {
        return this.employeeId;
    }

    @Generated
    public String getGender() {
        return this.gender;
    }

    @Generated
    public boolean isActive() {
        return this.active;
    }
 
    @Generated
    public String getAccessType() {
        return this.accessType;
    }
 
    @Generated
    public void setAccessType(String accessType) {
        this.accessType = accessType;
    }

    @Generated
    public Long getDepartmentId() {
        return this.departmentId;
    }

    @Generated
    public String getNewPassword() {
        return this.newPassword;
    }

    @Generated
    public void setName(String name) {
        this.name = name;
    }

    @Generated
    public void setEmail(String email) {
        this.email = email;
    }

    @Generated
    public void setEmployeeId(String employeeId) {
        this.employeeId = employeeId;
    }

    @Generated
    public void setGender(String gender) {
        this.gender = gender;
    }

    @Generated
    public void setActive(boolean active) {
        this.active = active;
    }

    @Generated
    public void setDepartmentId(Long departmentId) {
        this.departmentId = departmentId;
    }

    @Generated
    public void setNewPassword(String newPassword) {
        this.newPassword = newPassword;
    }

    @Generated
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof EditTeacherRequest)) {
            return false;
        }
        EditTeacherRequest other = (EditTeacherRequest)o;
        if (!other.canEqual(this)) {
            return false;
        }
        if (this.isActive() != other.isActive()) {
            return false;
        }
        Long this$departmentId = this.getDepartmentId();
        Long other$departmentId = other.getDepartmentId();
        if (this$departmentId == null ? other$departmentId != null : !((Object)this$departmentId).equals(other$departmentId)) {
            return false;
        }
        String this$name = this.getName();
        String other$name = other.getName();
        if (this$name == null ? other$name != null : !this$name.equals(other$name)) {
            return false;
        }
        String this$email = this.getEmail();
        String other$email = other.getEmail();
        if (this$email == null ? other$email != null : !this$email.equals(other$email)) {
            return false;
        }
        String this$employeeId = this.getEmployeeId();
        String other$employeeId = other.getEmployeeId();
        if (this$employeeId == null ? other$employeeId != null : !this$employeeId.equals(other$employeeId)) {
            return false;
        }
        String this$gender = this.getGender();
        String other$gender = other.getGender();
        if (this$gender == null ? other$gender != null : !this$gender.equals(other$gender)) {
            return false;
        }
        String this$newPassword = this.getNewPassword();
        String other$newPassword = other.getNewPassword();
        return !(this$newPassword == null ? other$newPassword != null : !this$newPassword.equals(other$newPassword));
    }

    @Generated
    protected boolean canEqual(Object other) {
        return other instanceof EditTeacherRequest;
    }

    @Generated
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        result = result * 59 + (this.isActive() ? 79 : 97);
        Long $departmentId = this.getDepartmentId();
        result = result * 59 + ($departmentId == null ? 43 : ((Object)$departmentId).hashCode());
        String $name = this.getName();
        result = result * 59 + ($name == null ? 43 : $name.hashCode());
        String $email = this.getEmail();
        result = result * 59 + ($email == null ? 43 : $email.hashCode());
        String $employeeId = this.getEmployeeId();
        result = result * 59 + ($employeeId == null ? 43 : $employeeId.hashCode());
        String $gender = this.getGender();
        result = result * 59 + ($gender == null ? 43 : $gender.hashCode());
        String $newPassword = this.getNewPassword();
        result = result * 59 + ($newPassword == null ? 43 : $newPassword.hashCode());
        return result;
    }

    @Generated
    public String toString() {
        return "EditTeacherRequest(name=" + this.getName() + ", email=" + this.getEmail() + ", employeeId=" + this.getEmployeeId() + ", gender=" + this.getGender() + ", active=" + this.isActive() + ", departmentId=" + this.getDepartmentId() + ", newPassword=" + this.getNewPassword() + ")";
    }
}
