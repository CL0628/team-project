package data_access;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Map;

/**
 * Sends one HTTP request. Kept as a small interface so the LootLocker DAO can be
 * tested with a fake instead of the real internet.
 */
public interface HttpTransport {

    /**
     * Sends a request.
     *
     * @param method  "GET", "POST" or "PATCH"
     * @param url     the full URL
     * @param headers request headers
     * @param body    the JSON body, or null for none
     * @return the response status code and body
     * @throws IOException          if the request fails
     * @throws InterruptedException if the thread is interrupted while waiting
     */
    Response send(String method, String url, Map<String, String> headers, String body)
            throws IOException, InterruptedException;

    /**
     * An HTTP response.
     */
    final class Response {
        private final int statusCode;
        private final String body;

        public Response(int statusCode, String body) {
            this.statusCode = statusCode;
            this.body = body == null ? "" : body;
        }

        public int getStatusCode() {
            return statusCode;
        }

        public String getBody() {
            return body;
        }

        public boolean isSuccess() {
            return statusCode >= 200 && statusCode < 300;
        }
    }

    /**
     * The real transport, using Java's built-in HttpClient.
     *
     * @return a transport that sends requests over the internet
     */
    static HttpTransport javaHttpClient() {
        final HttpClient client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
        return (method, url, headers, body) -> {
            final HttpRequest.Builder request = HttpRequest.newBuilder(URI.create(url))
                    .timeout(Duration.ofSeconds(10))
                    .method(method, body == null
                            ? HttpRequest.BodyPublishers.noBody()
                            : HttpRequest.BodyPublishers.ofString(body));
            for (Map.Entry<String, String> header : headers.entrySet()) {
                request.header(header.getKey(), header.getValue());
            }
            final HttpResponse<String> response =
                    client.send(request.build(), HttpResponse.BodyHandlers.ofString());
            return new Response(response.statusCode(), response.body());
        };
    }
}
