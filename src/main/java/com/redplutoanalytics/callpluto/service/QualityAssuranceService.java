
package com.redplutoanalytics.callpluto.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.redplutoanalytics.callpluto.dto.DashboardFilterDTO;
import com.redplutoanalytics.callpluto.repository.QualityAssuranceRepository;


import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.redplutoanalytics.callpluto.dto.DashboardFilterDTO;
import com.redplutoanalytics.callpluto.repository.QualityAssuranceRepository;

@Service
public class QualityAssuranceService {

    @Autowired
    private QualityAssuranceRepository repo;

    // Exact windows like DashboardService
    private static class DateRange {
        final LocalDateTime start, end;
        final String interval; // kept for compatibility if needed

        DateRange(LocalDateTime start, LocalDateTime end, String interval) {
            this.start = start;
            this.end = end;
            this.interval = interval;
        }
    }
    private DateRange getDateRange(String timeFilter, LocalDateTime from, LocalDateTime to) {
        if (from != null && to != null) {
            return new DateRange(from, to, "day");
        }
        
        // Use UTC to match database
        LocalDateTime now = LocalDateTime.now(java.time.ZoneOffset.UTC);
        String tf = (timeFilter == null ? "" : timeFilter.toLowerCase());
        
        switch (tf) {
            case "day":
            case "today":
                return new DateRange(
                    now.withHour(0).withMinute(0).withSecond(0).withNano(0),
                    now,
                    "hour"
                );
            case "yesterday":
                LocalDateTime y = now.minusDays(1).withHour(0).withMinute(0).withSecond(0).withNano(0);
                return new DateRange(
                    y,
                    y.plusHours(23).plusMinutes(59).plusSeconds(59),
                    "hour"
                );
            case "week":
                return new DateRange(
                    now.minusDays(6).withHour(0).withMinute(0).withSecond(0).withNano(0),
                    now,
                    "day"
                );
            case "month":
            case "currentmonth":
            default:
                return new DateRange(
                    now.minusDays(29).withHour(0).withMinute(0).withSecond(0).withNano(0),
                    now,
                    "day"
                );
        }
    }

    private boolean hasCustomDates(DashboardFilterDTO filters) {
        return filters.getStartDate() != null && filters.getEndDate() != null;
    }

    private DashboardFilterDTO withRange(DashboardFilterDTO base, LocalDateTime start, LocalDateTime end) {
        DashboardFilterDTO clone = new DashboardFilterDTO();
        clone.setDepartment(base.getDepartment());
        clone.setRmName(base.getRmName());
        clone.setProduct(base.getProduct());
        clone.setRegion(base.getRegion());
        clone.setCallType(base.getCallType());
        clone.setTimeFilter("custom");
        clone.setStartDate(start.toLocalDate());
        clone.setEndDate(end.toLocalDate());
        return clone;
    }


    public Map getQualityMetrics(DashboardFilterDTO filters) {
        DateRange dr = getDateRange(filters.getTimeFilter(), null, null);
        DashboardFilterDTO ranged = withRange(filters, dr.start, dr.end);
        
        long match = repo.countFilteredBetween("match", ranged);
        long mismatch = repo.countFilteredBetween("mismatch", ranged);
        long total = match + mismatch;
        double avgTime = repo.getAvgProcessingTimeBetween(ranged);
        
        return Map.of(
            "totalCalls", Map.of("value", total, "change", 0),
            "matchCount", Map.of("value", match, "change", 0),
            "mismatchCount", Map.of("value", mismatch, "change", 0),
            "avgProcessingTime", Map.of("value", String.format("%.2f", avgTime), "change", 0)
        );
    }


    // Match rate
    public Map getMatchRate(DashboardFilterDTO filters) {
        if (hasCustomDates(filters)) {
            return Map.of("matchRate", repo.getMatchRateWithCountsBetween(filters));
        }
        DateRange dr = getDateRange(filters.getTimeFilter(), null, null);
        DashboardFilterDTO ranged = withRange(filters, dr.start, dr.end);
        return Map.of("matchRate", repo.getMatchRateWithCountsBetween(ranged));
    }

    // Comparison
    public Map getMatchMismatchComparison(DashboardFilterDTO filters) {
        long match, mismatch;
        if (hasCustomDates(filters)) {
            match = repo.countFilteredBetween("match", filters);
            mismatch = repo.countFilteredBetween("mismatch", filters);
        } else {
            DateRange dr = getDateRange(filters.getTimeFilter(), null, null);
            DashboardFilterDTO ranged = withRange(filters, dr.start, dr.end);
            match = repo.countFilteredBetween("match", ranged);
            mismatch = repo.countFilteredBetween("mismatch", ranged);
        }
        return Map.of(
            "labels", List.of("Match", "Mismatch"),
            "datasets", List.of(Map.of("label", "Comparison", "data", List.of(match, mismatch)))
        );
    }

    // Mismatch by type
    public Map getMismatchByType(DashboardFilterDTO filters) {
        List<Map<String, Object>> rows;
        if (hasCustomDates(filters)) {
            rows = repo.getMismatchByTypeUnionBetween(filters);
        } else {
            DateRange dr = getDateRange(filters.getTimeFilter(), null, null);
            DashboardFilterDTO ranged = withRange(filters, dr.start, dr.end);
            rows = repo.getMismatchByTypeUnionBetween(ranged);
        }
        List<String> labels = new ArrayList<>();
        List<Long> counts = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            labels.add(String.valueOf(row.get("type")));
            counts.add(((Number) row.get("cnt")).longValue());
        }
        return Map.of(
            "labels", labels,
            "datasets", List.of(Map.of("label", "Mismatch By Type", "data", counts))
        );
    }

    // Trend
    public Map getMatchMismatchTrend(DashboardFilterDTO filters) {
        List<Object[]> rows;
        if (hasCustomDates(filters)) {
            rows = repo.getTrendBetween(filters);
        } else {
            DateRange dr = getDateRange(filters.getTimeFilter(), null, null);
            DashboardFilterDTO ranged = withRange(filters, dr.start, dr.end);
            rows = repo.getTrendBetween(ranged);
        }
        List<String> labels = new ArrayList<>();
        List<Long> matchData = new ArrayList<>();
        List<Long> mismatchData = new ArrayList<>();
        for (Object[] row : rows) {
            labels.add(row[0].toString());
            matchData.add(((Number) row[1]).longValue());
            mismatchData.add(((Number) row[2]).longValue());
        }
        return Map.of(
            "labels", labels,
            "datasets", List.of(
                Map.of("label", "Match", "data", matchData),
                Map.of("label", "Mismatch", "data", mismatchData)
            )
        );
    }

    // Records
    public Map getMatchAndMismatchRecords(DashboardFilterDTO filters, Map map) {
        List<Map<String, Object>> matched;
        List<Map<String, Object>> mismatched;
        if (hasCustomDates(filters)) {
            matched = repo.fetchRecordsBetween("match", filters);
            mismatched = repo.fetchRecordsBetween("mismatch", filters);
        } else {
            DateRange dr = getDateRange(filters.getTimeFilter(), null, null);
            DashboardFilterDTO ranged = withRange(filters, dr.start, dr.end);
            matched = repo.fetchRecordsBetween("match", ranged);
            mismatched = repo.fetchRecordsBetween("mismatch", ranged);
        }
        return Map.of("matchRecords", matched, "mismatchRecords", mismatched);
    }
}
