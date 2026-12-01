package com.MyPath.S_B.Controller.Auth;

import lombok.Data;

@Data
public class AuthenticationRequest {
    private String email;
    private String password;
}
