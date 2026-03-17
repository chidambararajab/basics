package com.project.basics.mapper;

import com.project.basics.dto.SignupRequest;
import com.project.basics.entity.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public User toEntity(SignupRequest request) {
        return new User(
                request.getName(),
                request.getEmail(),
                request.getPassword(), // password will be encoded in service layer
                User.Provider.LOCAL,
                User.Role.USER
        );
    }
}
