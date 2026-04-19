
package com.redplutoanalytics.callpluto.repository;
//
//import java.time.LocalDateTime;
//import java.util.ArrayList;
//import java.util.Arrays;
//import java.util.HashMap;
//import java.util.List;
//import java.util.Map;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.jdbc.core.JdbcTemplate;
//import org.springframework.stereotype.Repository;
//
//@Repository
//public class DashboardRepository {
//
//	private final JdbcTemplate jdbcTemplate;
//	private final String schema;
//
//	public DashboardRepository(JdbcTemplate jdbcTemplate,
//			@Value("${spring.jpa.properties.hibernate.default_schema}") String schema) {
//		this.jdbcTemplate = jdbcTemplate;
//		this.schema = schema;
//	}
//
//	public static class Metrics {
//		public int totalCalls;
//		public int matchCount;
//		public int mismatchCount;
//
//		public Metrics(int totalCalls, int matchCount, int mismatchCount) {
//			this.totalCalls = totalCalls;
//			this.matchCount = matchCount;
//			this.mismatchCount = mismatchCount;
//		}
//	}
//
////	public Metrics getKpiMetrics(LocalDateTime start, LocalDateTime end, Map<String, String> filters) {
////	    List<String> where = new ArrayList<>();
////	    where.add("cod.created_date BETWEEN ? AND ?");
////	    List<Object> params = new ArrayList<>(Arrays.asList(start, end));
////	    params.addAll(buildFilters(filters, where, "rd", "d", "e", "p", "l"));
////	    String whereClause = String.join(" AND ", where);
////
////	    String sql = String.format("""
////	    WITH call_classification AS (
////	        SELECT 
////	            cod.recording_name,
////	            CASE 
////	                WHEN BOOL_AND(qv.final_qa_status = 'match') THEN 'Accurate'
////	                WHEN BOOL_OR(qv.final_qa_status = 'mismatch') THEN 'Flagged'
////	                ELSE 'Unknown'
////	            END AS call_status
////	        FROM %s.call_order_details cod
////	        LEFT JOIN %s.qa_validation_output qv 
////	            ON cod.call_order_details_id = qv.call_order_details_id
////	        WHERE %s
////	        GROUP BY cod.recording_name
////	    )
////	    SELECT 
////	        COUNT(*) AS total_calls,
////	        COUNT(*) FILTER (WHERE call_status = 'Accurate') AS accurate_calls,
////	        COUNT(*) FILTER (WHERE call_status = 'Flagged') AS flagged_calls
////	    FROM call_classification;
////	    """, schema, schema, whereClause);
////
////	    try {
////	        Map<String, Object> row = jdbcTemplate.queryForMap(sql, params.toArray());
////
////	        int total = ((Number) row.getOrDefault("total_calls", 0)).intValue();
////	        int accurate = ((Number) row.getOrDefault("accurate_calls", 0)).intValue();
////	        int flagged = ((Number) row.getOrDefault("flagged_calls", 0)).intValue();
////
////	        return new Metrics(total, accurate, flagged);
////	    } catch (Exception ex) {
////	        System.err.println("Error executing KPI metrics query: " + ex.getMessage());
////	        return new Metrics(0, 0, 0);
////	    }
////	}
//
//
//
//	public Map<String, Object> getCSATScore(LocalDateTime start, LocalDateTime end, LocalDateTime prevStart,
//			LocalDateTime prevEnd, Map<String, String> filters) {
//		List<String> where = new ArrayList<>();
//		where.add("rlao.created_date BETWEEN ? AND ?");
//		List<Object> params = new ArrayList<>(Arrays.asList(start, end));
//		params.addAll(buildFilters(filters, where, "rd", "d", "e", "p", "l"));
//		String whereClause = String.join(" AND ", where);
//
//		String csatSql = String.format("""
//				SELECT AVG(rlao.csat_score::numeric) AS avg_score
//				FROM %s.recording_lvl_ai_output rlao
//				LEFT JOIN %s.recording_details rd ON rlao.recording_id = rd.recording_id
//				LEFT JOIN %s.employee_details e ON rd.rm_id = e.rm_id
//				LEFT JOIN %s.department_details d ON e.department_id = d.department_id
//				LEFT JOIN %s.client_details cl ON rd.client_key = cl.client_key
//				LEFT JOIN %s.location_details l ON cl.location_id = l.location_id
//				LEFT JOIN %s.recording_trade_link rtl ON rd.recording_id = rtl.recording_id
//				LEFT JOIN %s.trading_order_details t ON rtl.trading_order_details_id = t.trading_order_details_id
//				LEFT JOIN %s.equity_details eq ON t.instrument_id = eq.instrument_id
//				LEFT JOIN %s.product_details p ON eq.product_details_id = p.product_details_id
//				WHERE %s
//				""", schema, schema, schema, schema, schema, schema, schema, schema, schema, schema, whereClause);
//
//		Double avgScore = jdbcTemplate.queryForObject(csatSql, params.toArray(), Double.class);
//		if (avgScore == null)
//			avgScore = 0.0;
//
//		List<Object> prevParams = new ArrayList<>(params);
//		prevParams.set(0, prevStart);
//		prevParams.set(1, prevEnd);
//		Double prevScore = jdbcTemplate.queryForObject(csatSql, prevParams.toArray(), Double.class);
//		if (prevScore == null)
//			prevScore = 0.0;
//
//		double change = prevScore != 0 ? ((avgScore - prevScore) / prevScore) * 100.0 : 0;
//
//		Map<String, Object> csat = new HashMap<>();
//		csat.put("value", String.format("%.1f", avgScore));
//		csat.put("change", Math.round(change * 10.0) / 10.0);
//		return csat;
//	}
//
//	public Map<String, Double> getMatchRatio(LocalDateTime start, LocalDateTime end, Map<String, String> filters) {
//		List<String> where = new ArrayList<>();
//		where.add("qa.created_date BETWEEN ? AND ?");
//		List<Object> params = new ArrayList<>(Arrays.asList(start, end));
//		params.addAll(buildFilters(filters, where, "rd", "d", "e", "p", "l"));
//		String whereClause = String.join(" AND ", where);
//
//		String sql = String.format("""
//				SELECT
//				  COALESCE(SUM(CASE WHEN UPPER(qa.final_qa_status) = 'MATCH' THEN 1 ELSE 0 END), 0) AS match_count,
//				  COALESCE(SUM(CASE WHEN UPPER(qa.final_qa_status) = 'MISMATCH' THEN 1 ELSE 0 END), 0) AS mismatch_count
//				FROM %s.qa_validation_output qa
//				LEFT JOIN %s.call_order_details cod ON qa.call_order_details_id = cod.call_order_details_id
//				LEFT JOIN %s.recording_details rd ON cod.recording_name = rd.recording_name
//				LEFT JOIN %s.employee_details e ON rd.rm_id = e.rm_id
//				LEFT JOIN %s.department_details d ON e.department_id = d.department_id
//				LEFT JOIN %s.client_details cl ON rd.client_key = cl.client_key
//				LEFT JOIN %s.location_details l ON cl.location_id = l.location_id
//				LEFT JOIN %s.trading_order_details t ON qa.trading_order_details_id = t.trading_order_details_id
//				LEFT JOIN %s.equity_details eq ON t.instrument_id = eq.instrument_id
//				LEFT JOIN %s.product_details p ON eq.product_details_id = p.product_details_id
//				WHERE %s
//				""", schema, schema, schema, schema, schema, schema, schema, schema, schema, schema, whereClause);
//
//		Map<String, Object> result = jdbcTemplate.queryForMap(sql, params.toArray());
//		int matchCount = ((Number) result.get("match_count")).intValue();
//		int mismatchCount = ((Number) result.get("mismatch_count")).intValue();
//
//		int total = matchCount + mismatchCount;
//		double matchPercentage = (total > 0) ? (matchCount * 100.0 / total) : 0;
//		double mismatchPercentage = (total > 0) ? (mismatchCount * 100.0 / total) : 0;
//
//		Map<String, Double> res = new HashMap<>();
//		res.put("matchPercentage", matchPercentage);
//		res.put("mismatchPercentage", mismatchPercentage);
//		return res;
//	}
//
//	public List<Map<String, Object>> getTopAgents(LocalDateTime start, LocalDateTime end, Map<String, String> filters) {
//	    List<String> where = new ArrayList<>();
//	    where.add("(rlao.created_date BETWEEN ? AND ? OR rlao.created_date IS NULL)");
//	    List<Object> params = new ArrayList<>(Arrays.asList(start, end));
//	    params.addAll(buildFilters(filters, where, "rd", "d", "e", "p", "l"));
//	    String whereClause = String.join(" AND ", where);
//
//	    String sql = String.format("""
//	        WITH recording_scores AS (
//	            SELECT
//	                rlao.rm_id,
//	                rlao.recording_id,
//	                AVG(rlao.agent_performance_score::numeric) AS perf_score_per_recording,
//	                AVG(rlao.csat_score::numeric) AS csat_score_per_recording
//	            FROM %s.recording_lvl_ai_output rlao
//	            JOIN %s.recording_details rd
//	                ON rlao.recording_id = rd.recording_id
//	            WHERE %s
//	            GROUP BY rlao.rm_id, rlao.recording_id
//	        ),
//	        agent_scores AS (
//	            SELECT
//	                e.rm_id AS agent_id,
//	                e.first_name || ' ' || e.last_name AS agent_name,
//	                ROUND(AVG(perf_score_per_recording)) AS avg_performance_score,
//	                ROUND(AVG(csat_score_per_recording)) AS avg_csat_score
//	            FROM recording_scores rs
//	            JOIN %s.employee_details e
//	                ON rs.rm_id = e.rm_id
//	            GROUP BY e.rm_id, e.first_name, e.last_name
//	        )
//	        SELECT
//	            RANK() OVER (ORDER BY (avg_performance_score + avg_csat_score) DESC) AS rank,
//	            agent_name,
//	            avg_performance_score,
//	            avg_csat_score
//	        FROM agent_scores
//	        ORDER BY (avg_performance_score + avg_csat_score) DESC
//	        LIMIT 5
//	        """, schema, schema, whereClause, schema);
//
//	    return jdbcTemplate.query(sql, params.toArray(), (rs, rowNum) -> {
//	        Map<String, Object> map = new HashMap<>();
//	        map.put("rank", rs.getInt("rank"));
//	        map.put("agentName", rs.getString("agent_name"));
//	        map.put("avgPerformanceScore", rs.getBigDecimal("avg_performance_score"));
//	        map.put("avgCsatScore", rs.getBigDecimal("avg_csat_score"));
//	        return map;
//	    });
//	}
//
//	public List<Map<String, Object>> getCallVolume(LocalDateTime start, LocalDateTime end, String interval,
//			Map<String, String> filters) {
//		List<String> where = new ArrayList<>();
//		where.add("cod.created_date BETWEEN ? AND ?");
//		List<Object> params = new ArrayList<>(Arrays.asList(start, end));
//		params.addAll(buildFilters(filters, where, "rd", "d", "e", "p", "l"));
//		String whereClause = String.join(" AND ", where);
//
//		String sql = String.format("""
//				WITH time_series AS (
//				  SELECT generate_series(
//				    date_trunc('%s', ?::timestamp),
//				    date_trunc('%s', ?::timestamp),
//				    '1 %s'::interval
//				  ) AS time_bucket
//				),
//				call_counts AS (
//				  SELECT
//				    date_trunc('%s', cod.created_date) AS time_bucket,
//				    COUNT(DISTINCT cod.recording_name) AS call_count
//				  FROM %s.call_order_details cod
//				  LEFT JOIN %s.recording_details rd ON cod.recording_name = rd.recording_name
//				  LEFT JOIN %s.employee_details e ON rd.rm_id = e.rm_id
//				  LEFT JOIN %s.department_details d ON e.department_id = d.department_id
//				  LEFT JOIN %s.client_details cl ON rd.client_key = cl.client_key
//				  LEFT JOIN %s.location_details l ON cl.location_id = l.location_id
//				  LEFT JOIN %s.recording_trade_link rtl ON rd.recording_id = rtl.recording_id
//				  LEFT JOIN %s.trading_order_details t ON rtl.trading_order_details_id = t.trading_order_details_id
//				  LEFT JOIN %s.equity_details eq ON t.instrument_id = eq.instrument_id
//				  LEFT JOIN %s.product_details p ON eq.product_details_id = p.product_details_id
//				  WHERE %s
//				  GROUP BY date_trunc('%s', cod.created_date)
//				)
//				SELECT ts.time_bucket, COALESCE(cc.call_count, 0) AS call_count
//				FROM time_series ts
//				LEFT JOIN call_counts cc ON ts.time_bucket = cc.time_bucket
//				ORDER BY ts.time_bucket
//				""", interval, interval, interval, interval, schema, schema, schema, schema, schema, schema, schema,
//				schema, schema, schema, whereClause, interval);
//
//		List<Object> allParams = new ArrayList<>();
//		allParams.add(start);
//		allParams.add(end);
//		allParams.addAll(params);
//
//		return jdbcTemplate.query(sql, allParams.toArray(), (rs, rowNum) -> {
//			Map<String, Object> map = new HashMap<>();
//			map.put("time", rs.getTimestamp("time_bucket").toLocalDateTime().toString());
//			map.put("count", rs.getInt("call_count"));
//			return map;
//		});
//	}
//
//	private List<Object> buildFilters(Map<String, String> filters, List<String> where, String aliasCall,
//			String deptAlias, String empAlias, String prodAlias, String locAlias) {
//		List<Object> params = new ArrayList<>();
//		if (filters != null) {
//			if (filters.get("department") != null) {
//				where.add(deptAlias + ".dept_name = ?");
//				params.add(filters.get("department"));
//			}
//			if (filters.get("rm_name") != null) {
//				where.add("(COALESCE(" + empAlias + ".first_name,'') || ' ' || COALESCE(" + empAlias
//						+ ".last_name,'')) ILIKE ?");
//				params.add("%" + filters.get("rm_name") + "%");
//			}
//			if (filters.get("product") != null) {
//				where.add(prodAlias + ".product_name = ?");
//				params.add(filters.get("product"));
//			}
//			if (filters.get("region") != null) {
//				where.add(locAlias + ".state = ?");
//				params.add(filters.get("region"));
//			}
//			if (filters.get("call_type") != null) {
//				where.add("LOWER(" + aliasCall + ".call_type) = LOWER(?)");
//				params.add(filters.get("call_type"));
//			}
//		}
//		return params;
//	}
//	
////	public Map<String, Object> getCallAccuracy(Map<String, String> filters) {
////	    String sql = """
////	        WITH call_classification AS (
////	            SELECT 
////	                cod.recording_name,
////	                CASE 
////	                    WHEN BOOL_AND(qv.final_qa_status = 'match') THEN 'Accurate'
////	                    WHEN BOOL_OR(qv.final_qa_status = 'mismatch') THEN 'Flagged'
////	                    ELSE 'Unknown'
////	                END AS call_status
////	            FROM callpluto_test.call_order_details cod
////	            LEFT JOIN callpluto_test.qa_validation_output qv 
////	                ON cod.call_order_details_id = qv.call_order_details_id
////	            GROUP BY cod.recording_name
////	        ),
////	        counts AS (
////	            SELECT 
////	                COUNT(*) AS total_calls,
////	                COUNT(*) FILTER (WHERE call_status = 'Accurate') AS accurate_calls,
////	                COUNT(*) FILTER (WHERE call_status = 'Flagged') AS flagged_calls,
////	                COUNT(*) FILTER (WHERE call_status = 'Unknown') AS unknown_calls
////	            FROM call_classification
////	        )
////	        SELECT 
////	            total_calls,
////	            accurate_calls,
////	            flagged_calls,
////	            ROUND(
////	                (accurate_calls::NUMERIC / NULLIF((accurate_calls + flagged_calls), 0) * 100), 
////	                2
////	            ) AS accurate_calls_pct,
////	            ROUND(
////	                (flagged_calls::NUMERIC / NULLIF((accurate_calls + flagged_calls), 0) * 100), 
////	                2
////	            ) AS flagged_calls_pct
////	        FROM counts;
////	    """;
////
////	    return jdbcTemplate.queryForMap(sql);
////	}
////	
//	
//	
////	public Map<String, Object> getCallAccuracy(Map<String, String> filters) {
////	    // Build WHERE clause dynamically
////	    List<String> where = new ArrayList<>();
////	    where.add("1=1");
////	    List<Object> params = new ArrayList<>();
////	    params.addAll(buildFilters(filters, where, "rd", "d", "e", "p", "l"));
////	    String whereClause = String.join(" AND ", where);
////
////	    String sql = String.format("""
////	        WITH call_classification AS (
////	            SELECT 
////	                cod.recording_name,
////	                CASE 
////	                    WHEN BOOL_AND(qv.final_qa_status = 'match') THEN 'Accurate'
////	                    WHEN BOOL_OR(qv.final_qa_status = 'mismatch') THEN 'Flagged'
////	                    ELSE 'Unknown'
////	                END AS call_status
////	            FROM %s.call_order_details cod
////	            LEFT JOIN %s.qa_validation_output qv 
////	                ON cod.call_order_details_id = qv.call_order_details_id
////	            LEFT JOIN %s.recording_details rd ON cod.recording_name = rd.recording_name
////	            LEFT JOIN %s.employee_details e ON rd.rm_id = e.rm_id
////	            LEFT JOIN %s.department_details d ON e.department_id = d.department_id
////	            LEFT JOIN %s.client_details cl ON rd.client_key = cl.client_key
////	            LEFT JOIN %s.location_details l ON cl.location_id = l.location_id
////	            LEFT JOIN %s.recording_trade_link rtl ON rd.recording_id = rtl.recording_id
////	            LEFT JOIN %s.trading_order_details t ON rtl.trading_order_details_id = t.trading_order_details_id
////	            LEFT JOIN %s.equity_details eq ON t.instrument_id = eq.instrument_id
////	            LEFT JOIN %s.product_details p ON eq.product_details_id = p.product_details_id
////	            WHERE %s
////	            GROUP BY cod.recording_name
////	        ),
////	        counts AS (
////	            SELECT 
////	                COUNT(*) AS total_calls,
////	                COUNT(*) FILTER (WHERE call_status = 'Accurate') AS accurate_calls,
////	                COUNT(*) FILTER (WHERE call_status = 'Flagged') AS flagged_calls,
////	                COUNT(*) FILTER (WHERE call_status = 'Unknown') AS unknown_calls
////	            FROM call_classification
////	        )
////	        SELECT 
////	            total_calls,
////	            accurate_calls,
////	            flagged_calls,
////	            ROUND(
////	                (accurate_calls::NUMERIC / NULLIF((accurate_calls + flagged_calls), 0) * 100), 
////	                2
////	            ) AS accurate_calls_pct,
////	            ROUND(
////	                (flagged_calls::NUMERIC / NULLIF((accurate_calls + flagged_calls), 0) * 100), 
////	                2
////	            ) AS flagged_calls_pct
////	        FROM counts;
////	        """, schema, schema, schema, schema, schema, schema, schema, schema, schema, schema, schema, whereClause);
////
////	    return jdbcTemplate.queryForMap(sql, params.toArray());
////	}
////
//	public Map<String, Object> getCallAccuracy(Map<String, Object> filters) {
//	    // Build WHERE clause dynamically
//	    List<String> where = new ArrayList<>();
//	    List<Object> params = new ArrayList<>();
//
//	    // Date window: prefer injected values, else default to last 29 days
//	    LocalDateTime start = (filters != null) ? (LocalDateTime) filters.get("startDateTime") : null;
//	    LocalDateTime end = (filters != null) ? (LocalDateTime) filters.get("endDateTime") : null;
//
//	    if (start == null || end == null) {
//	        LocalDateTime now = LocalDateTime.now();
//	        start = now.minusDays(29).withHour(0).withMinute(0).withSecond(0).withNano(0);
//	        end = now;
//	    }
//
//	    where.add("cod.created_date BETWEEN ? AND ?");
//	    params.add(start);
//	    params.add(end);
//
//	    // Entity filters: department, rm_name, product, region, call_type
//	    params.addAll(buildFilters(filters, where, "rd", "d", "e", "p", "l"));
//
//	    String whereClause = String.join(" AND ", where);
//
//	    String sql = String.format("""
//	        WITH call_classification AS (
//	          SELECT
//	            cod.recording_name,
//	            CASE
//	              WHEN BOOL_AND(qv.final_qa_status = 'match') THEN 'Accurate'
//	              WHEN BOOL_OR(qv.final_qa_status = 'mismatch') THEN 'Flagged'
//	              ELSE 'Unknown'
//	            END AS call_status
//	          FROM %s.call_order_details cod
//	          LEFT JOIN %s.qa_validation_output qv ON cod.call_order_details_id = qv.call_order_details_id
//	          LEFT JOIN %s.recording_details rd ON cod.recording_name = rd.recording_name
//	          LEFT JOIN %s.employee_details e ON rd.rm_id = e.rm_id
//	          LEFT JOIN %s.department_details d ON e.department_id = d.department_id
//	          LEFT JOIN %s.client_details cl ON rd.client_key = cl.client_key
//	          LEFT JOIN %s.location_details l ON cl.location_id = l.location_id
//	          LEFT JOIN %s.recording_trade_link rtl ON rd.recording_id = rtl.recording_id
//	          LEFT JOIN %s.trading_order_details t ON rtl.trading_order_details_id = t.trading_order_details_id
//	          LEFT JOIN %s.equity_details eq ON t.instrument_id = eq.instrument_id
//	          LEFT JOIN %s.product_details p ON eq.product_details_id = p.product_details_id
//	          WHERE %s
//	          GROUP BY cod.recording_name
//	        ),
//	        counts AS (
//	          SELECT
//	            COUNT(*) AS total_calls,
//	            COUNT(*) FILTER (WHERE call_status = 'Accurate') AS accurate_calls,
//	            COUNT(*) FILTER (WHERE call_status = 'Flagged') AS flagged_calls,
//	            COUNT(*) FILTER (WHERE call_status = 'Unknown') AS unknown_calls
//	          FROM call_classification
//	        )
//	        SELECT
//	          total_calls,
//	          accurate_calls,
//	          flagged_calls,
//	          ROUND((accurate_calls::NUMERIC / NULLIF((accurate_calls + flagged_calls), 0) * 100), 2) AS accurate_calls_pct,
//	          ROUND((flagged_calls::NUMERIC / NULLIF((accurate_calls + flagged_calls), 0) * 100), 2) AS flagged_calls_pct
//	        FROM counts;
//	        """, schema, schema, schema, schema, schema, schema, schema, schema, schema, schema, schema, whereClause);
//
//	    return jdbcTemplate.queryForMap(sql, params.toArray());
//	}
//
//}



import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List; 
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class DashboardRepository {

    private final JdbcTemplate jdbcTemplate;
    private final String schema;

    public DashboardRepository(JdbcTemplate jdbcTemplate,
                               @Value("${spring.jpa.properties.hibernate.default_schema}") String schema) {
        this.jdbcTemplate = jdbcTemplate;
        this.schema = schema;
    }

    // Kept for compatibility (if used elsewhere)
    public static class Metrics {
        public int totalCalls;
        public int matchCount;
        public int mismatchCount;

        public Metrics(int totalCalls, int matchCount, int mismatchCount) {
            this.totalCalls = totalCalls;
            this.matchCount = matchCount;
            this.mismatchCount = mismatchCount;
        }
    }

    // Strongly-typed filter builder; first alias must own call_type (usually "cod")
    private List<Object> buildFilters(
        Map<String, Object> filters,
        List<String> where,
        String callAlias,  // alias of the table that has 'call_type'
        String deptAlias,
        String empAlias,
        String prodAlias,
        String locAlias
    ) {
        List<Object> params = new ArrayList<>();
        if (filters == null) return params;

        Object dept = filters.get("department");
        if (dept != null) {
            where.add(deptAlias + ".dept_name = ?");
            params.add(dept);
        }

        Object rm = filters.get("rm_name");
        if (rm != null) {
            where.add("(COALESCE(" + empAlias + ".first_name,'') || ' ' || COALESCE(" + empAlias + ".last_name,'')) ILIKE ?");
            params.add("%" + rm + "%");
        }

        Object product = filters.get("product");
        if (product != null) {
            where.add(prodAlias + ".product_name = ?");
            params.add(product);
        }

        Object region = filters.get("region");
        if (region != null) {
            where.add(locAlias + ".state = ?");
            params.add(region);
        }

        Object callType = filters.get("call_type");
        if (callType != null) {
            where.add("LOWER(" + callAlias + ".call_type) = LOWER(?)");
            params.add(callType);
        }

        return params;
    }

    // ---------------------- CSAT Score ----------------------
    public Map<String, Object> getCSATScore(LocalDateTime start,
                                            LocalDateTime end,
                                            LocalDateTime prevStart,
                                            LocalDateTime prevEnd,
                                            Map<String, Object> filters) {
        List<String> where = new ArrayList<>();
        where.add("rlao.created_date BETWEEN ? AND ?");
        List<Object> params = new ArrayList<>(Arrays.asList(start, end));

        // Join cod so call_type filter is available, and pass "cod" as callAlias
        params.addAll(buildFilters(filters, where, "cod", "d", "e", "p", "l"));
        String whereClause = String.join(" AND ", where);

        String csatSql = String.format("""
            SELECT AVG(rlao.csat_score::numeric) AS avg_score
            FROM %s.recording_lvl_ai_output rlao
            LEFT JOIN %s.recording_details rd ON rlao.recording_id = rd.recording_id
            LEFT JOIN %s.employee_details e ON rd.rm_id = e.rm_id
            LEFT JOIN %s.department_details d ON e.department_id = d.department_id
            LEFT JOIN %s.client_details cl ON rd.client_key = cl.client_key
            LEFT JOIN %s.location_details l ON cl.location_id = l.location_id
            LEFT JOIN %s.recording_trade_link rtl ON rd.recording_id = rtl.recording_id
            LEFT JOIN %s.trading_order_details t ON rtl.trading_order_details_id = t.trading_order_details_id
            LEFT JOIN %s.equity_details eq ON t.instrument_id = eq.instrument_id
            LEFT JOIN %s.product_details p ON eq.product_details_id = p.product_details_id
            LEFT JOIN %s.call_order_details cod ON rd.recording_name = cod.recording_name
            WHERE %s
            """,
            schema, schema, schema, schema, schema, schema, schema, schema, schema, schema, schema, whereClause
        );

        Double avgScore = jdbcTemplate.queryForObject(csatSql, params.toArray(), Double.class);
        if (avgScore == null) avgScore = 0.0;

        List<Object> prevParams = new ArrayList<>(params);
        prevParams.set(0, prevStart);
        prevParams.set(1, prevEnd);

        Double prevScore = jdbcTemplate.queryForObject(csatSql, prevParams.toArray(), Double.class);
        if (prevScore == null) prevScore = 0.0;

        double change = prevScore != 0 ? ((avgScore - prevScore) / prevScore) * 100.0 : 0;

        Map<String, Object> csat = new HashMap<>();
        csat.put("value", String.format("%.1f", avgScore));
        csat.put("change", Math.round(change * 10.0) / 10.0);
        return csat;
    }

    // ---------------------- Match Ratio ----------------------
    public Map<String, Object> getMatchRatio(LocalDateTime start,
                                             LocalDateTime end,
                                             Map<String, Object> filters) {
        List<String> where = new ArrayList<>();
        where.add("qa.created_date BETWEEN ? AND ?");
        List<Object> params = new ArrayList<>(Arrays.asList(start, end));

        // call_type lives on cod in this query
        params.addAll(buildFilters(filters, where, "cod", "d", "e", "p", "l"));
        String whereClause = String.join(" AND ", where);

        String sql = String.format("""
            SELECT
              COALESCE(SUM(CASE WHEN UPPER(qa.final_qa_status) = 'MATCH' THEN 1 ELSE 0 END), 0) AS match_count,
              COALESCE(SUM(CASE WHEN UPPER(qa.final_qa_status) = 'MISMATCH' THEN 1 ELSE 0 END), 0) AS mismatch_count
            FROM %s.qa_validation_output qa
            LEFT JOIN %s.call_order_details cod ON qa.call_order_details_id = cod.call_order_details_id
            LEFT JOIN %s.recording_details rd ON cod.recording_name = rd.recording_name
            LEFT JOIN %s.employee_details e ON rd.rm_id = e.rm_id
            LEFT JOIN %s.department_details d ON e.department_id = d.department_id
            LEFT JOIN %s.client_details cl ON rd.client_key = cl.client_key
            LEFT JOIN %s.location_details l ON cl.location_id = l.location_id
            LEFT JOIN %s.trading_order_details t ON qa.trading_order_details_id = t.trading_order_details_id
            LEFT JOIN %s.equity_details eq ON t.instrument_id = eq.instrument_id
            LEFT JOIN %s.product_details p ON eq.product_details_id = p.product_details_id
            WHERE %s
            """,
            schema, schema, schema, schema, schema, schema, schema, schema, schema, schema, whereClause
        );

        Map<String, Object> result = jdbcTemplate.queryForMap(sql, params.toArray());

        int matchCount = ((Number) result.getOrDefault("match_count", 0)).intValue();
        int mismatchCount = ((Number) result.getOrDefault("mismatch_count", 0)).intValue();
        int total = matchCount + mismatchCount;

        double matchPercentage = (total > 0) ? (matchCount * 100.0 / total) : 0.0;
        double mismatchPercentage = (total > 0) ? (mismatchCount * 100.0 / total) : 0.0;

        Map<String, Object> res = new HashMap<>();
        res.put("matchPercentage", matchPercentage);
        res.put("mismatchPercentage", mismatchPercentage);
        return res;
    }

    // ---------------------- Top Agents ----------------------
    public List<Map<String, Object>> getTopAgents(LocalDateTime start,
            LocalDateTime end,
            Map<String, Object> filters) {
List<String> where = new ArrayList<>();
// Include NULL created_date rows as before
where.add("(rlao.created_date BETWEEN ? AND ? OR rlao.created_date IS NULL)");
List<Object> params = new ArrayList<>(Arrays.asList(start, end));

// Ensure call_type is filterable by joining cod and passing "cod" as the first alias
params.addAll(buildFilters(filters, where, "cod", "d", "e", "p", "l"));
String whereClause = String.join(" AND ", where);

String sql = String.format("""
WITH recording_scores AS (
SELECT
rlao.rm_id,
rlao.recording_id,
AVG(rlao.agent_performance_score::numeric) AS perf_score_per_recording,
AVG(rlao.csat_score::numeric) AS csat_score_per_recording
FROM %s.recording_lvl_ai_output rlao
JOIN %s.recording_details rd ON rlao.recording_id = rd.recording_id
LEFT JOIN %s.call_order_details cod ON rd.recording_name = cod.recording_name
LEFT JOIN %s.employee_details e ON rd.rm_id = e.rm_id
LEFT JOIN %s.department_details d ON e.department_id = d.department_id
LEFT JOIN %s.client_details cl ON rd.client_key = cl.client_key
LEFT JOIN %s.location_details l ON cl.location_id = l.location_id
LEFT JOIN %s.recording_trade_link rtl ON rd.recording_id = rtl.recording_id
LEFT JOIN %s.trading_order_details t ON rtl.trading_order_details_id = t.trading_order_details_id
LEFT JOIN %s.equity_details eq ON t.instrument_id = eq.instrument_id
LEFT JOIN %s.product_details p ON eq.product_details_id = p.product_details_id
WHERE %s
GROUP BY rlao.rm_id, rlao.recording_id
),
agent_scores AS (
SELECT
e.rm_id AS agent_id,
e.first_name || ' ' || e.last_name AS agent_name,
ROUND(AVG(perf_score_per_recording)) AS avg_performance_score,
ROUND(AVG(csat_score_per_recording)) AS avg_csat_score
FROM recording_scores rs
JOIN %s.employee_details e ON rs.rm_id = e.rm_id
GROUP BY e.rm_id, e.first_name, e.last_name
)
SELECT
RANK() OVER (ORDER BY (avg_performance_score + avg_csat_score) DESC) AS rank,
agent_name,
avg_performance_score,
avg_csat_score
FROM agent_scores
ORDER BY (avg_performance_score + avg_csat_score) DESC
LIMIT 5
""",
// 11 schema args for the first CTE:
schema,  // recording_lvl_ai_output
schema,  // recording_details
schema,  // call_order_details
schema,  // employee_details
schema,  // department_details
schema,  // client_details
schema,  // location_details
schema,  // recording_trade_link
schema,  // trading_order_details
schema,  // equity_details
schema,  // product_details
// whereClause for WHERE %s
whereClause,
// final schema for agent_scores JOIN %s.employee_details
schema
);

return jdbcTemplate.query(sql, params.toArray(), (rs, rowNum) -> {
Map<String, Object> map = new HashMap<>();
map.put("rank", rs.getInt("rank"));
map.put("agentName", rs.getString("agent_name"));
map.put("avgPerformanceScore", rs.getBigDecimal("avg_performance_score"));
map.put("avgCsatScore", rs.getBigDecimal("avg_csat_score"));
return map;
});
}

    // ---------------------- Call Volume ----------------------
    public List<Map<String, Object>> getCallVolume(LocalDateTime start,
                                                   LocalDateTime end,
                                                   String interval,
                                                   Map<String, Object> filters) {
        List<String> where = new ArrayList<>();
        where.add("cod.created_date BETWEEN ? AND ?");
        List<Object> params = new ArrayList<>(Arrays.asList(start, end));

        // call_type belongs to cod in this query
        params.addAll(buildFilters(filters, where, "cod", "d", "e", "p", "l"));
        String whereClause = String.join(" AND ", where);

        String sql = String.format("""
            WITH time_series AS (
              SELECT generate_series(
                date_trunc('%s', ?::timestamp),
                date_trunc('%s', ?::timestamp),
                '1 %s'::interval
              ) AS time_bucket
            ),
            call_counts AS (
              SELECT
                date_trunc('%s', cod.created_date) AS time_bucket,
                COUNT(DISTINCT cod.recording_name) AS call_count
              FROM %s.call_order_details cod
              LEFT JOIN %s.recording_details rd ON cod.recording_name = rd.recording_name
              LEFT JOIN %s.employee_details e ON rd.rm_id = e.rm_id
              LEFT JOIN %s.department_details d ON e.department_id = d.department_id
              LEFT JOIN %s.client_details cl ON rd.client_key = cl.client_key
              LEFT JOIN %s.location_details l ON cl.location_id = l.location_id
              LEFT JOIN %s.recording_trade_link rtl ON rd.recording_id = rtl.recording_id
              LEFT JOIN %s.trading_order_details t ON rtl.trading_order_details_id = t.trading_order_details_id
              LEFT JOIN %s.equity_details eq ON t.instrument_id = eq.instrument_id
              LEFT JOIN %s.product_details p ON eq.product_details_id = p.product_details_id
              WHERE %s
              GROUP BY date_trunc('%s', cod.created_date)
            )
            SELECT ts.time_bucket, COALESCE(cc.call_count, 0) AS call_count
            FROM time_series ts
            LEFT JOIN call_counts cc ON ts.time_bucket = cc.time_bucket
            ORDER BY ts.time_bucket
            """,
            interval, interval, interval,
            interval,
            schema, schema, schema, schema, schema, schema, schema, schema, schema, schema,
            whereClause, interval
        );

        List<Object> allParams = new ArrayList<>();
        allParams.add(start);
        allParams.add(end);
        allParams.addAll(params);

        return jdbcTemplate.query(sql, allParams.toArray(), (rs, rowNum) -> {
            Map<String, Object> map = new HashMap<>();
            map.put("time", rs.getTimestamp("time_bucket").toLocalDateTime().toString());
            map.put("count", rs.getInt("call_count"));
            return map;
        });
    }

    // ---------------------- Call Accuracy (date-applied) ----------------------
//    public Map<String, Object> getCallAccuracy(Map<String, Object> filters) {
//        List<String> where = new ArrayList<>();
//        List<Object> params = new ArrayList<>();
//
//        // Prefer injected window, else default to last 29 days
//        LocalDateTime start = (filters != null) ? (LocalDateTime) filters.get("startDateTime") : null;
//        LocalDateTime end = (filters != null) ? (LocalDateTime) filters.get("endDateTime") : null;
//        if (start == null || end == null) {
//            LocalDateTime now = LocalDateTime.now();
//            start = now.minusDays(29).withHour(0).withMinute(0).withSecond(0).withNano(0);
//            end = now;
//        }
//
//        where.add("cod.created_date BETWEEN ? AND ?");
//        params.add(start);
//        params.add(end);
//
//        // call_type belongs to cod here
//        params.addAll(buildFilters(filters, where, "cod", "d", "e", "p", "l"));
//        String whereClause = String.join(" AND ", where);
//
//        String sql = String.format("""
//            WITH call_classification AS (
//              SELECT
//                cod.recording_name,
//                CASE
//                  WHEN BOOL_AND(qv.final_qa_status = 'match') THEN 'Accurate'
//                  WHEN BOOL_OR(qv.final_qa_status = 'mismatch') THEN 'Flagged'
//                  ELSE 'Unknown'
//                END AS call_status
//              FROM %s.call_order_details cod
//              LEFT JOIN %s.qa_validation_output qv ON cod.call_order_details_id = qv.call_order_details_id
//              LEFT JOIN %s.recording_details rd ON cod.recording_name = rd.recording_name
//              LEFT JOIN %s.employee_details e ON rd.rm_id = e.rm_id
//              LEFT JOIN %s.department_details d ON e.department_id = d.department_id
//              LEFT JOIN %s.client_details cl ON rd.client_key = cl.client_key
//              LEFT JOIN %s.location_details l ON cl.location_id = l.location_id
//              LEFT JOIN %s.recording_trade_link rtl ON rd.recording_id = rtl.recording_id
//              LEFT JOIN %s.trading_order_details t ON rtl.trading_order_details_id = t.trading_order_details_id
//              LEFT JOIN %s.equity_details eq ON t.instrument_id = eq.instrument_id
//              LEFT JOIN %s.product_details p ON eq.product_details_id = p.product_details_id
//              WHERE %s
//              GROUP BY cod.recording_name
//            ),
//            counts AS (
//              SELECT
//                COUNT(*) AS total_calls,
//                COUNT(*) FILTER (WHERE call_status = 'Accurate') AS accurate_calls,
//                COUNT(*) FILTER (WHERE call_status = 'Flagged') AS flagged_calls,
//                COUNT(*) FILTER (WHERE call_status = 'Unknown') AS unknown_calls
//              FROM call_classification
//            )
//            SELECT
//              total_calls,
//              accurate_calls,
//              flagged_calls,
//              ROUND((accurate_calls::NUMERIC / NULLIF((accurate_calls + flagged_calls), 0) * 100), 2) AS accurate_calls_pct,
//              ROUND((flagged_calls::NUMERIC / NULLIF((accurate_calls + flagged_calls), 0) * 100), 2) AS flagged_calls_pct
//            FROM counts;
//            """,
//            schema, schema, schema, schema, schema, schema, schema, schema, schema, schema, schema, whereClause
//        );
//
//        return jdbcTemplate.queryForMap(sql, params.toArray());
//    }
    public Map<String, Object> getCallAccuracy(Map<String, Object> filters) {
        List<String> where = new ArrayList<>();
        List<Object> params = new ArrayList<>();

        // Prefer injected window from service; else default to last 29 days
        LocalDateTime start = (filters != null) ? (LocalDateTime) filters.get("startDateTime") : null;
        LocalDateTime end = (filters != null) ? (LocalDateTime) filters.get("endDateTime") : null;
        if (start == null || end == null) {
            LocalDateTime now = LocalDateTime.now();
            start = now.minusDays(29).withHour(0).withMinute(0).withSecond(0).withNano(0);
            end = now;
        }
        where.add("cod.created_date BETWEEN ? AND ?");
        params.add(start);
        params.add(end);

        // Use cod as the alias that owns call_type
        params.addAll(buildFilters(filters, where, "cod", "d", "e", "p", "l"));
        String whereClause = String.join(" AND ", where);

        String sql = String.format("""
            WITH call_classification AS (
              SELECT
                cod.recording_name,
                CASE
                  WHEN BOOL_AND(qv.final_qa_status = 'match') THEN 'Accurate'
                  WHEN BOOL_OR(qv.final_qa_status = 'mismatch') THEN 'Flagged'
                  ELSE 'Unknown'
                END AS call_status
              FROM %s.call_order_details cod
              LEFT JOIN %s.qa_validation_output qv ON cod.call_order_details_id = qv.call_order_details_id
              LEFT JOIN %s.recording_details rd ON cod.recording_name = rd.recording_name
              LEFT JOIN %s.employee_details e ON rd.rm_id = e.rm_id
              LEFT JOIN %s.department_details d ON e.department_id = d.department_id
              LEFT JOIN %s.client_details cl ON rd.client_key = cl.client_key
              LEFT JOIN %s.location_details l ON cl.location_id = l.location_id
              LEFT JOIN %s.recording_trade_link rtl ON rd.recording_id = rtl.recording_id
              LEFT JOIN %s.trading_order_details t ON rtl.trading_order_details_id = t.trading_order_details_id
              LEFT JOIN %s.equity_details eq ON t.instrument_id = eq.instrument_id
              LEFT JOIN %s.product_details p ON eq.product_details_id = p.product_details_id
              WHERE %s
              GROUP BY cod.recording_name
            ),
            counts AS (
              SELECT
                COUNT(*) AS total_calls,
                COUNT(*) FILTER (WHERE call_status = 'Accurate') AS accurate_calls,
                COUNT(*) FILTER (WHERE call_status = 'Flagged') AS flagged_calls,
                COUNT(*) FILTER (WHERE call_status = 'Unknown') AS unknown_calls
              FROM call_classification
            )
            SELECT
              total_calls,
              accurate_calls,
              flagged_calls,
              ROUND((accurate_calls::NUMERIC / NULLIF((accurate_calls + flagged_calls), 0) * 100), 2) AS accurate_calls_pct,
              ROUND((flagged_calls::NUMERIC / NULLIF((accurate_calls + flagged_calls), 0) * 100), 2) AS flagged_calls_pct
            FROM counts;
            """, schema, schema, schema, schema, schema, schema, schema, schema, schema, schema, schema, whereClause);

        return jdbcTemplate.queryForMap(sql, params.toArray());
    }
}

