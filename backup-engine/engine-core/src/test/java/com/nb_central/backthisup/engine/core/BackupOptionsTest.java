package com.nb_central.backthisup.engine.core;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class BackupOptionsTest {

    @Test
    void acceptsValidGlobPatterns() {
        BackupOptions options = new BackupOptions(SymbolicLinkPolicy.FOLLOW,
                List.of("**/*.tmp", ".cache/**", "{a,b}.log"));
        assertEquals(SymbolicLinkPolicy.FOLLOW, options.symbolicLinkPolicy());
        assertEquals(3, options.excludePatterns().size());
    }

    @Test
    void acceptsNoExclusionPatterns() {
        assertDoesNotThrow(() -> new BackupOptions(SymbolicLinkPolicy.SKIP, List.of()));
    }

    @Test
    void rejectsBlankPatterns() {
        assertThrows(IllegalArgumentException.class,
                () -> new BackupOptions(SymbolicLinkPolicy.SKIP, List.of("  ")));
        assertThrows(IllegalArgumentException.class,
                () -> new BackupOptions(SymbolicLinkPolicy.SKIP, List.of("")));
    }

    @Test
    void rejectsPatternsThatAreNotValidGlobs() {
        assertThrows(IllegalArgumentException.class,
                () -> new BackupOptions(SymbolicLinkPolicy.SKIP, List.of("[unclosed")));
    }

    @Test
    void copiesThePatternListSoLaterChangesDoNotAffectTheOptions() {
        List<String> patterns = new ArrayList<>(List.of("*.tmp"));
        BackupOptions options = new BackupOptions(SymbolicLinkPolicy.SKIP, patterns);
        patterns.add("*.log");
        assertEquals(1, options.excludePatterns().size());
    }

    @Test
    void exposesAnUnmodifiablePatternList() {
        BackupOptions options = new BackupOptions(SymbolicLinkPolicy.SKIP, List.of("*.tmp"));
        assertThrows(UnsupportedOperationException.class, () -> options.excludePatterns().add("*.log"));
    }

    @Test
    void requiresThePolicyAndThePatternList() {
        assertThrows(NullPointerException.class, () -> new BackupOptions(null, List.of()));
        assertThrows(NullPointerException.class, () -> new BackupOptions(SymbolicLinkPolicy.SKIP, null));
    }
}
