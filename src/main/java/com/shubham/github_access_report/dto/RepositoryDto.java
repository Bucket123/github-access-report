package com.shubham.github_access_report.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record RepositoryDto(
        Long id,

        String name,

        @JsonProperty("full_name")
        String fullName,

        @JsonProperty("private")
        boolean privateRepository
) {
}