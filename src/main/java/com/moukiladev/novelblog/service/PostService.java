package com.moukiladev.novelblog.service;

import com.moukiladev.novelblog.dto.post.CreatePostRequest;
import com.moukiladev.novelblog.dto.post.PostResponse;
import com.moukiladev.novelblog.dto.post.UpdatePostRequest;
import com.moukiladev.novelblog.entity.Category;
import com.moukiladev.novelblog.entity.Post;
import com.moukiladev.novelblog.entity.UserEntity;
import com.moukiladev.novelblog.exception.ResourceNotFoundException;
import com.moukiladev.novelblog.mapper.PostMapper;
import com.moukiladev.novelblog.repository.CategoryRepository;
import com.moukiladev.novelblog.repository.PostRepository;
import com.moukiladev.novelblog.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

/**
 * Service class for managing posts.
 */
@Service
public class PostService {
    private final PostRepository postRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;
    private final PostMapper postMapper;
    public PostService(PostRepository postRepository, CategoryRepository categoryRepository, UserRepository userRepository
            , PostMapper postMapper){
        this.postRepository = postRepository;
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
        this.postMapper = postMapper;
    }

    /**
     * Retrieves all posts with pagination.
     *
     * @param p the pageable object for pagination
     * @return a page of posts
     */
    public Page<PostResponse> getAllPosts(Pageable p){

        Page<Post> savedPosts = postRepository.findAll(p);
        return savedPosts.map(postMapper::toPostResponse);
    }

    /**
     * Retrieves existing post by its ID.
     *
     * @param id the ID of the post
     * @return a post
     * @throws com.moukiladev.novelblog.exception.ResourceNotFoundException if the post is not found
     */
    public PostResponse findById(Long id){

            Post savedPost = postRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Post not found"));
            return postMapper.toPostResponse(savedPost);
    }

    /**
     * Creates a post for an authenticated administrator.
     *
     * @param currentUser the authenticated current user
     * @param dto data for the post to be created
     * @return the created post
     * @throws com.moukiladev.novelblog.exception.ResourceNotFoundException if the category or author is not found
     * @throws org.springframework.security.access.AccessDeniedException if the user is unauthorized
     */
    public PostResponse createPost(UserDetails currentUser, CreatePostRequest dto){

        //1- retrieve the category's targeted post
        Category category= categoryRepository.findById(dto.getCategoryId())
                .orElseThrow(()-> new ResourceNotFoundException("Category not found"));

        //2- retrieve the author based on the current user's username
        UserEntity author = userRepository.findByUsername(currentUser.getUsername())
                .orElseThrow(()-> new AccessDeniedException("User not found"));

        //3- check if the user is authorized to create a post
        if(currentUser.getAuthorities()
                .stream()
                .noneMatch(a -> a.getAuthority().equals("ROLE_ADMIN")))
            throw new AccessDeniedException("Unauthorized");

        //4- create the post entity from the dto
        Post requestedPost = postMapper.toPostEntity(dto);

        //5- set the author and category to the post entity.
        requestedPost.setAuthor(author);
        requestedPost.setCategory(category);

        //6- save and return the post entity
        Post savedPost = postRepository.save(requestedPost);
        return postMapper.toPostResponse(savedPost);
    }

    /**
     * update one post based on id and the
     *
     * @param currentUser the authenticated current user
     * @param dto data for the post to be updated
     * @param id the ID of the post to be updated
     * @return an updated post
     * @throws AccessDeniedException if the user is not authorized
     * @throws ResourceNotFoundException if the category of the post is not found
     */
    public PostResponse updatePost(UserDetails currentUser, UpdatePostRequest dto, Long id){

        //1- check if the user is authorized
        if(currentUser.getAuthorities()
                .stream()
                .noneMatch(a -> a.getAuthority().equals("ROLE_ADMIN")))
            throw new AccessDeniedException("Unauthorized");

        //2- retrieve the category of the requested post
        Category category = categoryRepository.findById(dto.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException ("Category of this post not found"));

        //3- retrieve the post to be updated and update it
        Post dbPost = postRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException ("Post not found"));
        postMapper.updatePostFromDto(dto, dbPost);

        //4- Set the category of the post
        dbPost.setCategory(category);

        //5- save and return the updated post
        Post savedPost = postRepository.save(dbPost);
         return postMapper.toPostResponse(savedPost);
    }

    /**
     * delete one post based on id and the
     *
     * @param id the ID of the post to be deleted
     * @param currentUser the authenticated current user
     * @throws AccessDeniedException if the user is not authorized
     * @throws ResourceNotFoundException if the post is not found
     */
    public void deleteByPostId(Long id, UserDetails currentUser){

        //1- check if the user is authorized
        if(currentUser.getAuthorities()
                .stream()
                .noneMatch(a -> a.getAuthority().equals("ROLE_ADMIN")))
            throw new AccessDeniedException("Unauthorized");

        //2- retrieve the post to be deleted and delete it
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException ("Post not found"));
        postRepository.delete(post);
    }
}
