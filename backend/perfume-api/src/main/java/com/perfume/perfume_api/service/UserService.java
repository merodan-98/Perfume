package com.perfume.perfume_api.service;

import com.perfume.perfume_api.dto.user.UserRequest;
import com.perfume.perfume_api.dto.user.UserResponse;

import java.util.UUID;

public interface UserService {

    UserResponse getUser(UUID id);

    UserResponse createUser(UserRequest request);

}