package com.moukiladev.novelblog;


import com.moukiladev.novelblog.entity.Role;
import com.moukiladev.novelblog.entity.UserEntity;
import com.moukiladev.novelblog.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * @author MoukilaDev
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class UserControllerTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    UserRepository userRepository;

    UserEntity userEntity;

    @BeforeEach
    void setup() {
        userEntity = new UserEntity("user","12345678","user@gmail.com", Role.USER);
        userRepository.save(userEntity);
    }

    /**
     * Test getUsers endpoint with user authorities
     * @throws Exception
     */
    @Test
    @WithMockUser(username = "user", roles = "USER")
    public void getUsersWithUserAuthorities() throws Exception {
        mockMvc.perform(get("/api/users"))
                .andExpect(status().isForbidden());

    }

    /**
     * Test getUsers endpoint with admin authorities
     * @throws Exception
     */
    @Test
    @WithMockUser(username = "user", roles = "ADMIN")
    public void getUsersWithAdminAuthorities() throws Exception {
        mockMvc.perform(get("/api/users"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isNotEmpty())
                .andExpect(jsonPath("$[*].password").doesNotExist());
    }

}
