package com.example.userauthservice.models;

import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
public class Role extends BaseModel{

    private String value; // "ADMIN", "USER", "MODERATOR"
    // List<Privileges>


    // USER : ROLE
    //    M : M

}
