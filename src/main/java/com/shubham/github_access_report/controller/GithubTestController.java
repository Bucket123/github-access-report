package com.shubham.github_access_report.controller;

import com.shubham.github_access_report.dto.AccessReportDto;
import com.shubham.github_access_report.service.AccessReportService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class GithubTestController {

    private final AccessReportService accessReportService;

    public GithubTestController(AccessReportService accessReportService) {
        this.accessReportService = accessReportService;
    }

    @GetMapping("/access-report/{organization}")
    public AccessReportDto getAccessReport(
            @PathVariable String organization) {

        return accessReportService.generateReport(organization);
    }
}















//package com.shubham.github_access_report.controller;
//
//import com.shubham.github_access_report.client.GithubClient;
//import com.shubham.github_access_report.dto.CollaboratorDto;
//import com.shubham.github_access_report.dto.RepositoryDto;
//import org.springframework.web.bind.annotation.GetMapping;
//import org.springframework.web.bind.annotation.PathVariable;
//import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.bind.annotation.RestController;
//
//import java.util.List;
//
//@RestController
//@RequestMapping("/api/github")
//public class GithubTestController {
//
//    private final GithubClient githubClient;
//
//    public GithubTestController(GithubClient githubClient) {
//        //this.githubClient = githubClient;
//    }
//
//    @GetMapping("/organizations/{organization}/repositories")
//    public List<RepositoryDto> getRepositories(
//            @PathVariable String organization) {
//
//        return githubClient.getRepositories(organization);
//    }
//    @GetMapping("/organizations/{organization}/repositories/{repository}/collaborators")
//    public List<CollaboratorDto> getCollaborators(
//            @PathVariable String organization,
//            @PathVariable String repository) {
//
//        return githubClient.getCollaborators(
//                organization,
//                repository
//        );
//    }
//
//    @GetMapping("/user")
//    public String getAuthenticatedUser() {
//        return githubClient.getAuthenticatedUser();
//    }
//}