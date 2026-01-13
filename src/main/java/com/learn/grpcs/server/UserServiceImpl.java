package com.learn.grpcs.server;
import com.learn.grpcs.UserRequest;
import com.learn.grpcs.UserResponse;
import com.learn.grpcs.UserServiceGrpc;
import io.grpc.stub.StreamObserver;

public class UserServiceImpl extends UserServiceGrpc.UserServiceImplBase {

    @Override
    public void greetUser(UserRequest request,
                          StreamObserver<UserResponse> responseObserver) {

        UserResponse response = UserResponse.newBuilder()
                .setMessage("Hello " + request.getName())
                .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    @Override
    public void greetUserStream(UserRequest request,
                                StreamObserver<UserResponse> responseObserver) {

        for (int i = 1; i <= 5; i++) {
            responseObserver.onNext(
                    UserResponse.newBuilder()
                            .setMessage("Hello " + request.getName() + " - " + i)
                            .build()
            );
        }
        responseObserver.onCompleted();
    }

    @Override
    public StreamObserver<UserRequest> greetUsers(
            StreamObserver<UserResponse> responseObserver) {

        return new StreamObserver<>() {
            StringBuilder names = new StringBuilder();

            @Override
            public void onNext(UserRequest user) {
                names.append(user.getName()).append(", ");
            }

            @Override
            public void onCompleted() {
                responseObserver.onNext(
                        UserResponse.newBuilder()
                                .setMessage("Hello " + names)
                                .build()
                );
                responseObserver.onCompleted();
            }

            @Override
            public void onError(Throwable t) {}
        };
    }

    @Override
    public StreamObserver<UserRequest> chat(
            StreamObserver<UserResponse> responseObserver) {

        return new StreamObserver<>() {
            @Override
            public void onNext(UserRequest user) {
                responseObserver.onNext(
                        UserResponse.newBuilder()
                                .setMessage("Server: Hi " + user.getName())
                                .build()
                );
            }

            @Override
            public void onCompleted() {
                responseObserver.onCompleted();
            }

            @Override
            public void onError(Throwable t) {}
        };
    }
}
