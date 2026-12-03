/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.springframework.data.domain.Page
 *  org.springframework.data.domain.Pageable
 *  org.springframework.data.jpa.repository.JpaRepository
 *  org.springframework.data.jpa.repository.JpaSpecificationExecutor
 *  org.springframework.stereotype.Repository
 */
package jjcet.attendance.repository;

import java.util.List;
import java.util.Optional;
import jjcet.attendance.entity.Role;
import jjcet.attendance.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository
extends JpaRepository<User, Long>,
JpaSpecificationExecutor<User> {
    public Optional<User> findByUserIdIgnoreCase(String var1);

    public Optional<User> findByEmailIgnoreCase(String var1);

    public Page<User> findByRoleIn(List<Role> var1, Pageable var2);

    public Optional<User> findByUserIdIgnoreCaseAndActiveTrue(String var1);

    public Optional<User> findByEmailIgnoreCaseAndActiveTrue(String var1);

    public boolean existsByUserIdIgnoreCase(String var1);

    public Page<User> findByRole(Role var1, Pageable var2);

    public Page<User> findByActive(boolean var1, Pageable var2);

    public Page<User> findAllByOrderByIdDesc(Pageable var1);

    public long countByRole(Role var1);

    public long countByRoleAndActiveTrue(Role var1);

    public long countByActive(boolean var1);
}
