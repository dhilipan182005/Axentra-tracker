/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 *  org.springframework.security.core.userdetails.User
 *  org.springframework.security.core.userdetails.UserDetails
 *  org.springframework.security.core.userdetails.UserDetailsService
 *  org.springframework.security.core.userdetails.UsernameNotFoundException
 */
package jjcet.attendance.security;

import java.util.List;
import jjcet.attendance.entity.User;
import jjcet.attendance.repository.UserRepository;
import lombok.Generated;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

public class CustomUserDetailsService
implements UserDetailsService {
    private final UserRepository userRepository;

    public UserDetails loadUserByUsername(String userId) {
        String normalizedUserId = userId.trim().toUpperCase();
        User user = this.userRepository.findByUserIdIgnoreCaseAndActiveTrue(normalizedUserId).or(() -> this.userRepository.findByEmailIgnoreCaseAndActiveTrue(normalizedUserId)).orElseThrow(() -> new UsernameNotFoundException("User not found: " + userId));
        return new org.springframework.security.core.userdetails.User(user.getUserId(), user.getPassword(), user.isActive(), true, true, true, List.of(user.getRole()));
    }

    @Generated
    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }
}
