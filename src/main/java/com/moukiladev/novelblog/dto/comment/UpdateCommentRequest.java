package com.moukiladev.novelblog.dto.comment;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class UpdateCommentRequest {
    @NotNull(message = "The id of the comment is required")
    private Long id;
    @NotBlank(message = "The content is required")
    private String content;

    //Constructors
    public UpdateCommentRequest(){}
    public UpdateCommentRequest(Long id, String content){
        this.id = id;
        this.content = content;
    }
    //Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long commentId) {
        this.id = commentId;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }
}