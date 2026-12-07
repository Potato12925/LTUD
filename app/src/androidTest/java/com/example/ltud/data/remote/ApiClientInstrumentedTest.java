package com.example.ltud.data.remote;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.json.JSONObject;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

@RunWith(AndroidJUnit4.class)
public class ApiClientInstrumentedTest {
    private static final String SUCCESS = "{\"success\":true,\"code\":\"OTP_SENT\","
            + "\"message\":\"sent\",\"data\":{\"challenge_id\":\"new\"},"
            + "\"errors\":null,\"meta\":null}";

    @Test public void publicRequestUsesOnePrefixAndNoBearer() throws Exception {
        FakeConnection[] captured = new FakeConnection[1];
        ApiClient client = new ApiClient(url -> {
            captured[0] = new FakeConnection(url, 202, SUCCESS);
            return captured[0];
        });
        ApiResponse<Object> response = client.call("POST", "/auth/register",
                new JSONObject().put("email", "test@example.com"), null);
        assertTrue(response.is(202, "OTP_SENT"));
        assertEquals("/api/v1/auth/register", captured[0].getURL().getPath());
        assertNull(captured[0].getRequestProperty("Authorization"));
        assertTrue(captured[0].written.toString("UTF-8").contains("test@example.com"));
    }

    @Test public void errorEnvelopeRetainsCodeFieldsAndRetryAfter() throws Exception {
        String error = "{\"success\":false,\"code\":\"VALIDATION_ERROR\","
                + "\"message\":\"invalid\",\"data\":null,"
                + "\"errors\":{\"otp\":[\"invalid\"]},\"meta\":null}";
        FakeConnection[] captured = new FakeConnection[1];
        ApiClient client = new ApiClient(url -> {
            captured[0] = new FakeConnection(url, 422, error);
            return captured[0];
        });
        ApiResponse<Object> response = client.call("POST", "/auth/register/verify",
                new JSONObject().put("otp", "001234"), null);
        assertFalse(response.success);
        assertEquals(422, response.status);
        assertEquals("VALIDATION_ERROR", response.code);
        assertEquals("invalid", response.fieldError("otp"));
        assertNull(response.data);
        assertTrue(captured[0].written.toString("UTF-8").contains("001234"));
    }

    @Test(expected = ApiClient.MalformedResponseException.class)
    public void missingEnvelopeFieldFailsClosed() throws Exception {
        ApiClient client = new ApiClient(url -> new FakeConnection(url, 200,
                "{\"success\":true,\"code\":\"SUCCESS\"}"));
        client.call("GET", "/auth/me", null, "access-token");
    }

    @Test public void rateLimitRetainsRetryAfterAndBearerHeader() throws Exception {
        String error = "{\"success\":false,\"code\":\"RATE_LIMITED\","
                + "\"message\":\"wait\",\"data\":null,\"errors\":null,\"meta\":null}";
        FakeConnection[] captured = new FakeConnection[1];
        ApiClient client = new ApiClient(url -> {
            captured[0] = new FakeConnection(url, 429, error);
            captured[0].retryAfter = "17";
            return captured[0];
        });
        ApiResponse<Object> response = client.call("POST", "/auth/refresh", null, "refresh-token");
        assertEquals(429, response.status);
        assertEquals(17, response.retryAfterSeconds);
        assertEquals("Bearer refresh-token", captured[0].getRequestProperty("Authorization"));
    }

    private static final class FakeConnection extends HttpURLConnection {
        private final int status;
        private final byte[] response;
        final ByteArrayOutputStream written = new ByteArrayOutputStream();
        String retryAfter;

        FakeConnection(URL url, int status, String response) {
            super(url);
            this.status = status;
            this.response = response.getBytes(StandardCharsets.UTF_8);
        }
        @Override public void disconnect() { }
        @Override public boolean usingProxy() { return false; }
        @Override public void connect() { }
        @Override public int getResponseCode() { return status; }
        @Override public InputStream getInputStream() { return new ByteArrayInputStream(response); }
        @Override public InputStream getErrorStream() { return new ByteArrayInputStream(response); }
        @Override public OutputStream getOutputStream() { return written; }
        @Override public String getHeaderField(String name) {
            return "Retry-After".equals(name) ? retryAfter : null;
        }
    }
}
