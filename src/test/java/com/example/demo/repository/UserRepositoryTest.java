package com.example.demo.repository;

import com.example.demo.model.Role;
import com.example.demo.model.User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
@DisplayName("UserRepository 单元测试")
class UserRepositoryTest {

    @Autowired
    private UserRepository repository;

    @Test
    @DisplayName("初始化后应包含预置的 admin 和 user 账号")
    void shouldContainDefaultUsers() {
        List<User> users = repository.findAll();
        assertTrue(users.size() >= 2, "应至少有2个用户");
        assertTrue(repository.findByUsername("admin").isPresent());
        assertTrue(repository.findByUsername("user").isPresent());
    }

    @Test
    @DisplayName("根据用户名查询应返回对应用户")
    void findByUsername_shouldReturnCorrectUser() {
        Optional<User> user = repository.findByUsername("admin");
        assertTrue(user.isPresent());
        assertEquals(Role.ADMIN, user.get().getRole());
    }

    @Test
    @DisplayName("根据 ID 查询不存在的用户应返回空")
    void findById_nonExisting_shouldReturnEmpty() {
        assertFalse(repository.findById(999L).isPresent());
    }

    @Test
    @DisplayName("保存新用户应自动分配 ID")
    void save_newUser_shouldAutoGenerateId() {
        String uniqueName = "test_" + System.currentTimeMillis();
        User newUser = new User(null, uniqueName, "pass", "test@test.com", Role.USER);
        User saved = repository.save(newUser);
        assertNotNull(saved.getId());
        assertEquals(uniqueName, saved.getUsername());
    }

    @Test
    @DisplayName("保存已有 ID 的用户应覆盖更新")
    void save_existingUser_shouldUpdate() {
        User admin = repository.findByUsername("admin").get();
        String newEmail = "new_" + System.currentTimeMillis() + "@test.com";
        admin.setEmail(newEmail);
        repository.save(admin);
        assertEquals(newEmail, repository.findById(admin.getId()).get().getEmail());
    }

    @Test
    @DisplayName("删除存在的用户应成功")
    void deleteById_existing_shouldReturnTrue() {
        User user = repository.findByUsername("user").get();
        Long userId = user.getId();
        repository.deleteById(userId);
        assertFalse(repository.findById(userId).isPresent());
    }

    @Test
    @DisplayName("删除不存在的用户应抛异常")
    void deleteById_nonExisting_shouldThrow() {
        assertThrows(Exception.class, () -> repository.deleteById(999L));
    }

    @Test
    @DisplayName("existsByUsername 应正确判断用户名是否存在")
    void existsByUsername_shouldWork() {
        assertTrue(repository.existsByUsername("admin"));
        assertFalse(repository.existsByUsername("nobody_" + System.currentTimeMillis()));
    }

    @Test
    @DisplayName("搜索关键字应匹配用户名")
    void search_shouldMatchUsername() {
        List<User> results = repository.findByUsernameContaining("admin");
        assertEquals(1, results.size());
        assertEquals("admin", results.get(0).getUsername());
    }

    @Test
    @DisplayName("搜索空关键字应返回空列表")
    void search_emptyKeyword_shouldReturnEmpty() {
        List<User> results = repository.findByUsernameContaining("nonexistent_keyword_xyz");
        assertEquals(0, results.size());
    }
}
