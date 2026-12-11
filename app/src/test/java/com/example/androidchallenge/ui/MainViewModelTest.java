package com.example.androidchallenge.ui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;

import com.example.androidchallenge.data.GreeterException;
import com.example.androidchallenge.data.GreeterRepository;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

import java.util.concurrent.AbstractExecutorService;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;

public class MainViewModelTest {

    @Rule
    public final InstantTaskExecutorRule instantTaskExecutorRule = new InstantTaskExecutorRule();

    private GreeterRepository repository;
    private ExecutorService directExecutor;
    private MainViewModel viewModel;

    @Before
    public void setUp() {
        repository = mock(GreeterRepository.class);
        directExecutor = new DirectExecutorService();
        viewModel = new MainViewModel(repository, directExecutor);
    }

    @After
    public void tearDown() {
        viewModel.onCleared();
    }

    @Test
    public void fetchGreeting_success_exposesMessage() throws Exception {
        when(repository.sayHello("Alex")).thenReturn("Hello, Alex!");

        viewModel.fetchGreeting("Alex");

        GreetingUiState state = viewModel.getUiState().getValue();
        assertEquals(GreetingUiState.Status.SUCCESS, state.getStatus());
        assertEquals("Hello, Alex!", state.getMessage());
        assertNull(state.getErrorMessage());
        assertFalse(state.isLoading());
    }

    @Test
    public void fetchGreeting_emptyName_stillSucceeds() throws Exception {
        when(repository.sayHello("")).thenReturn("Hello, World!");

        viewModel.fetchGreeting("");

        verify(repository).sayHello("");
        assertEquals(GreetingUiState.Status.SUCCESS, viewModel.getUiState().getValue().getStatus());
        assertEquals("Hello, World!", viewModel.getUiState().getValue().getMessage());
    }

    @Test
    public void fetchGreeting_failure_exposesError() throws Exception {
        when(repository.sayHello(anyString()))
                .thenThrow(new GreeterException("Can't reach the greeter server."));

        viewModel.fetchGreeting("Alex");

        GreetingUiState state = viewModel.getUiState().getValue();
        assertEquals(GreetingUiState.Status.ERROR, state.getStatus());
        assertEquals("Can't reach the greeter server.", state.getErrorMessage());
        assertNull(state.getMessage());
        assertTrue(state.getStatus() == GreetingUiState.Status.ERROR);
    }

    @Test
    public void onCleared_closesRepository() {
        viewModel.onCleared();
        verify(repository).close();
    }

    private static final class DirectExecutorService extends AbstractExecutorService {
        private volatile boolean shutdown;

        @Override
        public void execute(Runnable command) {
            command.run();
        }

        @Override
        public void shutdown() {
            shutdown = true;
        }

        @Override
        public java.util.List<Runnable> shutdownNow() {
            shutdown = true;
            return java.util.Collections.emptyList();
        }

        @Override
        public boolean isShutdown() {
            return shutdown;
        }

        @Override
        public boolean isTerminated() {
            return shutdown;
        }

        @Override
        public boolean awaitTermination(long timeout, TimeUnit unit) {
            return true;
        }
    }
}
