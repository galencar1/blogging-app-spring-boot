package com.app.blog.controllers;

import com.app.blog.dto.PostDto;
import com.app.blog.dto.UpdatePostDTO;
import com.app.blog.models.Posts;
import com.app.blog.models.Users;
import com.app.blog.repository.PostRepository;
import com.app.blog.repository.UserRepository;
import com.app.blog.util.EntityHawk;
import com.app.blog.util.JWTUtils;
import com.app.blog.util.PostMapper;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import com.app.blog.util.Constants;
import org.json.JSONArray;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.json.JSONObject;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
public class GlobalController extends EntityHawk {
    @Autowired
    private PostRepository postRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private JWTUtils jwtUtils;

    @PostMapping("/publish")
    public ResponseEntity<?> publish(@RequestBody PostDto dto, @RequestHeader("Authorization") String token) {
        // Autenticação JWT (simplificada)
        Users user = getUserFromToken(token);
        if (user == null) return genericError("Invalid token");
        if (dto.getTitle() == null || dto.getTitle().trim().isEmpty()) return genericError("Title should not be empty");
        if (dto.getBody() == null || dto.getBody().trim().isEmpty()) return genericError("body should not be empty");
        Posts post = new Posts();
        post.setPostTitle(dto.getTitle());
        post.setPostBody(dto.getBody());
        post.setPublishedBy(user);
        postRepository.save(post);
        return genericSuccess("Published");
    }

    @GetMapping("/getPost")
    public ResponseEntity<?> getAllPosts(@RequestHeader("Authorization") String token) {
        List<Posts> posts = postRepository.findAll();
        List<Map> dtos = posts.stream().map(
                post -> new PostMapper().postDetailsToMap(post))
                .collect(Collectors.toList());
        JSONObject res = new JSONObject();
        res.put("data", dtos);
        return ResponseEntity.ok(res.toString());
    }

    @GetMapping("/getPostCount")
    public ResponseEntity<?> getPostCount(@RequestHeader("Authorization") String token) {
        if (getUserFromToken(token) == null) return genericError("Invalid token");
        long count = postRepository.count();
        return genericSuccess(count);
    }

    @GetMapping("/getPostByUser/{userId}")
    public ResponseEntity<?> getPostByUser(@PathVariable Integer userId, @RequestHeader("Authorization") String token) {
        Users user = userRepository.findById(userId).orElse(null);
        JSONObject res = new JSONObject();
        if (user == null || user.getPostsList() == null || user.getPostsList().isEmpty()) {
            res.put("data", "No posts by user Id " + userId);
            res.put("status", false);
        } else {
            List<Posts> posts = user.getPostsList();
            List<Map> dtos = posts.stream()
                    .map(post -> new PostMapper().postDetailsToMap(post))
                    .collect(Collectors.toList());
            res.put("data", new JSONArray(dtos));
            res.put("status", true);
        }
        return ResponseEntity.ok(res.toString());
    }

    @GetMapping("/getPost/{postId}")
    public ResponseEntity<?> getPostById(@PathVariable Integer postId, @RequestHeader("Authorization") String token) {
        Posts post = postRepository.findById(postId).orElse(null);
        JSONObject res = new JSONObject();
        if (post == null) {
            res.put("data", "Post Not Found");
            res.put("status", false);
        } else {
            Map postMap = new PostMapper().postDetailsToMap(post);
            res.put("data", postMap);
            res.put("status", true);
        }
        return ResponseEntity.ok(res.toString());
    }

    @PostMapping("/updatePost")
    public ResponseEntity<?> updatePost(@RequestBody UpdatePostDTO dto, @RequestHeader("Authorization") String token) {
        Users user = getUserFromToken(token);
        if (user == null) return genericError("Invalid token");
        Optional<Posts> postOpt = postRepository.findById(dto.getPost_id());
        if (!postOpt.isPresent()) return genericError("Post Not Found");
        Posts post = postOpt.get();
        if (!post.getPublishedBy().getUserId().equals(user.getUserId())) return genericError("Unauthorized");
        post.setPostTitle(dto.getTitle());
        post.setPostBody(dto.getBody());
        postRepository.save(post);
        return genericSuccess("Post updated");
    }

    @GetMapping("/deletePost/{postId}")
    public ResponseEntity<?> deletePost(@PathVariable Integer postId, @RequestHeader("Authorization") String token) {
        Users user = getUserFromToken(token);
        if (user == null) return genericError("Invalid token");
        Optional<Posts> postOpt = postRepository.findById(postId);
        if (!postOpt.isPresent()) return genericError("Post Not Found");
        Posts post = postOpt.get();
        if (!post.getPublishedBy().getUserId().equals(user.getUserId())) return genericError("Unauthorized");
        postRepository.delete(post);
        return genericSuccess("Post Deleted");
    }

    // Método utilitário para extrair usuário do token JWT
    private Users getUserFromToken(String token) {
        try {
            if (token == null || !token.startsWith("Bearer ")) return null;
            String jwt = token.substring(7);
            Claims claims = Jwts.parser()
                .setSigningKey(Constants.JWT_SECRET)
                .parseClaimsJws(jwt)
                .getBody();
            String email = (String) claims.get("email");
            System.out.println("[JWT DEBUG] Email extraído do token: " + email);
            return userRepository.findByEmail(email);
        } catch (Exception e) {
            System.out.println("[JWT DEBUG] Erro ao extrair usuário do token: " + e.getMessage());
            return null;
        }
    }
}
