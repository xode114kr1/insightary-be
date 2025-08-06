package com.example.Insight_be.domain;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    @Id
    @Builder.Default
    private String id = UUID.randomUUID().toString();  // 빌더 사용 시에도 UUID 자동 생성

    private String name;

    private LocalDate birthDate;

    private String email;

    private String password;
}
