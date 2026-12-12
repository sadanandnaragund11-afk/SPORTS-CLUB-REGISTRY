import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FixtureDAO {

    private static final String SELECT_WITH_NAMES =
        "SELECT f.*, h.club_name AS home_name, a.club_name AS away_name FROM fixtures f " +
        "JOIN clubs h ON f.home_club_id = h.club_id JOIN clubs a ON f.away_club_id = a.club_id ";

    // CREATE
    public int scheduleFixture(Fixture f) throws SQLException {
        String sql = "INSERT INTO fixtures (home_club_id, away_club_id, match_date, venue, match_status) VALUES (?,?,?,?,'Scheduled')";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, f.getHomeClubId());
            ps.setInt(2, f.getAwayClubId());
            ps.setDate(3, f.getMatchDate());
            ps.setString(4, f.getVenue());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) { return rs.next() ? rs.getInt(1) : -1; }
        }
    }

    // READ
    public List<Fixture> getAllFixtures() throws SQLException {
        return query(SELECT_WITH_NAMES + "ORDER BY f.match_date", null);
    }

    /** status: "Scheduled" (upcoming), "Completed" or "Cancelled" */
    public List<Fixture> getFixturesByStatus(String status) throws SQLException {
        return query(SELECT_WITH_NAMES + "WHERE f.match_status = ? ORDER BY f.match_date", status);
    }

    // UPDATE: reschedule
    public boolean updateSchedule(int fixtureId, Date newDate, String newVenue) throws SQLException {
        String sql = "UPDATE fixtures SET match_date=?, venue=? WHERE fixture_id=? AND match_status='Scheduled'";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDate(1, newDate);
            ps.setString(2, newVenue);
            ps.setInt(3, fixtureId);
            return ps.executeUpdate() > 0;
        }
    }

    // UPDATE: record result
    public boolean recordResult(int fixtureId, int homeScore, int awayScore) throws SQLException {
        String sql = "UPDATE fixtures SET home_score=?, away_score=?, match_status='Completed' WHERE fixture_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, homeScore);
            ps.setInt(2, awayScore);
            ps.setInt(3, fixtureId);
            return ps.executeUpdate() > 0;
        }
    }

    // UPDATE: cancel
    public boolean cancelFixture(int fixtureId) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                 "UPDATE fixtures SET match_status='Cancelled' WHERE fixture_id=? AND match_status='Scheduled'")) {
            ps.setInt(1, fixtureId);
            return ps.executeUpdate() > 0;
        }
    }

    // DELETE
    public boolean deleteFixture(int fixtureId) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM fixtures WHERE fixture_id = ?")) {
            ps.setInt(1, fixtureId);
            return ps.executeUpdate() > 0;
        }
    }

    private List<Fixture> query(String sql, String param) throws SQLException {
        List<Fixture> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (param != null) ps.setString(1, param);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Fixture f = new Fixture();
                    f.setFixtureId(rs.getInt("fixture_id"));
                    f.setHomeClubId(rs.getInt("home_club_id"));
                    f.setAwayClubId(rs.getInt("away_club_id"));
                    f.setMatchDate(rs.getDate("match_date"));
                    f.setVenue(rs.getString("venue"));
                    f.setMatchStatus(rs.getString("match_status"));
                    int hs = rs.getInt("home_score"); f.setHomeScore(rs.wasNull() ? null : hs);
                    int as = rs.getInt("away_score"); f.setAwayScore(rs.wasNull() ? null : as);
                    f.setHomeClubName(rs.getString("home_name"));
                    f.setAwayClubName(rs.getString("away_name"));
                    list.add(f);
                }
            }
        }
        return list;
    }
}
