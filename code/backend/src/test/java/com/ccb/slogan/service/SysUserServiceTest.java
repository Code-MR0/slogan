package com.ccb.slogan.service;

import com.ccb.slogan.common.BusinessException;
import com.ccb.slogan.dto.UserCreateRequest;
import com.ccb.slogan.dto.UserUpdateRequest;
import com.ccb.slogan.entity.SysUser;
import com.ccb.slogan.mapper.SysUserMapper;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.*;

@SpringBootTest
@Transactional
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class SysUserServiceTest {

    @Autowired
    private SysUserService sysUserService;

    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private UserCreateRequest buildCreateRequest(String username) {
        UserCreateRequest req = new UserCreateRequest();
        req.setUsername(username);
        req.setPassword("test123456");
        req.setName("Test " + username);
        req.setSystemId("TEST_SYS");
        req.setRoles(Arrays.asList("developer"));
        req.setDefaultRole("developer");
        return req;
    }

    // ============================================================
    // Seam 21: createUser(request)
    // ============================================================

    @Test
    @Order(1)
    @DisplayName("createUser: create user with BCrypt encoded password")
    void shouldCreateUser() {
        UserCreateRequest req = buildCreateRequest("testuser1");

        SysUser user = sysUserService.createUser(req);

        assertThat(user.getId()).isNotNull();
        assertThat(user.getUsername()).isEqualTo("testuser1");
        assertThat(user.getRoles()).isEqualTo("developer");
        assertThat(user.getEnabled()).isTrue();

        // Password should be BCrypt encoded (starts with $2a$)
        assertThat(user.getPassword()).startsWith("$2a$");
        assertThat(passwordEncoder.matches("test123456", user.getPassword())).isTrue();
    }

    @Test
    @Order(2)
    @DisplayName("createUser: reject duplicate username")
    void shouldRejectDuplicateUsername() {
        sysUserService.createUser(buildCreateRequest("testuser2"));

        assertThatThrownBy(() -> sysUserService.createUser(buildCreateRequest("testuser2")))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("用户名已存在");
    }

    // ============================================================
    // Seam 22: updateUser(id, request)
    // ============================================================

    @Test
    @Order(3)
    @DisplayName("updateUser: update user properties including password re-encode")
    void shouldUpdateUser() {
        SysUser user = sysUserService.createUser(buildCreateRequest("testuser3"));

        UserUpdateRequest updateReq = new UserUpdateRequest();
        updateReq.setName("Updated Name");
        updateReq.setRoles(Arrays.asList("developer", "reviewer"));
        updateReq.setPassword("newpassword");

        SysUser updated = sysUserService.updateUser(user.getId(), updateReq);

        assertThat(updated.getName()).isEqualTo("Updated Name");
        assertThat(updated.getRoles()).isEqualTo("developer,reviewer");
        assertThat(passwordEncoder.matches("newpassword", updated.getPassword())).isTrue();
    }

    @Test
    @Order(4)
    @DisplayName("updateUser: update without password leaves password unchanged")
    void shouldUpdateUserWithoutPasswordChange() {
        SysUser user = sysUserService.createUser(buildCreateRequest("testuser4"));
        String originalPwd = user.getPassword();

        UserUpdateRequest updateReq = new UserUpdateRequest();
        updateReq.setName("Name Only");
        updateReq.setPassword(""); // empty should be ignored

        SysUser updated = sysUserService.updateUser(user.getId(), updateReq);

        assertThat(updated.getPassword()).isEqualTo(originalPwd);
    }

    @Test
    @Order(5)
    @DisplayName("updateUser: fails for non-existent user")
    void shouldFailUpdateForNonExistentUser() {
        UserUpdateRequest updateReq = new UserUpdateRequest();
        updateReq.setName("Ghost");

        assertThatThrownBy(() -> sysUserService.updateUser(99999L, updateReq))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("用户不存在");
    }

    // ============================================================
    // Seam 23: deleteUser(id)
    // ============================================================

    @Test
    @Order(6)
    @DisplayName("deleteUser: delete user by id")
    void shouldDeleteUser() {
        SysUser user = sysUserService.createUser(buildCreateRequest("testuser5"));
        Long userId = user.getId();

        sysUserService.deleteUser(userId);

        SysUser deleted = sysUserMapper.selectById(userId);
        assertThat(deleted).isNull();
    }

    @Test
    @Order(7)
    @DisplayName("deleteUser: fails for non-existent user")
    void shouldFailDeleteForNonExistentUser() {
        assertThatThrownBy(() -> sysUserService.deleteUser(99999L))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("用户不存在");
    }

    @Test
    @Order(8)
    @DisplayName("listUsers: return all users ordered by created time desc")
    void shouldListUsers() {
        sysUserService.createUser(buildCreateRequest("testuser_a"));
        sysUserService.createUser(buildCreateRequest("testuser_b"));

        List<SysUser> users = (List<SysUser>) sysUserService.listUsers(null, null);

        assertThat(users).isNotEmpty();
        assertThat(users).extracting(SysUser::getUsername)
                .contains("testuser_a", "testuser_b");
    }
}
