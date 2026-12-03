/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  jakarta.validation.constraints.NotBlank
 *  lombok.Generated
 */
package jjcet.attendance.dto.request;

import jakarta.validation.constraints.NotBlank;
import java.util.List;
import lombok.Generated;

public class BatchRequest {
    @NotBlank(message="Batch name is required")
    private @NotBlank(message="Batch name is required") String name;
    private Integer batchYear;
    private String note;
    private List<Long> departmentIds;

    @Generated
    public BatchRequest() {
    }

    @Generated
    public String getName() {
        return this.name;
    }

    @Generated
    public Integer getBatchYear() {
        return this.batchYear;
    }

    @Generated
    public String getNote() {
        return this.note;
    }

    @Generated
    public List<Long> getDepartmentIds() {
        return this.departmentIds;
    }

    @Generated
    public void setName(String name) {
        this.name = name;
    }

    @Generated
    public void setBatchYear(Integer batchYear) {
        this.batchYear = batchYear;
    }

    @Generated
    public void setNote(String note) {
        this.note = note;
    }

    @Generated
    public void setDepartmentIds(List<Long> departmentIds) {
        this.departmentIds = departmentIds;
    }

    @Generated
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof BatchRequest)) {
            return false;
        }
        BatchRequest other = (BatchRequest)o;
        if (!other.canEqual(this)) {
            return false;
        }
        Integer this$batchYear = this.getBatchYear();
        Integer other$batchYear = other.getBatchYear();
        if (this$batchYear == null ? other$batchYear != null : !((Object)this$batchYear).equals(other$batchYear)) {
            return false;
        }
        String this$name = this.getName();
        String other$name = other.getName();
        if (this$name == null ? other$name != null : !this$name.equals(other$name)) {
            return false;
        }
        String this$note = this.getNote();
        String other$note = other.getNote();
        if (this$note == null ? other$note != null : !this$note.equals(other$note)) {
            return false;
        }
        List<Long> this$departmentIds = this.getDepartmentIds();
        List<Long> other$departmentIds = other.getDepartmentIds();
        return !(this$departmentIds == null ? other$departmentIds != null : !((Object)this$departmentIds).equals(other$departmentIds));
    }

    @Generated
    protected boolean canEqual(Object other) {
        return other instanceof BatchRequest;
    }

    @Generated
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        Integer $batchYear = this.getBatchYear();
        result = result * 59 + ($batchYear == null ? 43 : ((Object)$batchYear).hashCode());
        String $name = this.getName();
        result = result * 59 + ($name == null ? 43 : $name.hashCode());
        String $note = this.getNote();
        result = result * 59 + ($note == null ? 43 : $note.hashCode());
        List<Long> $departmentIds = this.getDepartmentIds();
        result = result * 59 + ($departmentIds == null ? 43 : ((Object)$departmentIds).hashCode());
        return result;
    }

    @Generated
    public String toString() {
        return "BatchRequest(name=" + this.getName() + ", batchYear=" + this.getBatchYear() + ", note=" + this.getNote() + ", departmentIds=" + String.valueOf(this.getDepartmentIds()) + ")";
    }
}
