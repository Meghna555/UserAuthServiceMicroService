package com.example.userauthservice.services;

import com.example.userauthservice.dtos.UserToken;
import com.example.userauthservice.models.User;

public interface IAuthService {

    User signup(String name,String email, String password);

    UserToken login(String email, String password);

    Boolean validateToken(String token);

}
