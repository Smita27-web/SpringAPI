package com.redplutoanalytics.callpluto.controller;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.redplutoanalytics.callpluto.dto.DashboardFilterDTO;
import com.redplutoanalytics.callpluto.service.AgentPerformanceService;



@RestController
@RequestMapping("/api/agentperformance")
@CrossOrigin
public class AgentPerformanceController {

	@Autowired
	private AgentPerformanceService service;

	@GetMapping("/agent-performance")
	public ResponseEntity<Map<String, Object>> getAgentPerformance(
			@RequestAttribute("dashboardFilters") DashboardFilterDTO filters) {

		Map<String, Object> result = service.getAgentPerformance(filters.getTimeFilter(), filters.toMap());

		List<String> labels = new ArrayList<>();
		List<Number> data = new ArrayList<>();

		for (Map.Entry<String, Object> entry : result.entrySet()) {
			labels.add(entry.getKey());
			Object value = entry.getValue();
			if (value instanceof Number) {
				data.add((Number) value);
			} else {
				data.add(0); // fallback
			}
		}

		Map<String, Object> dataset = new HashMap<>();
		dataset.put("label", "Agent Performance");
		dataset.put("data", data);
		dataset.put("yAxisID", "y");

		Map<String, Object> response = new HashMap<>();
		response.put("labels", labels);
		response.put("datasets", List.of(dataset));

		return ResponseEntity.ok(response);
	}

@GetMapping("/agent-bottom5-by-rating")
public org.springframework.http.ResponseEntity<java.util.Map<String,Object>> getAgentLeaderboardTop5Desc(
    @org.springframework.web.bind.annotation.RequestAttribute(value="dashboardFilters", required=false)
    com.redplutoanalytics.callpluto.dto.DashboardFilterDTO filters,
    @org.springframework.web.bind.annotation.RequestParam(required=false) String startDate,
    @org.springframework.web.bind.annotation.RequestParam(required=false) String endDate
) {
    java.util.Map<String,Object> f = (filters != null) ? new java.util.HashMap<>(filters.toMap())
                                                       : new java.util.HashMap<>();
    if (startDate != null && !startDate.isBlank()) f.put("startDate", startDate);
    if (endDate != null && !endDate.isBlank()) f.put("endDate", endDate);

    java.util.List<java.util.Map<String,Object>> rows =
        service.getAgentLeaderboardTop5Desc(filters != null ? filters.getTimeFilter() : null, f);

    java.util.List<String> columns = java.util.Arrays.asList(
        "agentName","totalCalls","totalTrades","score","percentChange","teamAvg"
    );
    java.util.List<java.util.List<Object>> tableRows = rows.stream().map(r -> java.util.Arrays.asList(
        r.getOrDefault("agentName",""),
        r.getOrDefault("totalCalls",0),
        r.getOrDefault("totalTrades",0),
        r.getOrDefault("score",0),
        r.getOrDefault("percentChange", null),
        r.getOrDefault("teamAvg",0)
    )).collect(java.util.stream.Collectors.toList());

    java.util.Map<String,Object> table = new java.util.HashMap<>();
    table.put("columns", columns);
    table.put("rows", tableRows);
    return org.springframework.http.ResponseEntity.ok(java.util.Map.of("table", table));
}

@GetMapping("/agent-top5-by-rating")
public org.springframework.http.ResponseEntity<java.util.Map<String,Object>> getAgentLeaderboardTop5Asce(
    @org.springframework.web.bind.annotation.RequestAttribute(value="dashboardFilters", required=false)
    com.redplutoanalytics.callpluto.dto.DashboardFilterDTO filters,
    @org.springframework.web.bind.annotation.RequestParam(required=false) String startDate,
    @org.springframework.web.bind.annotation.RequestParam(required=false) String endDate
) {
    java.util.Map<String,Object> f = (filters != null) ? new java.util.HashMap<>(filters.toMap())
                                                       : new java.util.HashMap<>();
    if (startDate != null && !startDate.isBlank()) f.put("startDate", startDate);
    if (endDate != null && !endDate.isBlank()) f.put("endDate", endDate);

    java.util.List<java.util.Map<String,Object>> rows =
        service.getAgentLeaderboard(filters != null ? filters.getTimeFilter() : null, f);

    java.util.List<String> columns = java.util.Arrays.asList(
        "agentName","totalCalls","totalTrades","score","percentChange","teamAvg"
    );
    java.util.List<java.util.List<Object>> tableRows = rows.stream().map(r -> java.util.Arrays.asList(
        r.getOrDefault("agentName",""),
        r.getOrDefault("totalCalls",0),
        r.getOrDefault("totalTrades",0),
        r.getOrDefault("score",0),
        r.getOrDefault("percentChange", null),
        r.getOrDefault("teamAvg",0)
    )).collect(java.util.stream.Collectors.toList());

    java.util.Map<String,Object> table = new java.util.HashMap<>();
    table.put("columns", columns);
    table.put("rows", tableRows);
    return org.springframework.http.ResponseEntity.ok(java.util.Map.of("table", table));
}
	@GetMapping("/agent-performance-metrics")
	public ResponseEntity<Map<String, Object>> getAgentPerformancemetrics(
			@RequestAttribute("dashboardFilters") DashboardFilterDTO filters) {

		//
		Map<String, Object> result = service.agentperformancemetrics(filters.getTimeFilter(), filters.toMap());
		@SuppressWarnings("unchecked")
		List<Map<String, Object>> agentMetrics = (List<Map<String, Object>>) result.getOrDefault("agentMetrics",
				List.of());


		List<String> labels = new ArrayList<>();
		List<Number> data = new ArrayList<>();
		for (Map<String, Object> metric : agentMetrics) {
			labels.add((String) metric.getOrDefault("employeeName", "Unknown"));
			data.add((Number) metric.getOrDefault("avgScore", 0.0));
		}

		Map<String, Object> dataset = new HashMap<>();
		dataset.put("label", "Avg Agent Score");
		dataset.put("data", data);
		dataset.put("yAxisID", "y");


		Map<String, Object> chart = new HashMap<>();
		chart.put("labels", labels);
		chart.put("datasets", List.of(dataset));

		return ResponseEntity.ok(Map.of("agentPerformance", chart));
	}

	@GetMapping("/agent-positive-negative-words")
    public ResponseEntity<Map<String, Object>> getAgentPositiveNegativeWords(
            @RequestAttribute("dashboardFilters") DashboardFilterDTO filters) {
 
        List<Map<String, Object>> words =
                service.getAgentPositiveNegativeWords(filters.getTimeFilter(), filters.toMap());
 
       
        List<String> agentNames = new ArrayList<>();
        List<Integer> positiveCounts = new ArrayList<>();
        List<Integer> negativeCounts = new ArrayList<>();
 
        for (Map<String, Object> row : words) {
           
            agentNames.add((String) row.get("agentName"));
            positiveCounts.add((Integer) row.getOrDefault("positiveWordCount", 0));
            negativeCounts.add((Integer) row.getOrDefault("negativeWordCount", 0));
        }
 
       
        Map<String, Object> positiveDataset = new HashMap<>();
        positiveDataset.put("label", "Positive Words");
        positiveDataset.put("data", positiveCounts);
 
        Map<String, Object> negativeDataset = new HashMap<>();
        negativeDataset.put("label", "Negative Words");
        negativeDataset.put("data", negativeCounts);
 
      
        Map<String, Object> response = new HashMap<>();
        response.put("labels", agentNames);
        response.put("datasets", List.of(positiveDataset, negativeDataset));
 
        return ResponseEntity.ok(response);
    }
 
	@GetMapping("/agent-top5-by-csat")
    public ResponseEntity<Map<String, Object>> getTopAgentsByCSAT(
            @RequestAttribute("dashboardFilters") DashboardFilterDTO filters) {
 
        int limit = 5;
        List<Map<String, Object>> topAgents =
                service.getTopAgentsByCSAT(filters.getTimeFilter(), filters.toMap(), limit);
 
        Map<String, Object> response = new HashMap<>();
        response.put("title", "Top 5 Performing Agents by CSAT");
        response.put("agents", topAgents);
 
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/agent-bottom5-by-csat")
    public ResponseEntity<Map<String, Object>> getBottomAgentsByCSAT(
            @RequestAttribute("dashboardFilters") DashboardFilterDTO filters) {
 
        int limit = 5;
        List<Map<String, Object>> bottomAgents =
                service.getBottomAgentsByCSAT(filters.getTimeFilter(), filters.toMap(), limit);
 
        Map<String, Object> response = new HashMap<>();
        response.put("title", "Bottom 5 Performing Agents by CSAT");
        response.put("agents", bottomAgents);
 
        return ResponseEntity.ok(response);
    }


	private List<String> splitWords(String input) {
		if (input == null || input.isBlank()) {
			return Collections.emptyList();
		}
		return Arrays.stream(input.split(",")).map(String::trim).filter(s -> !s.isEmpty()).distinct()
				.collect(Collectors.toList());
	}
	@GetMapping("/agent-positive-words-list")
	public ResponseEntity<Map<String, Object>> getAgentPositiveWordsList(
	        @RequestAttribute("dashboardFilters") DashboardFilterDTO filters) {
 
	    List<Map<String, Object>> positiveWordsList = service.getAgentPositiveWordsList(filters.getTimeFilter(), filters.toMap());
 
	    List<String> agentNames = new ArrayList<>();
	    List<List<String>> positiveWords = new ArrayList<>();
 
	    for (Map<String, Object> row : positiveWordsList) {
	        agentNames.add((String) row.get("agentName"));
	        @SuppressWarnings("unchecked")
	        List<String> words = (List<String>) row.getOrDefault("positiveWords", List.of());
	        positiveWords.add(words);
	    }
 
	    Map<String, Object> response = new HashMap<>();
	    response.put("agentNames", agentNames);
	    response.put("positiveWords", positiveWords);
 
	    return ResponseEntity.ok(response);
	}
 
	@GetMapping("/agent-negative-words-list")
	public ResponseEntity<Map<String, Object>> getAgentNegativeWordsList(
	        @RequestAttribute("dashboardFilters") DashboardFilterDTO filters) {
 
	    List<Map<String, Object>> negativeWordsList = service.getAgentNegativeWordsList(filters.getTimeFilter(), filters.toMap());
 
	    List<String> agentNames = new ArrayList<>();
	    List<List<String>> negativeWords = new ArrayList<>();
 
	    for (Map<String, Object> row : negativeWordsList) {
	        agentNames.add((String) row.get("agentName"));
	        @SuppressWarnings("unchecked")
	        List<String> words = (List<String>) row.getOrDefault("negativeWords", List.of());
	        negativeWords.add(words);
	    }
 
	    Map<String, Object> response = new HashMap<>();
	    response.put("agentNames", agentNames);
	    response.put("negativeWords", negativeWords);
 
	    return ResponseEntity.ok(response);
	}
 
	
	@GetMapping("/total-validated-trades")
	public ResponseEntity<Map<String, Object>> getTotalValidatedTrades(
	        @RequestAttribute("dashboardFilters") DashboardFilterDTO filters) {
 
	    int total = service.getTotalValidatedTrades(filters.getTimeFilter(), filters.toMap());
 
	    Map<String, Object> card = new HashMap<>();
	    card.put("title", "Total Validated Trades");
	    card.put("value", total);
	    card.put("unit", "Trades");
	    card.put("type", "count");
 
	    return ResponseEntity.ok(card);
	}
 
 
}
