package com.redplutoanalytics.callpluto.repository;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class MissedOpportunitiesRepositoryImpl implements MissedOpportunitiesRepositoryCustom {

	private final JdbcTemplate jdbcTemplate;
	private final String schema;

	public MissedOpportunitiesRepositoryImpl(JdbcTemplate jdbcTemplate,
			@Value("${spring.jpa.properties.hibernate.default_schema}") String schema) {
		this.jdbcTemplate = jdbcTemplate;
		this.schema = schema;
	}

	@Override
	public Map<String, Object> fetchMissedByProduct(String timeFilter, Map<String, String> rawFilters) {
	   
	    Map<String, String> filters = cleanFilters(rawFilters);

	    StringBuilder sql = new StringBuilder(String.format("""
	        SELECT 
	            p.product_name,
	            COUNT(mbo.miss_buss_opp_id) AS total_missed_opportunity
	        FROM 
	            %s.miss_business_opportunity mbo
	        JOIN 
	            %s.product_details p 
	            ON mbo.product_name = p.product_name
	        WHERE 
	            LOWER(mbo.miss_buss_opp_status) IN ('y','yes')
	    """, schema, schema));

	   
	    List<Object> params = new ArrayList<>();

	   
	    applyDateFilter(sql, params, timeFilter, filters);
	    appendFilters(sql, params, filters);

	    
	    sql.append(" GROUP BY p.product_name ORDER BY total_missed_opportunity DESC ");

	   
	    List<String> labels = new ArrayList<>();
	    List<Integer> data = new ArrayList<>();

	  
	    jdbcTemplate.query(sql.toString(), params.toArray(), rs -> {
	        labels.add(rs.getString("product_name"));
	        data.add(rs.getInt("total_missed_opportunity"));
	    });

	    
	    Map<String, Object> dataset = new HashMap<>();
	    dataset.put("label", "Missed Opportunities by Product");
	    dataset.put("data", data);

	   
	    return Map.of("labels", labels, "datasets", List.of(dataset));
	}

	@Override
	public Map<String, Object> fetchMissedOpportunityStats(String timeFilter, Map<String, String> rawFilters) {
	    Map<String, String> filters = cleanFilters(rawFilters);

	    StringBuilder sql = new StringBuilder(String.format("""
	        SELECT
	            COUNT(DISTINCT mbo.miss_buss_opp_id) AS total_missed_opportunities
	        FROM %s.miss_business_opportunity mbo
	        LEFT JOIN %s.recording_details rd
	            ON mbo.recording_id = rd.recording_id
	        LEFT JOIN %s.employee_details e
	            ON rd.rm_id = e.rm_id
	        LEFT JOIN %s.client_details cl
	            ON rd.client_key = cl.client_key
	        LEFT JOIN %s.location_details l
	            ON cl.location_id = l.location_id
	        LEFT JOIN %s.recording_trade_link rtl
	            ON rd.recording_id = rtl.recording_id
	        LEFT JOIN %s.trading_order_details t
	            ON rtl.trading_order_details_id = t.trading_order_details_id
	        LEFT JOIN %s.product_details p
	            ON t.product_details_id = p.product_details_id
	        WHERE LOWER(mbo.miss_buss_opp_status) = 'y'
	    """, schema, schema, schema, schema, schema, schema, schema, schema));

	    List<Object> params = new ArrayList<>();

	    applyDateFilter(sql, params, timeFilter, filters);

	   
	    appendFilters(sql, params, filters);

	   
	    Integer totalMissed = jdbcTemplate.queryForObject(sql.toString(), params.toArray(), Integer.class);

	   
	    return Map.of("totalMissed", Map.of("value", totalMissed != null ? totalMissed : 0, "change", 0));
	}

	@Override
	public List<Map<String, Object>> fetchOpportunityTypes(String timeFilter, Map<String, String> rawFilters) {
	    Map<String, String> filters = cleanFilters(rawFilters);

	    StringBuilder sql = new StringBuilder(String.format("""
	            SELECT mbo.miss_buss_opp_category AS opportunity_type, COUNT(mbo.miss_buss_opp_id) AS count
	            FROM %s.miss_business_opportunity mbo
	            LEFT JOIN %s.recording_details r ON mbo.recording_id = r.recording_id
	            LEFT JOIN %s.employee_details e ON r.rm_id = e.rm_id
	            WHERE 1=1
	              AND mbo.miss_buss_opp_category IS NOT NULL
	              AND LOWER(mbo.miss_buss_opp_category) NOT IN ('na', 'n/a', 'none', '')
	            """, schema, schema, schema));

	    List<Object> params = new ArrayList<>();
	    applyDateFilter(sql, params, timeFilter, filters);
	    appendFilters(sql, params, filters);

	    sql.append(" GROUP BY mbo.miss_buss_opp_category ORDER BY count DESC ");

	    return jdbcTemplate.query(sql.toString(), params.toArray(),
	            (rs, rowNum) -> Map.of("type", rs.getString("opportunity_type"), "count", rs.getInt("count")));
	}

	@Override
	public Map<String, Object> fetchMissedByAgent(String timeFilter, Map<String, String> rawFilters) {
		Map<String, String> filters = cleanFilters(rawFilters);

		StringBuilder sql = new StringBuilder(String.format("""
				SELECT COALESCE(CONCAT(e.first_name, ' ', e.last_name), 'Unknown') AS agent_name,
				       COUNT(mbo.miss_buss_opp_id) AS count
				FROM %s.miss_business_opportunity mbo
				LEFT JOIN %s.recording_details r ON mbo.recording_id = r.recording_id
				LEFT JOIN %s.employee_details e ON r.rm_id = e.rm_id
				WHERE 1=1
				""", schema, schema, schema));

		List<Object> params = new ArrayList<>();
		applyDateFilter(sql, params, timeFilter, filters);
		appendFilters(sql, params, filters);

		sql.append(" GROUP BY agent_name ORDER BY count DESC LIMIT 5 ");

		List<String> labels = new ArrayList<>();
		List<Integer> data = new ArrayList<>();
		jdbcTemplate.query(sql.toString(), params.toArray(), rs -> {
			labels.add(rs.getString("agent_name"));
			data.add(rs.getInt("count"));
		});

		Map<String, Object> dataset = new HashMap<>();
		dataset.put("label", "Missed Opportunities");
		dataset.put("data", data);
		return Map.of("labels", labels, "datasets", List.of(dataset));
	}

	@Override
	public Map<String, Object> fetchMissedOpportunityTrend(String timeFilter, Map<String, String> rawFilters) {
	    Map<String, String> filters = cleanFilters(rawFilters);

	    StringBuilder sql = new StringBuilder(String.format("""
	        SELECT TO_CHAR(mbo.created_date, 'YYYY-MM-DD') AS day,
	               COUNT(DISTINCT mbo.recording_id) AS count
	        FROM %s.miss_business_opportunity mbo
	        LEFT JOIN %s.recording_trade_link rtl ON mbo.recording_id = rtl.recording_id
	        LEFT JOIN %s.trading_order_details t ON rtl.trading_order_details_id = t.trading_order_details_id
	        LEFT JOIN %s.recording_details rd ON rtl.recording_id = rd.recording_id
	        LEFT JOIN %s.employee_details e ON rd.rm_id = e.rm_id
	        LEFT JOIN %s.client_details cl ON rd.client_key = cl.client_key
	        LEFT JOIN %s.location_details l ON cl.location_id = l.location_id
	        LEFT JOIN %s.equity_details eq ON t.instrument_id = eq.instrument_id
	        LEFT JOIN %s.product_details p ON eq.product_details_id = p.product_details_id
	        WHERE LOWER(mbo.miss_buss_opp_status) IN ('y', 'yes')
	        """, schema, schema, schema, schema, schema, schema, schema, "callpluto_dev", schema));

	    List<Object> params = new ArrayList<>();
	    applyDateFilter(sql, params, timeFilter, filters);
	    appendFilters(sql, params, filters);

	    sql.append(" GROUP BY TO_CHAR(mbo.created_date, 'YYYY-MM-DD') ORDER BY day ");

	    List<String> labels = new ArrayList<>();
	    List<Integer> data = new ArrayList<>();

	    jdbcTemplate.query(sql.toString(), params.toArray(), rs -> {
	        labels.add(rs.getString("day"));
	        data.add(rs.getInt("count"));
	    });

	    Map<String, Object> dataset = new HashMap<>();
	    dataset.put("label", "Missed Opportunities");
	    dataset.put("data", data);

	    return Map.of("labels", labels, "datasets", List.of(dataset));
	}

	@Override
	public List<Map<String, Object>> fetchTopAgentsByMissedRevenueAndCommission(
	        String timeFilter, Map<String, String> rawFilters, String sortBy) {

	    Map<String, String> filters = cleanFilters(rawFilters);

	    String orderBy = "total_revenue_loss DESC, total_commission_loss DESC";
	    if ("commission".equalsIgnoreCase(sortBy)) {
	        orderBy = "total_commission_loss DESC, total_revenue_loss DESC";
	    }

	    StringBuilder sql = new StringBuilder(String.format("""
	            SELECT
	                e.rm_id,
	                COALESCE(e.first_name, '') || ' ' || COALESCE(e.last_name, '') AS agent_name,
	                COUNT(DISTINCT mbo.miss_buss_opp_id) AS total_missed_opportunity,
	                SUM(COALESCE(p.average_revenue_per_transaction, 0)) AS total_revenue_loss,
	                SUM(COALESCE(p.average_commission, 0)) AS total_commission_loss
	            FROM %s.miss_business_opportunity mbo
	            INNER JOIN %s.recording_details rd ON mbo.recording_id = rd.recording_id
	            INNER JOIN %s.employee_details e ON rd.rm_id = e.rm_id
	            LEFT JOIN %s.product_details p 
	                ON TRIM(LOWER(mbo.product_name)) = TRIM(LOWER(p.product_name))
	            WHERE LOWER(mbo.miss_buss_opp_status) = 'y'
	            """, schema, schema, schema, schema));

	    List<Object> params = new ArrayList<>();

	   
	    applyDateFilter(sql, params, timeFilter, filters);
	    appendFilters(sql, params, filters);

	   
	    sql.append(" GROUP BY e.rm_id, e.first_name, e.last_name ORDER BY %s LIMIT 5 ".formatted(orderBy));

	   
	    List<Map<String, Object>> results = jdbcTemplate.query(sql.toString(), params.toArray(), (rs, rowNum) -> {
	        Map<String, Object> map = new HashMap<>();
	        map.put("rm_id", rs.getString("rm_id"));
	        map.put("agent_name", rs.getString("agent_name"));
	        map.put("total_missed_opportunity", rs.getInt("total_missed_opportunity"));
	        map.put("total_revenue_loss",
	                rs.getBigDecimal("total_revenue_loss") != null ? rs.getBigDecimal("total_revenue_loss")
	                        : BigDecimal.ZERO);
	        map.put("total_commission_loss",
	                rs.getBigDecimal("total_commission_loss") != null ? rs.getBigDecimal("total_commission_loss")
	                        : BigDecimal.ZERO);
	        return map;
	    });

	    
	    int rank = 0;
	    BigDecimal previousRevenue = null;
	    for (Map<String, Object> agent : results) {
	        BigDecimal currentRevenue = (BigDecimal) agent.get("total_revenue_loss");
	        if (previousRevenue == null || currentRevenue.compareTo(previousRevenue) != 0) {
	            rank++;
	            previousRevenue = currentRevenue;
	        }
	        agent.put("rank", rank);
	    }

	    return results;
	}


	@Override
	public Map<String, Object> fetchProductCommissionRevenueRatio(String timeFilter, Map<String, String> rawFilters) {
	    Map<String, String> filters = cleanFilters(rawFilters);

	    StringBuilder sql = new StringBuilder(String.format("""
	            SELECT
	                COUNT(DISTINCT mbo.miss_buss_opp_id) AS ai_predicted_total_missed_opportunity,
	                COALESCE(
	                    ROUND(
	                        SUM(p.average_revenue_per_transaction)::NUMERIC /
	                        NULLIF(COUNT(DISTINCT mbo.miss_buss_opp_id), 0)
	                    )::BIGINT,
	                    0
	                ) AS ai_predicted_avg_revenue,
	                COALESCE(
	                    ROUND(
	                        SUM(p.average_commission)::NUMERIC /
	                        NULLIF(COUNT(DISTINCT mbo.miss_buss_opp_id), 0)
	                    )::BIGINT,
	                    0
	                ) AS ai_predicted_avg_commission
	            FROM %s.miss_business_opportunity mbo
	            LEFT JOIN %s.product_details p
	                ON TRIM(LOWER(mbo.product_name)) = TRIM(LOWER(p.product_name))
	            WHERE LOWER(mbo.miss_buss_opp_status) = 'y'
	            """, schema, schema));

	    List<Object> params = new ArrayList<>();

	    
	    applyDateFilter(sql, params, timeFilter, filters);

	    appendFilters(sql, params, filters);

	    return jdbcTemplate.queryForObject(sql.toString(), params.toArray(),
	            (rs, rowNum) -> Map.of(
	                    "ai_predicted_total_missed_opportunity", rs.getLong("ai_predicted_total_missed_opportunity"),
	                    "ai_predicted_avg_revenue", rs.getLong("ai_predicted_avg_revenue"),
	                    "ai_predicted_avg_commission", rs.getLong("ai_predicted_avg_commission")
	            ));
	}


	private void applyDateFilter(StringBuilder sql, List<Object> params, String timeFilter,
			Map<String, String> filters) {
		LocalDateTime start;
		LocalDateTime end;

		if (filters != null && filters.get("startDate") != null && !filters.get("startDate").isBlank()
				&& filters.get("endDate") != null && !filters.get("endDate").isBlank()) {
			start = LocalDate.parse(filters.get("startDate")).atStartOfDay();
			end = LocalDate.parse(filters.get("endDate")).atTime(23, 59, 59);
		} else {
			LocalDateTime now = LocalDateTime.now();
			String tf = timeFilter == null ? "currentmonth" : timeFilter.toLowerCase();

			switch (tf) {
			case "today" -> {
				start = now.with(java.time.LocalTime.MIN);
				end = now;
			}
			case "yesterday" -> {
				LocalDateTime y = now.minusDays(1);
				start = y.with(java.time.LocalTime.MIN);
				end = y.with(java.time.LocalTime.MAX);
			}
			case "week" -> {
				start = now.minusDays(6).with(java.time.LocalTime.MIN);
				end = now;
			}
			case "currentweek" -> {
				LocalDate today = LocalDate.now();
				start = today.with(java.time.DayOfWeek.MONDAY).atStartOfDay();
				end = today.with(java.time.DayOfWeek.SUNDAY).atTime(23, 59, 59);
			}
			case "month" -> {
				start = now.minusDays(29).with(java.time.LocalTime.MIN);
				end = now;
			}
			default -> {
				LocalDate first = LocalDate.now().withDayOfMonth(1);
				LocalDate last = first.plusMonths(1).minusDays(1);
				start = first.atStartOfDay();
				end = last.atTime(23, 59, 59);
			}
			}
		}

		sql.append(" AND mbo.created_date >= ? AND mbo.created_date <= ? ");
		params.add(Timestamp.valueOf(start));
		params.add(Timestamp.valueOf(end));
	}

	private void appendFilters(StringBuilder sql, List<Object> params, Map<String, String> filters) {
		if (filters.containsKey("rm_name")) {
			sql.append(" AND CONCAT(e.first_name, ' ', e.last_name) ILIKE ? ");
			params.add('%' + filters.get("rm_name") + '%');
		}
		if (filters.containsKey("region")) {
			sql.append(" AND e.city = ? ");
			params.add(filters.get("region"));
		}
		if (filters.containsKey("department")) {
			sql.append(" AND e.department_id = ? ");
			params.add(filters.get("department"));
		}
		if (filters.containsKey("product")) {
			sql.append(" AND mbo.product_name = ? ");
			params.add(filters.get("product"));
		}
		if (filters.containsKey("callType")) {
			sql.append(" AND LOWER(r.call_type) = LOWER(?) ");
			params.add(filters.get("callType"));
		}
	}

	private Map<String, String> cleanFilters(Map<String, String> rawFilters) {
		Map<String, String> cleaned = new HashMap<>();
		if (rawFilters != null) {
			rawFilters.forEach((k, v) -> {
				if (v != null && !v.trim().isEmpty()) {
					cleaned.put(k, v.trim());
				}
			});
		}
		return cleaned;
	}
}
