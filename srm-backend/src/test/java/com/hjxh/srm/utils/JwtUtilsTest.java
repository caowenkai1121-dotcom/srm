package com.hjxh.srm.utils;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JwtUtilsTest {

    private JwtUtils jwtUtils;

    @BeforeEach
    void setUp() {
        jwtUtils = new JwtUtils();
        // 使用反射设置私有字段，避免依赖Spring容器
        try {
            var secretField = JwtUtils.class.getDeclaredField("secret");
            secretField.setAccessible(true);
            secretField.set(jwtUtils, "this-is-a-test-secret-key-for-jwt-utils-testing-minimum-256-bits");

            var expirationField = JwtUtils.class.getDeclaredField("expiration");
            expirationField.setAccessible(true);
            expirationField.set(jwtUtils, 3600000L); // 1小时
        } catch (Exception e) {
            fail("无法初始化测试：" + e.getMessage());
        }
        jwtUtils.init();
    }

    @Test
    void generateToken_shouldReturnNonNullToken() {
        String token = jwtUtils.generateToken(1L, "admin");
        assertNotNull(token);
        assertTrue(token.length() > 0);
    }

    @Test
    void getUserId_shouldReturnCorrectId() {
        String token = jwtUtils.generateToken(42L, "testUser");
        Long userId = jwtUtils.getUserId(token);
        assertEquals(42L, userId);
    }

    @Test
    void getUsername_shouldReturnCorrectUsername() {
        String token = jwtUtils.generateToken(1L, "admin");
        String username = jwtUtils.getUsername(token);
        assertEquals("admin", username);
    }

    @Test
    void validateToken_withValidToken_shouldReturnTrue() {
        String token = jwtUtils.generateToken(1L, "admin");
        assertTrue(jwtUtils.validateToken(token));
    }

    @Test
    void validateToken_withInvalidToken_shouldReturnFalse() {
        assertFalse(jwtUtils.validateToken("invalid.token.here"));
        assertFalse(jwtUtils.validateToken(""));
        assertFalse(jwtUtils.validateToken(null));
    }

    @Test
    void generateToken_differentUsers_shouldReturnDifferentTokens() {
        String token1 = jwtUtils.generateToken(1L, "admin");
        String token2 = jwtUtils.generateToken(2L, "user");

        Long userId1 = jwtUtils.getUserId(token1);
        Long userId2 = jwtUtils.getUserId(token2);

        assertEquals(1L, userId1);
        assertEquals(2L, userId2);
        assertNotEquals(userId1, userId2);
    }

    @Test
    void getUserId_withInvalidToken_shouldReturnNull() {
        assertNull(jwtUtils.getUserId("invalid.token"));
    }

    @Test
    void getUsername_withInvalidToken_shouldReturnNull() {
        assertNull(jwtUtils.getUsername("invalid.token"));
    }

}
