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

public class ResetPasswordRequest {
    @NotBlank(message="Token is required")
    private @NotBlank(message="Token is required") String token;
    @NotBlank(message="Password is required")
    @Size(min=12, message="Password must be at least 12 characters")
    @Pattern(regexp="^(?=.*[a-z])(?=.*[A-Z])(?=.*[0-9])(?=.*[!@#$%^&*_=+-]).{12,}$", message="Password must be at least 12 chars with upper, lower, number, and special char")
    private @NotBlank(message="Password is required") @Size(min=12, message="Password must be at least 12 characters") @Pattern(regexp="^(?=.*[a-z])(?=.*[A-Z])(?=.*[0-9])(?=.*[!@#$%^&*_=+-]).{12,}$", message="Password must be at least 12 chars with upper, lower, number, and special char") String newPassword;

    @Generated
    public ResetPasswordRequest() {
    }

    @Generated
    public String getToken() {
        return this.token;
    }

    @Generated
    public String getNewPassword() {
        return this.newPassword;
    }

    @Generated
    public void setToken(String token) {
        this.token = token;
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
        if (!(o instanceof ResetPasswordRequest)) {
            return false;
        }
        ResetPasswordRequest other = (ResetPasswordRequest)o;
        if (!other.canEqual(this)) {
            return false;
        }
        String this$token = this.getToken();
        String other$token = other.getToken();
        if (this$token == null ? other$token != null : !this$token.equals(other$token)) {
            return false;
        }
        String this$newPassword = this.getNewPassword();
        String other$newPassword = other.getNewPassword();
        return !(this$newPassword == null ? other$newPassword != null : !this$newPassword.equals(other$newPassword));
    }

    @Generated
    protected boolean canEqual(Object other) {
        return other instanceof ResetPasswordRequest;
    }

    @Generated
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        String $token = this.getToken();
        result = result * 59 + ($token == null ? 43 : $token.hashCode());
        String $newPassword = this.getNewPassword();
        result = result * 59 + ($newPassword == null ? 43 : $newPassword.hashCode());
        return result;
    }

    @Generated
    public String toString() {
        return "ResetPasswordRequest(token=" + this.getToken() + ", newPassword=" + this.getNewPassword() + ")";
    }
}
