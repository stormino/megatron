package io.github.stormino.megatron.proxy;

import com.code_intelligence.jazzer.junit.FuzzTest;

import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Fuzzes the parsers for proxy lists (bodies downloaded from third-party sites) and for
 * user-supplied proxy specs.
 */
class ProxyParsingFuzzTest {

    /**
     * The first byte picks the list format ({@code % 6}, in {@link SourceKind} order) and the
     * protocol ({@code / 6 % 3}); the rest is the body. Seeds follow the same layout.
     */
    @FuzzTest(maxDuration = "5m")
    void parseProxyListBody(byte[] input) {
        if (input.length == 0) {
            return;
        }
        int selector = input[0] & 0xFF;
        SourceKind kind = SourceKind.values()[selector % SourceKind.values().length];
        ProxyProtocol protocol = ProxyProtocol.values()[selector / SourceKind.values().length % ProxyProtocol.values().length];
        String body = new String(input, 1, input.length - 1, StandardCharsets.UTF_8);

        List<ProxyInfo> proxies = ProxyScraper.parse(new ProxySource("fuzz", "http://list.test", kind, protocol), body);

        for (ProxyInfo p : proxies) {
            assertFalse(p.host().isBlank(), "blank host");
            assertTrue(p.port() >= 1 && p.port() <= 65535, "port out of range: " + p.port());
            assertEquals(protocol, p.protocol());
        }
    }

    @FuzzTest(maxDuration = "5m")
    void parseProxySpec(byte[] input) {
        String spec = new String(input, StandardCharsets.UTF_8);
        ProxyInfo p;
        try {
            p = ProxyInfo.parse(spec);
        } catch (IllegalArgumentException rejected) {
            return; // the documented way to reject a malformed spec
        }
        assertFalse(p.host().isBlank(), "blank host");
        assertTrue(p.port() >= 1 && p.port() <= 65535, "port out of range: " + p.port());
    }
}
