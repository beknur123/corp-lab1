package persistence;

import dto.TicketResponse;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class TicketJdbc {
    private final JdbcTemplate jdbc;

    public TicketJdbc(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public void insert(UUID id, String businessKey, String status, String title) {
        jdbc.update("""
            INSERT INTO ticket (id, business_key, status, title)
            VALUES (?, ?, ?, ?)
            """, id, businessKey, status, title);
    }

    public int count(String businessKey) {
        Integer n = jdbc.queryForObject(
            "SELECT count(*) FROM ticket WHERE business_key = ?",
            Integer.class,
            businessKey);
        return n == null ? 0 : n;
    }

    public Optional<TicketResponse> findById(UUID id) {
        List<TicketResponse> rows = jdbc.query(
            """
            SELECT id, business_key, status, title
            FROM ticket
            WHERE id = ?
            """,
            (rs, rowNum) -> new TicketResponse(
                rs.getObject("id", UUID.class),
                rs.getString("business_key"),
                rs.getString("status"),
                rs.getString("title")
            ),
            id
        );
        return rows.stream().findFirst();
    }

    public int updateStatus(UUID id, String status) {
        return jdbc.update("""
            UPDATE ticket
            SET status = ?
            WHERE id = ?
            """, status, id);
    }
}