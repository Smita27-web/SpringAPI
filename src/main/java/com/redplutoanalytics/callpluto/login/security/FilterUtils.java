package com.redplutoanalytics.callpluto.login.security;

import java.util.HashMap;
import java.util.Map;

import com.redplutoanalytics.callpluto.dto.DashboardFilterDTO;

public class FilterUtils {

    public static Map<String, String> toFilterMap(DashboardFilterDTO request) {
        Map<String, String> filters = new HashMap<>();

        if (request.getDepartment() != null && !request.getDepartment().isBlank())
            filters.put("department", request.getDepartment().trim());

        if (request.getRmName() != null && !request.getRmName().isBlank())
            filters.put("rm_name", request.getRmName().trim());

        if (request.getProduct() != null && !request.getProduct().isBlank())
            filters.put("product", request.getProduct().trim());

        if (request.getRegion() != null && !request.getRegion().isBlank())
            filters.put("region", request.getRegion().trim());

        if (request.getStartDate() != null)
            filters.put("startDate", request.getStartDate().toString());

        if (request.getEndDate() != null)
            filters.put("endDate", request.getEndDate().toString());

        return filters;
    }
}
