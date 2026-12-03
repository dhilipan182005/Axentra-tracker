/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  jakarta.persistence.Column
 *  jakarta.persistence.Entity
 *  jakarta.persistence.GeneratedValue
 *  jakarta.persistence.GenerationType
 *  jakarta.persistence.Id
 *  jakarta.persistence.PrePersist
 *  jakarta.persistence.Table
 *  lombok.Generated
 */
package jjcet.attendance.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import lombok.Generated;

@Entity
@Table(name="csv_imports")
public class CsvImport {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @Column(name="file_hash", nullable=false, length=64)
    private String fileHash;
    @Column(name="imported_by", nullable=false, length=100)
    private String importedBy;
    @Column(name="status", nullable=false, length=20)
    private String status;
    @Column(name="total_rows", nullable=false)
    private int totalRows;
    @Column(name="new_students", nullable=false)
    private int newStudents;
    @Column(name="updated_students", nullable=false)
    private int updatedStudents;
    @Column(name="unchanged_students", nullable=false)
    private int unchangedStudents;
    @Column(name="new_departments", nullable=false)
    private int newDepartments;
    @Column(name="new_batches", nullable=false)
    private int newBatches;
    @Column(name="error_rows", nullable=false)
    private int errorRows;
    @Column(name="created_at", nullable=false)
    private LocalDateTime createdAt;
    @Column(name="completed_at")
    private LocalDateTime completedAt;

    @PrePersist
    protected void onCreate() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
    }

    @Generated
    private static int $default$totalRows() {
        return 0;
    }

    @Generated
    private static int $default$newStudents() {
        return 0;
    }

    @Generated
    private static int $default$updatedStudents() {
        return 0;
    }

    @Generated
    private static int $default$unchangedStudents() {
        return 0;
    }

    @Generated
    private static int $default$newDepartments() {
        return 0;
    }

    @Generated
    private static int $default$newBatches() {
        return 0;
    }

    @Generated
    private static int $default$errorRows() {
        return 0;
    }

    @Generated
    public static CsvImportBuilder builder() {
        return new CsvImportBuilder();
    }

    @Generated
    public Long getId() {
        return this.id;
    }

    @Generated
    public String getFileHash() {
        return this.fileHash;
    }

    @Generated
    public String getImportedBy() {
        return this.importedBy;
    }

    @Generated
    public String getStatus() {
        return this.status;
    }

    @Generated
    public int getTotalRows() {
        return this.totalRows;
    }

    @Generated
    public int getNewStudents() {
        return this.newStudents;
    }

    @Generated
    public int getUpdatedStudents() {
        return this.updatedStudents;
    }

    @Generated
    public int getUnchangedStudents() {
        return this.unchangedStudents;
    }

    @Generated
    public int getNewDepartments() {
        return this.newDepartments;
    }

    @Generated
    public int getNewBatches() {
        return this.newBatches;
    }

    @Generated
    public int getErrorRows() {
        return this.errorRows;
    }

    @Generated
    public LocalDateTime getCreatedAt() {
        return this.createdAt;
    }

    @Generated
    public LocalDateTime getCompletedAt() {
        return this.completedAt;
    }

    @Generated
    public void setId(Long id) {
        this.id = id;
    }

    @Generated
    public void setFileHash(String fileHash) {
        this.fileHash = fileHash;
    }

    @Generated
    public void setImportedBy(String importedBy) {
        this.importedBy = importedBy;
    }

    @Generated
    public void setStatus(String status) {
        this.status = status;
    }

    @Generated
    public void setTotalRows(int totalRows) {
        this.totalRows = totalRows;
    }

    @Generated
    public void setNewStudents(int newStudents) {
        this.newStudents = newStudents;
    }

    @Generated
    public void setUpdatedStudents(int updatedStudents) {
        this.updatedStudents = updatedStudents;
    }

    @Generated
    public void setUnchangedStudents(int unchangedStudents) {
        this.unchangedStudents = unchangedStudents;
    }

    @Generated
    public void setNewDepartments(int newDepartments) {
        this.newDepartments = newDepartments;
    }

    @Generated
    public void setNewBatches(int newBatches) {
        this.newBatches = newBatches;
    }

    @Generated
    public void setErrorRows(int errorRows) {
        this.errorRows = errorRows;
    }

    @Generated
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Generated
    public void setCompletedAt(LocalDateTime completedAt) {
        this.completedAt = completedAt;
    }

    @Generated
    public CsvImport() {
        this.totalRows = CsvImport.$default$totalRows();
        this.newStudents = CsvImport.$default$newStudents();
        this.updatedStudents = CsvImport.$default$updatedStudents();
        this.unchangedStudents = CsvImport.$default$unchangedStudents();
        this.newDepartments = CsvImport.$default$newDepartments();
        this.newBatches = CsvImport.$default$newBatches();
        this.errorRows = CsvImport.$default$errorRows();
    }

    @Generated
    public CsvImport(Long id, String fileHash, String importedBy, String status, int totalRows, int newStudents, int updatedStudents, int unchangedStudents, int newDepartments, int newBatches, int errorRows, LocalDateTime createdAt, LocalDateTime completedAt) {
        this.id = id;
        this.fileHash = fileHash;
        this.importedBy = importedBy;
        this.status = status;
        this.totalRows = totalRows;
        this.newStudents = newStudents;
        this.updatedStudents = updatedStudents;
        this.unchangedStudents = unchangedStudents;
        this.newDepartments = newDepartments;
        this.newBatches = newBatches;
        this.errorRows = errorRows;
        this.createdAt = createdAt;
        this.completedAt = completedAt;
    }

    @Generated
    public static class CsvImportBuilder {
        @Generated
        private Long id;
        @Generated
        private String fileHash;
        @Generated
        private String importedBy;
        @Generated
        private String status;
        @Generated
        private boolean totalRows$set;
        @Generated
        private int totalRows$value;
        @Generated
        private boolean newStudents$set;
        @Generated
        private int newStudents$value;
        @Generated
        private boolean updatedStudents$set;
        @Generated
        private int updatedStudents$value;
        @Generated
        private boolean unchangedStudents$set;
        @Generated
        private int unchangedStudents$value;
        @Generated
        private boolean newDepartments$set;
        @Generated
        private int newDepartments$value;
        @Generated
        private boolean newBatches$set;
        @Generated
        private int newBatches$value;
        @Generated
        private boolean errorRows$set;
        @Generated
        private int errorRows$value;
        @Generated
        private LocalDateTime createdAt;
        @Generated
        private LocalDateTime completedAt;

        @Generated
        CsvImportBuilder() {
        }

        @Generated
        public CsvImportBuilder id(Long id) {
            this.id = id;
            return this;
        }

        @Generated
        public CsvImportBuilder fileHash(String fileHash) {
            this.fileHash = fileHash;
            return this;
        }

        @Generated
        public CsvImportBuilder importedBy(String importedBy) {
            this.importedBy = importedBy;
            return this;
        }

        @Generated
        public CsvImportBuilder status(String status) {
            this.status = status;
            return this;
        }

        @Generated
        public CsvImportBuilder totalRows(int totalRows) {
            this.totalRows$value = totalRows;
            this.totalRows$set = true;
            return this;
        }

        @Generated
        public CsvImportBuilder newStudents(int newStudents) {
            this.newStudents$value = newStudents;
            this.newStudents$set = true;
            return this;
        }

        @Generated
        public CsvImportBuilder updatedStudents(int updatedStudents) {
            this.updatedStudents$value = updatedStudents;
            this.updatedStudents$set = true;
            return this;
        }

        @Generated
        public CsvImportBuilder unchangedStudents(int unchangedStudents) {
            this.unchangedStudents$value = unchangedStudents;
            this.unchangedStudents$set = true;
            return this;
        }

        @Generated
        public CsvImportBuilder newDepartments(int newDepartments) {
            this.newDepartments$value = newDepartments;
            this.newDepartments$set = true;
            return this;
        }

        @Generated
        public CsvImportBuilder newBatches(int newBatches) {
            this.newBatches$value = newBatches;
            this.newBatches$set = true;
            return this;
        }

        @Generated
        public CsvImportBuilder errorRows(int errorRows) {
            this.errorRows$value = errorRows;
            this.errorRows$set = true;
            return this;
        }

        @Generated
        public CsvImportBuilder createdAt(LocalDateTime createdAt) {
            this.createdAt = createdAt;
            return this;
        }

        @Generated
        public CsvImportBuilder completedAt(LocalDateTime completedAt) {
            this.completedAt = completedAt;
            return this;
        }

        @Generated
        public CsvImport build() {
            int totalRows$value = this.totalRows$value;
            if (!this.totalRows$set) {
                totalRows$value = CsvImport.$default$totalRows();
            }
            int newStudents$value = this.newStudents$value;
            if (!this.newStudents$set) {
                newStudents$value = CsvImport.$default$newStudents();
            }
            int updatedStudents$value = this.updatedStudents$value;
            if (!this.updatedStudents$set) {
                updatedStudents$value = CsvImport.$default$updatedStudents();
            }
            int unchangedStudents$value = this.unchangedStudents$value;
            if (!this.unchangedStudents$set) {
                unchangedStudents$value = CsvImport.$default$unchangedStudents();
            }
            int newDepartments$value = this.newDepartments$value;
            if (!this.newDepartments$set) {
                newDepartments$value = CsvImport.$default$newDepartments();
            }
            int newBatches$value = this.newBatches$value;
            if (!this.newBatches$set) {
                newBatches$value = CsvImport.$default$newBatches();
            }
            int errorRows$value = this.errorRows$value;
            if (!this.errorRows$set) {
                errorRows$value = CsvImport.$default$errorRows();
            }
            return new CsvImport(this.id, this.fileHash, this.importedBy, this.status, totalRows$value, newStudents$value, updatedStudents$value, unchangedStudents$value, newDepartments$value, newBatches$value, errorRows$value, this.createdAt, this.completedAt);
        }

        @Generated
        public String toString() {
            return "CsvImport.CsvImportBuilder(id=" + this.id + ", fileHash=" + this.fileHash + ", importedBy=" + this.importedBy + ", status=" + this.status + ", totalRows$value=" + this.totalRows$value + ", newStudents$value=" + this.newStudents$value + ", updatedStudents$value=" + this.updatedStudents$value + ", unchangedStudents$value=" + this.unchangedStudents$value + ", newDepartments$value=" + this.newDepartments$value + ", newBatches$value=" + this.newBatches$value + ", errorRows$value=" + this.errorRows$value + ", createdAt=" + String.valueOf(this.createdAt) + ", completedAt=" + String.valueOf(this.completedAt) + ")";
        }
    }
}
