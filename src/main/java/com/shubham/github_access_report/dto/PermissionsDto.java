package com.shubham.github_access_report.dto;

public record PermissionsDto(
        boolean admin,
        boolean maintain,
        boolean push,
        boolean triage,
        boolean pull
) {
}