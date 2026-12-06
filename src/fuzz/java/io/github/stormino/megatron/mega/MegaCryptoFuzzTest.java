package io.github.stormino.megatron.mega;

import com.code_intelligence.jazzer.api.FuzzedDataProvider;
import com.code_intelligence.jazzer.junit.FuzzTest;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Fuzzes attribute decryption, which handles data served for nodes in shared folders. */
class MegaCryptoFuzzTest {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    @FuzzTest(maxDuration = "5m")
    void decryptArbitraryAttributes(FuzzedDataProvider data) {
        int[] key = data.consumeBoolean() ? data.consumeInts(4) : data.consumeInts(8);
        byte[] blob = data.consumeRemainingAsBytes();

        JsonNode node = MegaCrypto.decryptAttr(blob, key);

        assertTrue(node == null || node.isObject(), "attributes must be null or a JSON object");
    }

    @FuzzTest(maxDuration = "5m")
    void attributesRoundTrip(FuzzedDataProvider data) {
        int[] key = new int[4];
        for (int i = 0; i < key.length; i++) {
            key[i] = data.consumeInt();
        }
        String name = data.consumeRemainingAsString();
        if (!MegaLinksFuzzTest.isValidUtf16(name)) {
            return;
        }
        ObjectNode attrs = MAPPER.createObjectNode().put("n", name);

        JsonNode decrypted = MegaCrypto.decryptAttr(MegaCrypto.encryptAttr(attrs.toString(), key), key);

        assertNotNull(decrypted, "encrypted attributes did not decrypt");
        assertEquals(name, decrypted.path("n").asText());
    }
}
