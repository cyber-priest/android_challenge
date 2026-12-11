package com.example.androidchallenge.data;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import com.example.androidchallenge.grpc.GreeterGrpc;
import com.example.androidchallenge.grpc.HelloReply;
import com.example.androidchallenge.grpc.HelloRequest;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.concurrent.TimeUnit;

import io.grpc.ManagedChannel;
import io.grpc.Server;
import io.grpc.inprocess.InProcessChannelBuilder;
import io.grpc.inprocess.InProcessServerBuilder;
import io.grpc.stub.StreamObserver;

public class GrpcGreeterRepositoryTest {

    private Server server;
    private ManagedChannel channel;
    private GrpcGreeterRepository repository;

    @Before
    public void setUp() throws Exception {
        String serverName = InProcessServerBuilder.generateName();
        server = InProcessServerBuilder
                .forName(serverName)
                .directExecutor()
                .addService(new GreeterGrpc.GreeterImplBase() {
                    @Override
                    public void sayHello(HelloRequest request, StreamObserver<HelloReply> responseObserver) {
                        String name = request.getName().isEmpty() ? "World" : request.getName();
                        responseObserver.onNext(
                                HelloReply.newBuilder().setMessage("Hello, " + name + "!").build()
                        );
                        responseObserver.onCompleted();
                    }
                })
                .build()
                .start();

        channel = InProcessChannelBuilder.forName(serverName).directExecutor().build();
        repository = new GrpcGreeterRepository(channel);
    }

    @After
    public void tearDown() throws Exception {
        repository.close();
        channel.shutdownNow();
        server.shutdownNow();
        channel.awaitTermination(2, TimeUnit.SECONDS);
        server.awaitTermination(2, TimeUnit.SECONDS);
    }

    @Test
    public void sayHello_returnsServerMessage() throws Exception {
        assertEquals("Hello, Maya!", repository.sayHello("Maya"));
    }

    @Test
    public void sayHello_blankName_usesServerDefault() throws Exception {
        assertEquals("Hello, World!", repository.sayHello("  "));
    }

    @Test
    public void sayHello_whenServerDown_mapsUnavailable() throws Exception {
        server.shutdownNow();
        server.awaitTermination(2, TimeUnit.SECONDS);
        // Force channel to notice: new call after shutdown
        try {
            repository.sayHello("Maya");
            fail("Expected GreeterException");
        } catch (GreeterException e) {
            assertTrue(e.getMessage().toLowerCase().contains("greeter")
                    || e.getMessage().toLowerCase().contains("reach")
                    || e.getMessage().toLowerCase().contains("unable")
                    || e.getMessage().toLowerCase().contains("closed"));
        }
    }
}
