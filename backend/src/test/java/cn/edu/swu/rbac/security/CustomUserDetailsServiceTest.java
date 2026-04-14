package cn.edu.swu.rbac.security;

import cn.edu.swu.rbac.mapper.PermissionMapper;
import cn.edu.swu.rbac.mapper.UserMapper;
import cn.edu.swu.rbac.model.Permission;
import cn.edu.swu.rbac.model.Role;
import cn.edu.swu.rbac.model.User;
import cn.edu.swu.rbac.security.services.CustomUserDetails;
import cn.edu.swu.rbac.security.services.CustomUserDetailsService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CustomUserDetailsServiceTest {

    private CustomUserDetailsService customUserDetailsService;
    private UserMapper userMapper;
    private PermissionMapper permissionMapper;

    @BeforeEach
    void setUp() {
        userMapper = mock(UserMapper.class);
        permissionMapper = mock(PermissionMapper.class);
        customUserDetailsService = new CustomUserDetailsService(userMapper, permissionMapper);
    }

    @Test
    void testLoadUserByUsername_WithValidUser_ShouldReturnUserDetails() {
        User user = createUserWithRoles();
        when(userMapper.selectByUsernameWithRoles("testuser")).thenReturn(user);

        List<Permission> permissions = createPermissions();
        when(permissionMapper.selectByUser(1L)).thenReturn(permissions);
        when(permissionMapper.selectByRole(1L)).thenReturn(List.of(permissions.get(0)));
        when(permissionMapper.selectByRole(2L)).thenReturn(List.of(permissions.get(1)));

        UserDetails userDetails = customUserDetailsService.loadUserByUsername("testuser");

        assertNotNull(userDetails);
        assertEquals("testuser", userDetails.getUsername());
        assertTrue(userDetails.isEnabled());
        assertTrue(userDetails.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN")));
        assertTrue(userDetails.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_USER")));
    }

    @Test
    void testLoadUserByUsername_WithNonExistentUser_ShouldThrowException() {
        when(userMapper.selectByUsernameWithRoles("nonexistent")).thenReturn(null);

        assertThrows(UsernameNotFoundException.class, () ->
            customUserDetailsService.loadUserByUsername("nonexistent")
        );
    }

    @Test
    void testLoadUserByUsername_UserWithoutRoles_ShouldReturnUserDetails() {
        User user = User.builder()
                .id(2L)
                .username("noroles")
                .password("password123")
                .email("noroles@test.com")
                .enabled(true)
                .roles(new HashSet<>())
                .build();

        when(userMapper.selectByUsernameWithRoles("noroles")).thenReturn(user);

        UserDetails userDetails = customUserDetailsService.loadUserByUsername("noroles");

        assertNotNull(userDetails);
        assertEquals("noroles", userDetails.getUsername());
        assertTrue(userDetails.getAuthorities().isEmpty());
    }

    @Test
    void testLoadUserByUsername_DisabledUser_ShouldReturnDisabledUserDetails() {
        User user = User.builder()
                .id(3L)
                .username("disabled")
                .password("password123")
                .email("disabled@test.com")
                .enabled(false)
                .roles(new HashSet<>())
                .build();

        when(userMapper.selectByUsernameWithRoles("disabled")).thenReturn(user);

        UserDetails userDetails = customUserDetailsService.loadUserByUsername("disabled");

        assertNotNull(userDetails);
        assertFalse(userDetails.isEnabled());
    }

    @Test
    void testLoadUserByUsername_UserWithMultiplePermissions_ShouldLoadAllPermissions() {
        User user = createUserWithRoles();
        when(userMapper.selectByUsernameWithRoles("testuser")).thenReturn(user);

        List<Permission> permissions = createPermissions();
        when(permissionMapper.selectByUser(1L)).thenReturn(permissions);
        when(permissionMapper.selectByRole(1L)).thenReturn(List.of(permissions.get(0), permissions.get(1)));
        when(permissionMapper.selectByRole(2L)).thenReturn(List.of(permissions.get(2)));

        UserDetails userDetails = customUserDetailsService.loadUserByUsername("testuser");

        assertNotNull(userDetails);
        assertTrue(userDetails.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("user:read")));
        assertTrue(userDetails.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("user:write")));
        assertTrue(userDetails.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("file:delete")));
    }

    @Test
    void testLoadUserByUsername_RoleWithNullPermissions_ShouldHandleGracefully() {
        Role role = Role.builder()
                .id(1L)
                .name("ADMIN")
                .description("Admin role")
                .permissions(null)
                .build();

        Set<Role> roles = new HashSet<>();
        roles.add(role);

        User user = User.builder()
                .id(4L)
                .username("admin")
                .password("password123")
                .email("admin@test.com")
                .enabled(true)
                .roles(roles)
                .build();

        when(userMapper.selectByUsernameWithRoles("admin")).thenReturn(user);
        when(permissionMapper.selectByUser(4L)).thenReturn(List.of());
        when(permissionMapper.selectByRole(1L)).thenReturn(List.of());

        UserDetails userDetails = customUserDetailsService.loadUserByUsername("admin");

        assertNotNull(userDetails);
        assertEquals("admin", userDetails.getUsername());
        assertTrue(userDetails.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN")));
    }

    private User createUserWithRoles() {
        Role adminRole = Role.builder()
                .id(1L)
                .name("ADMIN")
                .description("Administrator")
                .build();

        Role userRole = Role.builder()
                .id(2L)
                .name("USER")
                .description("Regular user")
                .build();

        Set<Role> roles = new HashSet<>();
        roles.add(adminRole);
        roles.add(userRole);

        return User.builder()
                .id(1L)
                .username("testuser")
                .password("password123")
                .email("test@example.com")
                .enabled(true)
                .roles(roles)
                .build();
    }

    private List<Permission> createPermissions() {
        Permission perm1 = Permission.builder()
                .id(1L)
                .name("user:read")
                .description("Read users")
                .build();

        Permission perm2 = Permission.builder()
                .id(2L)
                .name("user:write")
                .description("Write users")
                .build();

        Permission perm3 = Permission.builder()
                .id(3L)
                .name("file:delete")
                .description("Delete files")
                .build();

        return List.of(perm1, perm2, perm3);
    }
}
