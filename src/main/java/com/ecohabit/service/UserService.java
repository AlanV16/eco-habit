package com.ecohabit.service;

import java.util.List;

import com.ecohabit.dto.UserRegistrationDto;
import com.ecohabit.entity.User;

public interface UserService {
    User registerUser(UserRegistrationDto registrationDto) throws Exception;
    List<User> findAllUsers();
    void toggleUserStatus(Long userId) throws Exception;
}