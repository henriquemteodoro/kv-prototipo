package kv.node;

import static org.assertj.core.api.Assertions.assertThat;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;
import kv.proto.PingReply;
import kv.proto.PingRequest;
import kv.proto.StorageNodeGrpc;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

/** Inicia um nó em outro processo e conversa com ele pela rede. */
@Timeout(30)
class NodePingIntegrationTest {

    private Process node;
    private ManagedChannel channel;

    @BeforeEach
    void iniciaONo() throws IOException {
        node = new ProcessBuilder(
                        Path.of(System.getProperty("java.home"), "bin", "java").toString(),
                        "-cp", System.getProperty("java.class.path"),
                        NodeMain.class.getName(), "node-1", "0")
                .redirectError(ProcessBuilder.Redirect.INHERIT)
                .start();

        // A primeira linha sai quando o nó já aceita conexões e termina com a porta escolhida.
        BufferedReader output = node.inputReader();
        String line = output.readLine();
        assertThat(line).as("saída do nó").isNotNull();
        int port = Integer.parseInt(line.substring(line.lastIndexOf(' ') + 1));

        channel = ManagedChannelBuilder.forAddress("localhost", port).usePlaintext().build();
    }

    @AfterEach
    void encerra() throws InterruptedException {
        if (channel != null) {
            channel.shutdownNow();
        }
        node.destroy();
        assertThat(node.waitFor(10, TimeUnit.SECONDS)).as("o nó encerrou").isTrue();
    }

    @Test
    void noRespondeComOSeuId() {
        PingReply reply = StorageNodeGrpc.newBlockingStub(channel)
                .withDeadlineAfter(5, TimeUnit.SECONDS)
                .ping(PingRequest.getDefaultInstance());

        assertThat(reply.getNodeId()).isEqualTo("node-1");
    }
}
