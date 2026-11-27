package com.perfume.perfume_api.user.service;

import com.perfume.perfume_api.user.dto.UserRequest;
import com.perfume.perfume_api.user.dto.UserResponse;

public interface UserService {

    UserResponse getMe(String firebaseUid);

    UserResponse createOrGetUser(
            UserRequest request,
            String firebaseUid
    );

}