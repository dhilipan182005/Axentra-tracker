package jjcet.attendance.service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import jjcet.attendance.dto.response.CoAdminScopeDto;
import jjcet.attendance.entity.BatchDepartment;
import jjcet.attendance.entity.CoAdminScope;
import jjcet.attendance.entity.CoAdminScopeType;
import jjcet.attendance.entity.Role;
import jjcet.attendance.entity.Section;
import jjcet.attendance.entity.Student;
import jjcet.attendance.entity.StudentBatch;
import jjcet.attendance.entity.User;
import jjcet.attendance.exception.CustomException;
import jjcet.attendance.repository.BatchDepartmentRepository;
import jjcet.attendance.repository.CoAdminScopeRepository;
import jjcet.attendance.repository.SectionRepository;
import jjcet.attendance.repository.StudentBatchRepository;
import jjcet.attendance.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CoAdminScopeService {

    private final CoAdminScopeRepository coAdminScopeRepository;
    private final UserRepository userRepository;
    private final SectionRepository sectionRepository;
    private final BatchDepartmentRepository batchDepartmentRepository;
    private final StudentBatchRepository studentBatchRepository;

    public User getCurrentUserOrNull() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) {
            return null;
        }
        return this.userRepository.findByUserIdIgnoreCase(auth.getName()).orElse(null);
    }

    public boolean isCurrentUserUnrestricted() {
        User user = getCurrentUserOrNull();
        return isUnrestricted(user);
    }

    @Transactional(readOnly = true)
    public boolean isUnrestricted(User user) {
        if (user == null || user.getRole() == Role.ADMIN) {
            return true;
        }
        if (user.getRole() != Role.CO_ADMIN) {
            return false;
        }
        List<CoAdminScope> scopes = this.coAdminScopeRepository.findByUserId(user.getId());
        return scopes.stream().anyMatch(s -> s.getScopeType() == CoAdminScopeType.ALL);
    }

    @Transactional(readOnly = true)
    public ResolvedAdminScope resolveCurrentScope() {
        User user = getCurrentUserOrNull();
        return resolveScope(user);
    }

    @Transactional(readOnly = true)
    public ResolvedAdminScope resolveScope(User user) {
        if (user == null || user.getRole() == Role.ADMIN) {
            return ResolvedAdminScope.unrestricted();
        }
        List<CoAdminScope> scopes = this.coAdminScopeRepository.findByUserId(user.getId());
        if (scopes.stream().anyMatch(s -> s.getScopeType() == CoAdminScopeType.ALL)) {
            return ResolvedAdminScope.unrestricted();
        }
        Set<Long> deptIds = new HashSet<>();
        Set<Long> batchIds = new HashSet<>();
        Set<Long> sectionIds = new HashSet<>();
        for (CoAdminScope sc : scopes) {
            if (sc.getScopeType() == CoAdminScopeType.DEPARTMENT && sc.getDepartment() != null) {
                deptIds.add(sc.getDepartment().getId());
                for (Section sec : this.sectionRepository.findByDepartmentId(sc.getDepartment().getId())) {
                    sectionIds.add(sec.getId());
                }
            } else if (sc.getScopeType() == CoAdminScopeType.BATCH && sc.getBatch() != null) {
                batchIds.add(sc.getBatch().getId());
            } else if (sc.getScopeType() == CoAdminScopeType.SECTION && sc.getSection() != null) {
                sectionIds.add(sc.getSection().getId());
                if (sc.getSection().getDepartment() != null) {
                    deptIds.add(sc.getSection().getDepartment().getId());
                }
            }
        }
        return new ResolvedAdminScope(false, deptIds, batchIds, sectionIds);
    }

    @Transactional(readOnly = true)
    public void assertDepartmentAccess(Long departmentId) {
        if (departmentId == null) return;
        ResolvedAdminScope scope = resolveCurrentScope();
        if (scope.unrestricted) return;
        if (!scope.departmentIds.contains(departmentId)) {
            throw new CustomException("Access denied: department is outside your Co-Admin scope.", HttpStatus.FORBIDDEN);
        }
    }

    @Transactional(readOnly = true)
    public void assertBatchAccess(Long batchId) {
        if (batchId == null) return;
        ResolvedAdminScope scope = resolveCurrentScope();
        if (scope.unrestricted) return;
        if (scope.batchIds.contains(batchId)) return;

        List<BatchDepartment> bds = this.batchDepartmentRepository.findByBatchId(batchId);
        if (!bds.isEmpty() && bds.stream().anyMatch(bd -> scope.departmentIds.contains(bd.getDepartment().getId()))) {
            return;
        }
        throw new CustomException("Access denied: batch is outside your Co-Admin scope.", HttpStatus.FORBIDDEN);
    }

    @Transactional(readOnly = true)
    public void assertSectionAccess(Section section) {
        if (section == null) return;
        ResolvedAdminScope scope = resolveCurrentScope();
        if (scope.unrestricted) return;
        if (scope.sectionIds.contains(section.getId())) return;
        if (section.getDepartment() != null && scope.departmentIds.contains(section.getDepartment().getId())) return;
        throw new CustomException("Access denied: section is outside your Co-Admin scope.", HttpStatus.FORBIDDEN);
    }

    @Transactional(readOnly = true)
    public void assertStudentAccess(Student student) {
        if (student == null) return;
        ResolvedAdminScope scope = resolveCurrentScope();
        if (scope.unrestricted) return;
        if (isStudentInScope(student, scope)) return;
        throw new CustomException("Access denied: student is outside your Co-Admin scope.", HttpStatus.FORBIDDEN);
    }

    public boolean isStudentInScope(Student student, ResolvedAdminScope scope) {
        if (scope.unrestricted) return true;
        if (student.getSection() != null && scope.sectionIds.contains(student.getSection().getId())) {
            return true;
        }
        if (student.getDepartment() != null && scope.departmentIds.contains(student.getDepartment().getId())) {
            return true;
        }
        if (!scope.batchIds.isEmpty()) {
            List<StudentBatch> sbs = this.studentBatchRepository.findByStudent(student);
            for (StudentBatch sb : sbs) {
                if (sb.getBatch() != null && scope.batchIds.contains(sb.getBatch().getId())) {
                    return true;
                }
            }
        }
        return false;
    }

    @Transactional(readOnly = true)
    public List<CoAdminScopeDto> getScopeDtos(Long userId) {
        return this.coAdminScopeRepository.findByUserId(userId).stream().map(sc -> {
            String label = switch (sc.getScopeType()) {
                case ALL -> "All Organization";
                case DEPARTMENT -> sc.getDepartment() != null ? "Dept: " + sc.getDepartment().getName() : "Department";
                case BATCH -> sc.getBatch() != null ? "Batch: " + sc.getBatch().getName() : "Batch";
                case SECTION -> sc.getSection() != null ? "Section: " + sc.getSection().getSectionName() : "Section";
            };
            return CoAdminScopeDto.builder()
                    .scopeType(sc.getScopeType().name())
                    .departmentId(sc.getDepartment() != null ? sc.getDepartment().getId() : null)
                    .batchId(sc.getBatch() != null ? sc.getBatch().getId() : null)
                    .sectionId(sc.getSection() != null ? sc.getSection().getId() : null)
                    .label(label)
                    .build();
        }).toList();
    }

    public static class ResolvedAdminScope {
        public final boolean unrestricted;
        public final Set<Long> departmentIds;
        public final Set<Long> batchIds;
        public final Set<Long> sectionIds;

        public ResolvedAdminScope(boolean unrestricted, Set<Long> departmentIds, Set<Long> batchIds, Set<Long> sectionIds) {
            this.unrestricted = unrestricted;
            this.departmentIds = departmentIds;
            this.batchIds = batchIds;
            this.sectionIds = sectionIds;
        }

        public static ResolvedAdminScope unrestricted() {
            return new ResolvedAdminScope(true, Set.of(), Set.of(), Set.of());
        }
    }
}
