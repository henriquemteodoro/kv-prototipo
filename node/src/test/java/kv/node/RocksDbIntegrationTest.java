package kv.node;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.TreeSet;
import kv.common.Keys;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.rocksdb.Options;
import org.rocksdb.RocksDB;
import org.rocksdb.RocksDBException;
import org.rocksdb.RocksIterator;

/** Confirma que o RocksDB faz, a partir do Java, o que o armazenamento do nó vai precisar. */
class RocksDbIntegrationTest {

    @TempDir
    Path dir;

    private Options options;
    private RocksDB db;

    @BeforeEach
    void abre() throws RocksDBException {
        options = new Options().setCreateIfMissing(true);
        db = RocksDB.open(options, dir.toString());
    }

    @AfterEach
    void fecha() {
        // Os objetos do RocksDB ocupam memória fora da JVM, que o coletor de lixo não libera.
        db.close();
        options.close();
    }

    @Test
    void leOQueGravou() throws RocksDBException {
        db.put(bytes("x"), bytes("1"));

        assertThat(db.get(bytes("x"))).isEqualTo(bytes("1"));
        assertThat(db.get(bytes("y"))).isNull();
    }

    @Test
    void dadosContinuamDepoisDeReabrir() throws RocksDBException {
        db.put(bytes("x"), bytes("1"));

        db.close();
        db = RocksDB.open(options, dir.toString());

        assertThat(db.get(bytes("x"))).isEqualTo(bytes("1"));
    }

    @Test
    void percorreUmIntervaloEmOrdem() throws RocksDBException {
        for (String key : List.of("d", "b", "ab", "c", "a")) {
            db.put(bytes(key), bytes("valor"));
        }

        List<String> found = new ArrayList<>();
        for (byte[] key : keysInRange(bytes("ab"), bytes("d"))) {
            found.add(new String(key, StandardCharsets.UTF_8));
        }

        assertThat(found).containsExactly("ab", "b", "c"); // o início entra, o fim não
    }

    @Test
    void ordemEhAMesmaDoKeysCompare() throws RocksDBException {
        Random random = new Random(42);
        TreeSet<byte[]> expected = new TreeSet<>(Keys::compare);
        for (int i = 0; i < 1_000; i++) {
            byte[] key = new byte[1 + random.nextInt(8)];
            random.nextBytes(key);
            expected.add(key);
            db.put(key, bytes("valor"));
        }

        List<byte[]> found = keysInRange(new byte[0], null);

        assertThat(found).containsExactlyElementsOf(expected);
    }

    /** Chaves em [start, end). Um end nulo vai até a última chave. */
    private List<byte[]> keysInRange(byte[] start, byte[] end) throws RocksDBException {
        List<byte[]> keys = new ArrayList<>();
        try (RocksIterator it = db.newIterator()) {
            it.seek(start);
            while (it.isValid() && (end == null || Keys.compare(it.key(), end) < 0)) {
                keys.add(it.key());
                it.next();
            }
            it.status(); // o iterador também para em caso de erro, e só aqui o erro aparece
        }
        return keys;
    }

    private static byte[] bytes(String text) {
        return text.getBytes(StandardCharsets.UTF_8);
    }
}
