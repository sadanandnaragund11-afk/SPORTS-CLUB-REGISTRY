import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ClubDAO {

    // CREATE
    public int addClub(Club c) throws SQLException {
        String sql = "INSERT INTO clubs (club_name, sport, location, coach_name) VALUES (?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, c.getClubName());
            ps.setString(2, c.getSport());
            ps.setString(3, c.getLocation());
            ps.setString(4, c.getCoachName());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) { return rs.next() ? rs.getInt(1) : -1; }
        }
    }

    // READ (all)
    public List<Club> getAllClubs() throws SQLException {
        List<Club> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM clubs ORDER BY club_id")) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    // READ (one)
    public Club getClubById(int id) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM clubs WHERE club_id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? map(rs) : null; }
        }
    }

    // UPDATE
    public boolean updateClub(Club c) throws SQLException {
        String sql = "UPDATE clubs SET club_name=?, sport=?, location=?, coach_name=? WHERE club_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, c.getClubName());
            ps.setString(2, c.getSport());
            ps.setString(3, c.getLocation());
            ps.setString(4, c.getCoachName());
            ps.setInt(5, c.getClubId());
            return ps.executeUpdate() > 0;
        }
    }

    // DELETE (players become club-less; the club's fixtures are removed by ON DELETE CASCADE)
    public boolean deleteClub(int id) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM clubs WHERE club_id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private Club map(ResultSet rs) throws SQLException {
        Club c = new Club(rs.getString("club_name"), rs.getString("sport"),
                          rs.getString("location"), rs.getString("coach_name"));
        c.setClubId(rs.getInt("club_id"));
        return c;
    }
}
