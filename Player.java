public class Player {
    private int playerId;
    private String playerName;
    private int age;
    private String gender;
    private String sport;
    private Integer clubId;      // null if player has no club
    private String position;
    private String clubName;     // filled by JOIN queries, display only

    public Player() {}

    public Player(String playerName, int age, String gender, String sport, Integer clubId, String position) {
        this.playerName = playerName; this.age = age; this.gender = gender;
        this.sport = sport; this.clubId = clubId; this.position = position;
    }

    public int getPlayerId() { return playerId; }
    public void setPlayerId(int playerId) { this.playerId = playerId; }
    public String getPlayerName() { return playerName; }
    public void setPlayerName(String playerName) { this.playerName = playerName; }
    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    public String getSport() { return sport; }
    public void setSport(String sport) { this.sport = sport; }
    public Integer getClubId() { return clubId; }
    public void setClubId(Integer clubId) { this.clubId = clubId; }
    public String getPosition() { return position; }
    public void setPosition(String position) { this.position = position; }
    public String getClubName() { return clubName; }
    public void setClubName(String clubName) { this.clubName = clubName; }

    @Override
    public String toString() {
        return String.format("%-4d %-20s %-4d %-8s %-12s %-20s %-12s",
            playerId, playerName, age, gender, sport, clubName == null ? "-" : clubName, position);
    }
}
