package com.moukiladev.novelblog;

import com.moukiladev.novelblog.entity.*;
import com.moukiladev.novelblog.exception.ResourceNotFoundException;
import com.moukiladev.novelblog.repository.CategoryRepository;
import com.moukiladev.novelblog.repository.CommentRepository;
import com.moukiladev.novelblog.repository.PostRepository;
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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class CommentControllerTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private CommentRepository commentRepository;
    @Autowired
    private PostRepository postRepository;
    @Autowired
    private CategoryRepository categoryRepository;
    @Autowired
    private UserRepository userRepository;

    private Comment savedComment;
    private Post savedPost;
    private Category savedCategory;
    private UserEntity alice;

    /**
     * Set up test data.
     */
    @BeforeEach
    void setUp() {
        // Initialize the two users
        alice = userRepository.save(new UserEntity("Alice", "12345678", "alice@testmail.com", Role.USER));
        userRepository.save(new UserEntity("Bob", "12345678", "bob@testmail.au", Role.USER));
        // Initialize and set the catedory of the post
        savedCategory = categoryRepository.save(new Category("The_category"));
        savedPost = postRepository.save(new Post("Test Post", "Test Content", alice, savedCategory));
        // Initialize the ownership of the comment
        savedComment = commentRepository.save(new Comment("Test Comment", alice, savedPost));
    }

    /**
     * Test updating a comment with the non-owner.
     */
    @Test
    @WithMockUser(username = "Bob", roles = "USER")
    void updateCommentTestWithTheNonOwner() throws Exception{
        mockMvc.perform(put("/api/comments")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                       {
                            "id": %d,
                            "content": "Updated Comment"
                       }""".formatted(savedComment.getId())))
                .andExpect(status().isForbidden());
        commentRepository.findById(savedComment.getId());
    }

    /**
     * Test updating a comment with the owner.
     */
    @Test
    @WithMockUser(username = "Alice", roles = "USER")
    void updateCommentTestWithTheOwner() throws Exception{
        mockMvc.perform(put("/api/comments")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                       {
                            "id": %d,
                            "content": "Updated Comment"
                       }""".formatted(savedComment.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(savedComment.getId()))
                .andExpect(jsonPath("$.authorName").value(alice.getUsername()));
        String responseContent = commentRepository.findById(savedComment.getId())
                .orElseThrow( () -> new ResourceNotFoundException("Comment not found"))
                .getContent();
        assertEquals(savedComment.getContent(), responseContent);

    }
}
