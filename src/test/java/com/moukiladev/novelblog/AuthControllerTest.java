package com.moukiladev.novelblog;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Test class for the AuthController.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class AuthControllerTest {

    @Autowired
    MockMvc mockMvc;

    @Value("${application.security.admin.name}")
    private String adminName;

    @Value("${application.security.admin.password}")
    private String adminPassword;

    /**
     * Test admin login endpoint.
     * @throws Exception if an error occurs during the test
     */
    @Test
    void testAdminLogin() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType("application/json")
                        .content("""
                                {
                                    "username": "%s",
                                    "password": "%s"
                                }""".formatted(adminName, adminPassword)))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").exists());
    }

    /**
    * Test login endpoint with wrong password.
    * @throws Exception if an error occurs during the test
    */
    @Test
    void testLoginWithWrongPassword() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType("application/json")
                        .content("""
                                {
                                    "username": "%s",
                                    "password": "wrongPassword"
                                }""".formatted(adminName)))
                .andDo(print())
                .andExpect(status().isUnauthorized());
    }

    /**
    * Test login endpoint with unknown username.
    * @throws Exception if an error occurs during the test
    */
    @Test
    void testLoginWithUnknownUsername() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType("application/json")
                        .content("""
                                {
                                    "username": "smokeUser",
                                    "password": "randomPassword"
                                }"""))
                .andDo(print())
                .andExpect(status().isUnauthorized());
    }

    /**
    * Test login endpoint with missing password.
    * @throws Exception if an error occurs during the test
    */
    @Test
    void testLoginWithMissingPassword() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType("application/json")
                        .content("""
                                {
                                    "username": "smokeUser",
                                }"""))
                .andDo(print())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").exists());
    }
}
