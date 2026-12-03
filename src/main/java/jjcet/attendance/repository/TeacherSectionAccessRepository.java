package jjcet.attendance.repository;

import java.util.List;
import jjcet.attendance.entity.ScopeType;
import jjcet.attendance.entity.Section;
import jjcet.attendance.entity.Teacher;
import jjcet.attendance.entity.TeacherSectionAccess;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TeacherSectionAccessRepository extends JpaRepository<TeacherSectionAccess, Long> {
    boolean existsByTeacherAndSection(Teacher teacher, Section section);

    boolean existsByTeacherAndScopeTypeAndScopeId(Teacher teacher, ScopeType scopeType, Long scopeId);

    List<TeacherSectionAccess> findByTeacher(Teacher teacher);

    List<TeacherSectionAccess> findByTeacherAndScopeType(Teacher teacher, ScopeType scopeType);

    long countByTeacher(Teacher teacher);

    void deleteByTeacher(Teacher teacher);
}
