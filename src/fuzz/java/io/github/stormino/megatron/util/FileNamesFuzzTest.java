package io.github.stormino.megatron.util;

import com.code_intelligence.jazzer.junit.FuzzTest;

import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Fuzzes the sanitizers that turn attacker-controlled Mega node names into local names.
 * Checks the guarantees documented on {@link FileNames}: together, no separators and no
 * dot-only names mean a sanitized name can never leave its target directory.
 */
class FileNamesFuzzTest {

    private static final Set<String> DEVICE_NAMES = Set.of(
            "CON", "PRN", "AUX", "NUL",
            "COM1", "COM2", "COM3", "COM4", "COM5", "COM6", "COM7", "COM8", "COM9",
            "LPT1", "LPT2", "LPT3", "LPT4", "LPT5", "LPT6", "LPT7", "LPT8", "LPT9");

    @FuzzTest(maxDuration = "5m")
    void sanitizeFileName(byte[] input) {
        String name = new String(input, StandardCharsets.UTF_8);
        assertSafe(name, FileNames.sanitizeFileName(name, "fallback"), FileNames.MAX_FILE_NAME_LENGTH);
    }

    @FuzzTest(maxDuration = "5m")
    void sanitizeFolderName(byte[] input) {
        String name = new String(input, StandardCharsets.UTF_8);
        assertSafe(name, FileNames.sanitizeFolderName(name, "fallback"), FileNames.MAX_FOLDER_NAME_LENGTH);
    }

    private static void assertSafe(String input, String out, int maxLength) {
        String context = " for input " + quote(input) + " -> " + quote(out);
        assertFalse(out.isEmpty(), "empty name" + context);
        assertTrue(out.length() <= maxLength, "longer than " + maxLength + context);
        for (int i = 0; i < out.length(); i++) {
            char c = out.charAt(i);
            assertFalse(c < 32 || c == 127, "control character" + context);
            assertTrue("<>:\"/\\|?*".indexOf(c) < 0, "reserved character" + context);
        }
        assertFalse(out.chars().allMatch(c -> c == '.'), "dot-only name" + context);
        assertTrue(isValidUtf16(out), "unpaired surrogate" + context);
        char last = out.charAt(out.length() - 1);
        assertFalse(last == '.' || last == ' ', "trailing dot or space" + context);
        int dot = out.indexOf('.');
        String stem = (dot >= 0 ? out.substring(0, dot) : out).toUpperCase(Locale.ROOT);
        assertFalse(DEVICE_NAMES.contains(stem), "Windows device name" + context);
    }

    private static boolean isValidUtf16(String s) {
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (Character.isHighSurrogate(c) && i + 1 < s.length() && Character.isLowSurrogate(s.charAt(i + 1))) {
                i++;
            } else if (Character.isSurrogate(c)) {
                return false;
            }
        }
        return true;
    }

    private static String quote(String s) {
        StringBuilder sb = new StringBuilder("\"");
        s.codePoints().limit(300).forEach(cp -> {
            if (cp < 32 || cp == 127 || (cp >= 0xD800 && cp <= 0xDFFF)) {
                sb.append(String.format("\\u%04x", cp));
            } else {
                sb.appendCodePoint(cp);
            }
        });
        return sb.append(s.length() > 300 ? "...\" (" + s.length() + " chars)" : "\"").toString();
    }
}
