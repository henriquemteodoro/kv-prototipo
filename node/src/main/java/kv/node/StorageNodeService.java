package kv.node;

import io.grpc.stub.StreamObserver;
import kv.proto.PingReply;
import kv.proto.PingRequest;
import kv.proto.StorageNodeGrpc;

/** Atende às chamadas definidas em node.proto. */
final class StorageNodeService extends StorageNodeGrpc.StorageNodeImplBase {

    private final String nodeId;

    StorageNodeService(String nodeId) {
        this.nodeId = nodeId;
    }

    @Override
    public void ping(PingRequest request, StreamObserver<PingReply> response) {
        response.onNext(PingReply.newBuilder().setNodeId(nodeId).build());
        response.onCompleted();
    }
}
