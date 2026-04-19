package com.redplutoanalytics.callpluto.service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.redplutoanalytics.callpluto.repository.DashboardRepository;



@Service
public class DashboardService {

    private final DashboardRepository repository;

    public DashboardService(DashboardRepository repository) {
        this.repository = repository;
    }

    public static class DateRange {
        public final LocalDateTime start, end;
        public final String interval;

        public DateRange(LocalDateTime start, LocalDateTime end, String interval) {
            this.start = start;
            this.end = end;
            this.interval = interval;
        }
    }

//    // Central date-range logic with required defaults
//    private DateRange getDateRange(String timeFilter, LocalDateTime from, LocalDateTime to) {
//        if (from != null && to != null) {
//            return new DateRange(from, to, "day"); // custom range buckets by day
//        }
//
//        LocalDateTime now = LocalDateTime.now();
//        String tf = (timeFilter == null ? "" : timeFilter.toLowerCase());
//
//        switch (tf) {
//            case "day":
//            case "today":
//                return new DateRange(
//                    now.withHour(0).withMinute(0).withSecond(0).withNano(0),
//                    now,
//                    "hour"
//                );
//            case "yesterday":
//                LocalDateTime y = now.minusDays(1).withHour(0).withMinute(0).withSecond(0).withNano(0);
//                return new DateRange(
//                    y,
//                    y.plusHours(23).plusMinutes(59).plusSeconds(59),
//                    "hour"
//                );
//            case "week":
//                return new DateRange(
//                    now.minusDays(6).withHour(0).withMinute(0).withSecond(0).withNano(0),
//                    now,
//                    "day"
//                );
//            case "month":
//            case "currentmonth": // tolerate existing default without changing DTO
//                return new DateRange(
//                    now.minusDays(29).withHour(0).withMinute(0).withSecond(0).withNano(0),
//                    now,
//                    "day"
//                );
//            default:
//                // Default to month (last 29 days)
//                return new DateRange(
//                    now.minusDays(29).withHour(0).withMinute(0).withSecond(0).withNano(0),
//                    now,
//                    "day"
//                );
//        }
//    }
    private DateRange getDateRange(String timeFilter, LocalDateTime from, LocalDateTime to) {
        if (from != null && to != null) {
            return new DateRange(from, to, "day");
        }
        
        // UTC to match database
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


    // ---------------------- Match Ratio ----------------------
    public Map getMatchRatio(String timeFilter, Map filters) {
        LocalDateTime from = filters.containsKey("startDate")
            ? LocalDateTime.parse(filters.get("startDate") + "T00:00:00")
            : null;
        LocalDateTime to = filters.containsKey("endDate")
            ? LocalDateTime.parse(filters.get("endDate") + "T23:59:59")
            : null;

        DateRange dr = getDateRange(timeFilter, from, to);
        return repository.getMatchRatio(dr.start, dr.end, filters);
    }

    // ---------------------- Top Agents ----------------------
    public List getTopAgents(String timeFilter, Map filters) {
        LocalDateTime from = filters.containsKey("startDate")
            ? LocalDateTime.parse(filters.get("startDate") + "T00:00:00")
            : null;
        LocalDateTime to = filters.containsKey("endDate")
            ? LocalDateTime.parse(filters.get("endDate") + "T23:59:59")
            : null;

        DateRange dr = getDateRange(timeFilter, from, to);
        return repository.getTopAgents(dr.start, dr.end, filters);
    }

    // ---------------------- Call Volume ----------------------
    public List getCallVolume(String timeFilter, Map filters) {
        LocalDateTime from = filters.containsKey("startDate")
            ? LocalDateTime.parse(filters.get("startDate") + "T00:00:00")
            : null;
        LocalDateTime to = filters.containsKey("endDate")
            ? LocalDateTime.parse(filters.get("endDate") + "T23:59:59")
            : null;

        DateRange dr = getDateRange(timeFilter, from, to);
        return repository.getCallVolume(dr.start, dr.end, dr.interval, filters);
    }

    // ---------------------- Call Accuracy (date-applied) ----------------------
//    public Map getCallAccuracy(String timeFilter, Map filters) {
//        LocalDateTime from = filters.containsKey("startDate")
//            ? LocalDateTime.parse(filters.get("startDate") + "T00:00:00")
//            : null;
//        LocalDateTime to = filters.containsKey("endDate")
//            ? LocalDateTime.parse(filters.get("endDate") + "T23:59:59")
//            : null;
//
//        DateRange dr = getDateRange(timeFilter, from, to);
//
//        Map f = new HashMap<>(filters);
//        // Inject concrete date-times so repo can enforce a window (if implemented there)
//        f.put("startDateTime", dr.start);
//        f.put("endDateTime", dr.end);
//
//        return repository.getCallAccuracy(f);
//    }
    public Map getCallAccuracy(String timeFilter, Map filters) {
        LocalDateTime from = filters.containsKey("startDate")
            ? LocalDateTime.parse(filters.get("startDate") + "T00:00:00")
            : null;
        LocalDateTime to = filters.containsKey("endDate")
            ? LocalDateTime.parse(filters.get("endDate") + "T23:59:59")
            : null;

        DateRange dr = getDateRange(timeFilter, from, to); // today => 00:00 to now

        Map f = new HashMap<>(filters);
        f.put("startDateTime", dr.start);
        f.put("endDateTime", dr.end);

        return repository.getCallAccuracy(f);
    }
}

//
//@Service
//public class DashboardService {
//
//	private final DashboardRepository repository;
//
//	public DashboardService(DashboardRepository repository) {
//		this.repository = repository;
//	}
//
//	public static class DateRange {
//		public final LocalDateTime start, end;
//		public final String interval;
//
//		public DateRange(LocalDateTime start, LocalDateTime end, String interval) {
//			this.start = start;
//			this.end = end;
//			this.interval = interval;
//		}
//	}
//
//	// ---------------------- Date Range with Custom Filter ----------------------
//	public DateRange getDateRange(String timeFilter, LocalDateTime from, LocalDateTime to) {
//		if (from != null && to != null) {
//			return new DateRange(from, to, "day"); // default interval for custom range
//		}
//
//		LocalDateTime now = LocalDateTime.now();
//		switch (timeFilter == null ? "" : timeFilter.toLowerCase()) {
//		case "today":
//			return new DateRange(now.withHour(0).withMinute(0).withSecond(0).withNano(0), now, "hour");
//		case "yesterday":
//			LocalDateTime yest = now.minusDays(1).withHour(0).withMinute(0).withSecond(0).withNano(0);
//			return new DateRange(yest, yest.plusHours(23).plusMinutes(59).plusSeconds(59), "hour");
//		case "week":
//			return new DateRange(now.minusDays(6).withHour(0).withMinute(0).withSecond(0).withNano(0), now, "day");
//		case "month":
//			return new DateRange(now.minusDays(29).withHour(0).withMinute(0).withSecond(0).withNano(0), now, "day");
//		default:
//			return new DateRange(now.minusDays(6).withHour(0).withMinute(0).withSecond(0).withNano(0), now, "day");
//		}
//	}
//
////	// ---------------------- Dashboard Metrics ----------------------
////	public Map<String, Object> getDashboardMetrics(String timeFilter, Map<String, String> filters) {
////	    LocalDateTime from = filters.containsKey("startDate")
////	            ? LocalDateTime.parse(filters.get("startDate") + "T00:00:00")
////	            : null;
////	    LocalDateTime to = filters.containsKey("endDate") ? LocalDateTime.parse(filters.get("endDate") + "T23:59:59")
////	            : null;
////
////	    DateRange dr = getDateRange(timeFilter, from, to);
////	    DashboardRepository.Metrics current = repository.getKpiMetrics(dr.start, dr.end, filters);
////
////	    int total = current.totalCalls;
////	    int accurate = current.matchCount;
////	    int flagged = current.mismatchCount;
////
////	    int valid = accurate + flagged;
////
////	    System.out.println("Total: " + total);
////	    System.out.println("Accurate: " + accurate);
////	    System.out.println("Flagged: " + flagged);
////	    System.out.println("Valid calls (accurate + flagged): " + valid);
////
////	    double accuratePct = valid > 0 ? (accurate * 100.0) / valid : 0.0;
////	    double flaggedPct = valid > 0 ? (flagged * 100.0) / valid : 0.0;
////
////	    Map<String, Object> out = new HashMap<>();
////	    out.put("total_calls", total);
////	    out.put("accurate_calls", accurate);
////	    out.put("flagged_calls", flagged);
////	    out.put("accurate_calls_pct", Math.round(accuratePct * 100.0) / 100.0);
////	    out.put("flagged_calls_pct", Math.round(flaggedPct * 100.0) / 100.0);
////
////	    return out;
////	}
//
//
//	// ---------------------- Match Ratio ----------------------
//	public Map<String, Double> getMatchRatio(String timeFilter, Map<String, String> filters) {
//		LocalDateTime from = filters.containsKey("startDate")
//				? LocalDateTime.parse(filters.get("startDate") + "T00:00:00")
//				: null;
//		LocalDateTime to = filters.containsKey("endDate") ? LocalDateTime.parse(filters.get("endDate") + "T23:59:59")
//				: null;
//
//		DateRange dr = getDateRange(timeFilter, from, to);
//		return repository.getMatchRatio(dr.start, dr.end, filters);
//	}
//
//	// ---------------------- Top Agents ----------------------
//	public List<Map<String, Object>> getTopAgents(String timeFilter, Map<String, String> filters) {
//		LocalDateTime from = filters.containsKey("startDate")
//				? LocalDateTime.parse(filters.get("startDate") + "T00:00:00")
//				: null;
//		LocalDateTime to = filters.containsKey("endDate") ? LocalDateTime.parse(filters.get("endDate") + "T23:59:59")
//				: null;
//
//		DateRange dr = getDateRange(timeFilter, from, to);
//		return repository.getTopAgents(dr.start, dr.end, filters);
//	}
//
//	// ---------------------- Call Volume ----------------------
//	public List<Map<String, Object>> getCallVolume(String timeFilter, Map<String, String> filters) {
//		LocalDateTime from = filters.containsKey("startDate")
//				? LocalDateTime.parse(filters.get("startDate") + "T00:00:00")
//				: null;
//		LocalDateTime to = filters.containsKey("endDate") ? LocalDateTime.parse(filters.get("endDate") + "T23:59:59")
//				: null;
//
//		DateRange dr = getDateRange(timeFilter, from, to);
//		return repository.getCallVolume(dr.start, dr.end, dr.interval, filters);
//	}
//	public Map<String, Object> getCallAccuracy(String timeFilter, Map<String, String> filters) {
//	    return repository.getCallAccuracy(filters);
//	}
//
//
//}
