package com.example.demo.service;

import com.example.demo.domain.Role;
import com.example.demo.domain.User;
import com.example.demo.domain.UserRole;
import com.example.demo.repository.RoleRepository;
import com.example.demo.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

/** Загрузка пользователя для Spring Security: логин, хеш пароля, роли и признак блокировки. */
@ExtendWith(MockitoExtension.class)
class CustomUserDetailsServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private RoleRepository roleRepository;

    @InjectMocks
    private CustomUserDetailsService service;

    private static Role role(Long id, String name) {
        Role r = new Role(name);
        r.setId(id);
        return r;
    }

    private static User user(boolean enabled, Long... roleIds) {
        User u = new User();
        u.setId(1L);
        u.setUsername("student1");
        u.setPassword("$2a$10$hash");
        u.setEnabled(enabled);
        for (Long id : roleIds) {
            u.getRoles().add(new UserRole(id));
        }
        return u;
    }

    @Test
    @DisplayName("Пользователь загружается с логином, хешем пароля и ролью из таблицы roles")
    void loadUserByUsername_returnsUserWithRoles() {
        when(userRepository.findByUsername("student1")).thenReturn(Optional.of(user(true, 2L)));
        when(roleRepository.findById(2L)).thenReturn(Optional.of(role(2L, "ROLE_USER")));

        UserDetails details = service.loadUserByUsername("student1");

        assertEquals("student1", details.getUsername());
        assertEquals("$2a$10$hash", details.getPassword());
        assertTrue(details.isEnabled());
        Set<String> authorities = details.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority).collect(Collectors.toSet());
        assertEquals(Set.of("ROLE_USER"), authorities);
    }

    @Test
    @DisplayName("Несколько ролей превращаются в несколько прав")
    void loadUserByUsername_multipleRoles() {
        when(userRepository.findByUsername("student1")).thenReturn(Optional.of(user(true, 1L, 2L)));
        when(roleRepository.findById(1L)).thenReturn(Optional.of(role(1L, "ROLE_ADMIN")));
        when(roleRepository.findById(2L)).thenReturn(Optional.of(role(2L, "ROLE_USER")));

        UserDetails details = service.loadUserByUsername("student1");

        Set<String> authorities = details.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority).collect(Collectors.toSet());
        assertEquals(Set.of("ROLE_ADMIN", "ROLE_USER"), authorities);
    }

    @Test
    @DisplayName("Заблокированный пользователь (enabled = false) войти не может")
    void loadUserByUsername_disabledUser() {
        when(userRepository.findByUsername("student1")).thenReturn(Optional.of(user(false)));

        UserDetails details = service.loadUserByUsername("student1");

        assertFalse(details.isEnabled());
    }

    @Test
    @DisplayName("Неизвестный логин: UsernameNotFoundException")
    void loadUserByUsername_unknown_throws() {
        when(userRepository.findByUsername("ghost")).thenReturn(Optional.empty());

        assertThrows(UsernameNotFoundException.class, () -> service.loadUserByUsername("ghost"));
    }
}
