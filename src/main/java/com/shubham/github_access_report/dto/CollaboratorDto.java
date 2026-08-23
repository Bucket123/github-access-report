package com.shubham.github_access_report.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record CollaboratorDto(
        String login,

        @JsonProperty("permissions")
        PermissionsDto permissions
) {
}