package com.example.databasepractice.util;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class PasswordUtilTest {

    @Test
    void hashesPasswordWithSha256LowercaseHex() {
        assertThat(PasswordUtil.sha256("admin123"))
                .isEqualTo("240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9");
    }

    @Test
    void matchesPlainPasswordAgainstStoredHash() {
        String storedHash = "7d551a4fb421bae4957db1baa81c617a80a5a7b5fa173660cc0db0be511f95a7";

        assertThat(PasswordUtil.matches("barista123", storedHash)).isTrue();
        assertThat(PasswordUtil.matches("wrong-password", storedHash)).isFalse();
    }
}
