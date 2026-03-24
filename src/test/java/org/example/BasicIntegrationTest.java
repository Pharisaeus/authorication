package org.example;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Base64;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class BasicIntegrationTest {
    @LocalServerPort
    private int port;

    private final HttpClient client = HttpClient.newBuilder()
            .build();

    @Test
    public void shouldReturn401WhenNoCredentialsProvided() throws IOException, InterruptedException, URISyntaxException {
        HttpRequest request = HttpRequest.newBuilder()
                .GET()
                .uri(new URI(String.format("http://localhost:%d/test", port)))
                .build();
        HttpResponse<Void> result = client.send(request, HttpResponse.BodyHandlers.discarding());

        assertThat(result.statusCode()).isEqualTo(401);
    }

    @Test
    public void shouldReturn401WhenWrongCredentialsProvided() throws IOException, InterruptedException, URISyntaxException {
        byte[] basicPayload = String.format("%s:%s", "user", "wrong").getBytes();
        String encoded = Base64.getEncoder().encodeToString(basicPayload);
        String basicHeader = String.format("Basic %s", encoded);
        HttpRequest request = HttpRequest.newBuilder()
                .GET()
                .uri(new URI(String.format("http://localhost:%d/test", port)))
                .header("Authorization", basicHeader)
                .build();
        HttpResponse<Void> result = client.send(request, HttpResponse.BodyHandlers.discarding());

        assertThat(result.statusCode()).isEqualTo(401);
    }

    @Test
    public void shouldReturn403WhenNotPrivilegedRole() throws IOException, InterruptedException, URISyntaxException {
        byte[] basicPayload = String.format("%s:%s", "user", "user").getBytes();
        String encoded = Base64.getEncoder().encodeToString(basicPayload);
        String basicHeader = String.format("Basic %s", encoded);
        HttpRequest request = HttpRequest.newBuilder()
                .GET()
                .uri(new URI(String.format("http://localhost:%d/test", port)))
                .header("Authorization", basicHeader)
                .build();
        HttpResponse<Void> result = client.send(request, HttpResponse.BodyHandlers.discarding());

        assertThat(result.statusCode()).isEqualTo(403);
    }

    @Test
    public void shouldReturn200WhenPrivilegedRole() throws IOException, InterruptedException, URISyntaxException {
        byte[] basicPayload = String.format("%s:%s", "admin", "admin").getBytes();
        String encoded = Base64.getEncoder().encodeToString(basicPayload);
        String basicHeader = String.format("Basic %s", encoded);
        HttpRequest request = HttpRequest.newBuilder()
                .GET()
                .uri(new URI(String.format("http://localhost:%d/test", port)))
                .header("Authorization", basicHeader)
                .build();
        HttpResponse<Void> result = client.send(request, HttpResponse.BodyHandlers.discarding());

        assertThat(result.statusCode()).isEqualTo(200);
    }

}
