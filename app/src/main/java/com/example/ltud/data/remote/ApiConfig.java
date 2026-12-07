package com.example.ltud.data.remote;

/** One development endpoint; release deployments must supply an HTTPS base URL. */
public final class ApiConfig {
    public static final String BASE_URL = "http://10.0.2.2:5000/api/v1";
    public static final boolean USES_LOCAL_NETWORK_BACKEND = true;

    private ApiConfig() {
    }
}
