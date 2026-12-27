package com.horizonhr.dto;

import java.util.List;

public record QueryDemoResponse(
        String strategy,
        long sqlStatementsExecuted,
        int departmentCount,
        List<DepartmentDTO> departments
) {
}
