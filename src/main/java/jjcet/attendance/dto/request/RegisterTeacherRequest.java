/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  jakarta.validation.constraints.NotBlank
 *  jakarta.validation.constraints.Pattern
 *  jakarta.validation.constraints.Size
 *  lombok.Generated
 */
package jjcet.attendance.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Generated;

public class RegisterTeacherRequest {
    @NotBlank(message="Full Name is required")
    @Size(max=100)
    private @NotBlank(message="Full Name is required") @Size(max=100) String name;
    private String userId;
    private String email;
    @NotBlank(message="Password is required")
    @Size(min=6, message="Password must be at least 6 characters")
    private String password;
    private String employeeId;
    @NotBlank(message="Access Type is required")
    @Pattern(regexp="^(ADMIN|TEACHER)$", message="Access must be ADMIN or TEACHER")
    private @NotBlank(message="Access Type is required") @Pattern(regexp="^(ADMIN|TEACHER)$", message="Access must be ADMIN or TEACHER") String accessType;
    private String gender;
    private Long departmentId;

    public String resolveEmail() {
        if (this.email != null && !this.email.isBlank()) {
            return this.email.trim();
        }
        if (this.userId != null && !this.userId.isBlank()) {
            return this.userId.trim();
        }
        return null;
    }

    @Generated
    public RegisterTeacherRequest() {
    }

    @Generated
    public String getName() {
        return this.name;
    }

    @Generated
    public String getUserId() {
        return this.userId;
    }

    @Generated
    public String getEmail() {
        return this.email;
    }

    @Generated
    public String getPassword() {
        return this.password;
    }

    @Generated
    public String getEmployeeId() {
        return this.employeeId;
    }

    @Generated
    public String getAccessType() {
        return this.accessType;
    }

    @Generated
    public String getGender() {
        return this.gender;
    }

    @Generated
    public Long getDepartmentId() {
        return this.departmentId;
    }

    @Generated
    public void setName(String name) {
        this.name = name;
    }

    @Generated
    public void setUserId(String userId) {
        this.userId = userId;
    }

    @Generated
    public void setEmail(String email) {
        this.email = email;
    }

    @Generated
    public void setPassword(String password) {
        this.password = password;
    }

    @Generated
    public void setEmployeeId(String employeeId) {
        this.employeeId = employeeId;
    }

    @Generated
    public void setAccessType(String accessType) {
        this.accessType = accessType;
    }

    @Generated
    public void setGender(String gender) {
        this.gender = gender;
    }

    @Generated
    public void setDepartmentId(Long departmentId) {
        this.departmentId = departmentId;
    }

    @Generated
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof RegisterTeacherRequest)) {
            return false;
        }
        RegisterTeacherRequest other = (RegisterTeacherRequest)o;
        if (!other.canEqual(this)) {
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
        String this$userId = this.getUserId();
        String other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) {
            return false;
        }
        String this$email = this.getEmail();
        String other$email = other.getEmail();
        if (this$email == null ? other$email != null : !this$email.equals(other$email)) {
            return false;
        }
        String this$password = this.getPassword();
        String other$password = other.getPassword();
        if (this$password == null ? other$password != null : !this$password.equals(other$password)) {
            return false;
        }
        String this$employeeId = this.getEmployeeId();
        String other$employeeId = other.getEmployeeId();
        if (this$employeeId == null ? other$employeeId != null : !this$employeeId.equals(other$employeeId)) {
            return false;
        }
        String this$accessType = this.getAccessType();
        String other$accessType = other.getAccessType();
        if (this$accessType == null ? other$accessType != null : !this$accessType.equals(other$accessType)) {
            return false;
        }
        String this$gender = this.getGender();
        String other$gender = other.getGender();
        return !(this$gender == null ? other$gender != null : !this$gender.equals(other$gender));
    }

    @Generated
    protected boolean canEqual(Object other) {
        return other instanceof RegisterTeacherRequest;
    }

    @Generated
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        Long $departmentId = this.getDepartmentId();
        result = result * 59 + ($departmentId == null ? 43 : ((Object)$departmentId).hashCode());
        String $name = this.getName();
        result = result * 59 + ($name == null ? 43 : $name.hashCode());
        String $userId = this.getUserId();
        result = result * 59 + ($userId == null ? 43 : $userId.hashCode());
        String $email = this.getEmail();
        result = result * 59 + ($email == null ? 43 : $email.hashCode());
        String $password = this.getPassword();
        result = result * 59 + ($password == null ? 43 : $password.hashCode());
        String $employeeId = this.getEmployeeId();
        result = result * 59 + ($employeeId == null ? 43 : $employeeId.hashCode());
        String $accessType = this.getAccessType();
        result = result * 59 + ($accessType == null ? 43 : $accessType.hashCode());
        String $gender = this.getGender();
        result = result * 59 + ($gender == null ? 43 : $gender.hashCode());
        return result;
    }

    @Generated
    public String toString() {
        return "RegisterTeacherRequest(name=" + this.getName() + ", userId=" + this.getUserId() + ", email=" + this.getEmail() + ", password=" + this.getPassword() + ", employeeId=" + this.getEmployeeId() + ", accessType=" + this.getAccessType() + ", gender=" + this.getGender() + ", departmentId=" + this.getDepartmentId() + ")";
    }
}
