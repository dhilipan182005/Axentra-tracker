package jjcet.attendance.security;

import java.util.ArrayList;
import java.util.List;
import jjcet.attendance.entity.AdminPermission;
import jjcet.attendance.entity.CoAdminPermission;
import jjcet.attendance.entity.Role;
import jjcet.attendance.entity.User;
import jjcet.attendance.repository.CoAdminPermissionRepository;
import jjcet.attendance.repository.UserRepository;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

public class CustomUserDetailsService implements UserDetailsService {
    private final UserRepository userRepository;
    private final CoAdminPermissionRepository coAdminPermissionRepository;

    public CustomUserDetailsService(UserRepository userRepository) {
        this(userRepository, null);
    }

    public CustomUserDetailsService(UserRepository userRepository, CoAdminPermissionRepository coAdminPermissionRepository) {
        this.userRepository = userRepository;
        this.coAdminPermissionRepository = coAdminPermissionRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String userId) {
        String normalizedUserId = userId.trim().toUpperCase();
        User user = this.userRepository.findByUserIdIgnoreCaseAndActiveTrue(normalizedUserId)
                .or(() -> this.userRepository.findByEmailIgnoreCaseAndActiveTrue(normalizedUserId))
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + userId));

        List<GrantedAuthority> authorities = new ArrayList<>();
        authorities.add(user.getRole());

        if (user.getRole() == Role.ADMIN) {
            for (AdminPermission perm : AdminPermission.values()) {
                authorities.add(perm);
            }
        } else if (user.getRole() == Role.CO_ADMIN && this.coAdminPermissionRepository != null) {
            for (CoAdminPermission perm : this.coAdminPermissionRepository.findByUserId(user.getId())) {
                if (perm.getPermissionKey() != null) {
                    authorities.add(new SimpleGrantedAuthority(perm.getPermissionKey().getAuthority()));
                }
            }
        }

        return new org.springframework.security.core.userdetails.User(
                user.getUserId(),
                user.getPassword(),
                user.isActive(),
                true,
                true,
                true,
                authorities
        );
    }
}
