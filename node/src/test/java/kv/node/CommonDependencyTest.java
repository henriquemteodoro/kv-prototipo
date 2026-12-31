package kv.node;

import static org.junit.jupiter.api.Assertions.assertTrue;

import kv.common.Keys;
import org.junit.jupiter.api.Test;

/** Provisório: só confirma que o módulo node enxerga o common. Sai quando o nó tiver código próprio. */
class CommonDependencyTest {

    @Test
    void nodeUsaClasseDoCommon() {
        assertTrue(Keys.compare("a".getBytes(), "b".getBytes()) < 0);
    }
}
