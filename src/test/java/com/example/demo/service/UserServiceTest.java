package com.example.demo.service;

import com.example.demo.model.Role;
import com.example.demo.model.User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
@DisplayName("UserService 单元测试")
class UserServiceTest {

    @Autowired
    private UserService userService;

    @Nested
    @DisplayName("登录功能")
    class LoginTests {

        @Test
        @DisplayName("正确的用户名密码应登录成功并返回 Token")
        void login_validCredentials_shouldReturnToken() {
            Map<String, Object> result = userService.login("admin", "admin123");
            assertNotNull(result);
            assertNotNull(result.get("token"));
            assertEquals("admin", result.get("username"));
            assertEquals("ADMIN", result.get("role"));
        }

        @Test
        @DisplayName("错误的密码应登录失败")
        void login_wrongPassword_shouldReturnNull() {
            assertNull(userService.login("admin", "wrong"));
        }

        @Test
        @DisplayName("不存在的用户名应登录失败")
        void login_nonExistingUser_shouldReturnNull() {
            assertNull(userService.login("nobody", "pass"));
        }

        @Test
        @DisplayName("登录后应能通过 Token 获取用户")
        void login_shouldStoreToken() {
            Map<String, Object> result = userService.login("admin", "admin123");
            String token = (String) result.get("token");
            User user = userService.getUserByToken(token);
            assertNotNull(user);
            assertEquals("admin", user.getUsername());
        }
    }

    @Nested
    @DisplayName("登出功能")
    class LogoutTests {

        @Test
        @DisplayName("登出后 Token 应失效")
        void logout_shouldInvalidateToken() {
            Map<String, Object> result = userService.login("admin", "admin123");
            String token = (String) result.get("token");
            userService.logout(token);
            assertNull(userService.getUserByToken(token));
        }

        @Test
        @DisplayName("登出 null Token 不应抛异常")
        void logout_nullToken_shouldNotThrow() {
            assertDoesNotThrow(() -> userService.logout(null));
        }
    }

    @Nested
    @DisplayName("创建用户")
    class CreateTests {

        @Test
        @DisplayName("创建新用户应成功并返回带 ID 的用户")
        void createUser_shouldSucceed() {
            User user = userService.createUser("newuser", "pass123", "new@test.com", Role.USER);
            assertNotNull(user.getId());
            assertEquals("newuser", user.getUsername());
            assertEquals(Role.USER, user.getRole());
        }

        @Test
        @DisplayName("创建重复用户名应抛出异常")
        void createUser_duplicateUsername_shouldThrow() {
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> userService.createUser("admin", "pass", "e@t.com", Role.USER));
            assertEquals("用户名已存在", ex.getMessage());
        }
    }

    @Nested
    @DisplayName("查询用户")
    class QueryTests {

        @Test
        @DisplayName("获取所有用户应返回预置的两个用户")
        void getAllUsers_shouldReturnDefaultUsers() {
            List<User> users = userService.getAllUsers();
            assertEquals(2, users.size());
        }

        @Test
        @DisplayName("根据 ID 查询存在的用户应返回")
        void getUserById_existing_shouldReturn() {
            assertTrue(userService.getUserById(1L).isPresent());
        }

        @Test
        @DisplayName("根据 ID 查询不存在的用户应返回空")
        void getUserById_nonExisting_shouldReturnEmpty() {
            assertFalse(userService.getUserById(999L).isPresent());
        }

        @Test
        @DisplayName("搜索用户应按关键字过滤")
        void searchUsers_shouldFilter() {
            assertEquals(1, userService.searchUsers("admin").size());
        }
    }

    @Nested
    @DisplayName("更新用户")
    class UpdateTests {

        @Test
        @DisplayName("更新存在用户的信息应成功")
        void updateUser_existing_shouldSucceed() {
            Optional<User> updated = userService.updateUser(1L, "admin_new", "admin_new@test.com", Role.ADMIN);
            assertTrue(updated.isPresent());
            assertEquals("admin_new", updated.get().getUsername());
            assertEquals("admin_new@test.com", updated.get().getEmail());
        }

        @Test
        @DisplayName("更新不存在的用户应返回空")
        void updateUser_nonExisting_shouldReturnEmpty() {
            assertFalse(userService.updateUser(999L, "x", "x@x.com", Role.USER).isPresent());
        }

        @Test
        @DisplayName("将用户名改为已存在的其他用户的用户名应抛出异常")
        void updateUser_duplicateUsername_shouldThrow() {
            User user1 = userService.getUserById(1L).get();
            User user2 = userService.getUserById(2L).get();
            
            assertThrows(IllegalArgumentException.class,
                    () -> userService.updateUser(user1.getId(), user2.getUsername(), "a@b.com", Role.ADMIN));
        }
    }

    @Nested
    @DisplayName("删除用户")
    class DeleteTests {

        @Test
        @DisplayName("删除存在的用户应成功")
        void deleteUser_existing_shouldReturnTrue() {
            User newUser = userService.createUser("to_delete_user", "pass123", "delete@test.com", Role.USER);
            assertTrue(userService.deleteUser(newUser.getId()));
            assertFalse(userService.getUserById(newUser.getId()).isPresent());
        }

        @Test
        @DisplayName("删除不存在的用户应返回 false")
        void deleteUser_nonExisting_shouldReturnFalse() {
            assertFalse(userService.deleteUser(999L));
        }
    }
}
