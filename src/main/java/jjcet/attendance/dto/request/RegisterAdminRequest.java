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

public class RegisterAdminRequest {
    @NotBlank(message="Name is required")
    private @NotBlank(message="Name is required") String name;
    @NotBlank(message="User ID is required")
    @Pattern(regexp="^[A-Za-z0-9]+$", message="Invalid User ID format")
    private @NotBlank(message="User ID is required") @Pattern(regexp="^[A-Za-z0-9]+$", message="Invalid User ID format") String userId;
    @NotBlank(message="Password is required")
    @Size(min=6, message="Password must be at least 6 characters")
    private @NotBlank(message="Password is required") @Size(min=6, message="Password must be at least 6 characters") String password;

    @Generated
    public RegisterAdminRequest() {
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
    public String getPassword() {
        return this.password;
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
    public void setPassword(String password) {
        this.password = password;
    }

    @Generated
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof RegisterAdminRequest)) {
            return false;
        }
        RegisterAdminRequest other = (RegisterAdminRequest)o;
        if (!other.canEqual(this)) {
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
        String this$password = this.getPassword();
        String other$password = other.getPassword();
        return !(this$password == null ? other$password != null : !this$password.equals(other$password));
    }

    @Generated
    protected boolean canEqual(Object other) {
        return other instanceof RegisterAdminRequest;
    }

    @Generated
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        String $name = this.getName();
        result = result * 59 + ($name == null ? 43 : $name.hashCode());
        String $userId = this.getUserId();
        result = result * 59 + ($userId == null ? 43 : $userId.hashCode());
        String $password = this.getPassword();
        result = result * 59 + ($password == null ? 43 : $password.hashCode());
        return result;
    }

    @Generated
    public String toString() {
        return "RegisterAdminRequest(name=" + this.getName() + ", userId=" + this.getUserId() + ", password=" + this.getPassword() + ")";
    }
}
