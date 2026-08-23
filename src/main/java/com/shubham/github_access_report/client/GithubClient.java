package com.shubham.github_access_report.client;

import com.shubham.github_access_report.dto.CollaboratorDto;
import com.shubham.github_access_report.dto.RepositoryDto;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.ArrayList;
import java.util.List;

@Component
public class GithubClient {

    private final WebClient githubWebClient;

    public GithubClient(WebClient githubWebClient) {
        this.githubWebClient = githubWebClient;
    }

    public List<RepositoryDto> getRepositories(String organization) {

        List<RepositoryDto> repositories = new ArrayList<>();

        int page = 1;
        int perPage = 100;

        while (true) {

            int currentPageNumber = page;

            List<RepositoryDto> currentPage = githubWebClient
                    .get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/orgs/{organization}/repos")
                            .queryParam("per_page", perPage)
                            .queryParam("page", currentPageNumber)
                            .build(organization))
                    .retrieve()
                    .bodyToFlux(RepositoryDto.class)
                    .collectList()
                    .block();

            if (currentPage == null || currentPage.isEmpty()) {
                break;
            }

            repositories.addAll(currentPage);

            if (currentPage.size() < perPage) {
                break;
            }

            page++;
        }

        return repositories;
    }

    public List<CollaboratorDto> getCollaborators(
            String organization,
            String repository) {

        List<CollaboratorDto> allCollaborators = new ArrayList<>();

        int page = 1;
        int perPage = 100;

        while (true) {

            final int currentPage = page;

            List<CollaboratorDto> collaborators = githubWebClient
                    .get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/repos/{organization}/{repository}/collaborators")
                            .queryParam("affiliation", "all")
                            .queryParam("per_page", perPage)
                            .queryParam("page", currentPage)
                            .build(organization, repository))
                    .retrieve()
                    .bodyToFlux(CollaboratorDto.class)
                    .collectList()
                    .block();

            if (collaborators == null || collaborators.isEmpty()) {
                break;
            }

            allCollaborators.addAll(collaborators);

            if (collaborators.size() < perPage) {
                break;
            }

            page++;
        }

        return allCollaborators;
    }

    public String getAuthenticatedUser() {

        return githubWebClient
                .get()
                .uri("/user")
                .retrieve()
                .bodyToMono(String.class)
                .block();
    }

}