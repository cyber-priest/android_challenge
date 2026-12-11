package com.example.androidchallenge.ui;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.VisibleForTesting;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.androidchallenge.data.GreeterException;
import com.example.androidchallenge.data.GreeterRepository;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

public final class MainViewModel extends ViewModel {

    private final GreeterRepository repository;
    private final ExecutorService ioExecutor;
    private final MutableLiveData<GreetingUiState> uiState =
            new MutableLiveData<>(GreetingUiState.idle());
    private final AtomicBoolean closed = new AtomicBoolean(false);

    public MainViewModel(@NonNull GreeterRepository repository) {
        this(repository, Executors.newSingleThreadExecutor());
    }

    @VisibleForTesting
    MainViewModel(@NonNull GreeterRepository repository, @NonNull ExecutorService ioExecutor) {
        this.repository = repository;
        this.ioExecutor = ioExecutor;
    }

    @NonNull
    public LiveData<GreetingUiState> getUiState() {
        return uiState;
    }

    public void fetchGreeting(@Nullable String name) {
        if (closed.get()) {
            return;
        }
        uiState.setValue(GreetingUiState.loading());
        ioExecutor.execute(() -> {
            try {
                String message = repository.sayHello(name);
                postState(GreetingUiState.success(message));
            } catch (GreeterException e) {
                String detail = e.getMessage();
                postState(GreetingUiState.error(
                        detail == null || detail.isBlank()
                                ? "Unable to fetch a greeting right now."
                                : detail
                ));
            } catch (RuntimeException e) {
                postState(GreetingUiState.error("Something unexpected went wrong."));
            }
        });
    }

    private void postState(@NonNull GreetingUiState state) {
        if (!closed.get()) {
            uiState.postValue(state);
        }
    }

    @Override
    protected void onCleared() {
        closed.set(true);
        ioExecutor.shutdownNow();
        repository.close();
    }
}
