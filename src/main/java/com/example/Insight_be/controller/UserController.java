package com.example.Insight_be.controller;

import com.example.Insight_be.dto.LoginResponseDto;
import com.example.Insight_be.dto.UserLoginDto;
import com.example.Insight_be.dto.UserRegisterDto;
import com.example.Insight_be.dto.UserResponseDto;
import com.example.Insight_be.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/user")
public class UserController {

    private final UserService userService;

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDto> login(@RequestBody UserLoginDto dto) {
        return ResponseEntity.ok(userService.login(dto));
    }

    @PostMapping("/register")
    public ResponseEntity<UserResponseDto> register(@RequestBody UserRegisterDto dto) {
        return ResponseEntity.ok(userService.register(dto));
    }
}