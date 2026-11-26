package com.moukiladev.novelblog.service;

import com.moukiladev.novelblog.dto.comment.CommentResponse;
import com.moukiladev.novelblog.dto.comment.CreateCommentRequest;
import com.moukiladev.novelblog.dto.comment.UpdateCommentRequest;
import com.moukiladev.novelblog.entity.Comment;
import com.moukiladev.novelblog.entity.Post;
import com.moukiladev.novelblog.entity.UserEntity;
import com.moukiladev.novelblog.exception.ResourceNotFoundException;
import com.moukiladev.novelblog.mapper.CommentMapper;
import com.moukiladev.novelblog.repository.CommentRepository;
import com.moukiladev.novelblog.repository.PostRepository;
import com.moukiladev.novelblog.repository.UserRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.util.List;
/**
 * Service class for managing comments.
 */
@Service
public class CommentService {
    // Injection of dependencies
    private final PostRepository postRepository;
    private final CommentRepository commentRepository;
    private final UserRepository userRepository;
    private final CommentMapper commentMapper;
    /**
     * Constructor for CommentService.
     */
    public CommentService(PostRepository postRepository
            , CommentRepository commentRepository, UserRepository userRepository, CommentMapper commentMapper){
        this.postRepository = postRepository;
        this.commentRepository = commentRepository;
        this.userRepository = userRepository;
        this.commentMapper = commentMapper;
    }
    /**
     * Retrieves a list of comments by post ID.
     * @param postId the ID of the post to retrieve comments for.
     * @return a list of comments.
     */
    public List<CommentResponse> getCommentsByPostId(Long postId){
        List<Comment> dbComments = commentRepository.findAllByPostId(postId);
        return dbComments.stream()
                .map(commentMapper::toCommentResponse)
                .toList();
    }

    /**
     * Retrieves a list of comments by author name.
     * @param authorName the name of the author to retrieve comments for.
     * @return the list of the author's comments.
     * @throws ResourceNotFoundException if the author is not found
     */
    public List<CommentResponse> findByAuthor(String authorName){
        //1- retrieve all comments belonging to the author
        List<Comment> dbComments = commentRepository.findAllByAuthor_Username(authorName);
        //2- map the comments to CommentResponse objects and return them
        return dbComments.stream()
                .map(commentMapper::toCommentResponse)
                .toList();
    }

    /**
     * Creates a new comment based on the provided request, and the current user.
     *
     * @param currentUser the authenticated current user.
     * @param dto the request containing the comment to be created.
     * @return a created comment.
     * @throws ResourceNotFoundException if the post or user is not found
     */
    public CommentResponse createComment(UserDetails currentUser, CreateCommentRequest dto){
        //1- retrieve the post associated with the comment
        Post post = postRepository.findById(dto.getPostId())
                .orElseThrow(() -> new ResourceNotFoundException("Post not found for this comment"));
        //2- verify the current user existence and retrieve it
        UserEntity author = userRepository.findByUsername(currentUser.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("user not found"));
        //3- create the comment
        Comment requestedComment = commentMapper.toCommentEntity(dto);
        //4- set the author and post
        requestedComment.setPost(post);
        requestedComment.setAuthor(author);
        //5- save and return the comment
        Comment savedComment = commentRepository.save(requestedComment);
        return commentMapper.toCommentResponse(savedComment);
    }

    /**
     * Updates an existing comment based on the provided request and the current user.
     * @param currentUser the authenticated current user
     * @param dto the update comment request
     * @return the updated comment response
     * @throws AccessDeniedException if the user is not authorized to update the comment
     * @throws ResourceNotFoundException if the comment is not found
     */
    public CommentResponse updateComment(UserDetails currentUser, UpdateCommentRequest dto){
        //1- retrieve & verify the targeted comment
        Comment requestedComment = commentRepository.findById(dto.getCommentId())
                .orElseThrow(() -> new ResourceNotFoundException("Comment not found"));
        //2- verify the user is authorized to update the comment
        if(!requestedComment.getAuthor().getUsername().equals(currentUser.getUsername())){
            throw new AccessDeniedException("Unauthorized");
        }
        //3- update the comment
        commentMapper.updateCommentFromDto(dto, requestedComment);
        //4- save and return the updated comment
        Comment savedComment = commentRepository.save(requestedComment);
        return commentMapper.toCommentResponse(savedComment);
    }

    /**
     * Deletes an existing comment based on the provided comment ID and the current user authorities.
     *
     * @param currentUser the authenticated current user.
     * @param commentId the ID of the comment to be deleted.
     * @throws AccessDeniedException if the user is not authorized to delete the comment
     * @throws ResourceNotFoundException if the comment is not found
     */
    public void deleteComment(UserDetails currentUser, Long commentId){
        //1- verify if the user is authorized to delete the comment
        if(currentUser.getAuthorities()
                .stream()
                .noneMatch(a -> a.getAuthority().equals("ROLE_ADMIN")))
            throw new AccessDeniedException("Unauthorized");
        //2- retrieve & verify the targeted comment
        Comment dbComment = commentRepository.findById(commentId)
                        .orElseThrow(() -> new ResourceNotFoundException("Comment not found"));
        //3- delete the comment
        commentRepository.deleteById(commentId);
    }
}