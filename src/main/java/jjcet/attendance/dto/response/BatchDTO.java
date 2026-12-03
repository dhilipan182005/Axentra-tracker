/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 */
package jjcet.attendance.dto.response;

import java.time.LocalDateTime;
import java.util.List;
import lombok.Generated;

public class BatchDTO {
    private Long id;
    private String name;
    private Integer batchYear;
    private String note;
    private List<DepartmentSummary> departments;
    private long studentCount;
    private boolean active;
    private LocalDateTime createdAt;

    @Generated
    public static BatchDTOBuilder builder() {
        return new BatchDTOBuilder();
    }

    @Generated
    public Long getId() {
        return this.id;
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
    public List<DepartmentSummary> getDepartments() {
        return this.departments;
    }

    @Generated
    public long getStudentCount() {
        return this.studentCount;
    }

    @Generated
    public boolean isActive() {
        return this.active;
    }

    @Generated
    public LocalDateTime getCreatedAt() {
        return this.createdAt;
    }

    @Generated
    public void setId(Long id) {
        this.id = id;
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
    public void setDepartments(List<DepartmentSummary> departments) {
        this.departments = departments;
    }

    @Generated
    public void setStudentCount(long studentCount) {
        this.studentCount = studentCount;
    }

    @Generated
    public void setActive(boolean active) {
        this.active = active;
    }

    @Generated
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Generated
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof BatchDTO)) {
            return false;
        }
        BatchDTO other = (BatchDTO)o;
        if (!other.canEqual(this)) {
            return false;
        }
        if (this.getStudentCount() != other.getStudentCount()) {
            return false;
        }
        if (this.isActive() != other.isActive()) {
            return false;
        }
        Long this$id = this.getId();
        Long other$id = other.getId();
        if (this$id == null ? other$id != null : !((Object)this$id).equals(other$id)) {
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
        List<DepartmentSummary> this$departments = this.getDepartments();
        List<DepartmentSummary> other$departments = other.getDepartments();
        if (this$departments == null ? other$departments != null : !((Object)this$departments).equals(other$departments)) {
            return false;
        }
        LocalDateTime this$createdAt = this.getCreatedAt();
        LocalDateTime other$createdAt = other.getCreatedAt();
        return !(this$createdAt == null ? other$createdAt != null : !((Object)this$createdAt).equals(other$createdAt));
    }

    @Generated
    protected boolean canEqual(Object other) {
        return other instanceof BatchDTO;
    }

    @Generated
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        long $studentCount = this.getStudentCount();
        result = result * 59 + (int)($studentCount >>> 32 ^ $studentCount);
        result = result * 59 + (this.isActive() ? 79 : 97);
        Long $id = this.getId();
        result = result * 59 + ($id == null ? 43 : ((Object)$id).hashCode());
        Integer $batchYear = this.getBatchYear();
        result = result * 59 + ($batchYear == null ? 43 : ((Object)$batchYear).hashCode());
        String $name = this.getName();
        result = result * 59 + ($name == null ? 43 : $name.hashCode());
        String $note = this.getNote();
        result = result * 59 + ($note == null ? 43 : $note.hashCode());
        List<DepartmentSummary> $departments = this.getDepartments();
        result = result * 59 + ($departments == null ? 43 : ((Object)$departments).hashCode());
        LocalDateTime $createdAt = this.getCreatedAt();
        result = result * 59 + ($createdAt == null ? 43 : ((Object)$createdAt).hashCode());
        return result;
    }

    @Generated
    public String toString() {
        return "BatchDTO(id=" + this.getId() + ", name=" + this.getName() + ", batchYear=" + this.getBatchYear() + ", note=" + this.getNote() + ", departments=" + String.valueOf(this.getDepartments()) + ", studentCount=" + this.getStudentCount() + ", active=" + this.isActive() + ", createdAt=" + String.valueOf(this.getCreatedAt()) + ")";
    }

    @Generated
    public BatchDTO(Long id, String name, Integer batchYear, String note, List<DepartmentSummary> departments, long studentCount, boolean active, LocalDateTime createdAt) {
        this.id = id;
        this.name = name;
        this.batchYear = batchYear;
        this.note = note;
        this.departments = departments;
        this.studentCount = studentCount;
        this.active = active;
        this.createdAt = createdAt;
    }

    @Generated
    public BatchDTO() {
    }

    @Generated
    public static class BatchDTOBuilder {
        @Generated
        private Long id;
        @Generated
        private String name;
        @Generated
        private Integer batchYear;
        @Generated
        private String note;
        @Generated
        private List<DepartmentSummary> departments;
        @Generated
        private long studentCount;
        @Generated
        private boolean active;
        @Generated
        private LocalDateTime createdAt;

        @Generated
        BatchDTOBuilder() {
        }

        @Generated
        public BatchDTOBuilder id(Long id) {
            this.id = id;
            return this;
        }

        @Generated
        public BatchDTOBuilder name(String name) {
            this.name = name;
            return this;
        }

        @Generated
        public BatchDTOBuilder batchYear(Integer batchYear) {
            this.batchYear = batchYear;
            return this;
        }

        @Generated
        public BatchDTOBuilder note(String note) {
            this.note = note;
            return this;
        }

        @Generated
        public BatchDTOBuilder departments(List<DepartmentSummary> departments) {
            this.departments = departments;
            return this;
        }

        @Generated
        public BatchDTOBuilder studentCount(long studentCount) {
            this.studentCount = studentCount;
            return this;
        }

        @Generated
        public BatchDTOBuilder active(boolean active) {
            this.active = active;
            return this;
        }

        @Generated
        public BatchDTOBuilder createdAt(LocalDateTime createdAt) {
            this.createdAt = createdAt;
            return this;
        }

        @Generated
        public BatchDTO build() {
            return new BatchDTO(this.id, this.name, this.batchYear, this.note, this.departments, this.studentCount, this.active, this.createdAt);
        }

        @Generated
        public String toString() {
            return "BatchDTO.BatchDTOBuilder(id=" + this.id + ", name=" + this.name + ", batchYear=" + this.batchYear + ", note=" + this.note + ", departments=" + String.valueOf(this.departments) + ", studentCount=" + this.studentCount + ", active=" + this.active + ", createdAt=" + String.valueOf(this.createdAt) + ")";
        }
    }

    public static class DepartmentSummary {
        private Long id;
        private String name;

        @Generated
        public static DepartmentSummaryBuilder builder() {
            return new DepartmentSummaryBuilder();
        }

        @Generated
        public Long getId() {
            return this.id;
        }

        @Generated
        public String getName() {
            return this.name;
        }

        @Generated
        public void setId(Long id) {
            this.id = id;
        }

        @Generated
        public void setName(String name) {
            this.name = name;
        }

        @Generated
        public boolean equals(Object o) {
            if (o == this) {
                return true;
            }
            if (!(o instanceof DepartmentSummary)) {
                return false;
            }
            DepartmentSummary other = (DepartmentSummary)o;
            if (!other.canEqual(this)) {
                return false;
            }
            Long this$id = this.getId();
            Long other$id = other.getId();
            if (this$id == null ? other$id != null : !((Object)this$id).equals(other$id)) {
                return false;
            }
            String this$name = this.getName();
            String other$name = other.getName();
            return !(this$name == null ? other$name != null : !this$name.equals(other$name));
        }

        @Generated
        protected boolean canEqual(Object other) {
            return other instanceof DepartmentSummary;
        }

        @Generated
        public int hashCode() {
            int PRIME = 59;
            int result = 1;
            Long $id = this.getId();
            result = result * 59 + ($id == null ? 43 : ((Object)$id).hashCode());
            String $name = this.getName();
            result = result * 59 + ($name == null ? 43 : $name.hashCode());
            return result;
        }

        @Generated
        public String toString() {
            return "BatchDTO.DepartmentSummary(id=" + this.getId() + ", name=" + this.getName() + ")";
        }

        @Generated
        public DepartmentSummary(Long id, String name) {
            this.id = id;
            this.name = name;
        }

        @Generated
        public DepartmentSummary() {
        }

        @Generated
        public static class DepartmentSummaryBuilder {
            @Generated
            private Long id;
            @Generated
            private String name;

            @Generated
            DepartmentSummaryBuilder() {
            }

            @Generated
            public DepartmentSummaryBuilder id(Long id) {
                this.id = id;
                return this;
            }

            @Generated
            public DepartmentSummaryBuilder name(String name) {
                this.name = name;
                return this;
            }

            @Generated
            public DepartmentSummary build() {
                return new DepartmentSummary(this.id, this.name);
            }

            @Generated
            public String toString() {
                return "BatchDTO.DepartmentSummary.DepartmentSummaryBuilder(id=" + this.id + ", name=" + this.name + ")";
            }
        }
    }
}
