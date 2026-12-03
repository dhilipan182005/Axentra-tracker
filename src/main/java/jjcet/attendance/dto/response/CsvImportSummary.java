/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 */
package jjcet.attendance.dto.response;

import java.util.List;
import jjcet.attendance.dto.response.CsvRowResult;
import lombok.Generated;

public class CsvImportSummary {
    private String fileHash;
    private int totalRows;
    private int newStudents;
    private int studentsToUpdate;
    private int unchangedStudents;
    private int newDepartments;
    private int newBatches;
    private int rowsWithErrors;
    private List<CsvRowResult> rows;

    @Generated
    public static CsvImportSummaryBuilder builder() {
        return new CsvImportSummaryBuilder();
    }

    @Generated
    public String getFileHash() {
        return this.fileHash;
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
    public int getStudentsToUpdate() {
        return this.studentsToUpdate;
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
    public int getRowsWithErrors() {
        return this.rowsWithErrors;
    }

    @Generated
    public List<CsvRowResult> getRows() {
        return this.rows;
    }

    @Generated
    public void setFileHash(String fileHash) {
        this.fileHash = fileHash;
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
    public void setStudentsToUpdate(int studentsToUpdate) {
        this.studentsToUpdate = studentsToUpdate;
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
    public void setRowsWithErrors(int rowsWithErrors) {
        this.rowsWithErrors = rowsWithErrors;
    }

    @Generated
    public void setRows(List<CsvRowResult> rows) {
        this.rows = rows;
    }

    @Generated
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof CsvImportSummary)) {
            return false;
        }
        CsvImportSummary other = (CsvImportSummary)o;
        if (!other.canEqual(this)) {
            return false;
        }
        if (this.getTotalRows() != other.getTotalRows()) {
            return false;
        }
        if (this.getNewStudents() != other.getNewStudents()) {
            return false;
        }
        if (this.getStudentsToUpdate() != other.getStudentsToUpdate()) {
            return false;
        }
        if (this.getUnchangedStudents() != other.getUnchangedStudents()) {
            return false;
        }
        if (this.getNewDepartments() != other.getNewDepartments()) {
            return false;
        }
        if (this.getNewBatches() != other.getNewBatches()) {
            return false;
        }
        if (this.getRowsWithErrors() != other.getRowsWithErrors()) {
            return false;
        }
        String this$fileHash = this.getFileHash();
        String other$fileHash = other.getFileHash();
        if (this$fileHash == null ? other$fileHash != null : !this$fileHash.equals(other$fileHash)) {
            return false;
        }
        List<CsvRowResult> this$rows = this.getRows();
        List<CsvRowResult> other$rows = other.getRows();
        return !(this$rows == null ? other$rows != null : !((Object)this$rows).equals(other$rows));
    }

    @Generated
    protected boolean canEqual(Object other) {
        return other instanceof CsvImportSummary;
    }

    @Generated
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        result = result * 59 + this.getTotalRows();
        result = result * 59 + this.getNewStudents();
        result = result * 59 + this.getStudentsToUpdate();
        result = result * 59 + this.getUnchangedStudents();
        result = result * 59 + this.getNewDepartments();
        result = result * 59 + this.getNewBatches();
        result = result * 59 + this.getRowsWithErrors();
        String $fileHash = this.getFileHash();
        result = result * 59 + ($fileHash == null ? 43 : $fileHash.hashCode());
        List<CsvRowResult> $rows = this.getRows();
        result = result * 59 + ($rows == null ? 43 : ((Object)$rows).hashCode());
        return result;
    }

    @Generated
    public String toString() {
        return "CsvImportSummary(fileHash=" + this.getFileHash() + ", totalRows=" + this.getTotalRows() + ", newStudents=" + this.getNewStudents() + ", studentsToUpdate=" + this.getStudentsToUpdate() + ", unchangedStudents=" + this.getUnchangedStudents() + ", newDepartments=" + this.getNewDepartments() + ", newBatches=" + this.getNewBatches() + ", rowsWithErrors=" + this.getRowsWithErrors() + ", rows=" + String.valueOf(this.getRows()) + ")";
    }

    @Generated
    public CsvImportSummary() {
    }

    @Generated
    public CsvImportSummary(String fileHash, int totalRows, int newStudents, int studentsToUpdate, int unchangedStudents, int newDepartments, int newBatches, int rowsWithErrors, List<CsvRowResult> rows) {
        this.fileHash = fileHash;
        this.totalRows = totalRows;
        this.newStudents = newStudents;
        this.studentsToUpdate = studentsToUpdate;
        this.unchangedStudents = unchangedStudents;
        this.newDepartments = newDepartments;
        this.newBatches = newBatches;
        this.rowsWithErrors = rowsWithErrors;
        this.rows = rows;
    }

    @Generated
    public static class CsvImportSummaryBuilder {
        @Generated
        private String fileHash;
        @Generated
        private int totalRows;
        @Generated
        private int newStudents;
        @Generated
        private int studentsToUpdate;
        @Generated
        private int unchangedStudents;
        @Generated
        private int newDepartments;
        @Generated
        private int newBatches;
        @Generated
        private int rowsWithErrors;
        @Generated
        private List<CsvRowResult> rows;

        @Generated
        CsvImportSummaryBuilder() {
        }

        @Generated
        public CsvImportSummaryBuilder fileHash(String fileHash) {
            this.fileHash = fileHash;
            return this;
        }

        @Generated
        public CsvImportSummaryBuilder totalRows(int totalRows) {
            this.totalRows = totalRows;
            return this;
        }

        @Generated
        public CsvImportSummaryBuilder newStudents(int newStudents) {
            this.newStudents = newStudents;
            return this;
        }

        @Generated
        public CsvImportSummaryBuilder studentsToUpdate(int studentsToUpdate) {
            this.studentsToUpdate = studentsToUpdate;
            return this;
        }

        @Generated
        public CsvImportSummaryBuilder unchangedStudents(int unchangedStudents) {
            this.unchangedStudents = unchangedStudents;
            return this;
        }

        @Generated
        public CsvImportSummaryBuilder newDepartments(int newDepartments) {
            this.newDepartments = newDepartments;
            return this;
        }

        @Generated
        public CsvImportSummaryBuilder newBatches(int newBatches) {
            this.newBatches = newBatches;
            return this;
        }

        @Generated
        public CsvImportSummaryBuilder rowsWithErrors(int rowsWithErrors) {
            this.rowsWithErrors = rowsWithErrors;
            return this;
        }

        @Generated
        public CsvImportSummaryBuilder rows(List<CsvRowResult> rows) {
            this.rows = rows;
            return this;
        }

        @Generated
        public CsvImportSummary build() {
            return new CsvImportSummary(this.fileHash, this.totalRows, this.newStudents, this.studentsToUpdate, this.unchangedStudents, this.newDepartments, this.newBatches, this.rowsWithErrors, this.rows);
        }

        @Generated
        public String toString() {
            return "CsvImportSummary.CsvImportSummaryBuilder(fileHash=" + this.fileHash + ", totalRows=" + this.totalRows + ", newStudents=" + this.newStudents + ", studentsToUpdate=" + this.studentsToUpdate + ", unchangedStudents=" + this.unchangedStudents + ", newDepartments=" + this.newDepartments + ", newBatches=" + this.newBatches + ", rowsWithErrors=" + this.rowsWithErrors + ", rows=" + String.valueOf(this.rows) + ")";
        }
    }
}
