package com.app.blog.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.app.blog.dto.RegisterUserDTO;
import com.app.blog.dto.LoginDto;
import com.app.blog.models.Users;
import com.app.blog.repository.UserRepository;
import com.app.blog.util.JWTUtils;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.app.blog.util.EntityHawk;

import java.util.Random;

@RestController
@RequestMapping("/")
public class UserController extends EntityHawk{

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private JWTUtils jwtUtils;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();


    @PostMapping("register")
    public ResponseEntity<?> register(@RequestBody RegisterUserDTO dto) {
        if (dto.getEmail() == null || dto.getEmail().isEmpty()) {
            return genericSuccess("Email Email cannot be blank");
        }
        if (dto.getPassword() == null || dto.getPassword().isEmpty()) {
            return genericSuccess("Password cannot be blank");
        }
        if (dto.getName() == null || dto.getName().isEmpty()) {
            return genericSuccess("Name cannot be blank");
        }
        if (userRepository.findByEmail(dto.getEmail()) != null) {
            return genericSuccess("Email already registered");
        }
        Users user = new Users();
        user.setUserName(dto.getName());
        user.setEmail(dto.getEmail());
        user.setPassword(dto.getPassword());
        userRepository.save(user);
        return genericSuccess("User Registered");
    }

    @PostMapping("login")
    public ResponseEntity<?> login(@RequestBody LoginDto dto) {
        Users user = userRepository.findByEmail(dto.getEmail());
        if (user == null || !dto.getPassword().matches(user.getPassword())) {
            return ResponseEntity.ok(java.util.Collections.singletonMap("data", "Invalid Username or Password"));
        }
        String jwt = jwtUtils.CreateJWTToken(user);
        return ResponseEntity.ok(java.util.Collections.singletonMap("data", jwt));
    }
}
