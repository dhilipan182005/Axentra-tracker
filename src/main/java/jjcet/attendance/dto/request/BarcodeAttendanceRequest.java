/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  jakarta.validation.constraints.NotBlank
 *  jakarta.validation.constraints.NotNull
 *  jakarta.validation.constraints.Pattern
 *  jakarta.validation.constraints.Size
 *  lombok.Generated
 */
package jjcet.attendance.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import jjcet.attendance.entity.Session;
import lombok.Generated;

public class BarcodeAttendanceRequest {
    @NotBlank(message="Register number is required")
    @Pattern(regexp="^[A-Za-z0-9]+$", message="Register number must be alphanumeric")
    @Size(max=20, message="Register number must not exceed 20 characters")
    private @NotBlank(message="Register number is required") @Pattern(regexp="^[A-Za-z0-9]+$", message="Register number must be alphanumeric") @Size(max=20, message="Register number must not exceed 20 characters") String registerNumber;
    @NotNull(message="Session is required")
    private @NotNull(message="Session is required") Session session;

    @Generated
    public BarcodeAttendanceRequest() {
    }

    @Generated
    public String getRegisterNumber() {
        return this.registerNumber;
    }

    @Generated
    public Session getSession() {
        return this.session;
    }

    @Generated
    public void setRegisterNumber(String registerNumber) {
        this.registerNumber = registerNumber;
    }

    @Generated
    public void setSession(Session session) {
        this.session = session;
    }

    @Generated
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof BarcodeAttendanceRequest)) {
            return false;
        }
        BarcodeAttendanceRequest other = (BarcodeAttendanceRequest)o;
        if (!other.canEqual(this)) {
            return false;
        }
        String this$registerNumber = this.getRegisterNumber();
        String other$registerNumber = other.getRegisterNumber();
        if (this$registerNumber == null ? other$registerNumber != null : !this$registerNumber.equals(other$registerNumber)) {
            return false;
        }
        Session this$session = this.getSession();
        Session other$session = other.getSession();
        return !(this$session == null ? other$session != null : !((Object)((Object)this$session)).equals((Object)other$session));
    }

    @Generated
    protected boolean canEqual(Object other) {
        return other instanceof BarcodeAttendanceRequest;
    }

    @Generated
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        String $registerNumber = this.getRegisterNumber();
        result = result * 59 + ($registerNumber == null ? 43 : $registerNumber.hashCode());
        Session $session = this.getSession();
        result = result * 59 + ($session == null ? 43 : ((Object)((Object)$session)).hashCode());
        return result;
    }

    @Generated
    public String toString() {
        return "BarcodeAttendanceRequest(registerNumber=" + this.getRegisterNumber() + ", session=" + String.valueOf((Object)this.getSession()) + ")";
    }
}
