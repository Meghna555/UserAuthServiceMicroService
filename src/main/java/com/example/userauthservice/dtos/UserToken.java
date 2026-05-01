package com.example.userauthservice.dtos;

import com.example.userauthservice.models.User;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserToken {

    private User user;
    private String token;

    public UserToken(User user, String token) {
        this.user = user;
        this.token = token;
    }

}
