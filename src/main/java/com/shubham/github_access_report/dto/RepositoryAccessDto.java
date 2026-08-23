package com.shubham.github_access_report.dto;

public record RepositoryAccessDto(
        String repository,
        String permission
) {
}