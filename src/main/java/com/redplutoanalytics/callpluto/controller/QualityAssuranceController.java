package com.redplutoanalytics.callpluto.controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.redplutoanalytics.callpluto.dto.DashboardFilterDTO;
import com.redplutoanalytics.callpluto.service.QualityAssuranceService;

//
//@RestController
//@RequestMapping("/api/qualityassurance")
//public class QualityAssuranceController {
//
//    @Autowired
//    private QualityAssuranceService service;
//
//    @GetMapping("/metrics")
//    public ResponseEntity<Map<String, Object>> getMetrics(@RequestAttribute("dashboardFilters") DashboardFilterDTO filters) {
//        return ResponseEntity.ok(service.getQualityMetrics(filters.getTimeFilter(), filters.toMap()));
//    }
//
//    @GetMapping("/match-rate")
//    public ResponseEntity<Map<String, Object>> getMatchRate(@RequestAttribute("dashboardFilters") DashboardFilterDTO filters) {
//        return ResponseEntity.ok(service.getMatchRate(filters.getTimeFilter(), filters.toMap()));
//    }
//
//    @GetMapping("/match-mismatch-comparison")
//    public ResponseEntity<Map<String, Object>> getMatchMismatchComparison(@RequestAttribute("dashboardFilters") DashboardFilterDTO filters) {
//        return ResponseEntity.ok(service.getMatchMismatchComparison(filters.getTimeFilter(), filters.toMap()));
//    }
//
//    @GetMapping("/mismatch-by-type")
//    public ResponseEntity<?> getMismatchByType(@RequestAttribute("dashboardFilters") DashboardFilterDTO filters) {
//        return ResponseEntity.ok(service.getMismatchByType(filters.getTimeFilter(), filters.toMap()));
//    }
//    @GetMapping("/match-mismatch-trend")
//    public ResponseEntity<Map<String, Object>> getMatchMismatchTrend(@RequestAttribute("dashboardFilters") DashboardFilterDTO filters) {
//        return ResponseEntity.ok(service.getMatchMismatchTrend(filters.getTimeFilter(), filters.toMap()));
//    }
//
//    @GetMapping("/result-records")
//    public ResponseEntity<Map<String, Object>> getResultRecords(@RequestAttribute("dashboardFilters") DashboardFilterDTO filters,
//                                                                @RequestParam(required = false) String callType) {
//        Map<String, String> map = filters.toMap();
//        if (callType != null) map.put("call_type", callType);
//
//        return ResponseEntity.ok(service.getMatchAndMismatchRecords(filters.getTimeFilter(), map));
//    }
//}
//@RestController
//@RequestMapping("/api/qualityassurance")
//public class QualityAssuranceController {
//
//	@Autowired
//	private QualityAssuranceService service;
//
//	@GetMapping("/metrics")
//	public ResponseEntity<Map<String, Object>> getMetrics(
//			@RequestAttribute("dashboardFilters") DashboardFilterDTO filters) {
//		return ResponseEntity.ok(service.getQualityMetrics(filters));
//	}
//
//	@GetMapping("/match-rate")
//	public ResponseEntity<Map<String, Object>> getMatchRate(
//			@RequestAttribute("dashboardFilters") DashboardFilterDTO filters) {
//		return ResponseEntity.ok(service.getMatchRate(filters));
//	}
//
//	@GetMapping("/match-mismatch-comparison")
//	public ResponseEntity<Map<String, Object>> getMatchMismatchComparison(
//			@RequestAttribute("dashboardFilters") DashboardFilterDTO filters) {
//		return ResponseEntity.ok(service.getMatchMismatchComparison(filters));
//	}
//
//	@GetMapping("/mismatch-by-type")
//	public ResponseEntity<Map<String, Object>> getMismatchByType(
//			@RequestAttribute("dashboardFilters") DashboardFilterDTO filters) {
//		return ResponseEntity.ok(service.getMismatchByType(filters));
//	}
//
//	@GetMapping("/match-mismatch-trend")
//	public ResponseEntity<Map<String, Object>> getMatchMismatchTrend(
//			@RequestAttribute("dashboardFilters") DashboardFilterDTO filters) {
//		return ResponseEntity.ok(service.getMatchMismatchTrend(filters));
//	}
//
//	@GetMapping("/result-records")
//	public ResponseEntity<Map<String, Object>> getResultRecords(
//			@RequestAttribute("dashboardFilters") DashboardFilterDTO filters,
//			@RequestParam(required = false) String callType) {
//
//		Map<String, String> map = filters.toMap();
//		if (callType != null) {
//			map.put("call_type", callType);
//		}
//
//		return ResponseEntity.ok(service.getMatchAndMismatchRecords(filters, map));
//	}
//}

import java.util.HashMap;


@RestController
@RequestMapping("/api/qualityassurance")
public class QualityAssuranceController {

    @Autowired
    private QualityAssuranceService service;

    @GetMapping("/metrics")
    public ResponseEntity<Object> getMetrics(
            @RequestAttribute("dashboardFilters") DashboardFilterDTO filters) {
        return ResponseEntity.ok(service.getQualityMetrics(filters));
    }

    @GetMapping("/match-rate")
    public ResponseEntity<Object> getMatchRate(
            @RequestAttribute("dashboardFilters") DashboardFilterDTO filters) {
        return ResponseEntity.ok(service.getMatchRate(filters));
    }

    @GetMapping("/match-mismatch-comparison")
    public ResponseEntity<Object> getMatchMismatchComparison(
            @RequestAttribute("dashboardFilters") DashboardFilterDTO filters) {
        return ResponseEntity.ok(service.getMatchMismatchComparison(filters));
    }

    @GetMapping("/mismatch-by-type")
    public ResponseEntity<Map<String, Object>> getMismatchByType(
            @RequestAttribute("dashboardFilters") DashboardFilterDTO filters,
            @RequestParam(required = false, name = "call_type") String callType) {

        // Normalize to the key the repository expects
        if (callType != null && !callType.isBlank()) {
            filters.toMap().put("calltype", callType); // repository expects "calltype"
        }
        return ResponseEntity.ok(service.getMismatchByType(filters));
    }

    @GetMapping("/match-mismatch-trend")
    public ResponseEntity<Object> getMatchMismatchTrend(
            @RequestAttribute("dashboardFilters") DashboardFilterDTO filters) {
        return ResponseEntity.ok(service.getMatchMismatchTrend(filters));
    }

    @GetMapping("/result-records")
    public ResponseEntity<?> getResultRecords(
        @RequestAttribute("dashboardFilters") DashboardFilterDTO filters,
        @RequestParam(name = "callType", required = false) String callType
    ) {
        Map<String, Object> map = new HashMap<>(filters.toMap());
        if (callType != null && !callType.isBlank()) {
            map.put("call_type", callType); // snake_case
            map.put("calltype", callType);  // camel-less variant used in repo
        }
        return ResponseEntity.ok(service.getMatchAndMismatchRecords(filters, map));
    }
}
