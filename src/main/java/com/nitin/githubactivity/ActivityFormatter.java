
package com.nitin.githubactivity;

import java.util.List;
import java.util.Map;

public class ActivityFormatter {

    public void displayActivities(String username, Object parsedData) {

        System.out.println();
        System.out.println("Recent activity for " + username + ":");
        System.out.println("========================================");

        if (!(parsedData instanceof List<?> events)) {
            System.out.println("No activity data available.");
            return;
        }

        if (events.isEmpty()) {
            System.out.println("No recent public activity found.");
            return;
        }

        for (Object eventObject : events) {

            if (!(eventObject instanceof Map<?, ?> event)) {
                continue;
            }

            String type = getString(event.get("type"));

            Map<?, ?> repo = asMap(event.get("repo"));
            Map<?, ?> payload = asMap(event.get("payload"));

            String repository = getString(repo.get("name"));

            String message = formatEvent(
                    type,
                    repository,
                    payload
            );

            if (message != null) {
                System.out.println("- " + message);
            }
        }
    }


    private String formatEvent(
            String type,
            String repository,
            Map<?, ?> payload) {

        return switch (type) {
            case "PushEvent" -> formatPushEvent(repository, payload);
            case "WatchEvent" -> "Starred " + repository;
            case "CreateEvent" -> formatCreateEvent(repository, payload);
            case "IssuesEvent" -> formatIssuesEvent(repository, payload);
            case "IssueCommentEvent" -> "Commented on an issue in " + repository;
            case "PullRequestEvent" -> formatPullRequestEvent(repository, payload);
            case "PullRequestReviewEvent" -> "Reviewed a pull request in " + repository;
            case "ForkEvent" -> "Forked " + repository;
            case "DeleteEvent" -> formatDeleteEvent(repository, payload);
            case "ReleaseEvent" -> "Published a release in " + repository;
            case "PublicEvent" -> "Made " + repository + " public";
            case "CommitCommentEvent" -> "Commented on a commit in " + repository;
            case "GollumEvent" -> "Updated wiki pages in " + repository;
            case "MemberEvent" -> "Updated repository collaborators in " + repository;
            default -> "Performed " + type + " in " + repository;
        };
    }


    private String formatPushEvent(
            String repository,
            Map<?, ?> payload) {

        Object sizeObject = payload.get("size");

        int commits = sizeObject instanceof Number number
                ? number.intValue()
                : 0;

        if (commits > 0) {
            return "Pushed " + commits + " commit(s) to " + repository;
        }

        return "Pushed code to " + repository;
    }

    private String formatCreateEvent(
            String repository,
            Map<?, ?> payload) {

        String refType = getString(payload.get("ref_type"));
        String ref = getString(payload.get("ref"));

        if (refType.isEmpty()) {
            return "Created something in " + repository;
        }

        if (ref.isEmpty()) {
            return "Created a new " + refType + " in " + repository;
        }

        return "Created " + refType + " " + ref
                + " in " + repository;
    }

    private String formatIssuesEvent(
            String repository,
            Map<?, ?> payload) {

        String action = getString(payload.get("action"));

        return switch (action) {
            case "opened" -> "Opened a new issue in " + repository;
            case "closed" -> "Closed an issue in " + repository;
            case "reopened" -> "Reopened an issue in " + repository;
            default -> "Updated an issue in " + repository;
        };
    }

    private String formatPullRequestEvent(
            String repository,
            Map<?, ?> payload) {

        String action = getString(payload.get("action"));

        return switch (action) {
            case "opened" -> "Opened a pull request in " + repository;
            case "closed" -> "Closed a pull request in " + repository;
            case "reopened" -> "Reopened a pull request in " + repository;
            default -> "Updated a pull request in " + repository;
        };
    }

    private String formatDeleteEvent(
            String repository,
            Map<?, ?> payload) {

        String refType = getString(payload.get("ref_type"));
        String ref = getString(payload.get("ref"));

        return "Deleted " + refType + " " + ref
                + " in " + repository;
    }

    private Map<?, ?> asMap(Object value) {
        if (value instanceof Map<?, ?> map) {
            return map;
        }

        return Map.of();
    }

    private String getString(Object value) {
        return value instanceof String string ? string : "";
    }
}
