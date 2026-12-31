package kv.common;

import java.util.Arrays;

/** Operações sobre chaves, que são sequências de bytes. */
public final class Keys {

    private Keys() {}

    /**
     * Compara duas chaves byte a byte, sem sinal. É a mesma ordem usada por padrão no RocksDB, e todos os
     * papéis do sistema precisam concordar com ela, porque cada unidade é um intervalo de chaves.
     */
    public static int compare(byte[] a, byte[] b) {
        return Arrays.compareUnsigned(a, b);
    }
}
