package com.redplutoanalytics.callpluto.repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

@Repository
public class AudioLibraryCustomRepositoryImpl implements AudioLibraryRepository {

    private final JdbcTemplate jdbcTemplate;
    private final String schema;

    public AudioLibraryCustomRepositoryImpl(JdbcTemplate jdbcTemplate,
            @Value("${spring.jpa.properties.hibernate.default_schema}") String schema) {
        this.jdbcTemplate = jdbcTemplate;
        this.schema = schema;
    }

    private boolean getBoolean(Object val) {
        if (val == null)
            return false;
        if (val instanceof Boolean)
            return (Boolean) val;
        return Boolean.parseBoolean(String.valueOf(val));
    }

    @Override
    public List<Map<String, Object>> findFilteredAudioFiles(Map<String, Object> filters) {

        StringBuilder query = new StringBuilder();
        query.append("""
                SELECT
                    co.call_order_details_id AS id,
                    co.recording_name AS recording_name,
                    co.recording_name AS file_name,
                    EXTRACT(EPOCH FROM (rd.end_time - rd.start_time)) AS duration_secs,
                    cs.call_transcribe AS transcript,
                    cs.call_translation AS translation,
                    TO_CHAR(co.order_placed_time, 'YYYY-MM-DD"T"HH24:MI:SS.MS') AS upload_date,
                    TO_CHAR(co.created_date, 'YYYY-MM-DD"T"HH24:MI:SS.MS') AS created_date,
                    COALESCE(e.first_name, '') || ' ' || COALESCE(e.last_name, '') AS rm_name,
                    cs.csat_score,
                    cs.positive_word_by_agent AS positive_words,
                    cs.negative_word_by_agent AS negative_words,
                    rd.call_type,
                    cs.call_summary AS summary,
                    cs.call_action_item AS action_item,
                    co.order_status AS status,
                    qa.final_qa_status AS qa_status
                FROM %s.call_order_details co
                LEFT JOIN %s.recording_details rd ON co.recording_name = rd.recording_name
                LEFT JOIN %s.recording_lvl_ai_output cs ON rd.recording_id = cs.recording_id
                LEFT JOIN %s.employee_details e ON rd.rm_id = e.rm_id
                LEFT JOIN %s.department_details d ON e.department_id = d.department_id
                LEFT JOIN %s.client_details cl ON rd.client_key = cl.client_key
                LEFT JOIN %s.location_details l ON cl.location_id = l.location_id
                LEFT JOIN %s.recording_trade_link rtl ON rd.recording_id = rtl.recording_id
                LEFT JOIN %s.trading_order_details t ON rtl.trading_order_details_id = t.trading_order_details_id
                LEFT JOIN %s.equity_details eq ON t.instrument_id = eq.instrument_id
                LEFT JOIN %s.product_details p ON t.product_details_id = p.product_details_id
                LEFT JOIN %s.qa_validation_output qa ON co.call_order_details_id = qa.call_order_details_id
                WHERE 1=1
                """.formatted(schema, schema, schema, schema, schema, schema, schema, schema, schema, schema, schema, schema));

        List<Object> params = new ArrayList<>();

        // Apply filters safely
        if (getBoolean(filters.get("mismatch"))) {
            query.append(" AND TRIM(UPPER(qa.final_qa_status)) = 'MISMATCH' ");
        }
        if (filters.get("rmName") != null && !filters.get("rmName").toString().isBlank()) {
            String rmName = filters.get("rmName").toString().trim();
            query.append("""
                AND TRIM(UPPER(COALESCE(e.first_name, '') || ' ' || COALESCE(e.last_name, ''))) 
                LIKE UPPER(?)
            """);
            params.add("%" + rmName + "%");
        }
        if (filters.get("region") != null && !filters.get("region").toString().isBlank()) {
            String region = filters.get("region").toString().trim();
            query.append(" AND TRIM(UPPER(l.state)) LIKE UPPER(?) ");
            params.add("%" + region + "%");
        }
        if (filters.get("department") != null && !filters.get("department").toString().isBlank()) {
            String dept = filters.get("department").toString().trim();
            query.append(" AND TRIM(UPPER(d.dept_name)) LIKE UPPER(?) ");
            params.add("%" + dept + "%");
        }
        if (filters.get("product") != null && !filters.get("product").toString().isBlank()) {
            String product = filters.get("product").toString().trim();
            query.append(" AND TRIM(UPPER(p.product_name)) LIKE UPPER(?) ");
            params.add("%" + product + "%");
        }
        if (filters.get("callType") != null && !filters.get("callType").toString().isBlank()) {
            String callType = filters.get("callType").toString().trim();
            query.append(" AND TRIM(UPPER(rd.call_type)) LIKE UPPER(?) ");
            params.add("%" + callType + "%");
        }

        return jdbcTemplate.query(query.toString(), params.toArray(), new RowMapper<Map<String, Object>>() {
            @Override
            public Map<String, Object> mapRow(ResultSet rs, int rowNum) throws SQLException {
                Map<String, Object> row = new HashMap<>();
                row.put("id", rs.getObject("id"));
                row.put("recordingName", rs.getString("recording_name"));
                row.put("fileName", rs.getString("file_name"));

                double durationSecs = rs.getDouble("duration_secs");
                String durationFormatted = String.format("%d:%02d", (int) durationSecs / 60, (int) durationSecs % 60);
                row.put("duration", durationFormatted);

                row.put("transcript", Optional.ofNullable(rs.getString("transcript")).orElse(""));
                row.put("translation", Optional.ofNullable(rs.getString("translation")).orElse(""));
                row.put("uploadDate", Optional.ofNullable(rs.getString("upload_date")).orElse(""));
                row.put("created_date", Optional.ofNullable(rs.getString("created_date")).orElse(""));
                row.put("rmName", Optional.ofNullable(rs.getString("rm_name")).orElse(""));
                row.put("csat_score", rs.getObject("csat_score"));
                row.put("positive_words", Optional.ofNullable(rs.getString("positive_words")).orElse(""));
                row.put("negative_words", Optional.ofNullable(rs.getString("negative_words")).orElse(""));
                row.put("call_type", Optional.ofNullable(rs.getString("call_type")).orElse(""));
                row.put("summary", Optional.ofNullable(rs.getString("summary")).orElse(""));
                row.put("action_item", Optional.ofNullable(rs.getString("action_item")).orElse(""));
                row.put("status", Optional.ofNullable(rs.getString("status")).orElse(""));
                row.put("qa_status", Optional.ofNullable(rs.getString("qa_status")).orElse(""));
                return row;
            }
        });
    }

    private final DateTimeFormatter[] parsers = new DateTimeFormatter[] {
            DateTimeFormatter.ISO_DATE_TIME,
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"),
            DateTimeFormatter.ISO_LOCAL_DATE_TIME
    };

    private String asString(Object o) {
        return o == null ? "" : o.toString().trim();
    }

    private Timestamp toTimestamp(String s) {
        if (s == null || s.trim().isEmpty())
            return null;
        s = s.trim();
        for (DateTimeFormatter fmt : parsers) {
            try {
                LocalDateTime ldt = LocalDateTime.parse(s, fmt);
                return Timestamp.valueOf(ldt);
            } catch (Exception ignored) {
            }
        }
        try {
            return Timestamp.valueOf(s);
        } catch (Exception e) {
            return null;
        }
    }

    private Double parseDoubleOrNull(String s) {
        if (s == null || s.isEmpty())
            return null;
        try {
            return Double.valueOf(s);
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    public void insertTradingOrder(Map<String, Object> row) {
        String sql = String.format("""
                INSERT INTO %s.trading_order_details
                (trading_order_details_id, client_key, rm_id, instrument_id, product_details_id,
                 quantity, price, transaction_type, stop_loss, target_price, order_status,
                 created_date, order_execution_time)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                ON CONFLICT (trading_order_details_id) DO UPDATE SET
                    client_key = EXCLUDED.client_key,
                    rm_id = EXCLUDED.rm_id,
                    instrument_id = EXCLUDED.instrument_id,
                    product_details_id = EXCLUDED.product_details_id,
                    quantity = EXCLUDED.quantity,
                    price = EXCLUDED.price,
                    transaction_type = EXCLUDED.transaction_type,
                    stop_loss = EXCLUDED.stop_loss,
                    target_price = EXCLUDED.target_price,
                    order_status = EXCLUDED.order_status,
                    created_date = EXCLUDED.created_date,
                    order_execution_time = EXCLUDED.order_execution_time
                """, schema);

        jdbcTemplate.update(sql,
                asString(row.get("trading_order_details_id")),
                asString(row.get("client_key")),
                asString(row.get("rm_id")),
                asString(row.get("instrument_id")),
                asString(row.get("product_details_id")),
                asString(row.get("quantity")),
                parseDoubleOrNull(asString(row.get("price"))),
                asString(row.get("transaction_type")),
                parseDoubleOrNull(asString(row.get("stop_loss"))),
                parseDoubleOrNull(asString(row.get("target_price"))),
                asString(row.get("order_status")),
                toTimestamp(asString(row.get("created_date"))),
                toTimestamp(asString(row.get("order_execution_time"))));
    }

    @Override
    public void insertRecordingDetails(Map<String, Object> row) {
        String checkSql = String.format("SELECT COUNT(*) FROM %s.recording_details WHERE recording_id = ?", schema);
        Integer count = jdbcTemplate.queryForObject(checkSql, Integer.class, asString(row.get("recording_id")));

        if (count != null && count > 0) {
            String updateSql = String.format("""
                    UPDATE %s.recording_details SET
                        recording_name = ?, client_key = ?, rm_id = ?,
                        call_type = ?, start_time = ?, end_time = ?, created_date = ?
                    WHERE recording_id = ?
                    """, schema);

            jdbcTemplate.update(updateSql,
                    asString(row.get("recording_name")),
                    asString(row.get("client_key")),
                    asString(row.get("rm_id")),
                    asString(row.get("call_type")),
                    toTimestamp(asString(row.get("start_time"))),
                    toTimestamp(asString(row.get("end_time"))),
                    toTimestamp(asString(row.get("created_date"))),
                    asString(row.get("recording_id")));
        } else {
            String insertSql = String.format("""
                    INSERT INTO %s.recording_details
                    (recording_id, recording_name, client_key, rm_id,
                     call_type, start_time, end_time, created_date)
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                    """, schema);

            jdbcTemplate.update(insertSql,
                    asString(row.get("recording_id")),
                    asString(row.get("recording_name")),
                    asString(row.get("client_key")),
                    asString(row.get("rm_id")),
                    asString(row.get("call_type")),
                    toTimestamp(asString(row.get("start_time"))),
                    toTimestamp(asString(row.get("end_time"))),
                    toTimestamp(asString(row.get("created_date"))));
        }
    }
}
