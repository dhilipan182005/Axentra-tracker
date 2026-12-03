/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  jakarta.validation.constraints.NotBlank
 *  jakarta.validation.constraints.Pattern
 *  lombok.Generated
 */
package jjcet.attendance.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Generated;

public class EditAdminRequest {
    @NotBlank(message="Name is required")
    private @NotBlank(message="Name is required") String name;
    @NotBlank(message="User ID is required")
    @Pattern(regexp="^[A-Za-z0-9]+$", message="Invalid User ID format")
    private @NotBlank(message="User ID is required") @Pattern(regexp="^[A-Za-z0-9]+$", message="Invalid User ID format") String userId;
    private Boolean enabled;

    @Generated
    public EditAdminRequest() {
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
    public Boolean getEnabled() {
        return this.enabled;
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
    public void setEnabled(Boolean enabled) {
        this.enabled = enabled;
    }

    @Generated
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof EditAdminRequest)) {
            return false;
        }
        EditAdminRequest other = (EditAdminRequest)o;
        if (!other.canEqual(this)) {
            return false;
        }
        Boolean this$enabled = this.getEnabled();
        Boolean other$enabled = other.getEnabled();
        if (this$enabled == null ? other$enabled != null : !((Object)this$enabled).equals(other$enabled)) {
            return false;
        }
        String this$name = this.getName();
        String other$name = other.getName();
        if (this$name == null ? other$name != null : !this$name.equals(other$name)) {
            return false;
        }
        String this$userId = this.getUserId();
        String other$userId = other.getUserId();
        return !(this$userId == null ? other$userId != null : !this$userId.equals(other$userId));
    }

    @Generated
    protected boolean canEqual(Object other) {
        return other instanceof EditAdminRequest;
    }

    @Generated
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        Boolean $enabled = this.getEnabled();
        result = result * 59 + ($enabled == null ? 43 : ((Object)$enabled).hashCode());
        String $name = this.getName();
        result = result * 59 + ($name == null ? 43 : $name.hashCode());
        String $userId = this.getUserId();
        result = result * 59 + ($userId == null ? 43 : $userId.hashCode());
        return result;
    }

    @Generated
    public String toString() {
        return "EditAdminRequest(name=" + this.getName() + ", userId=" + this.getUserId() + ", enabled=" + this.getEnabled() + ")";
    }
}
