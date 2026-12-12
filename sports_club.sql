-- Sports Club Player Registry : MySQL schema + sample data
CREATE DATABASE IF NOT EXISTS sports_club;
USE sports_club;

DROP TABLE IF EXISTS fixtures;
DROP TABLE IF EXISTS players;
DROP TABLE IF EXISTS clubs;

CREATE TABLE clubs (
    club_id    INT AUTO_INCREMENT PRIMARY KEY,
    club_name  VARCHAR(100) NOT NULL UNIQUE,
    sport      VARCHAR(50)  NOT NULL,
    location   VARCHAR(100),
    coach_name VARCHAR(100)
);

CREATE TABLE players (
    player_id   INT AUTO_INCREMENT PRIMARY KEY,
    player_name VARCHAR(100) NOT NULL,
    age         INT CHECK (age > 0),
    gender      VARCHAR(10),
    sport       VARCHAR(50),
    club_id     INT NULL,
    position    VARCHAR(50),
    CONSTRAINT fk_player_club FOREIGN KEY (club_id)
        REFERENCES clubs(club_id) ON DELETE SET NULL ON UPDATE CASCADE
);

CREATE TABLE fixtures (
    fixture_id   INT AUTO_INCREMENT PRIMARY KEY,
    home_club_id INT NOT NULL,
    away_club_id INT NOT NULL,
    match_date   DATE NOT NULL,
    venue        VARCHAR(100),
    match_status VARCHAR(30) NOT NULL DEFAULT 'Scheduled',  -- Scheduled / Completed / Cancelled
    home_score   INT NULL,
    away_score   INT NULL,
    CONSTRAINT fk_fix_home FOREIGN KEY (home_club_id) REFERENCES clubs(club_id) ON DELETE CASCADE,
    CONSTRAINT fk_fix_away FOREIGN KEY (away_club_id) REFERENCES clubs(club_id) ON DELETE CASCADE,
    CONSTRAINT chk_diff_clubs CHECK (home_club_id <> away_club_id)
);

-- Sample data
INSERT INTO clubs (club_name, sport, location, coach_name) VALUES
('Mysuru Warriors', 'Football', 'Mysuru', 'Ravi Kumar'),
('Bengaluru Strikers', 'Football', 'Bengaluru', 'Arjun Rao'),
('Coorg Hawks', 'Football', 'Madikeri', 'Suresh Nair');

INSERT INTO players (player_name, age, gender, sport, club_id, position) VALUES
('Karthik Gowda', 24, 'Male', 'Football', 1, 'Forward'),
('Anil Shetty', 27, 'Male', 'Football', 1, 'Goalkeeper'),
('Rohit Sharma', 22, 'Male', 'Football', 2, 'Midfielder'),
('Deepak Nair', 29, 'Male', 'Football', 3, 'Defender');

INSERT INTO fixtures (home_club_id, away_club_id, match_date, venue, match_status, home_score, away_score) VALUES
(1, 2, '2026-12-05', 'Chamundi Stadium', 'Scheduled', NULL, NULL),
(2, 3, '2026-10-20', 'Kanteerava Stadium', 'Completed', 2, 1);
