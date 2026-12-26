package com.nb_central.backthisup.engine.core;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class BackupStatisticsTest {

    @Test
    void acceptsZeroCounters() {
        assertDoesNotThrow(() -> new BackupStatistics(0, 0, 0, 0, 0, 0));
    }

    @Test
    void rejectsANegativeCounterInEveryPosition() {
        assertThrows(IllegalArgumentException.class, () -> new BackupStatistics(-1, 0, 0, 0, 0, 0));
        assertThrows(IllegalArgumentException.class, () -> new BackupStatistics(0, -1, 0, 0, 0, 0));
        assertThrows(IllegalArgumentException.class, () -> new BackupStatistics(0, 0, -1, 0, 0, 0));
        assertThrows(IllegalArgumentException.class, () -> new BackupStatistics(0, 0, 0, -1, 0, 0));
        assertThrows(IllegalArgumentException.class, () -> new BackupStatistics(0, 0, 0, 0, -1, 0));
        assertThrows(IllegalArgumentException.class, () -> new BackupStatistics(0, 0, 0, 0, 0, -1));
    }
}
