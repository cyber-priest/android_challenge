package com.example.androidchallenge.data;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.VisibleForTesting;

import com.example.androidchallenge.grpc.GreeterGrpc;
import com.example.androidchallenge.grpc.HelloReply;
import com.example.androidchallenge.grpc.HelloRequest;

import java.util.concurrent.TimeUnit;

import io.grpc.ManagedChannel;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import io.grpc.okhttp.OkHttpChannelBuilder;

public final class GrpcGreeterRepository implements GreeterRepository {

    private static final long DEADLINE_SECONDS = 5L;

    private final ManagedChannel channel;
    private final GreeterGrpc.GreeterBlockingStub stub;
    private final Object closeLock = new Object();
    private boolean closed;

    public GrpcGreeterRepository(@NonNull String host, int port) {
        this(OkHttpChannelBuilder.forAddress(host, port).usePlaintext().build());
    }

    @VisibleForTesting
    public GrpcGreeterRepository(@NonNull ManagedChannel channel) {
        this.channel = channel;
        this.stub = GreeterGrpc.newBlockingStub(channel);
    }

    @Override
    @NonNull
    public String sayHello(@Nullable String name) throws GreeterException {
        ensureOpen();

        String safeName = name == null ? "" : name.trim();
        HelloRequest request = HelloRequest.newBuilder().setName(safeName).build();

        try {
            HelloReply reply = stub
                    .withDeadlineAfter(DEADLINE_SECONDS, TimeUnit.SECONDS)
                    .sayHello(request);
            String message = reply.getMessage();
            if (message == null || message.isBlank()) {
                throw new GreeterException("The server returned an empty greeting.");
            }
            return message;
        } catch (StatusRuntimeException e) {
            throw new GreeterException(mapStatus(e.getStatus()), e);
        } catch (GreeterException e) {
            throw e;
        } catch (RuntimeException e) {
            throw new GreeterException("Something went wrong while fetching the greeting.", e);
        }
    }

    @Override
    public void close() {
        synchronized (closeLock) {
            if (closed) {
                return;
            }
            closed = true;
            channel.shutdownNow();
        }
    }

    private void ensureOpen() throws GreeterException {
        synchronized (closeLock) {
            if (closed || channel.isShutdown() || channel.isTerminated()) {
                throw new GreeterException("The connection to the greeter service is closed.");
            }
        }
    }

    @NonNull
    private static String mapStatus(@NonNull Status status) {
        Status.Code code = status.getCode();
        if (code == Status.Code.UNAVAILABLE || code == Status.Code.UNKNOWN) {
            return "Can't reach the greeter server. Is it running on port 50051?";
        }
        if (code == Status.Code.DEADLINE_EXCEEDED) {
            return "The greeter server took too long to respond.";
        }
        if (code == Status.Code.CANCELLED) {
            return "The greeting request was cancelled.";
        }
        String description = status.getDescription();
        if (description != null && !description.isBlank()) {
            return description;
        }
        return "Unable to fetch a greeting right now.";
    }
}
