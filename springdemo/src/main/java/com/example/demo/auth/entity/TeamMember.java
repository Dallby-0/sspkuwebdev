package com.example.demo.auth.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TeamMember {
    private Long teamId;
    private Long userId;
    private Integer roleType;
    private LocalDateTime joinTime;
}