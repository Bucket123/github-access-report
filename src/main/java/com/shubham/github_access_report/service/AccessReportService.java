package com.shubham.github_access_report.service;

import com.shubham.github_access_report.client.GithubClient;
import com.shubham.github_access_report.dto.AccessReportDto;
import com.shubham.github_access_report.dto.CollaboratorDto;
import com.shubham.github_access_report.dto.PermissionsDto;
import com.shubham.github_access_report.dto.RepositoryAccessDto;
import com.shubham.github_access_report.dto.RepositoryDto;
import com.shubham.github_access_report.dto.UserAccessDto;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AccessReportService {

    private final GithubClient githubClient;

    public AccessReportService(GithubClient githubClient) {
        this.githubClient = githubClient;
    }

    public AccessReportDto generateReport(String organization) {

        List<RepositoryDto> repositories =
                githubClient.getRepositories(organization);

        Map<String, List<RepositoryAccessDto>> userAccessMap =
                new HashMap<>();

        for (RepositoryDto repository : repositories) {

            List<CollaboratorDto> collaborators =
                    githubClient.getCollaborators(
                            organization,
                            repository.name()
                    );

            for (CollaboratorDto collaborator : collaborators) {

                String username = collaborator.login();

                String permission =
                        determinePermission(collaborator.permissions());

                RepositoryAccessDto repositoryAccess =
                        new RepositoryAccessDto(
                                repository.name(),
                                permission
                        );

                // STEP 5
                userAccessMap
                        .computeIfAbsent(username, key -> new ArrayList<>())
                        .add(repositoryAccess);
            }
        }

        List<UserAccessDto> users = userAccessMap.entrySet()
                .stream()
                .map(entry -> new UserAccessDto(
                        entry.getKey(),
                        entry.getValue()
                ))
                .sorted(Comparator.comparing(UserAccessDto::username))
                .toList();

        return new AccessReportDto(
                organization,
                users
        );
    }

    private String determinePermission(PermissionsDto permissions) {

        if (permissions.admin()) {
            return "admin";
        }

        if (permissions.maintain()) {
            return "maintain";
        }

        if (permissions.push()) {
            return "push";
        }

        if (permissions.triage()) {
            return "triage";
        }

        if (permissions.pull()) {
            return "pull";
        }

        return "none";
    }
}