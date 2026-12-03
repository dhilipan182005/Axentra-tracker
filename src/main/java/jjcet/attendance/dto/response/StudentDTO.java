/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 */
package jjcet.attendance.dto.response;

import java.util.List;
import lombok.Generated;

public class StudentDTO {
    private Long id;
    private String name;
    private String registerNo;
    private String email;
    private String gender;
    private String academicYear;
    private String type;
    private Long departmentId;
    private String departmentName;
    private Long sectionId;
    private String sectionName;
    private List<BatchSummary> batches;
    private boolean eveningClassEnabled;
    private boolean active;

    @Generated
    public static StudentDTOBuilder builder() {
        return new StudentDTOBuilder();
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
    public String getRegisterNo() {
        return this.registerNo;
    }

    @Generated
    public String getEmail() {
        return this.email;
    }

    @Generated
    public String getGender() {
        return this.gender;
    }

    @Generated
    public String getAcademicYear() {
        return this.academicYear;
    }

    @Generated
    public String getType() {
        return this.type;
    }

    @Generated
    public Long getDepartmentId() {
        return this.departmentId;
    }

    @Generated
    public String getDepartmentName() {
        return this.departmentName;
    }

    @Generated
    public Long getSectionId() {
        return this.sectionId;
    }

    @Generated
    public String getSectionName() {
        return this.sectionName;
    }

    @Generated
    public List<BatchSummary> getBatches() {
        return this.batches;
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
    public void setId(Long id) {
        this.id = id;
    }

    @Generated
    public void setName(String name) {
        this.name = name;
    }

    @Generated
    public void setRegisterNo(String registerNo) {
        this.registerNo = registerNo;
    }

    @Generated
    public void setEmail(String email) {
        this.email = email;
    }

    @Generated
    public void setGender(String gender) {
        this.gender = gender;
    }

    @Generated
    public void setAcademicYear(String academicYear) {
        this.academicYear = academicYear;
    }

    @Generated
    public void setType(String type) {
        this.type = type;
    }

    @Generated
    public void setDepartmentId(Long departmentId) {
        this.departmentId = departmentId;
    }

    @Generated
    public void setDepartmentName(String departmentName) {
        this.departmentName = departmentName;
    }

    @Generated
    public void setSectionId(Long sectionId) {
        this.sectionId = sectionId;
    }

    @Generated
    public void setSectionName(String sectionName) {
        this.sectionName = sectionName;
    }

    @Generated
    public void setBatches(List<BatchSummary> batches) {
        this.batches = batches;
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
        if (!(o instanceof StudentDTO)) {
            return false;
        }
        StudentDTO other = (StudentDTO)o;
        if (!other.canEqual(this)) {
            return false;
        }
        if (this.isEveningClassEnabled() != other.isEveningClassEnabled()) {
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
        Long this$departmentId = this.getDepartmentId();
        Long other$departmentId = other.getDepartmentId();
        if (this$departmentId == null ? other$departmentId != null : !((Object)this$departmentId).equals(other$departmentId)) {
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
        String this$registerNo = this.getRegisterNo();
        String other$registerNo = other.getRegisterNo();
        if (this$registerNo == null ? other$registerNo != null : !this$registerNo.equals(other$registerNo)) {
            return false;
        }
        String this$email = this.getEmail();
        String other$email = other.getEmail();
        if (this$email == null ? other$email != null : !this$email.equals(other$email)) {
            return false;
        }
        String this$gender = this.getGender();
        String other$gender = other.getGender();
        if (this$gender == null ? other$gender != null : !this$gender.equals(other$gender)) {
            return false;
        }
        String this$academicYear = this.getAcademicYear();
        String other$academicYear = other.getAcademicYear();
        if (this$academicYear == null ? other$academicYear != null : !this$academicYear.equals(other$academicYear)) {
            return false;
        }
        String this$type = this.getType();
        String other$type = other.getType();
        if (this$type == null ? other$type != null : !this$type.equals(other$type)) {
            return false;
        }
        String this$departmentName = this.getDepartmentName();
        String other$departmentName = other.getDepartmentName();
        if (this$departmentName == null ? other$departmentName != null : !this$departmentName.equals(other$departmentName)) {
            return false;
        }
        String this$sectionName = this.getSectionName();
        String other$sectionName = other.getSectionName();
        if (this$sectionName == null ? other$sectionName != null : !this$sectionName.equals(other$sectionName)) {
            return false;
        }
        List<BatchSummary> this$batches = this.getBatches();
        List<BatchSummary> other$batches = other.getBatches();
        return !(this$batches == null ? other$batches != null : !((Object)this$batches).equals(other$batches));
    }

    @Generated
    protected boolean canEqual(Object other) {
        return other instanceof StudentDTO;
    }

    @Generated
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        result = result * 59 + (this.isEveningClassEnabled() ? 79 : 97);
        result = result * 59 + (this.isActive() ? 79 : 97);
        Long $id = this.getId();
        result = result * 59 + ($id == null ? 43 : ((Object)$id).hashCode());
        Long $departmentId = this.getDepartmentId();
        result = result * 59 + ($departmentId == null ? 43 : ((Object)$departmentId).hashCode());
        Long $sectionId = this.getSectionId();
        result = result * 59 + ($sectionId == null ? 43 : ((Object)$sectionId).hashCode());
        String $name = this.getName();
        result = result * 59 + ($name == null ? 43 : $name.hashCode());
        String $registerNo = this.getRegisterNo();
        result = result * 59 + ($registerNo == null ? 43 : $registerNo.hashCode());
        String $email = this.getEmail();
        result = result * 59 + ($email == null ? 43 : $email.hashCode());
        String $gender = this.getGender();
        result = result * 59 + ($gender == null ? 43 : $gender.hashCode());
        String $academicYear = this.getAcademicYear();
        result = result * 59 + ($academicYear == null ? 43 : $academicYear.hashCode());
        String $type = this.getType();
        result = result * 59 + ($type == null ? 43 : $type.hashCode());
        String $departmentName = this.getDepartmentName();
        result = result * 59 + ($departmentName == null ? 43 : $departmentName.hashCode());
        String $sectionName = this.getSectionName();
        result = result * 59 + ($sectionName == null ? 43 : $sectionName.hashCode());
        List<BatchSummary> $batches = this.getBatches();
        result = result * 59 + ($batches == null ? 43 : ((Object)$batches).hashCode());
        return result;
    }

    @Generated
    public String toString() {
        return "StudentDTO(id=" + this.getId() + ", name=" + this.getName() + ", registerNo=" + this.getRegisterNo() + ", email=" + this.getEmail() + ", gender=" + this.getGender() + ", academicYear=" + this.getAcademicYear() + ", type=" + this.getType() + ", departmentId=" + this.getDepartmentId() + ", departmentName=" + this.getDepartmentName() + ", sectionId=" + this.getSectionId() + ", sectionName=" + this.getSectionName() + ", batches=" + String.valueOf(this.getBatches()) + ", eveningClassEnabled=" + this.isEveningClassEnabled() + ", active=" + this.isActive() + ")";
    }

    @Generated
    public StudentDTO(Long id, String name, String registerNo, String email, String gender, String academicYear, String type, Long departmentId, String departmentName, Long sectionId, String sectionName, List<BatchSummary> batches, boolean eveningClassEnabled, boolean active) {
        this.id = id;
        this.name = name;
        this.registerNo = registerNo;
        this.email = email;
        this.gender = gender;
        this.academicYear = academicYear;
        this.type = type;
        this.departmentId = departmentId;
        this.departmentName = departmentName;
        this.sectionId = sectionId;
        this.sectionName = sectionName;
        this.batches = batches;
        this.eveningClassEnabled = eveningClassEnabled;
        this.active = active;
    }

    @Generated
    public StudentDTO() {
    }

    @Generated
    public static class StudentDTOBuilder {
        @Generated
        private Long id;
        @Generated
        private String name;
        @Generated
        private String registerNo;
        @Generated
        private String email;
        @Generated
        private String gender;
        @Generated
        private String academicYear;
        @Generated
        private String type;
        @Generated
        private Long departmentId;
        @Generated
        private String departmentName;
        @Generated
        private Long sectionId;
        @Generated
        private String sectionName;
        @Generated
        private List<BatchSummary> batches;
        @Generated
        private boolean eveningClassEnabled;
        @Generated
        private boolean active;

        @Generated
        StudentDTOBuilder() {
        }

        @Generated
        public StudentDTOBuilder id(Long id) {
            this.id = id;
            return this;
        }

        @Generated
        public StudentDTOBuilder name(String name) {
            this.name = name;
            return this;
        }

        @Generated
        public StudentDTOBuilder registerNo(String registerNo) {
            this.registerNo = registerNo;
            return this;
        }

        @Generated
        public StudentDTOBuilder email(String email) {
            this.email = email;
            return this;
        }

        @Generated
        public StudentDTOBuilder gender(String gender) {
            this.gender = gender;
            return this;
        }

        @Generated
        public StudentDTOBuilder academicYear(String academicYear) {
            this.academicYear = academicYear;
            return this;
        }

        @Generated
        public StudentDTOBuilder type(String type) {
            this.type = type;
            return this;
        }

        @Generated
        public StudentDTOBuilder departmentId(Long departmentId) {
            this.departmentId = departmentId;
            return this;
        }

        @Generated
        public StudentDTOBuilder departmentName(String departmentName) {
            this.departmentName = departmentName;
            return this;
        }

        @Generated
        public StudentDTOBuilder sectionId(Long sectionId) {
            this.sectionId = sectionId;
            return this;
        }

        @Generated
        public StudentDTOBuilder sectionName(String sectionName) {
            this.sectionName = sectionName;
            return this;
        }

        @Generated
        public StudentDTOBuilder batches(List<BatchSummary> batches) {
            this.batches = batches;
            return this;
        }

        @Generated
        public StudentDTOBuilder eveningClassEnabled(boolean eveningClassEnabled) {
            this.eveningClassEnabled = eveningClassEnabled;
            return this;
        }

        @Generated
        public StudentDTOBuilder active(boolean active) {
            this.active = active;
            return this;
        }

        @Generated
        public StudentDTO build() {
            return new StudentDTO(this.id, this.name, this.registerNo, this.email, this.gender, this.academicYear, this.type, this.departmentId, this.departmentName, this.sectionId, this.sectionName, this.batches, this.eveningClassEnabled, this.active);
        }

        @Generated
        public String toString() {
            return "StudentDTO.StudentDTOBuilder(id=" + this.id + ", name=" + this.name + ", registerNo=" + this.registerNo + ", email=" + this.email + ", gender=" + this.gender + ", academicYear=" + this.academicYear + ", type=" + this.type + ", departmentId=" + this.departmentId + ", departmentName=" + this.departmentName + ", sectionId=" + this.sectionId + ", sectionName=" + this.sectionName + ", batches=" + String.valueOf(this.batches) + ", eveningClassEnabled=" + this.eveningClassEnabled + ", active=" + this.active + ")";
        }
    }

    public static class BatchSummary {
        private Long id;
        private String name;

        @Generated
        public static BatchSummaryBuilder builder() {
            return new BatchSummaryBuilder();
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
            if (!(o instanceof BatchSummary)) {
                return false;
            }
            BatchSummary other = (BatchSummary)o;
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
            return other instanceof BatchSummary;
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
            return "StudentDTO.BatchSummary(id=" + this.getId() + ", name=" + this.getName() + ")";
        }

        @Generated
        public BatchSummary(Long id, String name) {
            this.id = id;
            this.name = name;
        }

        @Generated
        public BatchSummary() {
        }

        @Generated
        public static class BatchSummaryBuilder {
            @Generated
            private Long id;
            @Generated
            private String name;

            @Generated
            BatchSummaryBuilder() {
            }

            @Generated
            public BatchSummaryBuilder id(Long id) {
                this.id = id;
                return this;
            }

            @Generated
            public BatchSummaryBuilder name(String name) {
                this.name = name;
                return this;
            }

            @Generated
            public BatchSummary build() {
                return new BatchSummary(this.id, this.name);
            }

            @Generated
            public String toString() {
                return "StudentDTO.BatchSummary.BatchSummaryBuilder(id=" + this.id + ", name=" + this.name + ")";
            }
        }
    }
}
