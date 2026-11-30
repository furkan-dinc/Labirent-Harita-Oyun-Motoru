package model;

public class ScoreRecord {
    public int scoreId;
    public String playerName;
    public String mapName;
    public String algorithm;
    public int steps;
    public int totalCost;
    public long timeMicros;

    public ScoreRecord(int scoreId, String playerName, String mapName,
                       String algorithm, int steps, int totalCost, long timeMicros) {
        this.scoreId = scoreId;
        this.playerName = playerName;
        this.mapName = mapName;
        this.algorithm = algorithm;
        this.steps = steps;
        this.totalCost = totalCost;
        this.timeMicros = timeMicros;
    }

    public int calculateScore() {
        int raw = 1000 - (totalCost * 10) - (steps * 5);
        return Math.max(raw, 50);
    }

    @Override
    public String toString() {
        return String.format("#%d | %-8s | %-20s | %-8s | Adım: %2d | Maliyet: %2d | Süre: %4d µs | Skor: %d",
                scoreId, playerName, mapName, algorithm, steps, totalCost, timeMicros, calculateScore());
    }
}

