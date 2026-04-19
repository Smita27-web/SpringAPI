package com.redplutoanalytics.callpluto.repository;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

@Repository
public interface AgentPerformanceRepositoryCustom {

	Map<String, Object> AgentMetrics(String timeFilter, Map<String, String> filters);

	Map<String, Object> fetchAgentMetrics(String timeFilter, Map<String, String> filters);

	List<Map<String, Object>> getAgentPositiveNegativeWords(String timeFilter, Map<String, String> filters);

	List<String> getRmNames();

	List<Map<String, Object>> getTopAgentsByCSAT(String timeFilter, Map<String, String> filters, int limit);

	List<Map<String, Object>> getBottomAgentsByCSAT(String timeFilter, Map<String, String> filters, int limit);

	List<Map<String, Object>> getAgentPositiveWordsList(String timeFilter, Map<String, String> filters);

	List<Map<String, Object>> getAgentNegativeWordsList(String timeFilter, Map<String, String> filters);

	int getTotalValidatedTrades(String timeFilter, Map<String, String> filters);
	
	
	List<Map<String, Object>> getAgentLeaderboardTop5Desc(String timeFilter, Map<String, Object> filters);

	List<Map<String, Object>> getAgentLeaderboard(String timeFilter, Map<String, Object> filters);

}
