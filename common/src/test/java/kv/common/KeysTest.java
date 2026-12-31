package kv.common;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class KeysTest {

    @Test
    void chavesIguaisEmpatam() {
        assertThat(Keys.compare(new byte[] {1, 2}, new byte[] {1, 2})).isZero();
    }

    @Test
    void prefixoVemAntesDaChaveMaior() {
        assertThat(Keys.compare("a".getBytes(), "ab".getBytes())).isNegative();
    }

    @Test
    void bytesSaoComparadosSemSinal() {
        // Em Java, o byte 0x80 vale -128. Com sinal, ele viria antes de 0x7F.
        assertThat(Keys.compare(new byte[] {0x7F}, new byte[] {(byte) 0x80})).isNegative();
    }
}
