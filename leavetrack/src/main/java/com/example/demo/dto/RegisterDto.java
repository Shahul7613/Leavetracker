package com.example.demo.dto;

import com.example.demo.entity.SchoolUser;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RegisterDto {
    private String username;
    private String password;
    private SchoolUser.UserRole role;
    private String fullName;
}
