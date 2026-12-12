import java.sql.Date;
import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

/** Console menu for the Sports Club Player Registry. */
public class Main {
    private static final Scanner sc = new Scanner(System.in);
    private static final PlayerDAO playerDAO = new PlayerDAO();
    private static final ClubDAO clubDAO = new ClubDAO();
    private static final FixtureDAO fixtureDAO = new FixtureDAO();

    public static void main(String[] args) {
        // Fail fast if the DB is unreachable
        try (var c = DBConnection.getConnection()) {
            System.out.println("Connected to MySQL successfully.");
        } catch (SQLException e) {
            System.out.println("Cannot connect to database: " + e.getMessage());
            System.out.println("Check MySQL is running, sports_club.sql is imported, and DB_USER/DB_PASSWORD are correct.");
            return;
        }

        boolean running = true;
        while (running) {
            System.out.println("\n===== SPORTS CLUB PLAYER REGISTRY =====");
            System.out.println("1. Player Management");
            System.out.println("2. Club Management");
            System.out.println("3. Fixture Management");
            System.out.println("0. Exit");
            switch (readInt("Choose: ")) {
                case 1 -> playerMenu();
                case 2 -> clubMenu();
                case 3 -> fixtureMenu();
                case 0 -> running = false;
                default -> System.out.println("Invalid choice.");
            }
        }
        System.out.println("Goodbye!");
    }

    // ---------------- PLAYERS ----------------
    private static void playerMenu() {
        System.out.println("\n--- Players ---");
        System.out.println("1. Add player  2. View all  3. View by club  4. Update  5. Delete  0. Back");
        try {
            switch (readInt("Choose: ")) {
                case 1 -> {
                    String name = readString("Name: ");
                    int age = readInt("Age: ");
                    String gender = readString("Gender: ");
                    String sport = readString("Sport: ");
                    Integer clubId = readOptionalInt("Club ID (blank for none): ");
                    String pos = readString("Position: ");
                    int id = playerDAO.addPlayer(new Player(name, age, gender, sport, clubId, pos));
                    System.out.println("Player added with ID " + id);
                }
                case 2 -> printPlayers(playerDAO.getAllPlayers());
                case 3 -> printPlayers(playerDAO.getPlayersByClub(readInt("Club ID: ")));
                case 4 -> {
                    Player p = playerDAO.getPlayerById(readInt("Player ID to update: "));
                    if (p == null) { System.out.println("Player not found."); return; }
                    System.out.println("Press Enter to keep the current value.");
                    p.setPlayerName(readKeep("Name [" + p.getPlayerName() + "]: ", p.getPlayerName()));
                    String age = readKeep("Age [" + p.getAge() + "]: ", String.valueOf(p.getAge()));
                    p.setAge(Integer.parseInt(age));
                    p.setGender(readKeep("Gender [" + p.getGender() + "]: ", p.getGender()));
                    p.setSport(readKeep("Sport [" + p.getSport() + "]: ", p.getSport()));
                    String cid = readKeep("Club ID [" + p.getClubId() + "] (type 0 to remove club): ",
                                          p.getClubId() == null ? "0" : String.valueOf(p.getClubId()));
                    p.setClubId(cid.equals("0") ? null : Integer.parseInt(cid));
                    p.setPosition(readKeep("Position [" + p.getPosition() + "]: ", p.getPosition()));
                    System.out.println(playerDAO.updatePlayer(p) ? "Player updated." : "Update failed.");
                }
                case 5 -> System.out.println(playerDAO.deletePlayer(readInt("Player ID to delete: "))
                        ? "Player deleted." : "Player not found.");
                default -> { }
            }
        } catch (SQLException | NumberFormatException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void printPlayers(List<Player> list) {
        if (list.isEmpty()) { System.out.println("No players found."); return; }
        System.out.printf("%-4s %-20s %-4s %-8s %-12s %-20s %-12s%n", "ID", "Name", "Age", "Gender", "Sport", "Club", "Position");
        list.forEach(System.out::println);
    }

    // ---------------- CLUBS ----------------
    private static void clubMenu() {
        System.out.println("\n--- Clubs ---");
        System.out.println("1. Register club  2. View all  3. Update  4. Delete  0. Back");
        try {
            switch (readInt("Choose: ")) {
                case 1 -> {
                    Club c = new Club(readString("Club name: "), readString("Sport: "),
                                      readString("Location: "), readString("Coach: "));
                    System.out.println("Club registered with ID " + clubDAO.addClub(c));
                }
                case 2 -> {
                    List<Club> list = clubDAO.getAllClubs();
                    if (list.isEmpty()) { System.out.println("No clubs found."); return; }
                    System.out.printf("%-4s %-22s %-12s %-15s %-18s%n", "ID", "Club", "Sport", "Location", "Coach");
                    list.forEach(System.out::println);
                }
                case 3 -> {
                    Club c = clubDAO.getClubById(readInt("Club ID to update: "));
                    if (c == null) { System.out.println("Club not found."); return; }
                    System.out.println("Press Enter to keep the current value.");
                    c.setClubName(readKeep("Name [" + c.getClubName() + "]: ", c.getClubName()));
                    c.setSport(readKeep("Sport [" + c.getSport() + "]: ", c.getSport()));
                    c.setLocation(readKeep("Location [" + c.getLocation() + "]: ", c.getLocation()));
                    c.setCoachName(readKeep("Coach [" + c.getCoachName() + "]: ", c.getCoachName()));
                    System.out.println(clubDAO.updateClub(c) ? "Club updated." : "Update failed.");
                }
                case 4 -> {
                    System.out.println("Warning: deleting a club also deletes its fixtures; its players become club-less.");
                    if (readString("Type YES to confirm: ").equals("YES"))
                        System.out.println(clubDAO.deleteClub(readInt("Club ID to delete: ")) ? "Club deleted." : "Club not found.");
                }
                default -> { }
            }
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // ---------------- FIXTURES ----------------
    private static void fixtureMenu() {
        System.out.println("\n--- Fixtures ---");
        System.out.println("1. Schedule  2. View all  3. Upcoming  4. Completed  5. Record result");
        System.out.println("6. Reschedule  7. Cancel  8. Delete  0. Back");
        try {
            switch (readInt("Choose: ")) {
                case 1 -> {
                    int home = readInt("Home club ID: ");
                    int away = readInt("Away club ID: ");
                    if (home == away) { System.out.println("A club cannot play itself."); return; }
                    Date date = Date.valueOf(readString("Match date (yyyy-mm-dd): "));
                    String venue = readString("Venue: ");
                    System.out.println("Fixture scheduled with ID " + fixtureDAO.scheduleFixture(new Fixture(home, away, date, venue)));
                }
                case 2 -> printFixtures(fixtureDAO.getAllFixtures());
                case 3 -> printFixtures(fixtureDAO.getFixturesByStatus("Scheduled"));
                case 4 -> printFixtures(fixtureDAO.getFixturesByStatus("Completed"));
                case 5 -> {
                    int id = readInt("Fixture ID: ");
                    int hs = readInt("Home score: ");
                    int as = readInt("Away score: ");
                    System.out.println(fixtureDAO.recordResult(id, hs, as) ? "Result saved." : "Fixture not found.");
                }
                case 6 -> {
                    int id = readInt("Fixture ID: ");
                    Date date = Date.valueOf(readString("New date (yyyy-mm-dd): "));
                    String venue = readString("New venue: ");
                    System.out.println(fixtureDAO.updateSchedule(id, date, venue) ? "Rescheduled."
                            : "Not found, or match is no longer 'Scheduled'.");
                }
                case 7 -> System.out.println(fixtureDAO.cancelFixture(readInt("Fixture ID: "))
                        ? "Fixture cancelled." : "Not found, or match is no longer 'Scheduled'.");
                case 8 -> System.out.println(fixtureDAO.deleteFixture(readInt("Fixture ID: "))
                        ? "Fixture deleted." : "Fixture not found.");
                default -> { }
            }
        } catch (SQLException | IllegalArgumentException e) {   // includes bad date format
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void printFixtures(List<Fixture> list) {
        if (list.isEmpty()) { System.out.println("No fixtures found."); return; }
        System.out.printf("%-4s %-20s    %-20s %-12s %-20s %-10s %-7s%n", "ID", "Home", "Away", "Date", "Venue", "Status", "Score");
        list.forEach(System.out::println);
    }

    // ---------------- INPUT HELPERS ----------------
    private static String readString(String prompt) {
        System.out.print(prompt);
        return sc.nextLine().trim();
    }

    private static String readKeep(String prompt, String current) {
        String s = readString(prompt);
        return s.isEmpty() ? current : s;
    }

    private static int readInt(String prompt) {
        while (true) {
            try { return Integer.parseInt(readString(prompt)); }
            catch (NumberFormatException e) { System.out.println("Please enter a valid number."); }
        }
    }

    private static Integer readOptionalInt(String prompt) {
        while (true) {
            String s = readString(prompt);
            if (s.isEmpty()) return null;
            try { return Integer.parseInt(s); }
            catch (NumberFormatException e) { System.out.println("Please enter a valid number or leave blank."); }
        }
    }
}
