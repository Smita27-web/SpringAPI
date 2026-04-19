package com.redplutoanalytics.callpluto.controller;
 
import java.util.ArrayList;
import java.util.LinkedHashMap;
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
import com.redplutoanalytics.callpluto.service.MissedOpportunitiesService;

@RestController
@RequestMapping("/api/missedopportunities")
@CrossOrigin
public class MissedOpportunitiesController {
 
    @Autowired
    private MissedOpportunitiesService service;
 
    @GetMapping("/missed-opportunities")
    public ResponseEntity<Map<String, Object>> getMissedOpportunityStats(
            @RequestAttribute("dashboardFilters") DashboardFilterDTO filters) {
 
        Map<String, Object> rawStats = service.getMissedOpportunityStats(filters.getTimeFilter(), filters.toMap());
 
        Map<String, Object> response = Map.of(
                "revenue", Map.of(
                        "value", rawStats.getOrDefault("revenue", 0),
                        "change", rawStats.getOrDefault("revenueChange", 0)
                ),
                "totalMissed", Map.of(
                        "value", rawStats.getOrDefault("totalMissed", 0),
                        "change", rawStats.getOrDefault("totalMissedChange", 0)
                )
        );
 
        return ResponseEntity.ok(response);
    }
    @GetMapping("/missed-opportunities/products")
    public ResponseEntity<Map<String, Object>> getMissedByProduct(
            @RequestAttribute("dashboardFilters") DashboardFilterDTO filters) {
 
        Map<String, Object> productData =
                service.getMissedByProduct(filters.getTimeFilter(), filters.toMap());
 
        return ResponseEntity.ok(Map.of("opportunitiesByProduct", productData));
    }
 
    @GetMapping("/missed-opportunities/types")
    public ResponseEntity<Map<String, Object>> getOpportunityTypes(
            @RequestAttribute("dashboardFilters") DashboardFilterDTO filters) {
 
        List<Map<String, Object>> types = service.getOpportunityTypes(filters.getTimeFilter(), filters.toMap());
 
        List<String> labels = types.stream()
                .map(type -> (String) type.get("type"))
                .collect(Collectors.toList());
 
        List<Number> data = types.stream()
                .map(type -> (Number) type.get("count"))
                .collect(Collectors.toList());
 
        Map<String, Object> response = Map.of(
                "opportunityTypes", Map.of(
                        "labels", labels,
                        "datasets", List.of(
                                Map.of("data", data)
                        )
                )
        );
 
        return ResponseEntity.ok(response);
    }
 
    @GetMapping("/missed-opportunities/agents")
    public ResponseEntity<Map<String, Object>> getMissedByAgent(
            @RequestAttribute("dashboardFilters") DashboardFilterDTO filters) {
 
        Map<String, Object> agentData = service.getMissedByAgent(filters.getTimeFilter(), filters.toMap());
 
      
        return ResponseEntity.ok(Map.of("opportunitiesByAgent", agentData));
    }
 
 
    @GetMapping("/missed-opportunities/trend")
    public ResponseEntity<Map<String, Object>> getMissedOpportunityTrend(
            @RequestAttribute("dashboardFilters") DashboardFilterDTO filters) {
 
       
        Map<String, Object> trendData = service.getMissedOpportunityTrend(filters.getTimeFilter(), filters.toMap());
 
        return ResponseEntity.ok(Map.of("opportunityTrend", trendData));
    }
    
    @GetMapping("/top-agents")
    public ResponseEntity<Map<String, Object>> getTopAgentsByMissedRevenueAndCommission(
            @RequestAttribute("dashboardFilters") DashboardFilterDTO filters) {
 
       
        List<Map<String, Object>> topAgents = service.getTopAgentsByMissedRevenue(
                filters.getTimeFilter(), filters.toMap());
 
        if (topAgents == null) topAgents = new ArrayList<>();
 
     
        List<LinkedHashMap<String, Object>> tableData = topAgents.stream()
                .map(d -> {
                    LinkedHashMap<String, Object> map = new LinkedHashMap<>();
                    map.put("rank", d.getOrDefault("rank", 0));
                    map.put("agentName", d.getOrDefault("agent_name", "N/A"));
                    map.put("totalRevenueLoss", d.getOrDefault("total_revenue_loss", 0.0));
                    map.put("totalCommissionLoss", d.getOrDefault("total_commission_loss", 0.0));
                    return map;
                })
                .collect(Collectors.toList());
 
      
        LinkedHashMap<String, Object> response = new LinkedHashMap<>();
        response.put("cardTitle", "Top Agents by Missed Revenue & Commission");
        response.put("tableData", tableData);
 
        return ResponseEntity.ok(response);
    }
 
    @GetMapping("/products/commission")
    public ResponseEntity<Map<String, Object>> getProductCommission(
            @RequestAttribute("dashboardFilters") DashboardFilterDTO filters) {

        Map<String, Object> product = service.getProductCommissionRevenueRatio(
                filters.getTimeFilter(), filters.toMap()
        );

        Map<String, Object> response = Map.of(
                "missedCommission", Map.of(
                        "value", product.get("ai_predicted_avg_commission"),
                        "change", 0.0
                )
        );

        return ResponseEntity.ok(response);
    }

    @GetMapping("/products/revenue")
    public ResponseEntity<Map<String, Object>> getProductRevenue(
            @RequestAttribute("dashboardFilters") DashboardFilterDTO filters) {

        Map<String, Object> product = service.getProductCommissionRevenueRatio(
                filters.getTimeFilter(), filters.toMap()
        );

        Map<String, Object> response = Map.of(
                "missedRevenue", Map.of(
                        "value", product.get("ai_predicted_avg_revenue"),
                        "change", 0.0
                )
        );

        return ResponseEntity.ok(response);
    }

}
