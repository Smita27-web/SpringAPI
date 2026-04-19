package com.redplutoanalytics.callpluto.service;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.redplutoanalytics.callpluto.repository.AgentPerformanceRepositoryCustom;

@Service
public class AgentPerformanceService {

	@Autowired
	private AgentPerformanceRepositoryCustom repository;

	public Map<String, Object> agentperformancemetrics(String timeFilter, Map<String, String> filters) {
		return repository.AgentMetrics(timeFilter, filters);
	}

	public List<Map<String, Object>> getAgentPositiveNegativeWords(String timeFilter, Map<String, String> filters) {
		return repository.getAgentPositiveNegativeWords(timeFilter, filters);
	}

	public List<String> getRmNames() {
		return repository.getRmNames();
	}

	public Map<String, Object> getAgentPerformance(String timeFilter, Map<String, String> filters) {
		return repository.fetchAgentMetrics(timeFilter, filters);
	}
	public java.util.List<java.util.Map<String, Object>> getAgentLeaderboardTop5Desc(String timeFilter, java.util.Map<String, Object> f) {
	    return repository.getAgentLeaderboardTop5Desc(timeFilter, f);
	}

	public java.util.List<java.util.Map<String, Object>> getAgentLeaderboard(String timeFilter, java.util.Map<String, Object> f) {
	    return repository.getAgentLeaderboard(timeFilter, f);
	}
    
    public List<Map<String, Object>> getTopAgentsByCSAT(String timeFilter, Map<String, String> filters, int limit) {
	    return repository.getTopAgentsByCSAT(timeFilter, filters, limit);
	}
 
	public List<Map<String, Object>> getBottomAgentsByCSAT(String timeFilter, Map<String, String> filters, int limit) {
	    return repository.getBottomAgentsByCSAT(timeFilter, filters, limit);
	}
	public List<Map<String, Object>> getAgentPositiveWordsList(String timeFilter, Map<String, String> filters) {
	    return repository.getAgentPositiveWordsList(timeFilter, filters);
	}
 
	public List<Map<String, Object>> getAgentNegativeWordsList(String timeFilter, Map<String, String> filters) {
	    return repository.getAgentNegativeWordsList(timeFilter, filters);
	}
	public int getTotalValidatedTrades(String timeFilter, Map<String, String> filters) {
	    return repository.getTotalValidatedTrades(timeFilter, filters);
	}
 
}
