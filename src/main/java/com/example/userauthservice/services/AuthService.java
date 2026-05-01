package com.example.userauthservice.services;

import com.example.userauthservice.dtos.UserToken;
import com.example.userauthservice.exceptions.IncorrectPasswordException;
import com.example.userauthservice.exceptions.UserAlreadyExistException;
import com.example.userauthservice.exceptions.UserNotExistException;
import com.example.userauthservice.models.Role;
import com.example.userauthservice.models.Session;
import com.example.userauthservice.models.State;
import com.example.userauthservice.models.User;
import com.example.userauthservice.repositories.RoleRepo;
import com.example.userauthservice.repositories.SessionRepo;
import com.example.userauthservice.repositories.UserRepo;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.MacAlgorithm;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class AuthService implements IAuthService{

    @Autowired
    private UserRepo userRepo;

    @Autowired
    private RoleRepo roleRepo;

    @Autowired
    private BCryptPasswordEncoder bCryptPasswordEncoder;

    @Autowired
    private SecretKey secretKey;

    @Autowired
    private SessionRepo sessionRepo;

    @Override
    public User signup(String name, String email, String password) {

        // Check if user with email already exists or not
        Optional<User> optionalUser = userRepo.findByEmail(email);

        if(optionalUser.isPresent()){
            throw new UserAlreadyExistException("User with email "+ email + " already exists");
        }

        User user = new User();
        user.setUsername(name);
        user.setEmail(email);

        // Encoding passowrd
        user.setPasswordHash(bCryptPasswordEncoder.encode(password));

        user.setState(State.ACTIVE);
        //user.setCreatedAt(System.currentTimeMillis());    :- JPA Auditing
        //user.setLastUpdatedAt(System.currentTimeMillis());

        // Assign Default role to user
        Optional<Role> optionalRole = roleRepo.findByValue("DEFAULT");
        Role roleToBeSet;

        if(optionalRole.isEmpty()){
            Role role = new Role();
            role.setValue("DEFAULT");
            roleRepo.save(role);
            roleToBeSet = role;
        }
        else{
            roleToBeSet = optionalRole.get();
        }

        user.setRoles(List.of(roleToBeSet));

        return userRepo.save(user);

    }

    @Override
    public UserToken login(String email, String password) {

        /*
        1) salt and cost factor
        2) extract from db passwordHash
        3) use the same salt and cost factor to encode raw password
        4) then compare
        */

        Optional<User> optionalUser = userRepo.findByEmail(email);
        if (optionalUser.isEmpty()) {
            throw new UserNotExistException("User with email "+ email + " does not exist");
        }

        User user = optionalUser.get();
        if( bCryptPasswordEncoder.matches(password, user.getPasswordHash()) ){

            // Generate JWT token and return it in response header
            Map<String,Object> payload = new HashMap<>();
            Long nowInMillis = System.currentTimeMillis(); // gets us timestamp in epoch
            payload.put("iat",nowInMillis);
            payload.put("exp",nowInMillis+100000);
            payload.put("userId",user.getId());
            payload.put("iss","Personal UserAuth Service");
            payload.put("scope",user.getRoles());
            //Payload generated

            //MacAlgorithm macAlgorithm = Jwts.SIG.HS256 ;
            //SecretKey secretKey = macAlgorithm.key().build();
            String token = Jwts.builder().claims(payload).signWith(secretKey).compact();

            // Store the session's info in the db (source of truth for all generated tokens)
            Session session = new Session();
            session.setUser(user);
            session.setToken(token);
            session.setState(State.ACTIVE);

            sessionRepo.save(session); 


            return new UserToken(user,token);
        }
        else{
            throw new IncorrectPasswordException("Incorrect password for user with email "+ email);
        }

    }

    public Boolean validateToken(String token) {

        Optional<Session> optionalSession = sessionRepo.findByToken(token);
        if( optionalSession.isEmpty()){
            return false;
        }

        /* Parsing :
                If the signature has been tampered with,
                the parser will throw an exception
         */
        JwtParser jwtParser = Jwts.parser().verifyWith(secretKey).build();
        Claims claims = jwtParser.parseSignedClaims(token).getPayload();

        Long currentTime = System.currentTimeMillis();
        Long expiryTime = (Long) claims.get("exp");

        if( expiryTime < currentTime ){
            // token expired
            Session session = optionalSession.get();
            session.setState(State.INACTIVE);
            sessionRepo.save(session);
            return false;
        }

        return true;
    }

}

/*

    JWT : has 3 parts
    header
    payload / claims
    signature

    While you can use any keys, following JWT standards is recommended:

    iat (Issued At): Timestamp of when the token was created.
    exp (Expiry): When the token becomes invalid.
    iss (Issuer): Who created the token (e.g., "scaler").
    userId: Custom claim for identification.
    scope: Roles/Permissions assigned to the user.

*/
