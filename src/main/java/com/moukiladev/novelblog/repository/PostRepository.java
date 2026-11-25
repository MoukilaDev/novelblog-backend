package com.moukiladev.novelblog.repository;

import com.moukiladev.novelblog.entity.Post;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.lang.NonNullApi;

public interface PostRepository extends JpaRepository<Post, Long> {}
