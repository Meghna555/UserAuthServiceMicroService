package com.example.userauthservice.models;

import com.example.userauthservice.dtos.UserDTO;
import jakarta.persistence.Entity;
import jakarta.persistence.ManyToMany;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Entity
public class User extends BaseModel{

    private String username;
    private String email;
    private String passwordHash;

    @ManyToMany
    private List<Role> roles = new ArrayList<>();
    // USER : ROLE
    //    M : M

    public UserDTO convertToUserDTO() {
        UserDTO userDTO = new UserDTO();
        userDTO.setId(this.getId());
        userDTO.setName(this.username);
        userDTO.setEmail(this.email);
        userDTO.setRoles(this.roles);
        return userDTO;
    }

}
