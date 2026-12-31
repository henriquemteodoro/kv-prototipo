package kv.node;

import io.grpc.Server;
import io.grpc.ServerBuilder;
import java.io.IOException;

/** Inicia um nó de armazenamento. */
public final class NodeMain {

    private NodeMain() {}

    public static void main(String[] args) throws IOException, InterruptedException {
        if (args.length != 2) {
            System.err.println("uso: NodeMain <id> <porta>   (porta 0 escolhe uma livre)");
            System.exit(1);
        }
        String id = args[0];
        int port = Integer.parseInt(args[1]);

        Server server = ServerBuilder.forPort(port)
                .addService(new StorageNodeService(id))
                .build()
                .start();
        Runtime.getRuntime().addShutdownHook(new Thread(server::shutdown));

        System.out.println("nó " + id + " na porta " + server.getPort());
        server.awaitTermination();
    }
}
