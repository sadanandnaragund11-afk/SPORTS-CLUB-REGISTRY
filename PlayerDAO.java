import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PlayerDAO {

    private static final String SELECT_WITH_CLUB =
        "SELECT p.*, c.club_name FROM players p LEFT JOIN clubs c ON p.club_id = c.club_id ";

    // CREATE
    public int addPlayer(Player p) throws SQLException {
        String sql = "INSERT INTO players (player_name, age, gender, sport, club_id, position) VALUES (?,?,?,?,?,?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, p.getPlayerName());
            ps.setInt(2, p.getAge());
            ps.setString(3, p.getGender());
            ps.setString(4, p.getSport());
            if (p.getClubId() == null) ps.setNull(5, Types.INTEGER); else ps.setInt(5, p.getClubId());
            ps.setString(6, p.getPosition());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) { return rs.next() ? rs.getInt(1) : -1; }
        }
    }

    // READ (all)
    public List<Player> getAllPlayers() throws SQLException {
        return query(SELECT_WITH_CLUB + "ORDER BY p.player_id", null);
    }

    // READ (by club)
    public List<Player> getPlayersByClub(int clubId) throws SQLException {
        return query(SELECT_WITH_CLUB + "WHERE p.club_id = ? ORDER BY p.player_id", clubId);
    }

    // READ (one)
    public Player getPlayerById(int id) throws SQLException {
        List<Player> r = query(SELECT_WITH_CLUB + "WHERE p.player_id = ?", id);
        return r.isEmpty() ? null : r.get(0);
    }

    // UPDATE
    public boolean updatePlayer(Player p) throws SQLException {
        String sql = "UPDATE players SET player_name=?, age=?, gender=?, sport=?, club_id=?, position=? WHERE player_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getPlayerName());
            ps.setInt(2, p.getAge());
            ps.setString(3, p.getGender());
            ps.setString(4, p.getSport());
            if (p.getClubId() == null) ps.setNull(5, Types.INTEGER); else ps.setInt(5, p.getClubId());
            ps.setString(6, p.getPosition());
            ps.setInt(7, p.getPlayerId());
            return ps.executeUpdate() > 0;
        }
    }

    // DELETE
    public boolean deletePlayer(int id) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM players WHERE player_id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private List<Player> query(String sql, Integer param) throws SQLException {
        List<Player> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (param != null) ps.setInt(1, param);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Player p = new Player();
                    p.setPlayerId(rs.getInt("player_id"));
                    p.setPlayerName(rs.getString("player_name"));
                    p.setAge(rs.getInt("age"));
                    p.setGender(rs.getString("gender"));
                    p.setSport(rs.getString("sport"));
                    int cid = rs.getInt("club_id");
                    p.setClubId(rs.wasNull() ? null : cid);
                    p.setPosition(rs.getString("position"));
                    p.setClubName(rs.getString("club_name"));
                    list.add(p);
                }
            }
        }
        return list;
    }
}
