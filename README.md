# GitHub User Activity CLI

A command-line application built with **Java 21** and **Apache Maven** that fetches and displays recent public GitHub activity for any GitHub username.

## Features

- Fetches recent public GitHub events using the GitHub REST API.
- Uses Java's built-in HttpClient.
- Parses JSON without external libraries.
- Displays readable activity descriptions.
- Handles invalid usernames and API errors.
- Supports multiple GitHub event types.

## Technologies

- Java 21
- Apache Maven 3.9.16
- GitHub REST API
- Java HttpClient
- Custom JSON Parser

## Project Structure

```text
github-activity/
├── src/
│   └── main/
│       └── java/
│           └── com/nitin/githubactivity/
│               ├── Main.java
│               ├── GitHubApiClient.java
│               ├── JsonParser.java
│               └── ActivityFormatter.java
├── pom.xml
├── .gitignore
└── README.md
```

## Build the Project

```bash
mvn clean package
```

## Run the Application

```bash
java -jar target/github-activity-1.0-SNAPSHOT.jar Nitin-Tiwari-1
```

Replace `Nitin-Tiwari-1` with any valid GitHub username.

## Example Output

```text
Recent activity for Nitin-Tiwari-1:
========================================
- Pushed code to Nitin-Tiwari-1/SpringEcom
- Starred Nitin-Tiwari-1/SpringEcom
- Created branch main in Nitin-Tiwari-1/quiz-console-app
```

## API

GitHub REST API:

https://api.github.com/users/{username}/events

## Author

Nitin Tiwari

GitHub: https://github.com/Nitin-Tiwari-1