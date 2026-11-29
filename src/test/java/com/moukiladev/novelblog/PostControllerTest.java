package com.moukiladev.novelblog;

import com.moukiladev.novelblog.entity.Category;
import com.moukiladev.novelblog.entity.Role;
import com.moukiladev.novelblog.entity.UserEntity;
import com.moukiladev.novelblog.repository.CategoryRepository;
import com.moukiladev.novelblog.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


/**
 * @author MoukilaDev
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class PostControllerTest {
    @Autowired
    MockMvc mockMvc;

    @Autowired
    UserRepository userRepository;

    @Autowired
    CategoryRepository categoryRepository;

    private Category savedCategory;

    /**
     * @throws Exception
     */
    @BeforeEach
    void setUp() {
        userRepository.save(new UserEntity("user", "12345678", "user@gmail.com", Role.ADMIN));
        savedCategory = categoryRepository.save(new Category("category"));
    }

    /**
     * @throws Exception
     * Smoke test to ensure that the controller is working as expected.
     */
    @Test
    void getAllPostsTest() throws Exception{
            mockMvc.perform(get("/api/posts"))
                    .andExpect(status().isOk());
    }

    /**
     * @throws Exception
     */
    @Test
    void createPostsTest() throws Exception{
            mockMvc.perform(post("/api/posts")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{}"))
                    .andExpect(status().isUnauthorized());
    }

    /**
     * @throws Exception
     */
    @Test
    @WithMockUser(roles = "USER")
    void createPostsTestWithUserAuthorities() throws Exception{
            mockMvc.perform(post("/api/posts")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{}"))
                    .andDo(print())
                    .andExpect(status().isForbidden());
    }

    /**
     * @throws Exception
     */
    @Test
    @WithMockUser(username = "user", roles = "ADMIN")
    void createPostsTestWithAdminAuthorities() throws Exception{
            mockMvc.perform(post("/api/posts")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                            {
                                "title": "ti",
                                "content": "co",
                                "categoryId": %s
                            }""".formatted(savedCategory.getId())))
                    .andExpect(jsonPath("$.authorName").value("user"))
                    .andExpect(jsonPath("$.categoryName").value("category"))
                    .andExpect(status().isOk());
    }
}
