package jjcet.attendance.service;

import java.time.Year;
import jjcet.attendance.entity.Organization;
import jjcet.attendance.exception.CustomException;
import jjcet.attendance.repository.OrganizationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class RegistrationNumberService {
    private static final int TOTAL_LENGTH = 12;
    private static final int CENTURY_CUTOFF = 50;

    @Value("${app.college-code:8113}")
    private String configuredCollegeCode;

    @Value("${app.engineering-course-duration-years:4}")
    private int courseDurationYears;

    @Autowired(required = false)
    private OrganizationRepository organizationRepository;

    public String normalize(String rawValue) {
        return rawValue == null ? null : rawValue.trim().toUpperCase();
    }

    private String getActivePrefix() {
        if (this.organizationRepository != null) {
            Organization org = this.organizationRepository.findFirstByActiveTrueOrderByIdAsc().orElse(null);
            if (org != null && org.getIdFormatPrefix() != null && !org.getIdFormatPrefix().isBlank()) {
                return org.getIdFormatPrefix().trim().toUpperCase();
            }
        }
        return this.configuredCollegeCode != null && !this.configuredCollegeCode.isBlank()
                ? this.configuredCollegeCode.trim().toUpperCase()
                : "AXN";
    }

    public String generateMemberId(String departmentCode, int admissionYear, long sequence) {
        String prefix = getActivePrefix();
        String yy = String.format("%02d", Math.abs(admissionYear) % 100);
        String dept = departmentCode != null ? departmentCode.trim().toUpperCase() : "GEN";
        return String.format("%s%s%s%03d", prefix, yy, dept, sequence);
    }

    public void validate(String value) {
        if (value == null || value.isEmpty()) {
            throw new CustomException("Registration / Member ID is required.", HttpStatus.BAD_REQUEST);
        }
        if (value.contains(" ") || value.contains("\t")) {
            throw new CustomException("Registration / Member ID cannot contain spaces.", HttpStatus.BAD_REQUEST);
        }
        String prefix = getActivePrefix();
        if (value.startsWith(prefix) && !value.chars().allMatch(Character::isDigit)) {
            if (!value.matches("^[A-Z0-9_-]{6,32}$")) {
                throw new CustomException("Member ID format is invalid.", HttpStatus.BAD_REQUEST);
            }
            return;
        }
        if (!value.chars().allMatch(Character::isDigit)) {
            throw new CustomException("Registration number must start with '" + prefix + "' or contain numbers only.", HttpStatus.BAD_REQUEST);
        }
        if (value.length() != TOTAL_LENGTH) {
            throw new CustomException("Numeric registration number must contain exactly 12 digits.", HttpStatus.BAD_REQUEST);
        }
    }

    public boolean isValid(String value) {
        try {
            this.validate(this.normalize(value));
            return true;
        } catch (CustomException e) {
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
        return normalizedValue.substring(6, 9);
    }

    public String parseStudentSerialNumber(String normalizedValue) {
        return normalizedValue.substring(9, 12);
    }

    public int resolveAdmissionYear(String admissionYearCode) {
        int code = Integer.parseInt(admissionYearCode);
        int fullYear = code < CENTURY_CUTOFF ? 2000 + code : 1900 + code;
        int currentYear = Year.now().getValue();
        if (fullYear > currentYear + 1 || fullYear < 2000) {
            throw new CustomException("Registration number has an invalid admission year.", HttpStatus.BAD_REQUEST);
        }
        return fullYear;
    }

    public void validateCollegeCode(String collegeCode) {
        String activePrefix = getActivePrefix();
        if (activePrefix.matches("^\\d{4}$")) {
            if (!activePrefix.equals(collegeCode) && (this.configuredCollegeCode == null || !this.configuredCollegeCode.equals(collegeCode))) {
                throw new CustomException("Registration number does not belong to this organization.", HttpStatus.BAD_REQUEST);
            }
            return;
        }
        if (this.configuredCollegeCode != null && !this.configuredCollegeCode.isBlank() && !this.configuredCollegeCode.equals(collegeCode)) {
            throw new CustomException("Registration number does not belong to this organization.", HttpStatus.BAD_REQUEST);
        }
    }

    public void validateDepartmentConsistency(String parsedDepartmentCode, String departmentDepartmentCode) {
        if (departmentDepartmentCode == null || !departmentDepartmentCode.equalsIgnoreCase(parsedDepartmentCode)) {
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
        String activePrefix = getActivePrefix();

        if (!normalized.chars().allMatch(Character::isDigit) && normalized.startsWith(activePrefix)) {
            String rest = normalized.substring(activePrefix.length()).replaceAll("^[-_]+", "");
            int admissionYear = Year.now().getValue();
            String admissionYearCode = String.format("%02d", admissionYear % 100);
            String deptCode = "";
            String serial = "";
            if (rest.length() >= 5 && Character.isDigit(rest.charAt(0)) && Character.isDigit(rest.charAt(1))) {
                admissionYearCode = rest.substring(0, 2);
                try {
                    admissionYear = resolveAdmissionYear(admissionYearCode);
                } catch (Exception ignored) {
                    admissionYear = Year.now().getValue();
                }
                String tail = rest.substring(2).replaceAll("^[-_]+", "");
                if (tail.length() >= 3) {
                    deptCode = tail.substring(0, Math.min(3, tail.length()));
                    serial = tail.length() > 3 ? tail.substring(3) : "";
                }
            }
            return new ParsedRegistrationNumber(normalized, activePrefix, admissionYearCode, admissionYear, deptCode, serial, this.courseDurationYears);
        }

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
        } catch (CustomException e) {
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
