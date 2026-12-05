package com.example.ltud.core.state;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.fail;

import org.junit.Test;

public class UiStateTest {
    @Test public void factoriesKeepFieldsConsistent() {
        assertEquals(UiState.Status.IDLE, UiState.idle().getStatus());
        assertEquals(UiState.Status.LOADING, UiState.loading().getStatus());
        assertEquals(UiState.Status.EMPTY, UiState.empty().getStatus());
        String value = "content";
        UiState<String> success = UiState.success(value);
        assertEquals(UiState.Status.SUCCESS, success.getStatus());
        assertSame(value, success.getData());
        assertNull(success.getErrorMessage());
        UiState<String> error = UiState.error("offline");
        assertEquals(UiState.Status.ERROR, error.getStatus());
        assertNull(error.getData());
        assertEquals("offline", error.getErrorMessage());
    }

    @Test public void invalidPayloadsAreRejected() {
        try { UiState.success(null); fail("null success accepted"); }
        catch (NullPointerException expected) { /* required payload */ }
        try { UiState.error("  "); fail("blank error accepted"); }
        catch (IllegalArgumentException expected) { /* required message */ }
    }
}
