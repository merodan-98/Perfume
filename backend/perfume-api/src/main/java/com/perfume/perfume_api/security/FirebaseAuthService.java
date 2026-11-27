package com.perfume.perfume_api.security;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.FirebaseToken;

import org.springframework.stereotype.Service;

@Service
public class FirebaseAuthService {

    public FirebaseToken verifyToken(String idToken) {

        try {

            return FirebaseAuth.getInstance()
                    .verifyIdToken(idToken, true);

        } catch (FirebaseAuthException e) {

            throw new RuntimeException(
                    "유효하지 않은 Firebase 토큰입니다.",
                    e
            );
        }
    }

    public String getUid(String idToken) {

        return verifyToken(idToken).getUid();
    }
}