package com.learn.grpcs.client;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.stub.StreamObserver;

import java.util.concurrent.TimeUnit;

public class GrpcClient {

    public static void main(String[] args) {

        ManagedChannel channel = ManagedChannelBuilder
                .forAddress("localhost", 9090)
                .usePlaintext()
                .intercept(new ClientInterceptorImpl())
                .build();

        // Blocking stub
        com.learn.grpcs.UserServiceGrpc.UserServiceBlockingStub blockingStub =
                com.learn.grpcs.UserServiceGrpc.newBlockingStub(channel);

        com.learn.grpcs.UserResponse response = blockingStub
                .withDeadlineAfter(2, TimeUnit.SECONDS)
                .greetUser(com.learn.grpcs.UserRequest.newBuilder().setName("Sagar").build());

        System.out.println(response.getMessage());

        // Async stub (for streaming)
        com.learn.grpcs.UserServiceGrpc.UserServiceStub asyncStub =
                com.learn.grpcs.UserServiceGrpc.newStub(channel);

        asyncStub.greetUserStream(
                com.learn.grpcs.UserRequest.newBuilder().setName("Sagar").build(),
                new StreamObserver<>() {
                    @Override
                    public void onNext(com.learn.grpcs.UserResponse value) {
                        System.out.println(value.getMessage());
                    }
                    @Override
                    public void onCompleted() {}
                    @Override
                    public void onError(Throwable t) {}
                });

        channel.shutdown();
    }
}
