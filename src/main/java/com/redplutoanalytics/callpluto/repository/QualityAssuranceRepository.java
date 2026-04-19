package com.redplutoanalytics.callpluto.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.redplutoanalytics.callpluto.dto.DashboardFilterDTO;

@Repository
public interface QualityAssuranceRepository {

	long countFiltered(String status, String interval, Map<String, String> filters);

	List<Object[]> countMismatchByInstrument(String interval, Map<String, String> filters);

	List<Object[]> getTrend(String interval, Map<String, String> filters);

	List<Map<String, Object>> getMismatchByTypeUnion();

	List<Map<String, Object>> fetchRecords(String status, String interval, Map<String, String> filters);

	Map<String, Object> getMatchRateWithCounts(String interval, Map<String, String> filters);

	List<Map<String, Object>> getMismatchByTypeUnion(String interval, Map<String, String> filters);

	Map<String, Object> getMatchRateWithCounts(LocalDate startDate, LocalDate endDate, Map<String, String> map);

	List<Map<String, Object>> fetchRecordsBetween(String string, DashboardFilterDTO filters);

	List<Object[]> getTrendBetween(DashboardFilterDTO filters);

	List<Map<String, Object>> getMismatchByTypeUnionBetween(DashboardFilterDTO filters);

	long countFilteredBetween(String string, DashboardFilterDTO filters);

	Map<String, Object> getMatchRateWithCountsBetween(DashboardFilterDTO filters);

	double getAvgProcessingTimeBetween(DashboardFilterDTO ranged);
}