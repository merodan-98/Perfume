package com.perfume.perfume_api.user.service;

import java.util.UUID;

import com.perfume.perfume_api.user.dto.UserRequest;
import com.perfume.perfume_api.user.dto.UserResponse;

public interface UserService {

    UserResponse getUser(UUID id);

    UserResponse createUser(UserRequest request);

}