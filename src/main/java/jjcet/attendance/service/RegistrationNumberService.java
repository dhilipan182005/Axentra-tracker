/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.springframework.beans.factory.annotation.Value
 *  org.springframework.http.HttpStatus
 *  org.springframework.stereotype.Service
 */
package jjcet.attendance.service;

import java.time.Year;
import jjcet.attendance.exception.CustomException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class RegistrationNumberService {
    private static final int TOTAL_LENGTH = 12;
    private static final int COLLEGE_CODE_LEN = 4;
    private static final int ADMISSION_YEAR_CODE_LEN = 2;
    private static final int DEPARTMENT_CODE_LEN = 3;
    private static final int SERIAL_LEN = 3;
    private static final int CENTURY_CUTOFF = 50;
    @Value(value="${app.college-code:8113}")
    private String configuredCollegeCode;
    @Value(value="${app.engineering-course-duration-years:4}")
    private int courseDurationYears;

    public String normalize(String rawValue) {
        return rawValue == null ? null : rawValue.trim();
    }

    public void validate(String value) {
        if (value == null || value.isEmpty()) {
            throw new CustomException("Registration number is required.", HttpStatus.BAD_REQUEST);
        }
        if (value.contains(" ") || value.contains("\t")) {
            throw new CustomException("Registration number can contain numbers only.", HttpStatus.BAD_REQUEST);
        }
        if (!value.chars().allMatch(Character::isDigit)) {
            throw new CustomException("Registration number can contain numbers only.", HttpStatus.BAD_REQUEST);
        }
        if (value.length() != 12) {
            throw new CustomException("Registration number must contain exactly 12 digits.", HttpStatus.BAD_REQUEST);
        }
    }

    public boolean isValid(String value) {
        try {
            this.validate(this.normalize(value));
            return true;
        }
        catch (CustomException e) {
            return false;
        }
    }

    public String parseCollegeCode(String normalizedValue) {
        return normalizedValue.substring(0, 4);
    }

    public String parseAdmissionYearCode(String normalizedValue) {
        return normalizedValue.substring(4, 6);
    }

    public String parseDepartmentCode(String normalizedValue) {
        int start = 6;
        return normalizedValue.substring(start, start + 3);
    }

    public String parseStudentSerialNumber(String normalizedValue) {
        int start = 9;
        return normalizedValue.substring(start, start + 3);
    }

    public int resolveAdmissionYear(String admissionYearCode) {
        int currentYear;
        int code = Integer.parseInt(admissionYearCode);
        int fullYear = code < 50 ? 2000 + code : 1900 + code;
        if (fullYear > (currentYear = Year.now().getValue()) + 1) {
            throw new CustomException("Registration number has an invalid admission year.", HttpStatus.BAD_REQUEST);
        }
        if (fullYear < 2000) {
            throw new CustomException("Registration number has an invalid admission year.", HttpStatus.BAD_REQUEST);
        }
        return fullYear;
    }

    public void validateCollegeCode(String collegeCode) {
        if (this.configuredCollegeCode != null && !this.configuredCollegeCode.equals(collegeCode)) {
            throw new CustomException("Registration number does not belong to this college.", HttpStatus.BAD_REQUEST);
        }
    }

    public void validateDepartmentConsistency(String parsedDepartmentCode, String departmentDepartmentCode) {
        if (departmentDepartmentCode == null || !departmentDepartmentCode.equals(parsedDepartmentCode)) {
            throw new CustomException("Registration number does not match the department.", HttpStatus.BAD_REQUEST);
        }
    }

    public void validateBatchConsistency(int expectedStartYear, int expectedEndYear, Integer candidateStartYear, Integer candidateEndYear) {
        if (candidateStartYear == null || candidateEndYear == null) {
            return;
        }
        if (!candidateStartYear.equals(expectedStartYear) || !candidateEndYear.equals(expectedEndYear)) {
            throw new CustomException("Batch does not match the admission year in the registration number.", HttpStatus.BAD_REQUEST);
        }
    }

    public String deriveExpectedBatch(int admissionYear) {
        return admissionYear + "-" + (admissionYear + this.courseDurationYears);
    }

    public ParsedRegistrationNumber parse(String rawValue) {
        String normalized = this.normalize(rawValue);
        this.validate(normalized);
        String collegeCode = this.parseCollegeCode(normalized);
        this.validateCollegeCode(collegeCode);
        String admissionYearCode = this.parseAdmissionYearCode(normalized);
        int admissionYear = this.resolveAdmissionYear(admissionYearCode);
        String departmentCode = this.parseDepartmentCode(normalized);
        String serial = this.parseStudentSerialNumber(normalized);
        return new ParsedRegistrationNumber(normalized, collegeCode, admissionYearCode, admissionYear, departmentCode, serial, this.courseDurationYears);
    }

    public ParsedRegistrationNumber tryParse(String rawValue) {
        try {
            return this.parse(rawValue);
        }
        catch (CustomException e) {
            return null;
        }
    }

    public static class ParsedRegistrationNumber {
        public final String registrationNumber;
        public final String collegeCode;
        public final String admissionYearCode;
        public final int admissionYear;
        public final String departmentCode;
        public final String studentSerialNumber;
        public final int expectedBatchStartYear;
        public final int expectedBatchEndYear;
        public final String expectedBatchName;

        ParsedRegistrationNumber(String registrationNumber, String collegeCode, String admissionYearCode, int admissionYear, String departmentCode, String studentSerialNumber, int courseDurationYears) {
            this.registrationNumber = registrationNumber;
            this.collegeCode = collegeCode;
            this.admissionYearCode = admissionYearCode;
            this.admissionYear = admissionYear;
            this.departmentCode = departmentCode;
            this.studentSerialNumber = studentSerialNumber;
            this.expectedBatchStartYear = admissionYear;
            this.expectedBatchEndYear = admissionYear + courseDurationYears;
            this.expectedBatchName = this.expectedBatchStartYear + "-" + this.expectedBatchEndYear;
        }
    }
}
