package com.moukiladev.novelblog.dto.comment;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class CreateCommentRequest {
    @NotBlank
    private String authorName;
    @NotBlank(message = "The content is required")
    private String content;
    @NotNull(message = "The id of the post is required")
    private Long postId;
    //Contructors
    public CreateCommentRequest(){};
    public CreateCommentRequest(String authorName, String content, Long postId){
        this.content = content;
        this.authorName = authorName;
        this.postId = postId;
    };
    //Getters and Setters
    public String getContent() {

        return content;
    }

    public void setContent(String content) {

        this.content = content;
    }

    public String getAuthorName() {
        return authorName;
    }

    public void setAuthorName(String authorName) {
        this.authorName = authorName;
    }

    public Long getPostId() {

        return postId;
    }
    public void setPostId(Long postId) {

        this.postId = postId;
    }
}