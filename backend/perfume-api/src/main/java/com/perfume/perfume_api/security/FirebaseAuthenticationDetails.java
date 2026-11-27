package com.perfume.perfume_api.security;

import java.time.Instant;

public record FirebaseAuthenticationDetails(

        Instant authTime

) {
}