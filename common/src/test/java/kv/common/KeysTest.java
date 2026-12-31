package kv.common;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class KeysTest {

    @Test
    void chavesIguaisEmpatam() {
        assertEquals(0, Keys.compare(new byte[] {1, 2}, new byte[] {1, 2}));
    }

    @Test
    void prefixoVemAntesDaChaveMaior() {
        assertTrue(Keys.compare("a".getBytes(), "ab".getBytes()) < 0);
    }

    @Test
    void bytesSaoComparadosSemSinal() {
        // Em Java, o byte 0x80 vale -128. Com sinal, ele viria antes de 0x7F.
        assertTrue(Keys.compare(new byte[] {0x7F}, new byte[] {(byte) 0x80}) < 0);
    }
}
