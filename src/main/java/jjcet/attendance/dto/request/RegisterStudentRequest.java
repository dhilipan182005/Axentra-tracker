/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  jakarta.validation.constraints.Max
 *  jakarta.validation.constraints.Min
 *  jakarta.validation.constraints.NotBlank
 *  jakarta.validation.constraints.NotNull
 *  jakarta.validation.constraints.Pattern
 *  jakarta.validation.constraints.Size
 *  lombok.Generated
 */
package jjcet.attendance.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.List;
import lombok.Generated;

public class RegisterStudentRequest {
    @NotBlank(message="Name is required")
    @Size(max=100)
    private @NotBlank(message="Name is required") @Size(max=100) String name;
    @NotBlank(message="Register number is required")
    @Pattern(regexp="^[A-Za-z0-9]+$")
    private @NotBlank(message="Register number is required") @Pattern(regexp="^[A-Za-z0-9]+$") String registerNumber;
    private String gender;
    @NotNull(message="Department ID is required")
    private @NotNull(message="Department ID is required") Long departmentId;
    @NotNull(message="Year is required")
    @Min(value=1L)
    @Max(value=5L)
    private @NotNull(message="Year is required") @Min(value=1L) @Max(value=5L) Integer year;
    private List<Long> batchIds;
    private Long sectionId;
    private boolean hosteller;
    private boolean eveningClassEnabled;
    private boolean active = true;

    @Generated
    public RegisterStudentRequest() {
    }

    @Generated
    public String getName() {
        return this.name;
    }

    @Generated
    public String getRegisterNumber() {
        return this.registerNumber;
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
    public Integer getYear() {
        return this.year;
    }

    @Generated
    public List<Long> getBatchIds() {
        return this.batchIds;
    }

    @Generated
    public Long getSectionId() {
        return this.sectionId;
    }

    @Generated
    public boolean isHosteller() {
        return this.hosteller;
    }

    @Generated
    public boolean isEveningClassEnabled() {
        return this.eveningClassEnabled;
    }

    @Generated
    public boolean isActive() {
        return this.active;
    }

    @Generated
    public void setName(String name) {
        this.name = name;
    }

    @Generated
    public void setRegisterNumber(String registerNumber) {
        this.registerNumber = registerNumber;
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
    public void setYear(Integer year) {
        this.year = year;
    }

    @Generated
    public void setBatchIds(List<Long> batchIds) {
        this.batchIds = batchIds;
    }

    @Generated
    public void setSectionId(Long sectionId) {
        this.sectionId = sectionId;
    }

    @Generated
    public void setHosteller(boolean hosteller) {
        this.hosteller = hosteller;
    }

    @Generated
    public void setEveningClassEnabled(boolean eveningClassEnabled) {
        this.eveningClassEnabled = eveningClassEnabled;
    }

    @Generated
    public void setActive(boolean active) {
        this.active = active;
    }

    @Generated
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof RegisterStudentRequest)) {
            return false;
        }
        RegisterStudentRequest other = (RegisterStudentRequest)o;
        if (!other.canEqual(this)) {
            return false;
        }
        if (this.isHosteller() != other.isHosteller()) {
            return false;
        }
        if (this.isEveningClassEnabled() != other.isEveningClassEnabled()) {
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
        Integer this$year = this.getYear();
        Integer other$year = other.getYear();
        if (this$year == null ? other$year != null : !((Object)this$year).equals(other$year)) {
            return false;
        }
        Long this$sectionId = this.getSectionId();
        Long other$sectionId = other.getSectionId();
        if (this$sectionId == null ? other$sectionId != null : !((Object)this$sectionId).equals(other$sectionId)) {
            return false;
        }
        String this$name = this.getName();
        String other$name = other.getName();
        if (this$name == null ? other$name != null : !this$name.equals(other$name)) {
            return false;
        }
        String this$registerNumber = this.getRegisterNumber();
        String other$registerNumber = other.getRegisterNumber();
        if (this$registerNumber == null ? other$registerNumber != null : !this$registerNumber.equals(other$registerNumber)) {
            return false;
        }
        String this$gender = this.getGender();
        String other$gender = other.getGender();
        if (this$gender == null ? other$gender != null : !this$gender.equals(other$gender)) {
            return false;
        }
        List<Long> this$batchIds = this.getBatchIds();
        List<Long> other$batchIds = other.getBatchIds();
        return !(this$batchIds == null ? other$batchIds != null : !((Object)this$batchIds).equals(other$batchIds));
    }

    @Generated
    protected boolean canEqual(Object other) {
        return other instanceof RegisterStudentRequest;
    }

    @Generated
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        result = result * 59 + (this.isHosteller() ? 79 : 97);
        result = result * 59 + (this.isEveningClassEnabled() ? 79 : 97);
        result = result * 59 + (this.isActive() ? 79 : 97);
        Long $departmentId = this.getDepartmentId();
        result = result * 59 + ($departmentId == null ? 43 : ((Object)$departmentId).hashCode());
        Integer $year = this.getYear();
        result = result * 59 + ($year == null ? 43 : ((Object)$year).hashCode());
        Long $sectionId = this.getSectionId();
        result = result * 59 + ($sectionId == null ? 43 : ((Object)$sectionId).hashCode());
        String $name = this.getName();
        result = result * 59 + ($name == null ? 43 : $name.hashCode());
        String $registerNumber = this.getRegisterNumber();
        result = result * 59 + ($registerNumber == null ? 43 : $registerNumber.hashCode());
        String $gender = this.getGender();
        result = result * 59 + ($gender == null ? 43 : $gender.hashCode());
        List<Long> $batchIds = this.getBatchIds();
        result = result * 59 + ($batchIds == null ? 43 : ((Object)$batchIds).hashCode());
        return result;
    }

    @Generated
    public String toString() {
        return "RegisterStudentRequest(name=" + this.getName() + ", registerNumber=" + this.getRegisterNumber() + ", gender=" + this.getGender() + ", departmentId=" + this.getDepartmentId() + ", year=" + this.getYear() + ", batchIds=" + String.valueOf(this.getBatchIds()) + ", sectionId=" + this.getSectionId() + ", hosteller=" + this.isHosteller() + ", eveningClassEnabled=" + this.isEveningClassEnabled() + ", active=" + this.isActive() + ")";
    }
}
