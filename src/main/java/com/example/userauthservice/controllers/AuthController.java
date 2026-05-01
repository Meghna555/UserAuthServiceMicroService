package com.example.userauthservice.controllers;

import com.example.userauthservice.dtos.*;
import com.example.userauthservice.exceptions.UnauthorizedException;
import com.example.userauthservice.models.User;
import com.example.userauthservice.services.IAuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/*
1)SignUp API :
    - Type of API : POST
    - Request : SignupRequestDTO
        - name, email, password
    - Response : UserDTO
        - name, email, roles, etc

2)Login API :
    - Type of API : POST
    - Request : LoginRequestDTO
        - email, password
    - Response : UserDTO
        - name, email, roles, etc (token can be included in Response header)

 */

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private IAuthService authService;

    @PostMapping("/signup")
    public ResponseEntity<UserDTO> signup( @RequestBody SignupRequestDTO signupRequestDTO) {

        try{
            User user = authService.signup(
                    signupRequestDTO.getName(),
                    signupRequestDTO.getEmail(),
                    signupRequestDTO.getPassword()
            );

            return new ResponseEntity<>(user.convertToUserDTO(), HttpStatus.CREATED);
        } catch(Exception e){
            throw e;
        }

    }

    @PostMapping("/login")
    public  ResponseEntity<UserDTO> login(@RequestBody LoginRequestDTO loginRequestDTO) {

        try{
            UserToken userToken = authService.login(
                    loginRequestDTO.getEmail(),
                    loginRequestDTO.getPassword()
            );

            // Setting the Headers
            HttpHeaders headers = new HttpHeaders();
            headers.add(HttpHeaders.SET_COOKIE, userToken.getToken());

            return ResponseEntity
                    .ok()
                    .headers(headers)
                    .body(userToken.getUser().convertToUserDTO());

        } catch (Exception e) {
            throw e;
        }

    }

    @PostMapping("/validate-token")
    public void validateToken(@RequestBody ValidateTokenDto validateTokenDto) {

        Boolean isValid = authService.validateToken(validateTokenDto.getToken());
        if( !isValid ){
            throw new UnauthorizedException("Invalid token");
        }

    }

}
