/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  jakarta.validation.constraints.NotBlank
 *  lombok.Generated
 */
package jjcet.attendance.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Generated;

public class ForgotPasswordRequest {
    @NotBlank(message="User ID or Email Address is required")
    private @NotBlank(message="User ID or Email Address is required") String identifier;

    @Generated
    public ForgotPasswordRequest() {
    }

    @Generated
    public String getIdentifier() {
        return this.identifier;
    }

    @Generated
    public void setIdentifier(String identifier) {
        this.identifier = identifier;
    }

    @Generated
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof ForgotPasswordRequest)) {
            return false;
        }
        ForgotPasswordRequest other = (ForgotPasswordRequest)o;
        if (!other.canEqual(this)) {
            return false;
        }
        String this$identifier = this.getIdentifier();
        String other$identifier = other.getIdentifier();
        return !(this$identifier == null ? other$identifier != null : !this$identifier.equals(other$identifier));
    }

    @Generated
    protected boolean canEqual(Object other) {
        return other instanceof ForgotPasswordRequest;
    }

    @Generated
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        String $identifier = this.getIdentifier();
        result = result * 59 + ($identifier == null ? 43 : $identifier.hashCode());
        return result;
    }

    @Generated
    public String toString() {
        return "ForgotPasswordRequest(identifier=" + this.getIdentifier() + ")";
    }
}
