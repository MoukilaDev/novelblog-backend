package com.moukiladev.novelblog.dto.post;
/**
 * Represents the response contract for a post.
 */
public class PostResponse {

    private Long id;
    private String title;
    private String categoryName;
    private String content;
    private String authorName;

    public PostResponse(){};
    public PostResponse(Long id, String title, String categoryName, String content, String authorName){
        this.id = id;
        this.title =title;
        this.categoryName = categoryName;
        this.content = content;
        this.authorName = authorName;
    }

    public Long getId() {
        return id;
    }
    public void setId(Long id) {
        this.id = id;
    }
    public String getTitle() {
        return title;
    }
    public void setTitle(String title) {
        this.title = title;
    }
    public String getCategoryName() {
        return categoryName;
    }
    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }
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
}