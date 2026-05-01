package com.hjxh.srm;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordTest {
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String rawPassword = "admin123";
        String encodedPassword = encoder.encode(rawPassword);
        System.out.println("New encoded password: " + encodedPassword);
        
        // Test match with existing hash
        String existingHash = "$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iKTx5.BUJW9fX.q.1y5M9P9fXO.S";
        System.out.println("Matches existing: " + encoder.matches(rawPassword, existingHash));
    }
}
