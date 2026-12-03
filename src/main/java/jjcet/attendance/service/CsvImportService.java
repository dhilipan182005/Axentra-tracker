/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.http.HttpStatus
 *  org.springframework.stereotype.Service
 *  org.springframework.transaction.annotation.Transactional
 *  org.springframework.web.multipart.MultipartFile
 */
package jjcet.attendance.service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import jjcet.attendance.dto.response.CsvImportSummary;
import jjcet.attendance.dto.response.CsvRowResult;
import jjcet.attendance.entity.Batch;
import jjcet.attendance.entity.BatchDepartment;
import jjcet.attendance.entity.CsvImport;
import jjcet.attendance.entity.Department;
import jjcet.attendance.entity.Section;
import jjcet.attendance.entity.Student;
import jjcet.attendance.entity.StudentBatch;
import jjcet.attendance.exception.CustomException;
import jjcet.attendance.repository.BatchDepartmentRepository;
import jjcet.attendance.repository.BatchRepository;
import jjcet.attendance.repository.CsvImportRepository;
import jjcet.attendance.repository.DepartmentRepository;
import jjcet.attendance.repository.SectionRepository;
import jjcet.attendance.repository.StudentBatchRepository;
import jjcet.attendance.repository.StudentRepository;
import jjcet.attendance.service.AuditService;
import jjcet.attendance.service.RegistrationNumberService;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
public class CsvImportService {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(CsvImportService.class);
    private final RegistrationNumberService registrationNumberService;
    private final StudentRepository studentRepository;
    private final DepartmentRepository departmentRepository;
    private final BatchRepository batchRepository;
    private final SectionRepository sectionRepository;
    private final CsvImportRepository csvImportRepository;
    private final AuditService auditService;
    private final BatchDepartmentRepository batchDepartmentRepository;
    private final StudentBatchRepository studentBatchRepository;
    private static final List<String> REQUIRED_HEADERS = List.of("register_number", "student_name", "gender", "department", "batch", "hostel", "evening_class");

    public CsvImportSummary preview(MultipartFile file) {
        List<CsvRow> rows = this.parseCsv(file);
        return this.process(rows, true, null);
    }

    @Transactional
    public CsvImportSummary confirm(MultipartFile file) {
        List<CsvRow> rows = this.parseCsv(file);
        String fileHash = this.computeHash(rows);
        CsvImport importRecord = CsvImport.builder().fileHash(fileHash).importedBy(this.auditService.getCurrentUserEmail()).status("STARTED").totalRows(rows.size()).build();
        this.csvImportRepository.save(importRecord);
        this.auditService.logAction("CSV_IMPORT_STARTED: " + rows.size() + " rows, file hash " + fileHash.substring(0, 12) + "...");
        log.info("CSV import started for {} rows by user {}", (Object)rows.size(), (Object)importRecord.getImportedBy());
        try {
            CsvImportSummary summary = this.process(rows, false, importRecord);
            importRecord.setStatus("COMPLETED");
            importRecord.setNewStudents(summary.getNewStudents());
            importRecord.setUpdatedStudents(summary.getStudentsToUpdate());
            importRecord.setUnchangedStudents(summary.getUnchangedStudents());
            importRecord.setNewDepartments(summary.getNewDepartments());
            importRecord.setNewBatches(summary.getNewBatches());
            importRecord.setErrorRows(summary.getRowsWithErrors());
            importRecord.setCompletedAt(LocalDateTime.now());
            this.csvImportRepository.save(importRecord);
            this.auditService.logAction("CSV_IMPORT_COMPLETED: " + summary.getNewStudents() + " new, " + summary.getStudentsToUpdate() + " updated, " + summary.getUnchangedStudents() + " unchanged, " + summary.getNewDepartments() + " new departments, " + summary.getNewBatches() + " new batches, " + summary.getRowsWithErrors() + " errors");
            log.info("CSV import completed: {} new students, {} updated, {} unchanged, {} new departments, {} new batches, {} errors", new Object[]{summary.getNewStudents(), summary.getStudentsToUpdate(), summary.getUnchangedStudents(), summary.getNewDepartments(), summary.getNewBatches(), summary.getRowsWithErrors()});
            return summary;
        }
        catch (RuntimeException e) {
            importRecord.setStatus("FAILED");
            importRecord.setCompletedAt(LocalDateTime.now());
            this.csvImportRepository.save(importRecord);
            this.auditService.logAction("CSV_IMPORT_FAILED: " + e.getMessage());
            log.error("CSV import failed: {}", (Object)e.getMessage());
            throw e;
        }
    }

    public String csvTemplate() {
        return "register_number,student_name,gender,department,section,batch,hostel,evening_class\n811323106013,Dhilipan S,Male,ECE,ECE-A,Python Training|Placement Training,No,No\n811324205027,Student Two,Female,CSE,CSE-A,Placement Training,Yes,No\n";
    }

    private CsvImportSummary process(List<CsvRow> rows, boolean dryRun, CsvImport importRecord) {
        ArrayList<CsvRowResult> results = new ArrayList<CsvRowResult>();
        int newStudents = 0;
        int updated = 0;
        int unchanged = 0;
        int newDepartments = 0;
        int newBatches = 0;
        int errors = 0;
        HashMap<String, Department> departmentsSeenThisRun = new HashMap<String, Department>();
        HashMap<String, Batch> batchesSeenThisRun = new HashMap<String, Batch>();
        HashSet<String> registrationNumbersSeenThisRun = new HashSet<String>();
        for (CsvRow row : rows) {
            try {
                CsvRowResult result = this.processRow(row, dryRun, departmentsSeenThisRun, batchesSeenThisRun, registrationNumbersSeenThisRun);
                results.add(result);
                switch (result.getStatus()) {
                    case "NEW_STUDENT": {
                        ++newStudents;
                        break;
                    }
                    case "UPDATE_EXISTING_STUDENT": {
                        ++updated;
                        break;
                    }
                    case "UNCHANGED_STUDENT": {
                        ++unchanged;
                        break;
                    }
                    default: {
                        ++errors;
                    }
                }
                if ("true".equals(row.extra.get("_newDepartment"))) {
                    ++newDepartments;
                }
                if (!"true".equals(row.extra.get("_newBatch"))) continue;
                ++newBatches;
            }
            catch (CustomException e) {
                ++errors;
                results.add(CsvRowResult.builder().rowNumber(row.rowNumber).registerNumber(row.registerNumber).studentName(row.studentName).departmentCode(row.department).departmentName(row.department).status("ROW_ERROR").errorCode(e.getErrorCode()).message(e.getMessage()).build());
            }
        }
        return CsvImportSummary.builder().fileHash(importRecord != null ? importRecord.getFileHash() : this.computeHash(rows)).totalRows(rows.size()).newStudents(newStudents).studentsToUpdate(updated).unchangedStudents(unchanged).newDepartments(newDepartments).newBatches(newBatches).rowsWithErrors(errors).rows(results).build();
    }

    private CsvRowResult processRow(CsvRow row, boolean dryRun, Map<String, Department> departmentsSeenThisRun, Map<String, Batch> batchesSeenThisRun, Set<String> registrationNumbersSeenThisRun) {
        String message;
        String status;
        if (row.registerNumber == null || row.registerNumber.isBlank()) {
            throw new CustomException("Registration number is required.", HttpStatus.BAD_REQUEST);
        }
        if (row.studentName == null || row.studentName.isBlank()) {
            throw new CustomException("Student name is required.", HttpStatus.BAD_REQUEST);
        }
        if (row.department == null || row.department.isBlank()) {
            throw new CustomException("Department is required.", HttpStatus.BAD_REQUEST);
        }
        if (row.batch == null || row.batch.isBlank()) {
            throw new CustomException("Batch is required.", HttpStatus.BAD_REQUEST);
        }
        RegistrationNumberService.ParsedRegistrationNumber parsed = this.registrationNumberService.parse(row.registerNumber);
        if (!registrationNumbersSeenThisRun.add(parsed.registrationNumber)) {
            throw new CustomException("Duplicate registration number within this file.", HttpStatus.BAD_REQUEST);
        }
        String deptLookup = row.department.trim();
        Department department = departmentsSeenThisRun.get(deptLookup);
        boolean isNewDepartment = false;
        if (department == null && (department = (Department)this.departmentRepository.findByDepartmentCode(deptLookup).orElse(null)) == null) {
            department = this.departmentRepository.findAll().stream().filter(d -> d.getName().equalsIgnoreCase(deptLookup) || d.getDepartmentCode().equalsIgnoreCase(deptLookup)).findFirst().orElse(null);
        }
        if (department == null) {
            throw new CustomException("Department '" + deptLookup + "' does not exist.", HttpStatus.BAD_REQUEST);
        }
        if (department.getId() != null) {
            departmentsSeenThisRun.put(deptLookup, department);
        }
        Long resolvedDeptId = department.getId();
        Optional<Student> existingOpt = this.studentRepository.findByRegisterNumberIgnoreCase(parsed.registrationNumber);
        Integer studentYear = null;
        if (existingOpt.isPresent() && existingOpt.get().getAcademicYear() != null) {
            studentYear = existingOpt.get().getAcademicYear();
        } else if (parsed != null) {
            int currentYear = LocalDate.now().getYear();
            int currentMonth = LocalDate.now().getMonthValue();
            int academicYearStart = currentMonth >= 6 ? currentYear : currentYear - 1;
            int calculated = academicYearStart - parsed.admissionYear + 1;
            if (calculated >= 1 && calculated <= 4) {
                studentYear = calculated;
            }
        }
        Integer targetStudentYear = studentYear;
        ArrayList<Batch> resolvedBatches = new ArrayList<Batch>();
        for (String rawBatchName : row.batch.split("\\|")) {
            String batchLookup = rawBatchName.trim();
            if (batchLookup.isEmpty()) continue;
            String batchKey = (batchLookup + "_" + String.valueOf(studentYear != null ? studentYear : "all")).toLowerCase();
            Batch batch = batchesSeenThisRun.get(batchKey);
            if (batch == null) {
                List<Batch> matches = this.batchRepository.findByNameIgnoreCase(batchLookup);
                if (matches.isEmpty()) {
                    throw new CustomException("Batch '" + batchLookup + "' does not exist.", HttpStatus.BAD_REQUEST);
                }
                if (matches.size() == 1) {
                    batch = matches.get(0);
                } else {
                    if (studentYear != null) {
                        List<Batch> yearMatches = matches.stream().filter(b -> targetStudentYear.equals(b.getBatchYear())).toList();
                        if (yearMatches.size() == 1) {
                            batch = yearMatches.get(0);
                        } else {
                            List<Batch> allYears = matches.stream().filter(b -> b.getBatchYear() == null).toList();
                            if (allYears.size() == 1) {
                                batch = allYears.get(0);
                            }
                        }
                    }
                    if (batch == null) {
                        throw new CustomException("Batch '" + batchLookup + "' matches more than one year and year cannot decide.", HttpStatus.BAD_REQUEST);
                    }
                }
            }
            if (resolvedDeptId != null) {
                boolean restrictedToOtherDepartments;
                List<BatchDepartment> restrictions = this.batchDepartmentRepository.findByBatch(batch);
                boolean bl = restrictedToOtherDepartments = !restrictions.isEmpty() && restrictions.stream().noneMatch(bd -> bd.getDepartment().getId().equals(resolvedDeptId));
                if (restrictedToOtherDepartments) {
                    throw new CustomException("Batch '" + batchLookup + "' is not available for department '" + deptLookup + "'.", HttpStatus.BAD_REQUEST);
                }
            }
            if (batch.getId() != null) {
                batchesSeenThisRun.put(batchKey, batch);
            }
            resolvedBatches.add(batch);
        }
        if (resolvedBatches.isEmpty()) {
            throw new CustomException("Batch is required.", HttpStatus.BAD_REQUEST);
        }
        Section section = null;
        if (row.section != null && !row.section.isBlank()) {
            section = this.sectionRepository.findBySectionNameIgnoreCaseAndDepartmentId(row.section.trim(), department.getId()).orElseThrow(() -> new CustomException("Section '" + row.section.trim() + "' does not exist in department '" + deptLookup + "'.", HttpStatus.BAD_REQUEST));
        }
        boolean hosteller = this.parseYesNo(row.hostel, "hostel");
        boolean eveningClassEnabled = this.parseYesNo(row.eveningClass, "evening_class");
        String normalizedStudentName = row.studentName.trim().toUpperCase();
        if (existingOpt.isEmpty()) {
            status = "NEW_STUDENT";
            message = "New student will be added.";
            if (!dryRun) {
                Student student = Student.builder().studentName(normalizedStudentName).registerNumber(parsed.registrationNumber).gender(row.gender != null ? row.gender.trim() : null).department(department).section(section).academicYear(studentYear != null ? studentYear : 1).hosteller(hosteller).eveningClassEnabled(eveningClassEnabled).active(true).build();
                Student savedStudent = (Student)this.studentRepository.save(student);
                for (Batch resolvedBatch : resolvedBatches) {
                    this.studentBatchRepository.save(StudentBatch.builder().student(savedStudent).batch(resolvedBatch).build());
                }
                this.auditService.logAction("STUDENT_CREATED_BY_CSV: Register " + parsed.registrationNumber);
            }
        } else {
            Student existing = existingOpt.get();
            if (existing.getDepartment() != null && !existing.getDepartment().getId().equals(department.getId())) {
                throw new CustomException("Student already exists but belongs to a different department.", HttpStatus.BAD_REQUEST);
            }
            boolean nameChanged = !normalizedStudentName.equals(existing.getStudentName());
            boolean genderChanged = row.gender != null && !row.gender.trim().equalsIgnoreCase(existing.getGender());
            boolean hostelChanged = existing.isHosteller() != hosteller;
            boolean eveningChanged = !Objects.equals(existing.getEveningClassEnabled(), eveningClassEnabled);
            boolean sectionChanged = section != null && (existing.getSection() == null || !existing.getSection().getId().equals(section.getId()));
            ArrayList<Batch> newMemberships = new ArrayList<Batch>();
            for (Batch resolvedBatch : resolvedBatches) {
                if (this.studentBatchRepository.existsByStudentAndBatch(existing, resolvedBatch)) continue;
                newMemberships.add(resolvedBatch);
            }
            if (!(nameChanged || genderChanged || hostelChanged || eveningChanged || sectionChanged || !newMemberships.isEmpty())) {
                status = "UNCHANGED_STUDENT";
                message = "No changes.";
            } else {
                status = "UPDATE_EXISTING_STUDENT";
                String string = message = newMemberships.isEmpty() ? "Student details will be updated." : "Student details will be updated; added to " + newMemberships.size() + " new batch(es) (existing memberships kept).";
                if (!dryRun) {
                    String oldName = existing.getStudentName();
                    existing.setStudentName(normalizedStudentName);
                    if (row.gender != null) {
                        existing.setGender(row.gender.trim());
                    }
                    if (hostelChanged) {
                        existing.setHosteller(hosteller);
                    }
                    if (eveningChanged) {
                        existing.setEveningClassEnabled(eveningClassEnabled);
                    }
                    if (sectionChanged) {
                        existing.setSection(section);
                    }
                    this.studentRepository.save(existing);
                    for (Batch newBatch : newMemberships) {
                        this.studentBatchRepository.save(StudentBatch.builder().student(existing).batch(newBatch).build());
                    }
                    this.auditService.logAction("STUDENT_UPDATED_BY_CSV: Register " + parsed.registrationNumber);
                }
            }
        }
        if (isNewDepartment) {
            row.extra.put("_newDepartment", "true");
        }
        return CsvRowResult.builder().rowNumber(row.rowNumber).registerNumber(parsed.registrationNumber).studentName(normalizedStudentName).departmentCode(department.getDepartmentCode()).departmentName(department.getName()).status(status).message(message).build();
    }

    private List<CsvRow> parseCsv(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new CustomException("Please select a CSV file.", HttpStatus.BAD_REQUEST, "CSV_INVALID");
        }
        ArrayList<String[]> lines = new ArrayList<String[]>();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8));){
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) continue;
                lines.add(this.splitCsvLine(line));
            }
        }
        catch (IOException e) {
            throw new CustomException("Could not read the CSV file.", HttpStatus.BAD_REQUEST, "CSV_INVALID");
        }
        if (lines.isEmpty()) {
            throw new CustomException("The CSV file is empty.", HttpStatus.BAD_REQUEST, "CSV_INVALID");
        }
        String[] header = (String[])lines.get(0);
        HashMap<String, Integer> headerIndex = new HashMap<String, Integer>();
        for (int i = 0; i < header.length; ++i) {
            headerIndex.put(header[i].trim().toLowerCase(), i);
        }
        for (String required : REQUIRED_HEADERS) {
            if (headerIndex.containsKey(required)) continue;
            throw new CustomException("CSV file is missing the required column: " + required, HttpStatus.BAD_REQUEST, "CSV_INVALID");
        }
        ArrayList<CsvRow> rows = new ArrayList<CsvRow>();
        for (int i = 1; i < lines.size(); ++i) {
            String[] cols = (String[])lines.get(i);
            CsvRow row = new CsvRow();
            row.rowNumber = i + 1;
            row.registerNumber = this.valueAt(cols, headerIndex, "register_number");
            row.studentName = this.valueAt(cols, headerIndex, "student_name");
            row.gender = this.valueAt(cols, headerIndex, "gender");
            row.department = this.valueAt(cols, headerIndex, "department");
            row.section = this.valueAt(cols, headerIndex, "section");
            row.batch = this.valueAt(cols, headerIndex, "batch");
            row.hostel = this.valueAt(cols, headerIndex, "hostel");
            row.eveningClass = this.valueAt(cols, headerIndex, "evening_class");
            rows.add(row);
        }
        return rows;
    }

    private String valueAt(String[] cols, Map<String, Integer> headerIndex, String key) {
        Integer idx = headerIndex.get(key);
        if (idx == null || idx >= cols.length) {
            return null;
        }
        return cols[idx].trim();
    }

    private boolean parseYesNo(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            return false;
        }
        String v = value.trim().toLowerCase();
        if (v.equals("yes") || v.equals("y") || v.equals("true") || v.equals("1")) {
            return true;
        }
        if (v.equals("no") || v.equals("n") || v.equals("false") || v.equals("0")) {
            return false;
        }
        throw new CustomException("Invalid value for " + fieldName + ": '" + value + "'. Use Yes/No.", HttpStatus.BAD_REQUEST);
    }

    private String[] splitCsvLine(String line) {
        ArrayList<String> fields = new ArrayList<String>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); ++i) {
            char c = line.charAt(i);
            if (c == '\"') {
                inQuotes = !inQuotes;
                continue;
            }
            if (c == ',' && !inQuotes) {
                fields.add(current.toString());
                current.setLength(0);
                continue;
            }
            current.append(c);
        }
        fields.add(current.toString());
        return fields.toArray(new String[0]);
    }

    private String computeHash(List<CsvRow> rows) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            StringBuilder sb = new StringBuilder();
            for (CsvRow row : rows) {
                sb.append(row.registerNumber).append('|').append(row.studentName).append('|').append(row.department).append('|').append(row.batch).append('\n');
            }
            byte[] hash = digest.digest(sb.toString().getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : hash) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        }
        catch (NoSuchAlgorithmException e) {
            return "unknown";
        }
    }

    @Generated
    public CsvImportService(RegistrationNumberService registrationNumberService, StudentRepository studentRepository, DepartmentRepository departmentRepository, BatchRepository batchRepository, SectionRepository sectionRepository, CsvImportRepository csvImportRepository, AuditService auditService, BatchDepartmentRepository batchDepartmentRepository, StudentBatchRepository studentBatchRepository) {
        this.registrationNumberService = registrationNumberService;
        this.studentRepository = studentRepository;
        this.departmentRepository = departmentRepository;
        this.batchRepository = batchRepository;
        this.sectionRepository = sectionRepository;
        this.csvImportRepository = csvImportRepository;
        this.auditService = auditService;
        this.batchDepartmentRepository = batchDepartmentRepository;
        this.studentBatchRepository = studentBatchRepository;
    }

    private static class CsvRow {
        int rowNumber;
        String registerNumber;
        String studentName;
        String gender;
        String department;
        String section;
        String batch;
        String hostel;
        String eveningClass;
        Map<String, String> extra = new HashMap<String, String>();

        private CsvRow() {
        }
    }
}
