package com.MyPath.S_B.Service.Auth;

import com.MyPath.S_B.Entity.Enum.Role;
import lombok.Data;

import java.util.UUID;

@Data
public class UserDto {
    private UUID id;
    private String email;
    private String name;
    private Role role;
}
