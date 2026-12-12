import java.sql.Date;

public class Fixture {
    private int fixtureId;
    private int homeClubId;
    private int awayClubId;
    private Date matchDate;
    private String venue;
    private String matchStatus;   // Scheduled / Completed / Cancelled
    private Integer homeScore;    // null until the match is played
    private Integer awayScore;
    private String homeClubName;  // display only (JOIN)
    private String awayClubName;

    public Fixture() {}

    public Fixture(int homeClubId, int awayClubId, Date matchDate, String venue) {
        this.homeClubId = homeClubId; this.awayClubId = awayClubId;
        this.matchDate = matchDate; this.venue = venue; this.matchStatus = "Scheduled";
    }

    public int getFixtureId() { return fixtureId; }
    public void setFixtureId(int fixtureId) { this.fixtureId = fixtureId; }
    public int getHomeClubId() { return homeClubId; }
    public void setHomeClubId(int homeClubId) { this.homeClubId = homeClubId; }
    public int getAwayClubId() { return awayClubId; }
    public void setAwayClubId(int awayClubId) { this.awayClubId = awayClubId; }
    public Date getMatchDate() { return matchDate; }
    public void setMatchDate(Date matchDate) { this.matchDate = matchDate; }
    public String getVenue() { return venue; }
    public void setVenue(String venue) { this.venue = venue; }
    public String getMatchStatus() { return matchStatus; }
    public void setMatchStatus(String matchStatus) { this.matchStatus = matchStatus; }
    public Integer getHomeScore() { return homeScore; }
    public void setHomeScore(Integer homeScore) { this.homeScore = homeScore; }
    public Integer getAwayScore() { return awayScore; }
    public void setAwayScore(Integer awayScore) { this.awayScore = awayScore; }
    public void setHomeClubName(String n) { this.homeClubName = n; }
    public void setAwayClubName(String n) { this.awayClubName = n; }

    @Override
    public String toString() {
        String score = (homeScore == null || awayScore == null) ? "-" : homeScore + " : " + awayScore;
        return String.format("%-4d %-20s vs %-20s %-12s %-20s %-10s %-7s",
            fixtureId, homeClubName, awayClubName, matchDate, venue, matchStatus, score);
    }
}
