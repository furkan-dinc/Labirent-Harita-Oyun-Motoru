package io;

import model.Cell;
import model.MazeGrid;
import model.ScoreRecord;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class CsvManager {

    public static List<MazeGrid> loadMaps(String filePath) {
        List<MazeGrid> maps = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line = br.readLine(); // başlık satırını atla
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split(",");
                int id = Integer.parseInt(parts[0].trim());
                String name = parts[1].trim();
                int rows = Integer.parseInt(parts[2].trim());
                int cols = Integer.parseInt(parts[3].trim());
                int sr = Integer.parseInt(parts[4].trim());
                int sc = Integer.parseInt(parts[5].trim());
                int er = Integer.parseInt(parts[6].trim());
                int ec = Integer.parseInt(parts[7].trim());

                MazeGrid maze = new MazeGrid(id, name, rows, cols, sr, sc, er, ec);
                String[] rowStrings = parts[8].trim().split("\\|");
                for (int r = 0; r < rows; r++) {
                    String[] cellVals = rowStrings[r].split(";");
                    for (int c = 0; c < cols; c++) {
                        int type = Integer.parseInt(cellVals[c].trim());
                        maze.grid[r][c] = new Cell(r, c, type);
                    }
                }
                maps.add(maze);
            }
        } catch (Exception e) {
            System.err.println("Harita okuma hatası: " + e.getMessage());
        }
        return maps;
    }

    public static List<ScoreRecord> loadScores(String filePath) {
        List<ScoreRecord> scores = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line = br.readLine();
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split(",");
                scores.add(new ScoreRecord(
                        Integer.parseInt(parts[0].trim()),
                        parts[1].trim(),
                        parts[2].trim(),
                        parts[3].trim(),
                        Integer.parseInt(parts[4].trim()),
                        Integer.parseInt(parts[5].trim()),
                        Long.parseLong(parts[6].trim())
                ));
            }
        } catch (Exception e) {
            System.err.println("Skor okuma hatası: " + e.getMessage());
        }
        return scores;
    }

    public static void appendScore(String filePath, ScoreRecord record) {
        try (FileWriter fw = new FileWriter(filePath, true);
             BufferedWriter bw = new BufferedWriter(fw)) {
            bw.write(String.format("%d,%s,%s,%s,%d,%d,%d%n",
                    record.scoreId, record.playerName, record.mapName,
                    record.algorithm, record.steps, record.totalCost, record.timeMicros));
        } catch (IOException e) {
            System.err.println("Skor kaydetme hatası: " + e.getMessage());
        }
    }
}
