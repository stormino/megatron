package io.github.stormino.megatron.mega;

import com.code_intelligence.jazzer.api.FuzzedDataProvider;
import com.code_intelligence.jazzer.junit.FuzzTest;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Fuzzes link parsing. Links come from users and from folder expansion, so parsing must never
 * throw and must classify a URL as at most one kind of link.
 */
class MegaLinksFuzzTest {

    private static final String HANDLE_CHARS =
            "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789_-";

    /** Seeds: {@code src/test/resources/.../MegaLinksFuzzTestInputs/parseArbitraryUrl}, one URL per file. */
    @FuzzTest(maxDuration = "5m")
    void parseArbitraryUrl(byte[] input) {
        String url = new String(input, StandardCharsets.UTF_8);

        Optional<MegaLinks.FolderJobLink> job = MegaLinks.parseFolderJob(url);
        Optional<MegaLinks.FolderLink> folder = MegaLinks.parseFolder(url);
        Optional<MegaLinks.FileLink> file = MegaLinks.parseFile(url);
        MegaLinks.extractHandle(url);

        int kinds = (job.isPresent() ? 1 : 0) + (folder.isPresent() ? 1 : 0) + (file.isPresent() ? 1 : 0);
        assertTrue(kinds <= 1, "URL classified as more than one link kind: " + url);
        assertEquals(folder.isPresent(), MegaLinks.isFolderLink(url));
        assertEquals(job.isPresent() || file.isPresent(), MegaLinks.isDownloadable(url));

        job.ifPresent(j -> {
            assertFalse(j.relPath().isEmpty());
            for (String segment : j.relPath()) {
                assertFalse(segment.isEmpty(), "empty path segment");
                assertFalse(segment.contains("/"), "path segment with a separator");
            }
            assertTrue(j.size() == null || j.size() >= 0, "negative size");
        });
    }

    @FuzzTest(maxDuration = "5m")
    void folderJobRoundTrip(FuzzedDataProvider data) {
        String folderId = token(data, HANDLE_CHARS, 1, 16);
        String nodeHandle = token(data, HANDLE_CHARS, 1, 16);
        String nodeKey = token(data, HANDLE_CHARS + ",", 1, 64);
        Long size = data.consumeBoolean() ? data.consumeLong(0, Long.MAX_VALUE) : null;
        List<String> relPath = new ArrayList<>();
        int segments = data.consumeInt(1, 6);
        for (int i = 0; i < segments; i++) {
            String segment = data.consumeString(40);
            if (segment.isEmpty() || segment.contains("/") || !isValidUtf16(segment)) {
                return;
            }
            relPath.add(segment);
        }

        String url = MegaLinks.buildFolderJobUrl(folderId, nodeHandle, nodeKey, relPath, size);
        MegaLinks.FolderJobLink parsed = MegaLinks.parseFolderJob(url)
                .orElseThrow(() -> new AssertionError("built job URL does not parse: " + url));

        assertEquals(folderId, parsed.folderId());
        assertEquals(nodeHandle, parsed.nodeHandle());
        assertEquals(nodeKey, parsed.nodeKeyB64());
        assertEquals(relPath, parsed.relPath());
        assertEquals(size, parsed.size());
        assertEquals(Optional.of(nodeHandle), MegaLinks.extractHandle(url));
        assertTrue(MegaLinks.isDownloadable(url));
        assertFalse(MegaLinks.isFolderLink(url));
    }

    private static String token(FuzzedDataProvider data, String alphabet, int min, int max) {
        int length = data.consumeInt(min, max);
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(alphabet.charAt(data.consumeInt(0, alphabet.length() - 1)));
        }
        return sb.toString();
    }

    /** False for strings with unpaired surrogates, which cannot survive a UTF-8 round trip. */
    static boolean isValidUtf16(String s) {
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (Character.isHighSurrogate(c)) {
                if (i + 1 >= s.length() || !Character.isLowSurrogate(s.charAt(i + 1))) {
                    return false;
                }
                i++;
            } else if (Character.isLowSurrogate(c)) {
                return false;
            }
        }
        return true;
    }
}
