package requests;

import okhttp3.*;
import utilities.ConfigReader;
import java.io.IOException;

public class ApiClient {
    private final OkHttpClient client;
    private final String baseUrl;
    private String bearerToken;
    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");

    public ApiClient() {
        this.client = new OkHttpClient();
        this.baseUrl = ConfigReader.get("base.url");
        this.bearerToken = ConfigReader.get("auth.token");
    }

    public void setBearerToken(String token) {
        this.bearerToken = token;
    }

    private Request.Builder buildRequestWithHeaders(String endpoint) {
        Request.Builder builder = new Request.Builder()
                .url(baseUrl + endpoint)
                .addHeader("Accept", "application/json");

        if (bearerToken != null && !bearerToken.isEmpty()) {
            builder.addHeader("Authorization", "Bearer " + bearerToken);
        }
        return builder;
    }

    public Response get(String endpoint) throws IOException {
        Request request = buildRequestWithHeaders(endpoint)
                .get()
                .build();
        return client.newCall(request).execute();
    }

    public Response post(String endpoint, String jsonBody) throws IOException {
        RequestBody body = RequestBody.create(jsonBody, JSON);
        Request request = buildRequestWithHeaders(endpoint)
                .post(body)
                .addHeader("Content-Type", "application/json")
                .build();
        return client.newCall(request).execute();
    }

    public Response put(String endpoint, String jsonBody) throws IOException {
        RequestBody body = RequestBody.create(jsonBody, JSON);
        Request request = buildRequestWithHeaders(endpoint)
                .put(body)
                .addHeader("Content-Type", "application/json")
                .build();
        return client.newCall(request).execute();
    }

    public Response patch(String endpoint, String jsonBody) throws IOException {
        RequestBody body = RequestBody.create(jsonBody, JSON);
        Request request = buildRequestWithHeaders(endpoint)
                .patch(body)
                .addHeader("Content-Type", "application/json")
                .build();
        return client.newCall(request).execute();
    }

    public Response delete(String endpoint) throws IOException {
        Request request = buildRequestWithHeaders(endpoint)
                .delete()
                .build();
        return client.newCall(request).execute();
    }
}