# GitHub Access Report

A Spring Boot service that connects to GitHub and generates an access report showing which users have access to which repositories within a GitHub organization.

## Overview

Organizations with multiple repositories and users need visibility into repository access and permissions.

This application:

* Authenticates with GitHub using a personal access token.
* Retrieves repositories belonging to a GitHub organization.
* Retrieves collaborators and their permissions for each repository.
* Aggregates the data from repository-centric access into a user-centric access report.
* Exposes the report through a REST API.

## Tech Stack

* Java 17
* Spring Boot 4
* Spring Web MVC
* Spring WebClient
* Maven
* GitHub REST API
* Jackson
* JUnit / Spring Boot Test

## Project Structure

```text
src/
└── main/
    ├── java/
    │   └── com.shubham.github_access_report/
    │       ├── client/
    │       │   └── GithubClient.java
    │       ├── config/
    │       │   └── GithubConfig.java
    │       ├── controller/
    │       │   └── GithubTestController.java
    │       ├── dto/
    │       │   ├── AccessReportDto.java
    │       │   ├── CollaboratorDto.java
    │       │   ├── PermissionsDto.java
    │       │   ├── RepositoryAccessDto.java
    │       │   ├── RepositoryDto.java
    │       │   └── UserAccessDto.java
    │       ├── service/
    │       │   └── AccessReportService.java
    │       └── GithubAccessReportApplication.java
    └── resources/
        └── application.properties
```

## Prerequisites

Before running the application, make sure you have:

* Java 17 or later
* Git
* Internet access
* A GitHub account
* A GitHub Personal Access Token with sufficient permissions to read the organization's repositories and collaborators

## Authentication Configuration

The application authenticates with GitHub using a GitHub Personal Access Token.

The token should **not** be hardcoded in the source code or committed to GitHub.

Configure the application to read the token from an environment variable.

Example:

```properties
github.token=${GITHUB_TOKEN}
```

Set the environment variable before starting the application.

### Windows PowerShell

```powershell
$env:GITHUB_TOKEN="your_github_token"
```

### Git Bash

```bash
export GITHUB_TOKEN="your_github_token"
```

The application uses this token when creating the GitHub `WebClient`.

> Never commit your GitHub token, password, or other credentials to the repository.

## Running the Project

Clone the repository:

```bash
git clone https://github.com/Bucket123/github-access-report.git
cd github-access-report
```

Set the `GITHUB_TOKEN` environment variable as described above.

Run the application using Maven Wrapper.

### Windows

```powershell
.\mvnw.cmd spring-boot:run
```

### Linux / macOS / Git Bash

```bash
./mvnw spring-boot:run
```

The application will start on:

```text
http://localhost:8080
```

## Running Tests

Run:

```bash
./mvnw test
```

On Windows:

```powershell
.\mvnw.cmd test
```

## API Endpoint

### Generate Access Report

```http
GET /api/access-report/{organization}
```

### Example

```http
GET http://localhost:8080/api/access-report/AeroTrip
```

Replace `AeroTrip` with the GitHub organization you want to inspect.

## Example Response

```json
{
  "organization": "AeroTrip",
  "users": [
    {
      "username": "ASHUTOSH6305",
      "repositories": [
        {
          "repository": "AiroTrip",
          "permission": "pull"
        },
        {
          "repository": "AeroTip-System",
          "permission": "pull"
        }
      ]
    },
    {
      "username": "Bucket123",
      "repositories": [
        {
          "repository": "AiroTrip",
          "permission": "admin"
        },
        {
          "repository": "AeroTip-System",
          "permission": "admin"
        }
      ]
    }
  ]
}
```

The response is aggregated by user, making it easy to see all repositories accessible to a particular user.

## Permission Handling

GitHub returns repository permissions as multiple boolean values:

```text
admin
maintain
push
triage
pull
```

The application converts these values into a single effective permission for the access report.

The permission priority is:

```text
admin
  ↓
maintain
  ↓
push
  ↓
triage
  ↓
pull
```

For example, if a collaborator has both `admin` and `push` permissions, the report returns:

```json
"permission": "admin"
```

## Pagination

GitHub API responses are paginated.

The application requests up to 100 records per page and continues requesting subsequent pages until all repositories or collaborators have been retrieved.

This allows the application to work with organizations containing more than 100 repositories or more than 100 collaborators for a repository.

## Design Decisions

### Separation of responsibilities

The application is organized into separate layers:

```text
Controller
    ↓
Service
    ↓
GitHub Client
    ↓
GitHub REST API
```

The controller handles HTTP requests, the service contains the access-report aggregation logic, and the client is responsible for communicating with GitHub.

### DTOs

Separate DTOs are used for:

* GitHub API responses
* Repository access information
* User access information
* The final access report

This keeps the external GitHub API model separate from the application's response model.

### User-centric aggregation

GitHub provides collaborator information on a repository-by-repository basis.

The application transforms this:

```text
Repository → Users
```

into:

```text
User → Repositories
```

which matches the required access-report format.

### Deterministic output

Users are sorted alphabetically by username before being returned in the API response. This makes the API response consistent and easier to test and consume.

### API usage

The GitHub API client uses pagination with a page size of 100 to reduce the number of API requests required for larger organizations.

## Assumptions

* The GitHub token has sufficient permissions to access the requested organization and repository collaborator information.
* The organization name supplied to the API is a valid GitHub organization.
* Repository access is represented using the collaborator permissions returned by GitHub.
* The report currently represents direct collaborator access returned by the GitHub collaborators API.
* GitHub API rate limits still apply.
* The application does not persist the access report; the report is generated from GitHub when the endpoint is called.

## Error Handling

GitHub API errors are propagated through the application's API layer. Invalid organizations, unauthorized requests, and GitHub API failures may therefore result in an HTTP error response.

## Future Improvements

Possible improvements for a production-scale implementation include:

* Controlled concurrent retrieval of collaborator information across repositories.
* More detailed exception handling and custom API error responses.
* Caching of GitHub API responses.
* Retry and backoff handling for transient GitHub API failures.
* Authentication using a GitHub App instead of a personal access token.
* Additional filtering and reporting options.
* Integration and performance tests for large organizations.

## License

This project was created as a technical assignment demonstrating GitHub API integration, Spring Boot development, REST API design, and access-report aggregation.
