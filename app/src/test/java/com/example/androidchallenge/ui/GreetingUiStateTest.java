package com.example.androidchallenge.ui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class GreetingUiStateTest {

    @Test
    public void idle_hasNoPayload() {
        GreetingUiState state = GreetingUiState.idle();
        assertEquals(GreetingUiState.Status.IDLE, state.getStatus());
        assertNull(state.getMessage());
        assertNull(state.getErrorMessage());
        assertFalse(state.isLoading());
    }

    @Test
    public void loading_marksBusy() {
        assertTrue(GreetingUiState.loading().isLoading());
    }

    @Test
    public void success_keepsMessage() {
        GreetingUiState state = GreetingUiState.success("Hello, World!");
        assertEquals(GreetingUiState.Status.SUCCESS, state.getStatus());
        assertEquals("Hello, World!", state.getMessage());
        assertNull(state.getErrorMessage());
    }

    @Test
    public void error_keepsMessage() {
        GreetingUiState state = GreetingUiState.error("offline");
        assertEquals(GreetingUiState.Status.ERROR, state.getStatus());
        assertEquals("offline", state.getErrorMessage());
        assertNull(state.getMessage());
    }
}
