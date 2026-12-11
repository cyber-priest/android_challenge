package com.example.androidchallenge.ui;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

public final class GreetingUiState {

    public enum Status {
        IDLE,
        LOADING,
        SUCCESS,
        ERROR
    }

    private final Status status;
    @Nullable
    private final String message;
    @Nullable
    private final String errorMessage;

    private GreetingUiState(
            @NonNull Status status,
            @Nullable String message,
            @Nullable String errorMessage
    ) {
        this.status = status;
        this.message = message;
        this.errorMessage = errorMessage;
    }

    @NonNull
    public static GreetingUiState idle() {
        return new GreetingUiState(Status.IDLE, null, null);
    }

    @NonNull
    public static GreetingUiState loading() {
        return new GreetingUiState(Status.LOADING, null, null);
    }

    @NonNull
    public static GreetingUiState success(@NonNull String message) {
        return new GreetingUiState(Status.SUCCESS, message, null);
    }

    @NonNull
    public static GreetingUiState error(@NonNull String errorMessage) {
        return new GreetingUiState(Status.ERROR, null, errorMessage);
    }

    @NonNull
    public Status getStatus() {
        return status;
    }

    @Nullable
    public String getMessage() {
        return message;
    }

    @Nullable
    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isLoading() {
        return status == Status.LOADING;
    }
}
