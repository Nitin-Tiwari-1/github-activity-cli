
package com.nitin.githubactivity;

import java.util.List;

public class Main {

    public static void main(String[] args) {

        if (args.length == 0 || args[0].isBlank()) {
            System.out.println("Usage: github-activity <username>");
            return;
        }

        String username = args[0].trim();

        GitHubApiClient client = new GitHubApiClient();
        ActivityFormatter formatter = new ActivityFormatter();

        try {
            System.out.println("Fetching activity for: " + username);

            String json = client.fetchUserActivity(username);

            Object parsedData = JsonParser.parse(json);

            if (!(parsedData instanceof List<?>)) {
                System.out.println("Unexpected GitHub API response.");
                return;
            }

            formatter.displayActivities(username, parsedData);

        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("Request interrupted.");

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
