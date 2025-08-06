package com.example.Insight_be.service;

import com.example.Insight_be.config.JwtUtil;
import com.example.Insight_be.domain.User;
import com.example.Insight_be.dto.LoginResponseDto;
import com.example.Insight_be.dto.UserLoginDto;
import com.example.Insight_be.dto.UserRegisterDto;
import com.example.Insight_be.dto.UserResponseDto;
import com.example.Insight_be.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;

    public LoginResponseDto login(UserLoginDto dto) {
        User user = userRepository.findByEmail(dto.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("이메일이 존재하지 않습니다."));

        if (!user.getPassword().equals(dto.getPassword())) {
            throw new IllegalArgumentException("비밀번호가 일치하지 않습니다.");
        }

        String token = jwtUtil.createToken(user.getEmail());

        return new LoginResponseDto(token, user.getId(), user.getEmail(), user.getName());
    }

    public UserResponseDto register(UserRegisterDto dto) {
        if (userRepository.findByEmail(dto.getEmail()).isPresent()) {
            throw new IllegalArgumentException("이미 존재하는 이메일입니다.");
        }

        // UUID는 User 클래스에서 builder 사용 시 자동 생성됨
        User user = User.builder()
                .email(dto.getEmail())
                .password(dto.getPassword())
                .name(dto.getName())
                .birthDate(dto.getBirthDate())
                .build();

        userRepository.save(user);

        return new UserResponseDto(user.getId(), user.getEmail());
    }
}
