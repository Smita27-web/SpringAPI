package com.redplutoanalytics.callpluto.dto;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import com.fasterxml.jackson.annotation.JsonFormat;

public class DashboardFilterDTO {

    private String timeFilter = "currentMonth";
    private String department = "all";
    private String rm_name = "all";
    private String product = "all";
    private String region = "all";

    private String call_type;
    private Boolean mismatchOnly = false;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate startDate;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate endDate;

    public String getTimeFilter() {
        return timeFilter;
    }

    public void setTimeFilter(String timeFilter) {
        if (!"custom".equals(this.timeFilter) && startDate == null && endDate == null 
                && timeFilter != null && !timeFilter.isBlank()) {
            this.timeFilter = timeFilter;
        }
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getRmName() {
        return rm_name;
    }

    public void setRmName(String rmName) {
        this.rm_name = rmName;
    }

    public String getProduct() {
        return product;
    }

    public void setProduct(String product) {
        this.product = product;
    }

    public String getRegion() {
        return region;
    }

    public void setRegion(String region) {
        this.region = region;
    }

    public String getCallType() {
        return call_type;
    }

    public void setCallType(String callType) {
        this.call_type = callType;
    }

    public Boolean getMismatchOnly() {
        return mismatchOnly;
    }

    public void setMismatchOnly(Boolean mismatchOnly) {
        this.mismatchOnly = mismatchOnly != null ? mismatchOnly : false;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
        if (startDate != null) this.timeFilter = "custom";
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
        if (endDate != null) this.timeFilter = "custom";
    }

    public Map<String, String> toMap() {
        Map<String, String> map = new HashMap<>();
        if (department != null && !department.isBlank() && !"all".equalsIgnoreCase(department))
            map.put("department", department);
        if (rm_name != null && !rm_name.isBlank() && !"all".equalsIgnoreCase(rm_name))
            map.put("rmname", rm_name);
        if (product != null && !product.isBlank() && !"all".equalsIgnoreCase(product))
            map.put("product", product);
        if (region != null && !region.isBlank() && !"all".equalsIgnoreCase(region))
            map.put("region", region);

        if (call_type != null && !call_type.isBlank())
            map.put("calltype", call_type);

        if (startDate != null && endDate != null) {
            map.put("startDate", startDate.toString());
            map.put("endDate", endDate.toString());
            map.put("timeFilter", "custom");
        } else {
            map.put("timeFilter", timeFilter);
        }

        if (Boolean.TRUE.equals(mismatchOnly))
            map.put("mismatch", "true");

        return map;
    }

   
    public Map<String, Object> toAudioLibraryMap() {
        Map<String, Object> map = new HashMap<>();
        if (department != null) map.put("department", department);
        if (rm_name != null) map.put("rm_name", rm_name);
        if (product != null) map.put("product", product);
        if (region != null) map.put("region", region);

        
        if (call_type != null && !call_type.isBlank()) {
            map.put("callType", call_type);
        }

        if (Boolean.TRUE.equals(mismatchOnly)) {
            map.put("mismatch", true);
        }

        return map;
    }
}
