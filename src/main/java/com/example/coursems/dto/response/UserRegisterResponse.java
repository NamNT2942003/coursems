package com.example.coursems.dto.response;

import com.example.coursems.entities.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class UserRegisterResponse {
    private String username;
    private String email;
    private String fullName;
    private Role role ;
}
