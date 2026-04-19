package com.redplutoanalytics.callpluto.repository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.redplutoanalytics.callpluto.dto.DashboardFilterDTO;

@Repository
public class QualityAssuranceRepositoryImpl implements QualityAssuranceRepository {

    private final JdbcTemplate jdbcTemplate;
    private final String schema;

    public QualityAssuranceRepositoryImpl(JdbcTemplate jdbcTemplate,
            @Value("${spring.jpa.properties.hibernate.default_schema}") String schema) {
        this.jdbcTemplate = jdbcTemplate;
        this.schema = schema;
    }

    // ---------------- Common joins ----------------
    private String commonJoins() {
        return """
            LEFT JOIN %s.call_order_details cod
              ON qv.call_order_details_id = cod.call_order_details_id
            LEFT JOIN %s.recording_details rd
              ON cod.recording_name = rd.recording_name
            LEFT JOIN %s.employee_details e
              ON rd.rm_id = e.rm_id
            LEFT JOIN %s.department_details d
              ON e.department_id = d.department_id
            LEFT JOIN %s.client_details cl
              ON rd.client_key = cl.client_key
            LEFT JOIN %s.location_details l
              ON cl.location_id = l.location_id
            LEFT JOIN %s.trading_order_details t
              ON qv.trading_order_details_id = t.trading_order_details_id
            LEFT JOIN %s.equity_details eq
              ON t.instrument_id = eq.instrument_id
            LEFT JOIN %s.product_details p
              ON t.product_details_id = p.product_details_id
        """.formatted(schema, schema, schema, schema, schema, schema, schema, schema, schema);
    }

    // ---------------- Interval-based ----------------
    @Override
    public long countFiltered(String status, String interval, Map<String,String> filters) {
        StringBuilder sql = new StringBuilder("""
            SELECT COUNT(*) FROM %s.qa_validation_output qv
        """.formatted(schema)).append(commonJoins()).append("""
            WHERE LOWER(qv.final_qa_status) = LOWER(?)
              AND qv.created_date >= NOW() - (?::interval)
        """);
        List<Object> params = new ArrayList<>(List.of(status.toLowerCase(), interval));
        appendFilters(sql, params, filters);
        return jdbcTemplate.queryForObject(sql.toString(), params.toArray(), Long.class);
    }

    @Override
    public Map<String, Object> getMatchRateWithCounts(String interval, Map<String, String> filters) {
        StringBuilder sql = new StringBuilder("""
            WITH qa_counts AS (
                SELECT
                    SUM(CASE WHEN qv.final_qa_status ILIKE 'match' THEN 1 ELSE 0 END) AS match_count,
                    SUM(CASE WHEN qv.final_qa_status ILIKE 'mismatch' THEN 1 ELSE 0 END) AS mismatch_count,
                    COUNT(*) AS total_records
                FROM %s.qa_validation_output qv
                LEFT JOIN %s.recording_trade_link rtl 
                    ON qv.trading_order_details_id = rtl.trading_order_details_id
                LEFT JOIN %s.recording_details rd 
                    ON rtl.recording_id = rd.recording_id
                LEFT JOIN %s.employee_details e 
                    ON rd.rm_id = e.rm_id
                LEFT JOIN %s.department_details d 
                    ON e.department_id = d.department_id
                LEFT JOIN %s.client_details cl 
                    ON rd.client_key = cl.client_key
                LEFT JOIN %s.location_details l 
                    ON cl.location_id = l.location_id
                LEFT JOIN %s.trading_order_details t 
                    ON rtl.trading_order_details_id = t.trading_order_details_id
                LEFT JOIN %s.equity_details eq 
                    ON t.instrument_id = eq.instrument_id
                LEFT JOIN %s.product_details p 
                    ON eq.product_details_id = p.product_details_id
                WHERE qv.created_date >= NOW() - (?::interval)
            )
            SELECT
                match_count,
                mismatch_count,
                ROUND((match_count::numeric / NULLIF(total_records, 0)) * 100, 2) AS match_rate_percent
            FROM qa_counts
        """.formatted(schema, schema, schema, schema, schema, schema, schema, schema, schema, schema));

        // Parameters
        List<Object> params = new ArrayList<>(List.of(interval));
        appendFilters(sql, params, filters);

        // Execute and map result
        return jdbcTemplate.queryForObject(sql.toString(), params.toArray(), (rs, rowNum) -> {
            int match = rs.getInt("match_count");
            int mismatch = rs.getInt("mismatch_count");
            int total = match + mismatch;
            double percent = rs.getDouble("match_rate_percent");
            return Map.of(
                "change", 0,
                "matchCount", match,
                "mismatchCount", mismatch,
                "total", total,
                "value", String.format("%.2f%%", percent)
            );
        });
    }


    @Override
    public List<Object[]> getTrend(String interval, Map<String,String> filters) {
        StringBuilder sql = new StringBuilder("""
            SELECT DATE(qv.created_date) AS date,
                   SUM(CASE WHEN LOWER(qv.final_qa_status) = 'match' THEN 1 ELSE 0 END) AS match_count,
                   SUM(CASE WHEN LOWER(qv.final_qa_status) = 'mismatch' THEN 1 ELSE 0 END) AS mismatch_count
            FROM %s.qa_validation_output qv
        """.formatted(schema)).append(commonJoins()).append("""
            WHERE qv.created_date >= NOW() - (?::interval)
        """);
        List<Object> params = new ArrayList<>(List.of(interval));
        appendFilters(sql, params, filters);
        sql.append(" GROUP BY DATE(qv.created_date) ORDER BY DATE(qv.created_date)");
        return jdbcTemplate.query(sql.toString(), params.toArray(), (rs, rowNum) ->
            new Object[]{ rs.getDate("date"), rs.getInt("match_count"), rs.getInt("mismatch_count") }
        );
    }

    @Override
    public List<Map<String,Object>> getMismatchByTypeUnion(String interval, Map<String,String> filters) {
        String from = "FROM %s.qa_validation_output qv".formatted(schema);
        String joins = commonJoins();
        String base = " %s %s WHERE qv.created_date >= NOW() - (?::interval) ".formatted(from, joins);

        StringBuilder filterSql = new StringBuilder();
        List<Object> fParams = new ArrayList<>();
        appendFilters(filterSql, fParams, filters);

        String sql = """
            SELECT type, cnt
            FROM (
              SELECT 'Quantity Mismatch'  AS type, COUNT(*)::bigint AS cnt %1$s AND LOWER(qv.qty_qa_status)  = 'mismatch' %2$s
              UNION ALL
              SELECT 'Price Mismatch'     AS type, COUNT(*)::bigint AS cnt %1$s AND LOWER(qv.price_qa_status)= 'mismatch' %2$s
              UNION ALL
              SELECT 'Time Mismatch'      AS type, COUNT(*)::bigint AS cnt %1$s AND LOWER(qv.time_qa_status) = 'mismatch' %2$s
            ) t
        """.formatted(base, filterSql.toString());

        List<Object> params = new ArrayList<>();
        // we now have 3 unions -> repeat interval + fParams 3 times
        for (int i = 0; i < 3; i++) {
            params.add(interval);
            params.addAll(fParams);
        }
        return jdbcTemplate.queryForList(sql, params.toArray());
    }

    @Override
    public List<Map<String,Object>> fetchRecords(String status, String interval, Map<String,String> filters) {
        StringBuilder sql = new StringBuilder("""
            SELECT qv.* FROM %s.qa_validation_output qv
        """.formatted(schema)).append(commonJoins()).append("""
            WHERE LOWER(qv.final_qa_status) = LOWER(?)
              AND qv.created_date >= NOW() - (?::interval)
        """);
        List<Object> params = new ArrayList<>(List.of(status.toLowerCase(), interval));
        appendFilters(sql, params, filters);
        sql.append(" ORDER BY qv.created_date DESC LIMIT 1000");
        return jdbcTemplate.queryForList(sql.toString(), params.toArray());
    }

    
    public long countFilteredBetween(String status, DashboardFilterDTO filters) {
        StringBuilder sql = new StringBuilder();
        List<Object> params = new ArrayList<>();
        
        sql.append("SELECT COUNT(*) FROM ").append(schema).append(".qa_validation_output qv");
        sql.append(commonJoins());
        sql.append(" WHERE 1=1");
        
        // Add date range filter
        if (filters.getStartDate() != null) {
            sql.append(" AND qv.created_date >= ?");
            params.add(filters.getStartDate());
        }
        if (filters.getEndDate() != null) {
            sql.append(" AND qv.created_date < ? + INTERVAL '1 day'");
            params.add(filters.getEndDate());
        }
        
        // Add status filter (match or mismatch)
        if ("match".equalsIgnoreCase(status)) {
            sql.append(" AND LOWER(qv.final_qa_status) = 'match'");
        } else if ("mismatch".equalsIgnoreCase(status)) {
            sql.append(" AND LOWER(qv.final_qa_status) = 'mismatch'");
        }
        
        // Apply other filters
        appendFilters(sql, params, filters.toMap());
        
        Long result = jdbcTemplate.queryForObject(sql.toString(), params.toArray(), Long.class);
        return result != null ? result : 0;
    }

    public double getAvgProcessingTimeBetween(DashboardFilterDTO filters) {
        StringBuilder sql = new StringBuilder();
        List<Object> params = new ArrayList<>();
        
        sql.append("SELECT AVG(EXTRACT(EPOCH FROM qv.time_difference)) ")
            .append("FROM ").append(schema).append(".qa_validation_output qv");
        sql.append(commonJoins());
        sql.append(" WHERE 1=1");
        
        if (filters.getStartDate() != null) {
            sql.append(" AND qv.created_date >= ?");
            params.add(filters.getStartDate());
        }
        if (filters.getEndDate() != null) {
            sql.append(" AND qv.created_date < ? + INTERVAL '1 day'");
            params.add(filters.getEndDate());
        }
        
        // Exclude null values
        sql.append(" AND qv.time_difference IS NOT NULL");
        
        appendFilters(sql, params, filters.toMap());
        
        Double result = jdbcTemplate.queryForObject(sql.toString(), params.toArray(), Double.class);
        return result != null ? result : 0.0;
    }

    // ---------------- Date-range ----------------
//    @Override
//    public long countFilteredBetween(String status, DashboardFilterDTO filters) {
//        StringBuilder sql = new StringBuilder("""
//            SELECT COUNT(*) FROM %s.qa_validation_output qv
//        """.formatted(schema)).append(commonJoins()).append("""
//            WHERE LOWER(qv.final_qa_status) = LOWER(?)
//              AND qv.created_date BETWEEN ? AND ?
//        """);
//        List<Object> params = new ArrayList<>(List.of(status.toLowerCase(), filters.getStartDate(), filters.getEndDate()));
//        appendFilters(sql, params, filters.toMap());
//        return jdbcTemplate.queryForObject(sql.toString(), params.toArray(), Long.class);
//    }

    @Override
    public Map<String,Object> getMatchRateWithCountsBetween(DashboardFilterDTO filters) {
        StringBuilder sql = new StringBuilder("""
            SELECT
              SUM(CASE WHEN LOWER(qv.final_qa_status) = 'match'    THEN 1 ELSE 0 END) AS match_count,
              SUM(CASE WHEN LOWER(qv.final_qa_status) = 'mismatch' THEN 1 ELSE 0 END) AS mismatch_count
            FROM %s.qa_validation_output qv
        """.formatted(schema)).append(commonJoins()).append("""
            WHERE qv.created_date BETWEEN ? AND ?
        """);
        List<Object> params = new ArrayList<>(List.of(filters.getStartDate(), filters.getEndDate()));
        appendFilters(sql, params, filters.toMap());
        return jdbcTemplate.queryForObject(sql.toString(), params.toArray(), (rs, rowNum) -> {
            int match = rs.getInt("match_count");
            int mismatch = rs.getInt("mismatch_count");
            int total = match + mismatch;
            double percent = total > 0 ? (match * 100.0 / total) : 0;
            return Map.of("change", 0, "matchCount", match, "mismatchCount", mismatch, "total", total,
                          "value", String.format("%.0f%%", percent));
        });
    }

    @Override
    public List<Object[]> getTrendBetween(DashboardFilterDTO filters) {
        StringBuilder sql = new StringBuilder("""
            SELECT DATE(qv.created_date) AS date,
                   SUM(CASE WHEN LOWER(qv.final_qa_status) = 'match' THEN 1 ELSE 0 END)    AS match_count,
                   SUM(CASE WHEN LOWER(qv.final_qa_status) = 'mismatch' THEN 1 ELSE 0 END) AS mismatch_count
            FROM %s.qa_validation_output qv
        """.formatted(schema)).append(commonJoins()).append("""
            WHERE qv.created_date BETWEEN ? AND ?
        """);
        List<Object> params = new ArrayList<>(List.of(filters.getStartDate(), filters.getEndDate()));
        appendFilters(sql, params, filters.toMap());
        sql.append(" GROUP BY DATE(qv.created_date) ORDER BY DATE(qv.created_date)");
        return jdbcTemplate.query(sql.toString(), params.toArray(), (rs, rowNum) ->
            new Object[]{ rs.getDate("date"), rs.getInt("match_count"), rs.getInt("mismatch_count") }
        );
    }
    
    @Override
    public List<Map<String,Object>> getMismatchByTypeUnionBetween(DashboardFilterDTO filters) {
        String from = "FROM %s.qa_validation_output qv".formatted(schema);
        String joins = commonJoins();
        String base = " %s %s WHERE qv.created_date BETWEEN ? AND ? ".formatted(from, joins);

        StringBuilder filterSql = new StringBuilder();
        List<Object> fParams = new ArrayList<>();
        appendFilters(filterSql, fParams, filters.toMap());

        String sql = """
            SELECT type, cnt
            FROM (
              SELECT 'Quantity Mismatch'  AS type, COUNT(*)::bigint AS cnt %1$s AND LOWER(qv.qty_qa_status)  = 'mismatch' %2$s
              UNION ALL
              SELECT 'Price Mismatch'     AS type, COUNT(*)::bigint AS cnt %1$s AND LOWER(qv.price_qa_status)= 'mismatch' %2$s
              UNION ALL
              SELECT 'Time Mismatch'      AS type, COUNT(*)::bigint AS cnt %1$s AND LOWER(qv.time_qa_status) = 'mismatch' %2$s
            ) t
        """.formatted(base, filterSql.toString());

        List<Object> params = new ArrayList<>();
        // 3 unions -> for each: startDate, endDate, then fParams
        for (int i = 0; i < 3; i++) {
            params.add(filters.getStartDate());
            params.add(filters.getEndDate());
            params.addAll(fParams);
        }
        return jdbcTemplate.queryForList(sql, params.toArray());
    }

    @Override
    public List<Map<String,Object>> fetchRecordsBetween(String status, DashboardFilterDTO filters) {
        StringBuilder sql = new StringBuilder("""
            SELECT qv.* FROM %s.qa_validation_output qv
        """.formatted(schema)).append(commonJoins()).append("""
            WHERE LOWER(qv.final_qa_status) = LOWER(?)
              AND qv.created_date BETWEEN ? AND ?
        """);
        List<Object> params = new ArrayList<>(List.of(status.toLowerCase(), filters.getStartDate(), filters.getEndDate()));
        appendFilters(sql, params, filters.toMap());
        sql.append(" ORDER BY qv.created_date DESC LIMIT 1000");
        return jdbcTemplate.queryForList(sql.toString(), params.toArray());
    }

    // ---------------- Filters ----------------
    private void appendFilters(StringBuilder sql, List<Object> params, Map<String,String> filters) {
        if (filters == null) return;
        if (filters.containsKey("department")) {
            sql.append(" AND d.dept_name = ? ");
            params.add(filters.get("department"));
        }
        if (filters.containsKey("rmname")) {
            sql.append(" AND (COALESCE(e.first_name,'') || ' ' || COALESCE(e.last_name,'')) ILIKE ? ");
            params.add("%" + filters.get("rmname") + "%");
        }
        if (filters.containsKey("product")) {
            sql.append(" AND p.product_name = ? ");
            params.add(filters.get("product"));
        }
        if (filters.containsKey("region")) {
            sql.append(" AND l.state = ? ");
            params.add(filters.get("region"));
        }
        if (filters.containsKey("calltype")) {
            sql.append(" AND LOWER(rd.call_type) = LOWER(?) ");
            params.add(filters.get("calltype"));
        }
    }
//    private void appendFilters(StringBuilder sql, List<Object> params, Map<String, Object> filters) {
//        if (filters == null) return;
//
//        Object dept = filters.get("department");
//        if (dept != null && !"all".equalsIgnoreCase(String.valueOf(dept))) {
//            sql.append(" AND d.dept_name = ? ");
//            params.add(dept);
//        }
//
//        Object rm = filters.get("rmname");
//        if (rm == null) rm = filters.get("rm_name");
//        if (rm != null && !"all".equalsIgnoreCase(String.valueOf(rm))) {
//            sql.append(" AND (COALESCE(e.first_name,'') || ' ' || COALESCE(e.last_name,'')) ILIKE ? ");
//            params.add("%" + rm + "%");
//        }
//
//        Object product = filters.get("product");
//        if (product != null && !"all".equalsIgnoreCase(String.valueOf(product))) {
//            sql.append(" AND p.product_name = ? ");
//            params.add(product);
//        }
//
//        Object region = filters.get("region");
//        if (region != null && !"all".equalsIgnoreCase(String.valueOf(region))) {
//            sql.append(" AND l.state = ? ");
//            params.add(region);
//        }
//
//        // Accept both calltype and call_type keys
//        Object callType = filters.get("calltype");
//        if (callType == null) callType = filters.get("call_type");
//        if (callType != null && !"all".equalsIgnoreCase(String.valueOf(callType))) {
//            // Repository currently checks rd.call_type in joins; keep alias as-is to avoid logic changes
//            sql.append(" AND LOWER(rd.call_type) = LOWER(?) ");
//            params.add(callType);
//        }
//    }
    // ---------------- Optional summaries ----------------
    @Override
    public List<Object[]> countMismatchByInstrument(String interval, Map<String,String> filters) {
        StringBuilder sql = new StringBuilder("""
            SELECT COALESCE(qv.instrument_name, 'Unknown') AS instrument,
                   COUNT(*)::bigint AS mismatch_count
            FROM %s.qa_validation_output qv
        """.formatted(schema)).append(commonJoins()).append("""
            WHERE qv.created_date >= NOW() - (?::interval)
              AND (
                   LOWER(qv.qty_qa_status)  = 'mismatch'
                OR LOWER(qv.price_qa_status)= 'mismatch'
                OR LOWER(qv.time_qa_status) = 'mismatch'
                OR qv.instrument_name IS DISTINCT FROM eq.instrument_name
              )
            GROUP BY COALESCE(qv.instrument_name, 'Unknown')
            ORDER BY mismatch_count DESC
        """);
        List<Object> params = new ArrayList<>(List.of(interval));
        appendFilters(sql, params, filters);
        return jdbcTemplate.query(sql.toString(), params.toArray(), (rs, rowNum) ->
            new Object[]{ rs.getString("instrument"), rs.getLong("mismatch_count") }
        );
    }

    @Override
    public Map<String,Object> getMatchRateWithCounts(LocalDate startDate, LocalDate endDate, Map<String,String> filters) {
        StringBuilder sql = new StringBuilder("""
            SELECT
              SUM(CASE WHEN LOWER(qv.final_qa_status) = 'match' THEN 1 ELSE 0 END) AS match_count,
              SUM(CASE WHEN LOWER(qv.final_qa_status) = 'mismatch' THEN 1 ELSE 0 END) AS mismatch_count
            FROM %s.qa_validation_output qv
        """.formatted(schema)).append(commonJoins()).append("""
            WHERE qv.created_date BETWEEN ? AND ?
        """);
        List<Object> params = new ArrayList<>(List.of(startDate, endDate));
        appendFilters(sql, params, filters);
        return jdbcTemplate.queryForObject(sql.toString(), params.toArray(), (rs, rowNum) -> {
            int match = rs.getInt("match_count");
            int mismatch = rs.getInt("mismatch_count");
            int total = match + mismatch;
            double percent = total > 0 ? (match * 100.0 / total) : 0;
            return Map.of("change", 0, "matchCount", match, "mismatchCount", mismatch, "total", total,
                          "value", String.format("%.0f%%", percent));
        });
    }

    @Override
    public List<Map<String,Object>> getMismatchByTypeUnion() {
        String from = "FROM %s.qa_validation_output qv".formatted(schema);
        String base = " %s %s WHERE 1=1 ".formatted(from, commonJoins());
        String sql = """
            SELECT type, cnt
            FROM (
              SELECT 'Quantity Mismatch'  AS type, COUNT(*)::bigint AS cnt %1$s AND LOWER(qv.qty_qa_status)  = 'mismatch'
              UNION ALL
              SELECT 'Price Mismatch'     AS type, COUNT(*)::bigint AS cnt %1$s AND LOWER(qv.price_qa_status)= 'mismatch'
              UNION ALL
              SELECT 'Instrument Mismatch'AS type, COUNT(*)::bigint AS cnt %1$s AND qv.instrument_name IS DISTINCT FROM eq.instrument_name
              UNION ALL
              SELECT 'Time Mismatch'      AS type, COUNT(*)::bigint AS cnt %1$s AND LOWER(qv.time_qa_status) = 'mismatch'
            ) t
        """.formatted(base);
        return jdbcTemplate.queryForList(sql);
    }
}
