package com.moukiladev.novelblog.mapper;

import com.moukiladev.novelblog.dto.post.CreatePostRequest;
import com.moukiladev.novelblog.dto.post.PostResponse;
import com.moukiladev.novelblog.dto.post.UpdatePostRequest;
import com.moukiladev.novelblog.entity.Post;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

/**
 * Mapper for the entity {@link Post} and its DTOs
 * {@link PostResponse}
 * {@link CreatePostRequest}
 * {@link UpdatePostRequest}.
 */
@Mapper(componentModel = "spring")
public interface PostMapper {
    //for the author attribute, the source is the author's username instead of the entire author object
    @Mapping(target ="authorName", source = "author.username")
    //for the category attribute, the source is the category's name instead of the entire category object
    @Mapping(target="categoryName", source = "category.categoryName")
    public PostResponse toPostResponse(Post post);

    //Ignore the category and author attributes when mapping from DTO to entity
    @Mapping(target = "category", ignore = true)
    @Mapping(target = "author", ignore = true)
    public Post toPostEntity(CreatePostRequest dto);

    //Take this existing Post and modify its properties using the data from the DTO.
    public void updatePostFromDto(UpdatePostRequest dto, @MappingTarget Post post);
}
