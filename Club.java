public class Club {
    private int clubId;
    private String clubName;
    private String sport;
    private String location;
    private String coachName;

    public Club() {}

    public Club(String clubName, String sport, String location, String coachName) {
        this.clubName = clubName; this.sport = sport; this.location = location; this.coachName = coachName;
    }

    public int getClubId() { return clubId; }
    public void setClubId(int clubId) { this.clubId = clubId; }
    public String getClubName() { return clubName; }
    public void setClubName(String clubName) { this.clubName = clubName; }
    public String getSport() { return sport; }
    public void setSport(String sport) { this.sport = sport; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public String getCoachName() { return coachName; }
    public void setCoachName(String coachName) { this.coachName = coachName; }

    @Override
    public String toString() {
        return String.format("%-4d %-22s %-12s %-15s %-18s", clubId, clubName, sport, location, coachName);
    }
}
