package jjcet.attendance.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import jjcet.attendance.entity.Batch;
import jjcet.attendance.entity.Department;
import jjcet.attendance.entity.ScopeType;
import jjcet.attendance.entity.Section;
import jjcet.attendance.entity.Student;
import jjcet.attendance.entity.StudentBatch;
import jjcet.attendance.entity.Teacher;
import jjcet.attendance.entity.TeacherSectionAccess;
import jjcet.attendance.repository.BatchRepository;
import jjcet.attendance.repository.DepartmentRepository;
import jjcet.attendance.repository.SectionRepository;
import jjcet.attendance.repository.StudentBatchRepository;
import jjcet.attendance.repository.TeacherSectionAccessRepository;
import lombok.Builder;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class TeacherScopeResolutionService {

    private final TeacherSectionAccessRepository accessRepository;
    private final SectionRepository sectionRepository;
    private final StudentBatchRepository studentBatchRepository;
    private final DepartmentRepository departmentRepository;
    private final BatchRepository batchRepository;

    @Data
    @Builder
    public static class ResolvedScopeSummary {
        private Set<Section> resolvedSections;
        private List<Long> resolvedSectionIds;
        private String tooltip;
        private int count;
        private List<Long> directSectionIds;
        private List<Long> batchIds;
        private List<Long> departmentIds;
    }

    @Transactional(readOnly = true)
    public List<Long> getResolvedSectionIds(Teacher teacher) {
        return resolve(teacher).getResolvedSectionIds();
    }

    @Transactional(readOnly = true)
    public Set<Section> getResolvedSections(Teacher teacher) {
        return resolve(teacher).getResolvedSections();
    }

    @Transactional(readOnly = true)
    public ResolvedScopeSummary resolve(Teacher teacher) {
        List<TeacherSectionAccess> accesses = accessRepository.findByTeacher(teacher);
        Set<Section> resolved = new LinkedHashSet<>();
        Map<Long, Section> sectionMap = new HashMap<>();

        List<Long> directSectionIds = new ArrayList<>();
        List<Long> batchIds = new ArrayList<>();
        List<Long> departmentIds = new ArrayList<>();

        Map<Long, String> sourceReasonBySectionId = new HashMap<>();

        for (TeacherSectionAccess acc : accesses) {
            ScopeType type = acc.getScopeType() != null ? acc.getScopeType() : ScopeType.SECTION;
            Long scopeId = acc.getScopeId() != null ? acc.getScopeId() : (acc.getSection() != null ? acc.getSection().getId() : null);
            if (scopeId == null) continue;

            if (type == ScopeType.SECTION) {
                directSectionIds.add(scopeId);
                sectionRepository.findById(scopeId).filter(Section::isActive).ifPresent(sec -> {
                    resolved.add(sec);
                    sectionMap.put(sec.getId(), sec);
                    sourceReasonBySectionId.putIfAbsent(sec.getId(), "direct");
                });
            } else if (type == ScopeType.DEPARTMENT) {
                departmentIds.add(scopeId);
                Department dept = departmentRepository.findById(scopeId).orElse(null);
                String deptName = dept != null ? dept.getName() : ("Dept " + scopeId);
                List<Section> deptSections = sectionRepository.findByDepartmentIdAndActiveTrue(scopeId);
                for (Section s : deptSections) {
                    resolved.add(s);
                    sectionMap.put(s.getId(), s);
                    sourceReasonBySectionId.putIfAbsent(s.getId(), "via department " + deptName);
                }
            } else if (type == ScopeType.BATCH) {
                batchIds.add(scopeId);
                Batch b = batchRepository.findById(scopeId).orElse(null);
                String batchName = b != null ? b.getName() : ("Batch " + scopeId);
                List<StudentBatch> sbs = studentBatchRepository.findByBatchId(scopeId);
                for (StudentBatch sb : sbs) {
                    Student st = sb.getStudent();
                    if (st != null && st.isActive() && st.getSection() != null && st.getSection().isActive()) {
                        Section s = st.getSection();
                        resolved.add(s);
                        sectionMap.put(s.getId(), s);
                        sourceReasonBySectionId.putIfAbsent(s.getId(), "via batch " + batchName);
                    }
                }
            }
        }

        List<Long> resolvedIds = resolved.stream()
                .map(Section::getId)
                .sorted()
                .collect(Collectors.toList());

        // Build descriptive tooltip
        String tooltip;
        int count = resolvedIds.size();
        if (count == 0) {
            tooltip = "0 sections assigned";
        } else {
            // Count sources
            long viaDept = sourceReasonBySectionId.values().stream().filter(r -> r.startsWith("via department")).count();
            long viaBatch = sourceReasonBySectionId.values().stream().filter(r -> r.startsWith("via batch")).count();
            long direct = sourceReasonBySectionId.values().stream().filter("direct"::equals).count();

            List<String> details = new ArrayList<>();
            if (direct > 0) details.add(direct + " direct");
            if (viaDept > 0) {
                // Find department names
                String deptNames = departmentIds.stream()
                        .map(id -> departmentRepository.findById(id).map(Department::getName).orElse(String.valueOf(id)))
                        .collect(Collectors.joining(", "));
                details.add(viaDept + " via department " + deptNames);
            }
            if (viaBatch > 0) {
                String bNames = batchIds.stream()
                        .map(id -> batchRepository.findById(id).map(Batch::getName).orElse(String.valueOf(id)))
                        .collect(Collectors.joining(", "));
                details.add(viaBatch + " via batch " + bNames);
            }

            tooltip = count + (count == 1 ? " section" : " sections");
            if (!details.isEmpty()) {
                tooltip += " (" + String.join(", ", details) + ")";
            }
        }

        return ResolvedScopeSummary.builder()
                .resolvedSections(resolved)
                .resolvedSectionIds(resolvedIds)
                .tooltip(tooltip)
                .count(count)
                .directSectionIds(directSectionIds)
                .batchIds(batchIds)
                .departmentIds(departmentIds)
                .build();
    }
}
