package com.shubham.github_access_report.dto;

import java.util.List;

public record AccessReportDto(
        String organization,
        List<UserAccessDto> users
) {
}