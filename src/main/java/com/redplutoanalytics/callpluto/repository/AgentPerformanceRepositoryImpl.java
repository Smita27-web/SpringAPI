//package com.redplutoanalytics.callpluto.repository;
//
//import java.time.LocalDate;
//import java.time.LocalDateTime;
//import java.util.ArrayList;
//import java.util.Arrays;
//import java.util.HashMap;
//import java.util.LinkedHashMap;
//import java.util.List;
//import java.util.Map;
//import java.util.stream.Collectors;
//
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.jdbc.core.JdbcTemplate;
//import org.springframework.jdbc.core.RowMapper;
//import org.springframework.stereotype.Repository;
//
//@Repository
//public class AgentPerformanceRepositoryImpl implements AgentPerformanceRepositoryCustom {
//
//	private final JdbcTemplate jdbcTemplate;
//	private final String schema;
//
//	public AgentPerformanceRepositoryImpl(JdbcTemplate jdbcTemplate,
//			@Value("${spring.jpa.properties.hibernate.default_schema}") String schema) {
//		this.jdbcTemplate = jdbcTemplate;
//		this.schema = schema;
//	}
//
//	private String table(String tableName) {
//		return schema + "." + tableName;
//	}
//
//	@Override
//	public Map<String, Object> AgentMetrics(String timeFilter, Map<String, String> filters) {
//		try {
//
//			StringBuilder sql = new StringBuilder("""
//					WITH recording_data AS (
//					    SELECT *
//					    FROM %s
//					    ORDER BY recording_id, created_date DESC
//					),
//					agent_stats AS (
//					    SELECT
//					        e.rm_id AS employee_id,
//					        e.first_name || ' ' || e.last_name AS employee_name,
//					        COALESCE(c.agent_performance_score, 0) AS score,
//					        COUNT(r.recording_id) AS total_calls
//					    FROM %s e
//					    LEFT JOIN %s c ON e.rm_id = c.rm_id
//					    LEFT JOIN recording_data r ON c.recording_id = r.recording_id
//					    LEFT JOIN %s d ON e.department_id = d.department_id
//					    LEFT JOIN %s cl ON r.client_key = cl.client_key
//					    LEFT JOIN %s l ON cl.location_id = l.location_id
//					    LEFT JOIN %s t ON r.client_key = t.client_key
//					    LEFT JOIN %s eq ON t.instrument_id = eq.instrument_id
//					    LEFT JOIN %s p ON eq.product_details_id = p.product_details_id
//					    WHERE 1=1
//					""".formatted(table("recording_details"), table("employee_details"),
//					table("recording_lvl_ai_output"), table("department_details"), table("client_details"),
//					table("location_details"), table("trading_order_details"), table("equity_details"),
//					table("product_details")));
//
//			List<Object> params = new ArrayList<>();
//			applyDateFilter(sql, params, timeFilter, filters);
//			appendFilters(sql, params, filters);
//
//			sql.append("""
//					GROUP BY e.rm_id, e.first_name, e.last_name, c.agent_performance_score
//					)
//					SELECT employee_name, ROUND(AVG(score)::numeric, 2) AS avg_score
//					FROM agent_stats
//					GROUP BY employee_name
//					ORDER BY avg_score DESC
//					""");
//
//			List<Map<String, Object>> results = jdbcTemplate.query(sql.toString(), params.toArray(), (rs, rowNum) -> {
//				Map<String, Object> map = new HashMap<>();
//				map.put("employeeName", rs.getString("employee_name"));
//				map.put("avgScore", rs.getDouble("avg_score"));
//				return map;
//			});
//
//			return Map.of("agentMetrics", results);
//		} catch (Exception e) {
//			e.printStackTrace();
//			return Map.of("agentMetrics", List.of());
//		}
//	}
//
//	@Override
//	public Map<String, Object> fetchAgentMetrics(String timeFilter, Map<String, String> filters) {
//		try {
//			StringBuilder sql = new StringBuilder("""
//					SELECT total_calls, avg_satisfaction, avg_csat
//					FROM (
//					    SELECT
//					        COUNT(r.recording_name) AS total_calls,
//					        ROUND(AVG(c.agent_performance_score)::numeric, 2) AS avg_satisfaction,
//					        ROUND(AVG(c.csat_score)::numeric, 2) AS avg_csat
//					    FROM %s c
//					    LEFT JOIN %s r ON c.client_key = r.client_key AND c.rm_id = r.rm_id
//					    LEFT JOIN %s e ON c.rm_id = e.rm_id
//					    LEFT JOIN %s d ON e.department_id = d.department_id
//					    LEFT JOIN %s cl ON r.client_key = cl.client_key
//					    LEFT JOIN %s l ON cl.location_id = l.location_id
//					    LEFT JOIN %s t ON r.client_key = t.client_key
//					    LEFT JOIN %s eq ON t.instrument_id = eq.instrument_id
//					    LEFT JOIN %s p ON eq.product_details_id = p.product_details_id
//					    WHERE 1=1
//					""".formatted(table("recording_lvl_ai_output"), table("recording_details"),
//					table("employee_details"), table("department_details"), table("client_details"),
//					table("location_details"), table("trading_order_details"), table("equity_details"),
//					table("product_details")));
//
//			List<Object> params = new ArrayList<>();
//			applyDateFilter(sql, params, timeFilter, filters);
//			appendFilters(sql, params, filters);
//
//			sql.append(") sub WHERE total_calls > 0");
//
//			List<Map<String, Object>> results = jdbcTemplate.query(sql.toString(), params.toArray(),
//					agentMetricsMapper());
//			return results.isEmpty() ? Map.of() : results.get(0);
//
//		} catch (Exception e) {
//			e.printStackTrace();
//			return Map.of();
//		}
//	}
//
//	@Override
//	public List<Map<String, Object>> getAgentPositiveNegativeWords(String timeFilter, Map<String, String> filters) {
//
//		StringBuilder sql = new StringBuilder(
//				"""
//						    SELECT
//						        e.first_name || ' ' || e.last_name AS agent_name,
//						        COALESCE(SUM(cardinality(string_to_array(regexp_replace(r.positive_word_by_agent, '[,]+', ',', 'g'), ','))), 0) AS positive_word_count,
//						        COALESCE(SUM(cardinality(string_to_array(regexp_replace(r.negative_word_by_agent, '[,]+', ',', 'g'), ','))), 0) AS negative_word_count
//						    FROM %s r
//						    JOIN %s e ON r.rm_id = e.rm_id
//						    LEFT JOIN %s d ON e.department_id = d.department_id
//						    LEFT JOIN %s cl ON r.client_key = cl.client_key
//						    LEFT JOIN %s l ON cl.location_id = l.location_id
//						    LEFT JOIN %s rtl ON r.recording_id = rtl.recording_id
//						    LEFT JOIN %s tod ON rtl.trading_order_details_id = tod.trading_order_details_id
//						    LEFT JOIN %s eq ON tod.instrument_id = eq.instrument_id
//						    LEFT JOIN %s pd ON eq.product_details_id = pd.product_details_id
//						    WHERE 1=1
//						"""
//						.formatted(table("recording_lvl_ai_output"), table("employee_details"),
//								table("department_details"), table("client_details"), table("location_details"),
//								table("recording_trade_link"), table("trading_order_details"), table("equity_details"),
//								table("product_details")));
//
//		List<Object> params = new ArrayList<>();
//
//		// Apply optional filters (time range, department, client, etc.)
//		applyDateFilter(sql, params, timeFilter, filters);
//		appendFilters(sql, params, filters);
//
//		sql.append(" GROUP BY e.first_name, e.last_name ORDER BY agent_name");
//
//		return jdbcTemplate.query(sql.toString(), params.toArray(), (rs, rowNum) -> {
//			Map<String, Object> map = new HashMap<>();
//			map.put("agentName", rs.getString("agent_name"));
//			map.put("positiveWordCount", rs.getInt("positive_word_count"));
//			map.put("negativeWordCount", rs.getInt("negative_word_count"));
//			return map;
//		});
//	}
//
//	@Override
//	public List<String> getRmNames() {
//		return jdbcTemplate.query("SELECT first_name || ' ' || last_name AS full_name FROM " + table("employee_details")
//				+ " ORDER BY full_name", (rs, rowNum) -> rs.getString("full_name"));
//	}
//
//	private void appendFilters(StringBuilder sql, List<Object> params, Map<String, String> filters) {
//		if (filters == null)
//			return;
//
//		if (filters.containsKey("department") && !"all".equalsIgnoreCase(filters.get("department"))) {
//			sql.append(" AND d.dept_name = ?");
//			params.add(filters.get("department"));
//		}
//		if (filters.containsKey("rm_name") && !"all".equalsIgnoreCase(filters.get("rm_name"))) {
//			sql.append(" AND CONCAT(e.first_name, ' ', e.last_name) ILIKE ?");
//			params.add('%' + filters.get("rm_name") + '%');
//		}
//		if (filters.containsKey("region") && !"all".equalsIgnoreCase(filters.get("region"))) {
//			sql.append(" AND l.state = ?");
//			params.add(filters.get("region"));
//		}
//		if (filters.containsKey("product") && !"all".equalsIgnoreCase(filters.get("product"))) {
//			sql.append(" AND p.product_name = ?");
//			params.add(filters.get("product"));
//		}
//		if (filters.containsKey("callType") && !"all".equalsIgnoreCase(filters.get("callType"))) {
//			sql.append(" AND LOWER(r.call_type) = LOWER(?)");
//			params.add(filters.get("callType"));
//		}
//	}
//
//	private RowMapper<Map<String, Object>> agentMetricsMapper() {
//		return (rs, rowNum) -> {
//			Map<String, Object> map = new LinkedHashMap<>();
//			map.put("totalCallsReviewed", rs.getInt("total_calls"));
//			map.put("avgSatisfactionScore", rs.getDouble("avg_satisfaction"));
//			map.put("avgCSATScore", rs.getDouble("avg_csat"));
//			return map;
//		};
//	}
//
//	private List<String> splitWords(String input) {
//		if (input == null || input.isBlank()) {
//			return List.of();
//		}
//		return Arrays.stream(input.split(",")).map(String::trim).filter(s -> !s.isEmpty()).distinct()
//				.collect(Collectors.toList());
//	}
//
//	private void applyDateFilter(StringBuilder sql, List<Object> params, String timeFilter,
//			Map<String, String> filters) {
//		LocalDateTime start;
//		LocalDateTime end;
//
//		if (filters != null && filters.get("startDate") != null && !filters.get("startDate").isBlank()
//				&& filters.get("endDate") != null && !filters.get("endDate").isBlank()) {
//			start = LocalDate.parse(filters.get("startDate")).atStartOfDay();
//			end = LocalDate.parse(filters.get("endDate")).atTime(23, 59, 59);
//		} else {
//			LocalDateTime now = LocalDateTime.now();
//			String tf = timeFilter == null ? "currentmonth" : timeFilter.toLowerCase();
//
//			switch (tf) {
//			case "today" -> {
//				start = now.with(java.time.LocalTime.MIN);
//				end = now;
//			}
//			case "yesterday" -> {
//				LocalDateTime y = now.minusDays(1);
//				start = y.with(java.time.LocalTime.MIN);
//				end = y.with(java.time.LocalTime.MAX);
//			}
//			case "week" -> {
//				start = now.minusDays(6).with(java.time.LocalTime.MIN);
//				end = now;
//			}
//			case "currentweek" -> {
//				LocalDate today = LocalDate.now();
//				start = today.with(java.time.DayOfWeek.MONDAY).atStartOfDay();
//				end = today.with(java.time.DayOfWeek.SUNDAY).atTime(23, 59, 59);
//			}
//			case "month" -> {
//				start = now.minusDays(29).with(java.time.LocalTime.MIN);
//				end = now;
//			}
//			default -> {
//				LocalDate first = LocalDate.now().withDayOfMonth(1);
//				LocalDate last = first.plusMonths(1).minusDays(1);
//				start = first.atStartOfDay();
//				end = last.atTime(23, 59, 59);
//			}
//			}
//		}
//		sql.append(" AND r.created_date >= ? AND r.created_date <= ? ");
//		params.add(java.sql.Timestamp.valueOf(start));
//		params.add(java.sql.Timestamp.valueOf(end));
//	}
//
//	@Override
//	public List<Map<String, Object>> getBottomAgentsByCSAT(String timeFilter, Map<String, String> filters, int limit) {
//		try {
//			StringBuilder sql = new StringBuilder(
//					"""
//							    WITH params AS (
//							      SELECT
//							        DATE '2025-10-31' AS start_date,
//							        DATE '2025-10-31' AS end_date
//							    ),
//
//							    period_length AS (
//							      SELECT (end_date - start_date + 1) AS days FROM params
//							    ),
//
//							    processed_recordings AS (
//							      SELECT DISTINCT
//							        rd.recording_id,
//							        rd.recording_name,
//							        rd.rm_id,
//							        co.created_date AS processed_created_date
//							      FROM %s co
//							      JOIN %s rd
//							        ON co.recording_name = rd.recording_name
//							    ),
//
//							    trades_per_recording AS (
//							      SELECT
//							        rtl.recording_id,
//							        COUNT(DISTINCT rtl.trading_order_details_id) AS trades_in_recording
//							      FROM %s rtl
//							      WHERE rtl.recording_id IS NOT NULL
//							      GROUP BY rtl.recording_id
//							    ),
//
//							    daily_scores AS (
//							      SELECT
//							        pr.rm_id,
//							        DATE_TRUNC('day', pr.processed_created_date) AS record_date,
//							        COUNT(DISTINCT pr.recording_id) AS total_calls,
//							        ROUND(AVG(l.agent_performance_score)::numeric, 2) AS avg_score
//							      FROM processed_recordings pr
//							      JOIN %s l
//							        ON pr.recording_id = l.recording_id
//							      GROUP BY pr.rm_id, DATE_TRUNC('day', pr.processed_created_date)
//							    ),
//
//							    daily_trades AS (
//							      SELECT
//							        pr.rm_id,
//							        DATE_TRUNC('day', pr.processed_created_date) AS record_date,
//							        COALESCE(SUM(tpr.trades_in_recording), 0) AS total_trades
//							      FROM processed_recordings pr
//							      LEFT JOIN trades_per_recording tpr
//							        ON pr.recording_id = tpr.recording_id
//							      GROUP BY pr.rm_id, DATE_TRUNC('day', pr.processed_created_date)
//							    ),
//
//							    combined AS (
//							      SELECT
//							        ds.rm_id,
//							        ds.record_date,
//							        ds.total_calls,
//							        COALESCE(dt.total_trades, 0) AS total_trades,
//							        ds.avg_score
//							      FROM daily_scores ds
//							      LEFT JOIN daily_trades dt
//							        ON ds.rm_id = dt.rm_id
//							       AND ds.record_date = dt.record_date
//							    ),
//
//							    aggregated AS (
//							      SELECT
//							        c.rm_id,
//							        'current' AS period_type,
//							        SUM(total_calls) AS total_calls,
//							        SUM(total_trades) AS total_trades,
//							        ROUND(AVG(avg_score)::numeric, 2) AS avg_score
//							      FROM combined c, params
//							      WHERE c.record_date BETWEEN params.start_date AND params.end_date
//							      GROUP BY c.rm_id
//
//							      UNION ALL
//
//							      SELECT
//							        c.rm_id,
//							        'previous' AS period_type,
//							        SUM(total_calls) AS total_calls,
//							        SUM(total_trades) AS total_trades,
//							        ROUND(AVG(avg_score)::numeric, 2) AS avg_score
//							      FROM combined c, params, period_length pl
//							      WHERE c.record_date BETWEEN (params.start_date - pl.days) AND (params.start_date - INTERVAL '1 day')
//							      GROUP BY c.rm_id
//							    ),
//
//							    percent_change_calc AS (
//							      SELECT
//							        cur.rm_id,
//							        cur.total_calls,
//							        cur.total_trades,
//							        cur.avg_score AS current_score,
//							        prev.avg_score AS previous_score,
//							        ROUND(
//							          CASE
//							            WHEN prev.avg_score IS NOT NULL AND prev.avg_score <> 0
//							            THEN ((cur.avg_score - prev.avg_score) / prev.avg_score) * 100
//							            ELSE NULL
//							          END, 2
//							        ) AS percent_change
//							      FROM aggregated cur
//							      LEFT JOIN aggregated prev
//							        ON cur.rm_id = prev.rm_id
//							       AND prev.period_type = 'previous'
//							      WHERE cur.period_type = 'current'
//							    ),
//
//							    team_avg AS (
//							      SELECT ROUND(AVG(agent_performance_score)::numeric, 2) AS avg_score
//							      FROM %s
//							    )
//
//							    SELECT
//							      'Bottom Performing Agent' AS category,
//							      e.first_name || ' ' || e.last_name AS agent_name,
//							      pcc.total_calls,
//							      pcc.total_trades,
//							      pcc.current_score AS csat_score,
//							      pcc.percent_change,
//							      ta.avg_score AS team_avg,
//							      TO_CHAR(params.end_date, 'YYYY-MM-DD') AS record_date
//							    FROM percent_change_calc pcc
//							    LEFT JOIN %s e
//							      ON pcc.rm_id = e.rm_id
//							    CROSS JOIN team_avg ta
//							    CROSS JOIN params
//							    ORDER BY pcc.current_score ASC
//							    LIMIT ?
//							"""
//							.formatted(table("call_order_details"), table("recording_details"),
//									table("recording_trade_link"), table("recording_lvl_ai_output"),
//									table("recording_lvl_ai_output"), table("employee_details")));
//
//			List<Object> params = new ArrayList<>();
//			appendFilters(sql, params, filters);
//			params.add(limit);
//
//			return jdbcTemplate.query(sql.toString(), params.toArray(), (rs, rowNum) -> {
//				Map<String, Object> map = new LinkedHashMap<>();
//				map.put("category", rs.getString("category"));
//				map.put("agentName", rs.getString("agent_name"));
//				map.put("totalCalls", rs.getInt("total_calls"));
//				map.put("totalTrades", rs.getInt("total_trades"));
//				map.put("csatScore", rs.getBigDecimal("csat_score"));
//				map.put("percentChange", rs.getBigDecimal("percent_change"));
//				map.put("teamAvg", rs.getBigDecimal("team_avg"));
//
//				return map;
//			});
//
//		} catch (Exception e) {
//			e.printStackTrace();
//			return List.of();
//		}
//	}
//
//	@Override
//	public List<Map<String, Object>> getTopAgentsByCSAT(String timeFilter, Map<String, String> filters, int limit) {
//		try {
//			StringBuilder sql = new StringBuilder(
//					"""
//							    WITH period_length AS (
//							      SELECT (0 + 1) AS days
//							    ),
//
//							    processed_recordings AS (
//							      SELECT DISTINCT
//							        recording_details.recording_id,
//							        recording_details.recording_name,
//							        recording_details.rm_id,
//							        call_order_details.created_date AS processed_created_date
//							      FROM %s call_order_details
//							      JOIN %s recording_details
//							        ON call_order_details.recording_name = recording_details.recording_name
//							    ),
//
//							    trades_per_recording AS (
//							      SELECT
//							        recording_trade_link.recording_id,
//							        COUNT(DISTINCT recording_trade_link.trading_order_details_id) AS trades_in_recording
//							      FROM %s recording_trade_link
//							      WHERE recording_trade_link.recording_id IS NOT NULL
//							      GROUP BY recording_trade_link.recording_id
//							    ),
//
//							    daily_scores AS (
//							      SELECT
//							        processed_recordings.rm_id,
//							        DATE_TRUNC('day', processed_recordings.processed_created_date) AS record_date,
//							        COUNT(DISTINCT processed_recordings.recording_id) AS total_calls,
//							        ROUND(AVG(recording_lvl_ai_output.agent_performance_score)::numeric, 2) AS avg_score
//							      FROM processed_recordings
//							      JOIN %s recording_lvl_ai_output
//							        ON processed_recordings.recording_id = recording_lvl_ai_output.recording_id
//							      GROUP BY processed_recordings.rm_id, DATE_TRUNC('day', processed_recordings.processed_created_date)
//							    ),
//
//							    daily_trades AS (
//							      SELECT
//							        processed_recordings.rm_id,
//							        DATE_TRUNC('day', processed_recordings.processed_created_date) AS record_date,
//							        COALESCE(SUM(trades_per_recording.trades_in_recording), 0) AS total_trades
//							      FROM processed_recordings
//							      LEFT JOIN trades_per_recording
//							        ON processed_recordings.recording_id = trades_per_recording.recording_id
//							      GROUP BY processed_recordings.rm_id, DATE_TRUNC('day', processed_recordings.processed_created_date)
//							    ),
//
//							    combined AS (
//							      SELECT
//							        daily_scores.rm_id,
//							        daily_scores.record_date,
//							        daily_scores.total_calls,
//							        COALESCE(daily_trades.total_trades, 0) AS total_trades,
//							        daily_scores.avg_score
//							      FROM daily_scores
//							      LEFT JOIN daily_trades
//							        ON daily_scores.rm_id = daily_trades.rm_id
//							       AND daily_scores.record_date = daily_trades.record_date
//							    ),
//
//							    aggregated AS (
//							      SELECT
//							        combined.rm_id,
//							        'current' AS period_type,
//							        SUM(total_calls) AS total_calls,
//							        SUM(total_trades) AS total_trades,
//							        ROUND(AVG(avg_score)::numeric, 2) AS avg_score
//							      FROM combined
//							      WHERE combined.record_date = DATE '2025-10-31'
//							      GROUP BY combined.rm_id
//
//							      UNION ALL
//
//							      SELECT
//							        combined.rm_id,
//							        'previous' AS period_type,
//							        SUM(total_calls) AS total_calls,
//							        SUM(total_trades) AS total_trades,
//							        ROUND(AVG(avg_score)::numeric, 2) AS avg_score
//							      FROM combined, period_length
//							      WHERE combined.record_date BETWEEN (DATE '2025-10-31' - period_length.days)
//							        AND (DATE '2025-10-31' - INTERVAL '1 day')
//							      GROUP BY combined.rm_id
//							    ),
//
//							    percent_change_calc AS (
//							      SELECT
//							        aggregated.rm_id,
//							        aggregated.total_calls,
//							        aggregated.total_trades,
//							        aggregated.avg_score AS current_score,
//							        previous.avg_score AS previous_score,
//							        ROUND(
//							          CASE
//							            WHEN previous.avg_score IS NOT NULL AND previous.avg_score <> 0
//							            THEN ((aggregated.avg_score - previous.avg_score) / previous.avg_score) * 100
//							            ELSE NULL
//							          END, 2
//							        ) AS percent_change
//							      FROM aggregated
//							      LEFT JOIN aggregated AS previous
//							        ON aggregated.rm_id = previous.rm_id
//							       AND previous.period_type = 'previous'
//							      WHERE aggregated.period_type = 'current'
//							    ),
//
//							    team_avg AS (
//							      SELECT ROUND(AVG(agent_performance_score)::numeric, 2) AS avg_score
//							      FROM %s recording_lvl_ai_output
//							    )
//
//							    SELECT
//							      'Top Performing Agent' AS category,
//							      employee_details.first_name || ' ' || employee_details.last_name AS agent_name,
//							      percent_change_calc.total_calls,
//							      percent_change_calc.total_trades,
//							      percent_change_calc.current_score AS csat_score,
//							      percent_change_calc.percent_change,
//							      team_avg.avg_score AS team_avg
//							    FROM percent_change_calc
//							    LEFT JOIN %s employee_details
//							      ON percent_change_calc.rm_id = employee_details.rm_id
//							    CROSS JOIN team_avg
//							    WHERE 1=1
//							"""
//							.formatted(table("call_order_details"), table("recording_details"),
//									table("recording_trade_link"), table("recording_lvl_ai_output"),
//									table("recording_lvl_ai_output"), table("employee_details")));
//
//			List<Object> params = new ArrayList<>();
//
//			appendFilters(sql, params, filters);
//
//			sql.append(" ORDER BY percent_change_calc.current_score DESC LIMIT ? ");
//			params.add(limit);
//
//			return jdbcTemplate.query(sql.toString(), params.toArray(), (rs, rowNum) -> {
//				Map<String, Object> map = new LinkedHashMap<>();
//				map.put("category", rs.getString("category"));
//				map.put("agentName", rs.getString("agent_name"));
//				map.put("totalCalls", rs.getInt("total_calls"));
//				map.put("totalTrades", rs.getInt("total_trades"));
//				map.put("csatScore", rs.getBigDecimal("csat_score"));
//				map.put("percentChange", rs.getBigDecimal("percent_change"));
//				map.put("teamAvg", rs.getBigDecimal("team_avg"));
//				return map;
//			});
//
//		} catch (Exception e) {
//			e.printStackTrace();
//			return List.of();
//		}
//	}
//
//	@Override
//	public List<Map<String, Object>> getAgentPositiveWordsList(String timeFilter, Map<String, String> filters) {
//		StringBuilder sql = new StringBuilder("""
//				    SELECT
//				        e.first_name || ' ' || e.last_name AS agent_name,
//				        COALESCE(string_agg(DISTINCT r.positive_word_by_agent, ','), '') AS positive_words_agg
//				    FROM %s r
//				    JOIN %s e ON r.rm_id = e.rm_id
//				    WHERE 1=1
//				""".formatted(table("recording_lvl_ai_output"), table("employee_details")));
//
//		List<Object> params = new ArrayList<>();
//		applyDateFilter(sql, params, timeFilter, filters);
//		appendFilters(sql, params, filters);
//
//		sql.append(" GROUP BY e.first_name, e.last_name ORDER BY agent_name");
//
//		return jdbcTemplate.query(sql.toString(), params.toArray(), (rs, rowNum) -> {
//			Map<String, Object> map = new HashMap<>();
//			map.put("agentName", rs.getString("agent_name"));
//			map.put("positiveWords", splitWords(rs.getString("positive_words_agg")));
//			return map;
//		});
//	}
//
//	@Override
//	public List<Map<String, Object>> getAgentNegativeWordsList(String timeFilter, Map<String, String> filters) {
//		StringBuilder sql = new StringBuilder("""
//				    SELECT
//				        e.first_name || ' ' || e.last_name AS agent_name,
//				        COALESCE(string_agg(DISTINCT r.negative_word_by_agent, ','), '') AS negative_words_agg
//				    FROM %s r
//				    JOIN %s e ON r.rm_id = e.rm_id
//				    WHERE 1=1
//				""".formatted(table("recording_lvl_ai_output"), table("employee_details")));
//
//		List<Object> params = new ArrayList<>();
//		applyDateFilter(sql, params, timeFilter, filters);
//		appendFilters(sql, params, filters);
//
//		sql.append(" GROUP BY e.first_name, e.last_name ORDER BY agent_name");
//
//		return jdbcTemplate.query(sql.toString(), params.toArray(), (rs, rowNum) -> {
//			Map<String, Object> map = new HashMap<>();
//			map.put("agentName", rs.getString("agent_name"));
//			map.put("negativeWords", splitWords(rs.getString("negative_words_agg")));
//			return map;
//		});
//	}
//
//	@Override
//	public int getTotalValidatedTrades(String timeFilter, Map<String, String> filters) {
//		try {
//			String sql = "SELECT COUNT(*) AS total_trades FROM " + table("qa_validation_output")
//					+ " WHERE final_qa_status IN ('match', 'mismatch')";
//			Integer count = jdbcTemplate.queryForObject(sql, Integer.class);
//
//			return count != null ? count : 0;
//		} catch (Exception e) {
//			e.printStackTrace();
//			return 0;
//		}
//	}
//
//	@Override
//	public java.util.List<java.util.Map<String, Object>> getAgentLeaderboard(String timeFilter,
//			java.util.Map<String, Object> filters) {
//		String sql = """
//				WITH params AS (
//				  SELECT CAST(? AS DATE) AS start_date, CAST(? AS DATE) AS end_date
//				),
//				period_length AS (
//				  SELECT (end_date - start_date + 1) AS days FROM params
//				),
//				processed_recordings AS (
//				  SELECT DISTINCT rd.recording_id, rd.recording_name, rd.rm_id, co.created_date AS processed_created_date
//				  FROM %1$s co
//				  JOIN %2$s rd ON co.recording_name = rd.recording_name
//				),
//				trades_per_recording AS (
//				  SELECT rtl.recording_id, COUNT(DISTINCT rtl.trading_order_details_id) AS trades_in_recording
//				  FROM %3$s rtl
//				  WHERE rtl.recording_id IS NOT NULL
//				  GROUP BY rtl.recording_id
//				),
//				daily_scores AS (
//				  SELECT pr.rm_id,
//				         DATE_TRUNC('day', pr.processed_created_date) AS record_date,
//				         COUNT(DISTINCT pr.recording_id) AS total_calls,
//				         ROUND(AVG(l.agent_performance_score)::numeric, 2) AS avg_score
//				  FROM processed_recordings pr
//				  JOIN %4$s l ON pr.recording_id = l.recording_id
//				  GROUP BY pr.rm_id, DATE_TRUNC('day', pr.processed_created_date)
//				),
//				daily_trades AS (
//				  SELECT pr.rm_id,
//				         DATE_TRUNC('day', pr.processed_created_date) AS record_date,
//				         COALESCE(SUM(tpr.trades_in_recording), 0) AS total_trades
//				  FROM processed_recordings pr
//				  LEFT JOIN trades_per_recording tpr ON pr.recording_id = tpr.recording_id
//				  GROUP BY pr.rm_id, DATE_TRUNC('day', pr.processed_created_date)
//				),
//				combined AS (
//				  SELECT ds.rm_id, ds.record_date, ds.total_calls, COALESCE(dt.total_trades, 0) AS total_trades, ds.avg_score
//				  FROM daily_scores ds
//				  LEFT JOIN daily_trades dt ON ds.rm_id = dt.rm_id AND ds.record_date = dt.record_date
//				),
//				aggregated AS (
//				  SELECT c.rm_id, 'current' AS period_type,
//				         SUM(total_calls) AS total_calls, SUM(total_trades) AS total_trades,
//				         ROUND(AVG(avg_score)::numeric, 2) AS avg_score
//				  FROM combined c, params
//				  WHERE c.record_date BETWEEN params.start_date AND params.end_date
//				  GROUP BY c.rm_id
//
//				  UNION ALL
//
//				  SELECT c.rm_id, 'previous' AS period_type,
//				         SUM(total_calls) AS total_calls, SUM(total_trades) AS total_trades,
//				         ROUND(AVG(avg_score)::numeric, 2) AS avg_score
//				  FROM combined c, params, period_length pl
//				  WHERE c.record_date BETWEEN (params.start_date - pl.days) AND (params.start_date - INTERVAL '1 day')
//				  GROUP BY c.rm_id
//				),
//				percent_change_calc AS (
//				  SELECT cur.rm_id, cur.total_calls, cur.total_trades,
//				         cur.avg_score AS current_score, prev.avg_score AS previous_score,
//				         ROUND(CASE WHEN prev.avg_score IS NOT NULL AND prev.avg_score <> 0
//				                    THEN ((cur.avg_score - prev.avg_score) / prev.avg_score) * 100
//				                    ELSE NULL END, 2) AS percent_change
//				  FROM aggregated cur
//				  LEFT JOIN aggregated prev ON cur.rm_id = prev.rm_id AND prev.period_type = 'previous'
//				  WHERE cur.period_type = 'current'
//				),
//				team_avg AS (
//				  SELECT ROUND(AVG(agent_performance_score)::numeric, 2) AS avg_score
//				  FROM %4$s
//				)
//				SELECT e.first_name || ' ' || e.last_name AS agent_name,
//				       pcc.total_calls, pcc.total_trades, pcc.current_score AS score,
//				       pcc.percent_change, ta.avg_score AS team_avg
//				FROM percent_change_calc pcc
//				LEFT JOIN %5$s e ON pcc.rm_id = e.rm_id
//				CROSS JOIN team_avg ta
//				ORDER BY pcc.current_score ASC
//				LIMIT 5
//				"""
//				.formatted(table("call_order_details"), table("recording_details"), table("recording_trade_link"),
//						table("recording_lvl_ai_output"), table("employee_details"));
//
//		java.util.List<Object> params = new java.util.ArrayList<>();
//		params.add(filters != null ? filters.get("startDate") : null);
//		params.add(filters != null ? filters.get("endDate") : null);
//
//		return jdbcTemplate.query(sql, params.toArray(), (rs, rowNum) -> {
//			java.util.Map<String, Object> m = new java.util.LinkedHashMap<>();
//			m.put("agentName", rs.getString("agent_name"));
//			m.put("totalCalls", rs.getInt("total_calls"));
//			m.put("totalTrades", rs.getInt("total_trades"));
//			m.put("score", rs.getBigDecimal("score"));
//			m.put("percentChange", rs.getBigDecimal("percent_change"));
//			m.put("teamAvg", rs.getBigDecimal("team_avg"));
//			return m;
//		});
//
//	}
//
//	@Override
//	public java.util.List<java.util.Map<String, Object>> getAgentLeaderboardTop5Desc(String timeFilter,
//			java.util.Map<String, Object> filters) {
//		String sql = """
//				WITH params AS (
//				  SELECT CAST(? AS DATE) AS start_date, CAST(? AS DATE) AS end_date
//				),
//				period_length AS (
//				  SELECT (end_date - start_date + 1) AS days FROM params
//				),
//				processed_recordings AS (
//				  SELECT DISTINCT rd.recording_id, rd.recording_name, rd.rm_id, co.created_date AS processed_created_date
//				  FROM %1$s co
//				  JOIN %2$s rd ON co.recording_name = rd.recording_name
//				),
//				trades_per_recording AS (
//				  SELECT rtl.recording_id, COUNT(DISTINCT rtl.trading_order_details_id) AS trades_in_recording
//				  FROM %3$s rtl
//				  WHERE rtl.recording_id IS NOT NULL
//				  GROUP BY rtl.recording_id
//				),
//				daily_scores AS (
//				  SELECT pr.rm_id,
//				         DATE_TRUNC('day', pr.processed_created_date) AS record_date,
//				         COUNT(DISTINCT pr.recording_id) AS total_calls,
//				         ROUND(AVG(l.agent_performance_score)::numeric, 2) AS avg_score
//				  FROM processed_recordings pr
//				  JOIN %4$s l ON pr.recording_id = l.recording_id
//				  GROUP BY pr.rm_id, DATE_TRUNC('day', pr.processed_created_date)
//				),
//				daily_trades AS (
//				  SELECT pr.rm_id,
//				         DATE_TRUNC('day', pr.processed_created_date) AS record_date,
//				         COALESCE(SUM(tpr.trades_in_recording), 0) AS total_trades
//				  FROM processed_recordings pr
//				  LEFT JOIN trades_per_recording tpr ON pr.recording_id = tpr.recording_id
//				  GROUP BY pr.rm_id, DATE_TRUNC('day', pr.processed_created_date)
//				),
//				combined AS (
//				  SELECT ds.rm_id, ds.record_date, ds.total_calls, COALESCE(dt.total_trades, 0) AS total_trades, ds.avg_score
//				  FROM daily_scores ds
//				  LEFT JOIN daily_trades dt ON ds.rm_id = dt.rm_id AND ds.record_date = dt.record_date
//				),
//				aggregated AS (
//				  SELECT c.rm_id, 'current' AS period_type,
//				         SUM(total_calls) AS total_calls, SUM(total_trades) AS total_trades,
//				         ROUND(AVG(avg_score)::numeric, 2) AS avg_score
//				  FROM combined c, params
//				  WHERE c.record_date BETWEEN params.start_date AND params.end_date
//				  GROUP BY c.rm_id
//
//				  UNION ALL
//
//				  SELECT c.rm_id, 'previous' AS period_type,
//				         SUM(total_calls) AS total_calls, SUM(total_trades) AS total_trades,
//				         ROUND(AVG(avg_score)::numeric, 2) AS avg_score
//				  FROM combined c, params, period_length pl
//				  WHERE c.record_date BETWEEN (params.start_date - pl.days) AND (params.start_date - INTERVAL '1 day')
//				  GROUP BY c.rm_id
//				),
//				percent_change_calc AS (
//				  SELECT cur.rm_id, cur.total_calls, cur.total_trades,
//				         cur.avg_score AS current_score, prev.avg_score AS previous_score,
//				         ROUND(CASE WHEN prev.avg_score IS NOT NULL AND prev.avg_score <> 0
//				                    THEN ((cur.avg_score - prev.avg_score) / prev.avg_score) * 100
//				                    ELSE NULL END, 2) AS percent_change
//				  FROM aggregated cur
//				  LEFT JOIN aggregated prev ON cur.rm_id = prev.rm_id AND prev.period_type = 'previous'
//				  WHERE cur.period_type = 'current'
//				),
//				team_avg AS (
//				  SELECT ROUND(AVG(agent_performance_score)::numeric, 2) AS avg_score
//				  FROM %4$s
//				)
//				SELECT e.first_name || ' ' || e.last_name AS agent_name,
//				       pcc.total_calls, pcc.total_trades, pcc.current_score AS score,
//				       pcc.percent_change, ta.avg_score AS team_avg
//				FROM percent_change_calc pcc
//				LEFT JOIN %5$s e ON pcc.rm_id = e.rm_id
//				CROSS JOIN team_avg ta
//				ORDER BY pcc.current_score DESC
//				LIMIT 5
//				"""
//				.formatted(table("call_order_details"), table("recording_details"), table("recording_trade_link"),
//						table("recording_lvl_ai_output"), table("employee_details"));
//
//		java.util.List<Object> params = new java.util.ArrayList<>();
//		params.add(filters != null ? filters.get("startDate") : null);
//		params.add(filters != null ? filters.get("endDate") : null);
//
//		return jdbcTemplate.query(sql, params.toArray(), (rs, rowNum) -> {
//			java.util.Map<String, Object> m = new java.util.LinkedHashMap<>();
//			m.put("agentName", rs.getString("agent_name"));
//			m.put("totalCalls", rs.getInt("total_calls"));
//			m.put("totalTrades", rs.getInt("total_trades"));
//			m.put("score", rs.getBigDecimal("score"));
//			m.put("percentChange", rs.getBigDecimal("percent_change"));
//			m.put("teamAvg", rs.getBigDecimal("team_avg"));
//			return m;
//		});
//	}
//
//}

package com.redplutoanalytics.callpluto.repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

@Repository
public class AgentPerformanceRepositoryImpl implements AgentPerformanceRepositoryCustom {

	private final JdbcTemplate jdbcTemplate;
	private final String schema;

	public AgentPerformanceRepositoryImpl(JdbcTemplate jdbcTemplate,
			@Value("${spring.jpa.properties.hibernate.default_schema}") String schema) {
		this.jdbcTemplate = jdbcTemplate;
		this.schema = schema;
	}

	private String table(String tableName) {
		return schema + "." + tableName;
	}

	@Override
	public Map<String, Object> AgentMetrics(String timeFilter, Map<String, String> filters) {
	    try {

	        StringBuilder sql = new StringBuilder("""
	            WITH agent_stats AS (
	                SELECT
	                    e.rm_id AS employee_id,
	                    e.first_name || ' ' || e.last_name AS employee_name,
	                    COALESCE(rlao.agent_performance_score, 0) AS score,
	                    COUNT(*) AS total_calls
	                FROM %s e
	                LEFT JOIN %s rlao
	                    ON e.rm_id = rlao.rm_id
	                LEFT JOIN %s r
	                    ON rlao.recording_id = r.recording_id
	                WHERE 1 = 1
	            """.formatted(
	                table("employee_details"),
	                table("recording_lvl_ai_output"),
	                table("recording_details")
	            ));

	        List<Object> params = new ArrayList<>();

	        // 🔥 add dynamic date filter (on recording_details.created_date)
	        sql.append(" AND r.created_date BETWEEN ? AND ? ");
	        applyDateFilter(sql, params, timeFilter, filters);

	        // 🔥 add dynamic filters: department, agentId, client, location, etc.
	        appendFilters(sql, params, filters);


	        // Finish CTE
	        sql.append("""
	                GROUP BY e.rm_id, e.first_name, e.last_name, rlao.agent_performance_score
	                HAVING COUNT(*) > 0
	            ),
	            final_metrics AS (
	                SELECT
	                    employee_name,
	                    ROUND(AVG(score)::numeric, 2) AS avg_score
	                FROM agent_stats
	                GROUP BY employee_name
	                ORDER BY avg_score DESC
	            )
	            SELECT * FROM final_metrics
	        """);

	        List<Map<String, Object>> results = jdbcTemplate.query(sql.toString(), params.toArray(), (rs, rowNum) -> {
	            Map<String, Object> map = new HashMap<>();
	            map.put("employeeName", rs.getString("employee_name"));
	            map.put("avgScore", rs.getDouble("avg_score"));
	            return map;
	        });

	        return Map.of("agentMetrics", results.isEmpty() ? List.of() : results);

	    } catch (Exception e) {
	        e.printStackTrace();
	        return Map.of("agentMetrics", List.of());
	    }
	}



	@Override
	public Map<String, Object> fetchAgentMetrics(String timeFilter, Map<String, String> filters) {
		try {
			StringBuilder sql = new StringBuilder("""
					SELECT total_calls, avg_satisfaction, avg_csat
					FROM (
					    SELECT
					        COUNT(r.recording_name) AS total_calls,
					        ROUND(AVG(c.agent_performance_score)::numeric, 2) AS avg_satisfaction,
					        ROUND(AVG(c.csat_score)::numeric, 2) AS avg_csat
					    FROM %s c
					    LEFT JOIN %s r ON c.client_key = r.client_key AND c.rm_id = r.rm_id
					    LEFT JOIN %s e ON c.rm_id = e.rm_id
					    LEFT JOIN %s d ON e.department_id = d.department_id
					    LEFT JOIN %s cl ON r.client_key = cl.client_key
					    LEFT JOIN %s l ON cl.location_id = l.location_id
					    LEFT JOIN %s t ON r.client_key = t.client_key
					    LEFT JOIN %s eq ON t.instrument_id = eq.instrument_id
					    LEFT JOIN %s p ON eq.product_details_id = p.product_details_id
					    WHERE 1=1
					""".formatted(table("recording_lvl_ai_output"), table("recording_details"),
					table("employee_details"), table("department_details"), table("client_details"),
					table("location_details"), table("trading_order_details"), table("equity_details"),
					table("product_details")));

			List<Object> params = new ArrayList<>();
			applyDateFilter(sql, params, timeFilter, filters);
			appendFilters(sql, params, filters);

			sql.append(") sub WHERE total_calls > 0");

			List<Map<String, Object>> results = jdbcTemplate.query(sql.toString(), params.toArray(),
					agentMetricsMapper());
			return results.isEmpty() ? Map.of() : results.get(0);

		} catch (Exception e) {
			e.printStackTrace();
			return Map.of();
		}
	}

	@Override
	public List<Map<String, Object>> getAgentPositiveNegativeWords(String timeFilter, Map<String, String> filters) {

		StringBuilder sql = new StringBuilder(
				"""
						    SELECT
						        e.first_name || ' ' || e.last_name AS agent_name,
						        COALESCE(SUM(cardinality(string_to_array(regexp_replace(r.positive_word_by_agent, '[,]+', ',', 'g'), ','))), 0) AS positive_word_count,
						        COALESCE(SUM(cardinality(string_to_array(regexp_replace(r.negative_word_by_agent, '[,]+', ',', 'g'), ','))), 0) AS negative_word_count
						    FROM %s r
						    JOIN %s e ON r.rm_id = e.rm_id
						    LEFT JOIN %s d ON e.department_id = d.department_id
						    LEFT JOIN %s cl ON r.client_key = cl.client_key
						    LEFT JOIN %s l ON cl.location_id = l.location_id
						    LEFT JOIN %s rtl ON r.recording_id = rtl.recording_id
						    LEFT JOIN %s tod ON rtl.trading_order_details_id = tod.trading_order_details_id
						    LEFT JOIN %s eq ON tod.instrument_id = eq.instrument_id
						    LEFT JOIN %s pd ON eq.product_details_id = pd.product_details_id
						    WHERE 1=1
						"""
						.formatted(table("recording_lvl_ai_output"), table("employee_details"),
								table("department_details"), table("client_details"), table("location_details"),
								table("recording_trade_link"), table("trading_order_details"), table("equity_details"),
								table("product_details")));

		List<Object> params = new ArrayList<>();

		// Apply optional filters (time range, department, client, etc.)
		applyDateFilter(sql, params, timeFilter, filters);
		appendFilters(sql, params, filters);

		sql.append(" GROUP BY e.first_name, e.last_name ORDER BY agent_name");

		return jdbcTemplate.query(sql.toString(), params.toArray(), (rs, rowNum) -> {
			Map<String, Object> map = new HashMap<>();
			map.put("agentName", rs.getString("agent_name"));
			map.put("positiveWordCount", rs.getInt("positive_word_count"));
			map.put("negativeWordCount", rs.getInt("negative_word_count"));
			return map;
		});
	}

	@Override
	public List<String> getRmNames() {
		return jdbcTemplate.query("SELECT first_name || ' ' || last_name AS full_name FROM " + table("employee_details")
				+ " ORDER BY full_name", (rs, rowNum) -> rs.getString("full_name"));
	}

	private void appendFilters(StringBuilder sql, List<Object> params, Map<String, String> filters) {
		if (filters == null || filters.isEmpty())
			return;

		String q = sql.toString().toLowerCase();

		if (filters.containsKey("department") && !"all".equalsIgnoreCase(filters.get("department"))) {
			if (q.contains(" d.")) {
				sql.append(" AND d.dept_name = ? ");
				params.add(filters.get("department"));
			}
		}

		if (filters.containsKey("rm_name") && !"all".equalsIgnoreCase(filters.get("rm_name"))) {
			if (q.contains(" e.")) {
				sql.append(" AND CONCAT(e.first_name, ' ', e.last_name) ILIKE ? ");
				params.add("%" + filters.get("rm_name") + "%");
			}
		}

		if (filters.containsKey("region") && !"all".equalsIgnoreCase(filters.get("region"))) {
			if (q.contains(" l.")) {
				sql.append(" AND l.state = ? ");
				params.add(filters.get("region"));
			}
		}

		if (filters.containsKey("product") && !"all".equalsIgnoreCase(filters.get("product"))) {
			if (q.contains(" p.")) {
				sql.append(" AND p.product_name = ? ");
				params.add(filters.get("product"));
			}
		}

		if (filters.containsKey("callType") && !"all".equalsIgnoreCase(filters.get("callType"))) {
			if (q.contains(" r.")) {
				sql.append(" AND LOWER(r.call_type) = LOWER(?) ");
				params.add(filters.get("callType"));
			}
		}
	}

	private RowMapper<Map<String, Object>> agentMetricsMapper() {
		return (rs, rowNum) -> {
			Map<String, Object> map = new LinkedHashMap<>();
			map.put("totalCallsReviewed", rs.getInt("total_calls"));
			map.put("avgSatisfactionScore", rs.getDouble("avg_satisfaction"));
			map.put("avgCSATScore", rs.getDouble("avg_csat"));
			return map;
		};
	}

	private List<String> splitWords(String input) {
		if (input == null || input.isBlank()) {
			return List.of();
		}
		return Arrays.stream(input.split(",")).map(String::trim).filter(s -> !s.isEmpty()).distinct()
				.collect(Collectors.toList());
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
				start = now.toLocalDate().atStartOfDay();
				end = now;
			}
			case "yesterday" -> {
				LocalDate y = now.minusDays(1).toLocalDate();
				start = y.atStartOfDay();
				end = y.atTime(23, 59, 59);
			}
			case "week" -> {
				start = now.minusDays(6).toLocalDate().atStartOfDay();
				end = now;
			}
			case "currentweek" -> {
				LocalDate today = LocalDate.now();
				start = today.with(java.time.DayOfWeek.MONDAY).atStartOfDay();
				end = today.with(java.time.DayOfWeek.SUNDAY).atTime(23, 59, 59);
			}
			case "month" -> {
				start = now.minusDays(29).toLocalDate().atStartOfDay();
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

		String lower = sql.toString().toLowerCase();

		if (lower.contains(" from " + table("recording_lvl_ai_output").toLowerCase() + " c")) {
			sql.append(" AND c.created_date BETWEEN ? AND ? ");
		} else if (lower.contains(" from " + table("recording_lvl_ai_output").toLowerCase() + " r")) {
			sql.append(" AND r.created_date BETWEEN ? AND ? ");
		} else if (lower.contains(" from " + table("call_order_details").toLowerCase() + " cod")) {
			sql.append(" AND cod.created_date BETWEEN ? AND ? ");
		} else if (lower.contains(" from " + table("call_order_details").toLowerCase() + " co")) {
			sql.append(" AND co.created_date BETWEEN ? AND ? ");
		} else if (lower.contains(" from " + table("qa_validation_output").toLowerCase() + " r")) {
			sql.append(" AND r.created_date BETWEEN ? AND ? ");
		}

		params.add(java.sql.Timestamp.valueOf(start));
		params.add(java.sql.Timestamp.valueOf(end));
	}

	@Override
	public List<Map<String, Object>> getBottomAgentsByCSAT(String timeFilter, Map<String, String> filters, int limit) {
		try {
			StringBuilder sql = new StringBuilder(
					"""
							    WITH params AS (
							      SELECT
							        DATE '2025-10-31' AS start_date,
							        DATE '2025-10-31' AS end_date
							    ),

							    period_length AS (
							      SELECT (end_date - start_date + 1) AS days FROM params
							    ),

							    processed_recordings AS (
							      SELECT DISTINCT
							        rd.recording_id,
							        rd.recording_name,
							        rd.rm_id,
							        co.created_date AS processed_created_date
							      FROM %s co
							      JOIN %s rd
							        ON co.recording_name = rd.recording_name
							    ),

							    trades_per_recording AS (
							      SELECT
							        rtl.recording_id,
							        COUNT(DISTINCT rtl.trading_order_details_id) AS trades_in_recording
							      FROM %s rtl
							      WHERE rtl.recording_id IS NOT NULL
							      GROUP BY rtl.recording_id
							    ),

							    daily_scores AS (
							      SELECT
							        pr.rm_id,
							        DATE_TRUNC('day', pr.processed_created_date) AS record_date,
							        COUNT(DISTINCT pr.recording_id) AS total_calls,
							        ROUND(AVG(l.agent_performance_score)::numeric, 2) AS avg_score
							      FROM processed_recordings pr
							      JOIN %s l
							        ON pr.recording_id = l.recording_id
							      GROUP BY pr.rm_id, DATE_TRUNC('day', pr.processed_created_date)
							    ),

							    daily_trades AS (
							      SELECT
							        pr.rm_id,
							        DATE_TRUNC('day', pr.processed_created_date) AS record_date,
							        COALESCE(SUM(tpr.trades_in_recording), 0) AS total_trades
							      FROM processed_recordings pr
							      LEFT JOIN trades_per_recording tpr
							        ON pr.recording_id = tpr.recording_id
							      GROUP BY pr.rm_id, DATE_TRUNC('day', pr.processed_created_date)
							    ),

							    combined AS (
							      SELECT
							        ds.rm_id,
							        ds.record_date,
							        ds.total_calls,
							        COALESCE(dt.total_trades, 0) AS total_trades,
							        ds.avg_score
							      FROM daily_scores ds
							      LEFT JOIN daily_trades dt
							        ON ds.rm_id = dt.rm_id
							       AND ds.record_date = dt.record_date
							    ),

							    aggregated AS (
							      SELECT
							        c.rm_id,
							        'current' AS period_type,
							        SUM(total_calls) AS total_calls,
							        SUM(total_trades) AS total_trades,
							        ROUND(AVG(avg_score)::numeric, 2) AS avg_score
							      FROM combined c, params
							      WHERE c.record_date BETWEEN params.start_date AND params.end_date
							      GROUP BY c.rm_id

							      UNION ALL

							      SELECT
							        c.rm_id,
							        'previous' AS period_type,
							        SUM(total_calls) AS total_calls,
							        SUM(total_trades) AS total_trades,
							        ROUND(AVG(avg_score)::numeric, 2) AS avg_score
							      FROM combined c, params, period_length pl
							      WHERE c.record_date BETWEEN (params.start_date - pl.days) AND (params.start_date - INTERVAL '1 day')
							      GROUP BY c.rm_id
							    ),

							    percent_change_calc AS (
							      SELECT
							        cur.rm_id,
							        cur.total_calls,
							        cur.total_trades,
							        cur.avg_score AS current_score,
							        prev.avg_score AS previous_score,
							        ROUND(
							          CASE
							            WHEN prev.avg_score IS NOT NULL AND prev.avg_score <> 0
							            THEN ((cur.avg_score - prev.avg_score) / prev.avg_score) * 100
							            ELSE NULL
							          END, 2
							        ) AS percent_change
							      FROM aggregated cur
							      LEFT JOIN aggregated prev
							        ON cur.rm_id = prev.rm_id
							       AND prev.period_type = 'previous'
							      WHERE cur.period_type = 'current'
							    ),

							    team_avg AS (
							      SELECT ROUND(AVG(agent_performance_score)::numeric, 2) AS avg_score
							      FROM %s
							    )

							    SELECT
							      'Bottom Performing Agent' AS category,
							      e.first_name || ' ' || e.last_name AS agent_name,
							      pcc.total_calls,
							      pcc.total_trades,
							      pcc.current_score AS csat_score,
							      pcc.percent_change,
							      ta.avg_score AS team_avg,
							      TO_CHAR(params.end_date, 'YYYY-MM-DD') AS record_date
							    FROM percent_change_calc pcc
							    LEFT JOIN %s e
							      ON pcc.rm_id = e.rm_id
							    CROSS JOIN team_avg ta
							    CROSS JOIN params
							    ORDER BY pcc.current_score ASC
							    LIMIT ?
							"""
							.formatted(table("call_order_details"), table("recording_details"),
									table("recording_trade_link"), table("recording_lvl_ai_output"),
									table("recording_lvl_ai_output"), table("employee_details")));

			List<Object> params = new ArrayList<>();
			appendFilters(sql, params, filters);
			params.add(limit);

			return jdbcTemplate.query(sql.toString(), params.toArray(), (rs, rowNum) -> {
				Map<String, Object> map = new LinkedHashMap<>();
				map.put("category", rs.getString("category"));
				map.put("agentName", rs.getString("agent_name"));
				map.put("totalCalls", rs.getInt("total_calls"));
				map.put("totalTrades", rs.getInt("total_trades"));
				map.put("csatScore", rs.getBigDecimal("csat_score"));
				map.put("percentChange", rs.getBigDecimal("percent_change"));
				map.put("teamAvg", rs.getBigDecimal("team_avg"));

				return map;
			});

		} catch (Exception e) {
			e.printStackTrace();
			return List.of();
		}
	}

	@Override
	public List<Map<String, Object>> getTopAgentsByCSAT(String timeFilter, Map<String, String> filters, int limit) {
		try {
			StringBuilder sql = new StringBuilder(
					"""
							    WITH period_length AS (
							      SELECT (0 + 1) AS days
							    ),

							    processed_recordings AS (
							      SELECT DISTINCT
							        recording_details.recording_id,
							        recording_details.recording_name,
							        recording_details.rm_id,
							        call_order_details.created_date AS processed_created_date
							      FROM %s call_order_details
							      JOIN %s recording_details
							        ON call_order_details.recording_name = recording_details.recording_name
							    ),

							    trades_per_recording AS (
							      SELECT
							        recording_trade_link.recording_id,
							        COUNT(DISTINCT recording_trade_link.trading_order_details_id) AS trades_in_recording
							      FROM %s recording_trade_link
							      WHERE recording_trade_link.recording_id IS NOT NULL
							      GROUP BY recording_trade_link.recording_id
							    ),

							    daily_scores AS (
							      SELECT
							        processed_recordings.rm_id,
							        DATE_TRUNC('day', processed_recordings.processed_created_date) AS record_date,
							        COUNT(DISTINCT processed_recordings.recording_id) AS total_calls,
							        ROUND(AVG(recording_lvl_ai_output.agent_performance_score)::numeric, 2) AS avg_score
							      FROM processed_recordings
							      JOIN %s recording_lvl_ai_output
							        ON processed_recordings.recording_id = recording_lvl_ai_output.recording_id
							      GROUP BY processed_recordings.rm_id, DATE_TRUNC('day', processed_recordings.processed_created_date)
							    ),

							    daily_trades AS (
							      SELECT
							        processed_recordings.rm_id,
							        DATE_TRUNC('day', processed_recordings.processed_created_date) AS record_date,
							        COALESCE(SUM(trades_per_recording.trades_in_recording), 0) AS total_trades
							      FROM processed_recordings
							      LEFT JOIN trades_per_recording
							        ON processed_recordings.recording_id = trades_per_recording.recording_id
							      GROUP BY processed_recordings.rm_id, DATE_TRUNC('day', processed_recordings.processed_created_date)
							    ),

							    combined AS (
							      SELECT
							        daily_scores.rm_id,
							        daily_scores.record_date,
							        daily_scores.total_calls,
							        COALESCE(daily_trades.total_trades, 0) AS total_trades,
							        daily_scores.avg_score
							      FROM daily_scores
							      LEFT JOIN daily_trades
							        ON daily_scores.rm_id = daily_trades.rm_id
							       AND daily_scores.record_date = daily_trades.record_date
							    ),

							    aggregated AS (
							      SELECT
							        combined.rm_id,
							        'current' AS period_type,
							        SUM(total_calls) AS total_calls,
							        SUM(total_trades) AS total_trades,
							        ROUND(AVG(avg_score)::numeric, 2) AS avg_score
							      FROM combined
							      WHERE combined.record_date = DATE '2025-10-31'
							      GROUP BY combined.rm_id

							      UNION ALL

							      SELECT
							        combined.rm_id,
							        'previous' AS period_type,
							        SUM(total_calls) AS total_calls,
							        SUM(total_trades) AS total_trades,
							        ROUND(AVG(avg_score)::numeric, 2) AS avg_score
							      FROM combined, period_length
							      WHERE combined.record_date BETWEEN (DATE '2025-10-31' - period_length.days)
							        AND (DATE '2025-10-31' - INTERVAL '1 day')
							      GROUP BY combined.rm_id
							    ),

							    percent_change_calc AS (
							      SELECT
							        aggregated.rm_id,
							        aggregated.total_calls,
							        aggregated.total_trades,
							        aggregated.avg_score AS current_score,
							        previous.avg_score AS previous_score,
							        ROUND(
							          CASE
							            WHEN previous.avg_score IS NOT NULL AND previous.avg_score <> 0
							            THEN ((aggregated.avg_score - previous.avg_score) / previous.avg_score) * 100
							            ELSE NULL
							          END, 2
							        ) AS percent_change
							      FROM aggregated
							      LEFT JOIN aggregated AS previous
							        ON aggregated.rm_id = previous.rm_id
							       AND previous.period_type = 'previous'
							      WHERE aggregated.period_type = 'current'
							    ),

							    team_avg AS (
							      SELECT ROUND(AVG(agent_performance_score)::numeric, 2) AS avg_score
							      FROM %s recording_lvl_ai_output
							    )

							    SELECT
							      'Top Performing Agent' AS category,
							      employee_details.first_name || ' ' || employee_details.last_name AS agent_name,
							      percent_change_calc.total_calls,
							      percent_change_calc.total_trades,
							      percent_change_calc.current_score AS csat_score,
							      percent_change_calc.percent_change,
							      team_avg.avg_score AS team_avg
							    FROM percent_change_calc
							    LEFT JOIN %s employee_details
							      ON percent_change_calc.rm_id = employee_details.rm_id
							    CROSS JOIN team_avg
							    WHERE 1=1
							"""
							.formatted(table("call_order_details"), table("recording_details"),
									table("recording_trade_link"), table("recording_lvl_ai_output"),
									table("recording_lvl_ai_output"), table("employee_details")));

			List<Object> params = new ArrayList<>();

			appendFilters(sql, params, filters);

			sql.append(" ORDER BY percent_change_calc.current_score DESC LIMIT ? ");
			params.add(limit);

			return jdbcTemplate.query(sql.toString(), params.toArray(), (rs, rowNum) -> {
				Map<String, Object> map = new LinkedHashMap<>();
				map.put("category", rs.getString("category"));
				map.put("agentName", rs.getString("agent_name"));
				map.put("totalCalls", rs.getInt("total_calls"));
				map.put("totalTrades", rs.getInt("total_trades"));
				map.put("csatScore", rs.getBigDecimal("csat_score"));
				map.put("percentChange", rs.getBigDecimal("percent_change"));
				map.put("teamAvg", rs.getBigDecimal("team_avg"));
				return map;
			});

		} catch (Exception e) {
			e.printStackTrace();
			return List.of();
		}
	}

	@Override
	public List<Map<String, Object>> getAgentPositiveWordsList(String timeFilter, Map<String, String> filters) {
		StringBuilder sql = new StringBuilder("""
				    SELECT
				        e.first_name || ' ' || e.last_name AS agent_name,
				        COALESCE(string_agg(DISTINCT r.positive_word_by_agent, ','), '') AS positive_words_agg
				    FROM %s r
				    JOIN %s e ON r.rm_id = e.rm_id
				    WHERE 1=1
				""".formatted(table("recording_lvl_ai_output"), table("employee_details")));

		List<Object> params = new ArrayList<>();
		applyDateFilter(sql, params, timeFilter, filters);
		appendFilters(sql, params, filters);

		sql.append(" GROUP BY e.first_name, e.last_name ORDER BY agent_name");

		return jdbcTemplate.query(sql.toString(), params.toArray(), (rs, rowNum) -> {
			Map<String, Object> map = new HashMap<>();
			map.put("agentName", rs.getString("agent_name"));
			map.put("positiveWords", splitWords(rs.getString("positive_words_agg")));
			return map;
		});
	}

	@Override
	public List<Map<String, Object>> getAgentNegativeWordsList(String timeFilter, Map<String, String> filters) {
		StringBuilder sql = new StringBuilder("""
				    SELECT
				        e.first_name || ' ' || e.last_name AS agent_name,
				        COALESCE(string_agg(DISTINCT r.negative_word_by_agent, ','), '') AS negative_words_agg
				    FROM %s r
				    JOIN %s e ON r.rm_id = e.rm_id
				    WHERE 1=1
				""".formatted(table("recording_lvl_ai_output"), table("employee_details")));

		List<Object> params = new ArrayList<>();
		applyDateFilter(sql, params, timeFilter, filters);
		appendFilters(sql, params, filters);

		sql.append(" GROUP BY e.first_name, e.last_name ORDER BY agent_name");

		return jdbcTemplate.query(sql.toString(), params.toArray(), (rs, rowNum) -> {
			Map<String, Object> map = new HashMap<>();
			map.put("agentName", rs.getString("agent_name"));
			map.put("negativeWords", splitWords(rs.getString("negative_words_agg")));
			return map;
		});
	}

	@Override
	public int getTotalValidatedTrades(String timeFilter, Map<String, String> filters) {
		try {
			StringBuilder sql = new StringBuilder("""
					    SELECT COUNT(*) AS total_trades
					    FROM %s r
					    WHERE r.final_qa_status IN ('match', 'mismatch')
					""".formatted(table("qa_validation_output")));

			List<Object> params = new ArrayList<>();

			// Apply date filter (start_date / end_date / timeFilter)
			applyDateFilter(sql, params, timeFilter, filters);

			// Append dynamic filters
			appendFilters(sql, params, filters);

			Integer count = jdbcTemplate.queryForObject(sql.toString(), params.toArray(), Integer.class);
			return count == null ? 0 : count;
		} catch (Exception e) {
			e.printStackTrace();
			return 0;
		}
	}

	@Override
	public java.util.List<java.util.Map<String, Object>> getAgentLeaderboard(String timeFilter,
			java.util.Map<String, Object> filters) {
		String sql = """
				WITH params AS (
				  SELECT CAST(? AS DATE) AS start_date, CAST(? AS DATE) AS end_date
				),
				period_length AS (
				  SELECT (end_date - start_date + 1) AS days FROM params
				),
				processed_recordings AS (
				  SELECT DISTINCT rd.recording_id, rd.recording_name, rd.rm_id, co.created_date AS processed_created_date
				  FROM %1$s co
				  JOIN %2$s rd ON co.recording_name = rd.recording_name
				),
				trades_per_recording AS (
				  SELECT rtl.recording_id, COUNT(DISTINCT rtl.trading_order_details_id) AS trades_in_recording
				  FROM %3$s rtl
				  WHERE rtl.recording_id IS NOT NULL
				  GROUP BY rtl.recording_id
				),
				daily_scores AS (
				  SELECT pr.rm_id,
				         DATE_TRUNC('day', pr.processed_created_date) AS record_date,
				         COUNT(DISTINCT pr.recording_id) AS total_calls,
				         ROUND(AVG(l.agent_performance_score)::numeric, 2) AS avg_score
				  FROM processed_recordings pr
				  JOIN %4$s l ON pr.recording_id = l.recording_id
				  GROUP BY pr.rm_id, DATE_TRUNC('day', pr.processed_created_date)
				),
				daily_trades AS (
				  SELECT pr.rm_id,
				         DATE_TRUNC('day', pr.processed_created_date) AS record_date,
				         COALESCE(SUM(tpr.trades_in_recording), 0) AS total_trades
				  FROM processed_recordings pr
				  LEFT JOIN trades_per_recording tpr ON pr.recording_id = tpr.recording_id
				  GROUP BY pr.rm_id, DATE_TRUNC('day', pr.processed_created_date)
				),
				combined AS (
				  SELECT ds.rm_id, ds.record_date, ds.total_calls, COALESCE(dt.total_trades, 0) AS total_trades, ds.avg_score
				  FROM daily_scores ds
				  LEFT JOIN daily_trades dt ON ds.rm_id = dt.rm_id AND ds.record_date = dt.record_date
				),
				aggregated AS (
				  SELECT c.rm_id, 'current' AS period_type,
				         SUM(total_calls) AS total_calls, SUM(total_trades) AS total_trades,
				         ROUND(AVG(avg_score)::numeric, 2) AS avg_score
				  FROM combined c, params
				  WHERE c.record_date BETWEEN params.start_date AND params.end_date
				  GROUP BY c.rm_id

				  UNION ALL

				  SELECT c.rm_id, 'previous' AS period_type,
				         SUM(total_calls) AS total_calls, SUM(total_trades) AS total_trades,
				         ROUND(AVG(avg_score)::numeric, 2) AS avg_score
				  FROM combined c, params, period_length pl
				  WHERE c.record_date BETWEEN (params.start_date - pl.days) AND (params.start_date - INTERVAL '1 day')
				  GROUP BY c.rm_id
				),
				percent_change_calc AS (
				  SELECT cur.rm_id, cur.total_calls, cur.total_trades,
				         cur.avg_score AS current_score, prev.avg_score AS previous_score,
				         ROUND(CASE WHEN prev.avg_score IS NOT NULL AND prev.avg_score <> 0
				                    THEN ((cur.avg_score - prev.avg_score) / prev.avg_score) * 100
				                    ELSE NULL END, 2) AS percent_change
				  FROM aggregated cur
				  LEFT JOIN aggregated prev ON cur.rm_id = prev.rm_id AND prev.period_type = 'previous'
				  WHERE cur.period_type = 'current'
				),
				team_avg AS (
				  SELECT ROUND(AVG(agent_performance_score)::numeric, 2) AS avg_score
				  FROM %4$s
				)
				SELECT e.first_name || ' ' || e.last_name AS agent_name,
				       pcc.total_calls, pcc.total_trades, pcc.current_score AS score,
				       pcc.percent_change, ta.avg_score AS team_avg
				FROM percent_change_calc pcc
				LEFT JOIN %5$s e ON pcc.rm_id = e.rm_id
				CROSS JOIN team_avg ta
				ORDER BY pcc.current_score ASC
				LIMIT 5
				"""
				.formatted(table("call_order_details"), table("recording_details"), table("recording_trade_link"),
						table("recording_lvl_ai_output"), table("employee_details"));

		java.util.List<Object> params = new java.util.ArrayList<>();
		params.add(filters != null ? filters.get("startDate") : null);
		params.add(filters != null ? filters.get("endDate") : null);

		return jdbcTemplate.query(sql, params.toArray(), (rs, rowNum) -> {
			java.util.Map<String, Object> m = new java.util.LinkedHashMap<>();
			m.put("agentName", rs.getString("agent_name"));
			m.put("totalCalls", rs.getInt("total_calls"));
			m.put("totalTrades", rs.getInt("total_trades"));
			m.put("score", rs.getBigDecimal("score"));
			m.put("percentChange", rs.getBigDecimal("percent_change"));
			m.put("teamAvg", rs.getBigDecimal("team_avg"));
			return m;
		});

	}

	@Override
	public java.util.List<java.util.Map<String, Object>> getAgentLeaderboardTop5Desc(String timeFilter,
			java.util.Map<String, Object> filters) {
		String sql = """
				WITH params AS (
				  SELECT CAST(? AS DATE) AS start_date, CAST(? AS DATE) AS end_date
				),
				period_length AS (
				  SELECT (end_date - start_date + 1) AS days FROM params
				),
				processed_recordings AS (
				  SELECT DISTINCT rd.recording_id, rd.recording_name, rd.rm_id, co.created_date AS processed_created_date
				  FROM %1$s co
				  JOIN %2$s rd ON co.recording_name = rd.recording_name
				),
				trades_per_recording AS (
				  SELECT rtl.recording_id, COUNT(DISTINCT rtl.trading_order_details_id) AS trades_in_recording
				  FROM %3$s rtl
				  WHERE rtl.recording_id IS NOT NULL
				  GROUP BY rtl.recording_id
				),
				daily_scores AS (
				  SELECT pr.rm_id,
				         DATE_TRUNC('day', pr.processed_created_date) AS record_date,
				         COUNT(DISTINCT pr.recording_id) AS total_calls,
				         ROUND(AVG(l.agent_performance_score)::numeric, 2) AS avg_score
				  FROM processed_recordings pr
				  JOIN %4$s l ON pr.recording_id = l.recording_id
				  GROUP BY pr.rm_id, DATE_TRUNC('day', pr.processed_created_date)
				),
				daily_trades AS (
				  SELECT pr.rm_id,
				         DATE_TRUNC('day', pr.processed_created_date) AS record_date,
				         COALESCE(SUM(tpr.trades_in_recording), 0) AS total_trades
				  FROM processed_recordings pr
				  LEFT JOIN trades_per_recording tpr ON pr.recording_id = tpr.recording_id
				  GROUP BY pr.rm_id, DATE_TRUNC('day', pr.processed_created_date)
				),
				combined AS (
				  SELECT ds.rm_id, ds.record_date, ds.total_calls, COALESCE(dt.total_trades, 0) AS total_trades, ds.avg_score
				  FROM daily_scores ds
				  LEFT JOIN daily_trades dt ON ds.rm_id = dt.rm_id AND ds.record_date = dt.record_date
				),
				aggregated AS (
				  SELECT c.rm_id, 'current' AS period_type,
				         SUM(total_calls) AS total_calls, SUM(total_trades) AS total_trades,
				         ROUND(AVG(avg_score)::numeric, 2) AS avg_score
				  FROM combined c, params
				  WHERE c.record_date BETWEEN params.start_date AND params.end_date
				  GROUP BY c.rm_id

				  UNION ALL

				  SELECT c.rm_id, 'previous' AS period_type,
				         SUM(total_calls) AS total_calls, SUM(total_trades) AS total_trades,
				         ROUND(AVG(avg_score)::numeric, 2) AS avg_score
				  FROM combined c, params, period_length pl
				  WHERE c.record_date BETWEEN (params.start_date - pl.days) AND (params.start_date - INTERVAL '1 day')
				  GROUP BY c.rm_id
				),
				percent_change_calc AS (
				  SELECT cur.rm_id, cur.total_calls, cur.total_trades,
				         cur.avg_score AS current_score, prev.avg_score AS previous_score,
				         ROUND(CASE WHEN prev.avg_score IS NOT NULL AND prev.avg_score <> 0
				                    THEN ((cur.avg_score - prev.avg_score) / prev.avg_score) * 100
				                    ELSE NULL END, 2) AS percent_change
				  FROM aggregated cur
				  LEFT JOIN aggregated prev ON cur.rm_id = prev.rm_id AND prev.period_type = 'previous'
				  WHERE cur.period_type = 'current'
				),
				team_avg AS (
				  SELECT ROUND(AVG(agent_performance_score)::numeric, 2) AS avg_score
				  FROM %4$s
				)
				SELECT e.first_name || ' ' || e.last_name AS agent_name,
				       pcc.total_calls, pcc.total_trades, pcc.current_score AS score,
				       pcc.percent_change, ta.avg_score AS team_avg
				FROM percent_change_calc pcc
				LEFT JOIN %5$s e ON pcc.rm_id = e.rm_id
				CROSS JOIN team_avg ta
				ORDER BY pcc.current_score DESC
				LIMIT 5
				"""
				.formatted(table("call_order_details"), table("recording_details"), table("recording_trade_link"),
						table("recording_lvl_ai_output"), table("employee_details"));

		java.util.List<Object> params = new java.util.ArrayList<>();
		params.add(filters != null ? filters.get("startDate") : null);
		params.add(filters != null ? filters.get("endDate") : null);

		return jdbcTemplate.query(sql, params.toArray(), (rs, rowNum) -> {
			java.util.Map<String, Object> m = new java.util.LinkedHashMap<>();
			m.put("agentName", rs.getString("agent_name"));
			m.put("totalCalls", rs.getInt("total_calls"));
			m.put("totalTrades", rs.getInt("total_trades"));
			m.put("score", rs.getBigDecimal("score"));
			m.put("percentChange", rs.getBigDecimal("percent_change"));
			m.put("teamAvg", rs.getBigDecimal("team_avg"));
			return m;
		});
	}

}