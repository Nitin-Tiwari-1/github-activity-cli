
package com.nitin.githubactivity;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class GitHubApiClient {

    private static final String API_URL =
            "https://api.github.com/users/";

    private final HttpClient httpClient;

    public GitHubApiClient() {
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }


    public String fetchUserActivity(String username)
            throws IOException, InterruptedException {

        if (username == null
                || !username.matches("[A-Za-z0-9-]{1,39}")
                || username.startsWith("-")
                || username.endsWith("-")
                || username.contains("--")) {

            throw new IllegalArgumentException(
                    "Invalid GitHub username: " + username
            );
        }

        String url = API_URL + username + "/events";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(20))
                .header("Accept", "application/vnd.github+json")
                .header("X-GitHub-Api-Version", "2022-11-28")
                .header("User-Agent", "GitHubActivityCLI")
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        int statusCode = response.statusCode();

        if (statusCode == 200) {
            return response.body();
        }

        if (statusCode == 404) {
            throw new IllegalArgumentException(
                    "GitHub username not found: " + username
            );
        }

        if (statusCode == 403 || statusCode == 429) {
            throw new IOException(
                    "GitHub API rate limit exceeded. Try again later."
            );
        }

        throw new IOException(
                "GitHub API error. HTTP Status: " + statusCode
        );
    }

}
