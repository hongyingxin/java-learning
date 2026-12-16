package com.hong.learning;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class NicknameServiceTest {
    private final NicknameService service = new NicknameService();

    @Test
    void missingNicknameShowsGuest() {
        Assertions.assertEquals("游客", service.displayName(null));
    }

    @Test
    void blankNicknameShowsGuest() {
        Assertions.assertEquals("游客", service.displayName("   "));
    }

    @Test
    void removesSurroundingSpaces() {
        Assertions.assertEquals("hong", service.displayName("  hong  "));
    }
}
