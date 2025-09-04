package com.app.blog.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.app.blog.models.Posts;
import com.app.blog.models.Users;

import java.util.List;

public interface PostRepository extends JpaRepository<Posts, Integer> {
    List<Posts> findByPublishedBy(Users user);
}