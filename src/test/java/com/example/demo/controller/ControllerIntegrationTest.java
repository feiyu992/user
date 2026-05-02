package com.example.demo.controller;

import com.example.demo.model.Result;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * 接口层集成测试
 * <p>使用 MockMvc 模拟 HTTP 请求，覆盖认证和用户管理的核心场景</p>
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@DisplayName("Controller 接口测试")
class ControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private com.example.demo.repository.UserRepository userRepository;

    private String adminToken;
    private String userToken;

    @BeforeEach
    void setUp() throws Exception {
        if (userRepository.count() == 0) {
            com.example.demo.model.User admin = new com.example.demo.model.User();
            admin.setUsername("admin");
            admin.setPassword("admin123");
            admin.setEmail("admin@example.com");
            admin.setRole(com.example.demo.model.Role.ADMIN);
            userRepository.save(admin);

            com.example.demo.model.User user = new com.example.demo.model.User();
            user.setUsername("user");
            user.setPassword("user123");
            user.setEmail("user@example.com");
            user.setRole(com.example.demo.model.Role.USER);
            userRepository.save(user);
        }
        adminToken = loginAndGetToken("admin", "admin123");
        userToken = loginAndGetToken("user", "user123");
    }

    /** 登录并提取 Token */
    private String loginAndGetToken(String username, String password) throws Exception {
        Map<String, String> body = new HashMap<>();
        body.put("username", username);
        body.put("password", password);

        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isOk())
                .andReturn();

        Map<?, ?> res = objectMapper.readValue(result.getResponse().getContentAsString(), Map.class);
        Map<?, ?> data = (Map<?, ?>) res.get("data");
        return (String) data.get("token");
    }

    // ==================== 认证接口测试 ====================

    @Nested
    @DisplayName("认证接口 /api/auth")
    class AuthTests {

        @Test
        @DisplayName("POST /login - 正确凭据应登录成功")
        void login_success() throws Exception {
            Map<String, String> body = new HashMap<>();
            body.put("username", "admin");
            body.put("password", "admin123");

            mockMvc.perform(post("/api/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(body)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(200))
                    .andExpect(jsonPath("$.data.token").isNotEmpty())
                    .andExpect(jsonPath("$.data.role").value("ADMIN"));
        }

        @Test
        @DisplayName("POST /login - 错误密码应返回 401")
        void login_wrongPassword() throws Exception {
            Map<String, String> body = new HashMap<>();
            body.put("username", "admin");
            body.put("password", "wrong");

            mockMvc.perform(post("/api/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(body)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(401));
        }

        @Test
        @DisplayName("POST /login - 缺少参数应返回 400")
        void login_missingParams() throws Exception {
            mockMvc.perform(post("/api/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{}"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(400));
        }

        @Test
        @DisplayName("POST /register - 注册新用户应成功")
        void register_success() throws Exception {
            Map<String, String> body = new HashMap<>();
            body.put("username", "newuser_reg");
            body.put("password", "pass123");
            body.put("email", "new@test.com");

            mockMvc.perform(post("/api/auth/register")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(body)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(200))
                    .andExpect(jsonPath("$.message").value("注册成功"));
        }

        @Test
        @DisplayName("POST /register - 重复用户名应返回 400")
        void register_duplicateUsername() throws Exception {
            Map<String, String> body = new HashMap<>();
            body.put("username", "admin");
            body.put("password", "pass123");

            mockMvc.perform(post("/api/auth/register")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(body)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(400));
        }

        @Test
        @DisplayName("GET /info - 携带有效 Token 应返回用户信息")
        void info_withToken() throws Exception {
            mockMvc.perform(get("/api/auth/info")
                            .header("Authorization", "Bearer " + adminToken))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(200))
                    .andExpect(jsonPath("$.data.username").value("admin"));
        }

        @Test
        @DisplayName("GET /info - 不携带 Token 应返回 401")
        void info_withoutToken() throws Exception {
            mockMvc.perform(get("/api/auth/info"))
                    .andExpect(status().isUnauthorized());
        }
    }

    // ==================== 用户管理接口测试 ====================

    @Nested
    @DisplayName("用户管理接口 /api/users")
    class UserTests {

        @Test
        @DisplayName("GET /users - 应返回用户列表")
        void list_shouldReturnUsers() throws Exception {
            mockMvc.perform(get("/api/users")
                            .header("Authorization", "Bearer " + adminToken))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(200))
                    .andExpect(jsonPath("$.data.list").isArray());
        }

        @Test
        @DisplayName("GET /users?keyword=admin - 搜索应只返回匹配用户")
        void list_withKeyword_shouldFilter() throws Exception {
            mockMvc.perform(get("/api/users")
                            .param("keyword", "admin")
                            .header("Authorization", "Bearer " + adminToken))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.total").value(1));
        }

        @Test
        @DisplayName("GET /users - 未登录应返回 401")
        void list_unauthorized() throws Exception {
            mockMvc.perform(get("/api/users"))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("GET /users/{id} - 应返回指定用户")
        void getById_shouldReturnUser() throws Exception {
            mockMvc.perform(get("/api/users/1")
                            .header("Authorization", "Bearer " + adminToken))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.username").value("admin"));
        }

        @Test
        @DisplayName("GET /users/{id} - 不存在的用户应返回 404")
        void getById_notFound() throws Exception {
            mockMvc.perform(get("/api/users/999")
                            .header("Authorization", "Bearer " + adminToken))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(404));
        }

        @Test
        @DisplayName("POST /users - 管理员创建用户应成功")
        void create_asAdmin_shouldSucceed() throws Exception {
            Map<String, String> body = new HashMap<>();
            body.put("username", "created_user");
            body.put("password", "pass123");
            body.put("email", "c@test.com");
            body.put("role", "USER");

            mockMvc.perform(post("/api/users")
                            .header("Authorization", "Bearer " + adminToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(body)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(200))
                    .andExpect(jsonPath("$.data.username").value("created_user"));
        }

        @Test
        @DisplayName("POST /users - 普通用户创建应返回 403")
        void create_asUser_shouldBeForbidden() throws Exception {
            Map<String, String> body = new HashMap<>();
            body.put("username", "hacker");
            body.put("password", "pass123");

            mockMvc.perform(post("/api/users")
                            .header("Authorization", "Bearer " + userToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(body)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(403));
        }

        @Test
        @DisplayName("PUT /users/{id} - 管理员更新任意用户应成功")
        void update_asAdmin_shouldSucceed() throws Exception {
            Map<String, String> body = new HashMap<>();
            body.put("username", "user_updated");
            body.put("email", "updated@test.com");
            body.put("role", "USER");

            mockMvc.perform(put("/api/users/2")
                            .header("Authorization", "Bearer " + adminToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(body)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(200));
        }

        @Test
        @DisplayName("PUT /users/{id} - 普通用户修改他人应返回 403")
        void update_asUser_otherUser_shouldBeForbidden() throws Exception {
            Map<String, String> body = new HashMap<>();
            body.put("username", "hacked");

            mockMvc.perform(put("/api/users/1")
                            .header("Authorization", "Bearer " + userToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(body)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(403));
        }

        @Test
        @DisplayName("DELETE /users/{id} - 管理员删除用户应成功")
        void delete_asAdmin_shouldSucceed() throws Exception {
            // 先创建一个用户再删除
            Map<String, String> body = new HashMap<>();
            body.put("username", "to_delete");
            body.put("password", "pass123");
            MvcResult createResult = mockMvc.perform(post("/api/users")
                            .header("Authorization", "Bearer " + adminToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(body)))
                    .andReturn();
            Map<?, ?> res = objectMapper.readValue(createResult.getResponse().getContentAsString(), Map.class);
            Map<?, ?> data = (Map<?, ?>) res.get("data");
            Integer id = (Integer) data.get("id");

            mockMvc.perform(delete("/api/users/" + id)
                            .header("Authorization", "Bearer " + adminToken))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(200));
        }

        @Test
        @DisplayName("DELETE /users/{id} - 管理员不能删除自己")
        void delete_self_shouldBeForbidden() throws Exception {
            mockMvc.perform(delete("/api/users/1")
                            .header("Authorization", "Bearer " + adminToken))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(400));
        }

        @Test
        @DisplayName("DELETE /users/{id} - 普通用户删除应返回 403")
        void delete_asUser_shouldBeForbidden() throws Exception {
            mockMvc.perform(delete("/api/users/1")
                            .header("Authorization", "Bearer " + userToken))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(403));
        }
    }
}
