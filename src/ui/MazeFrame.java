package ui;

import algorithms.MazeGenerator;
import algorithms.PathFinder;
import algorithms.PathFinder.SearchResult;
import algorithms.SortAndSearch;
import datastructures.AVLTree;
import datastructures.CustomStack;
import io.CsvManager;
import model.Cell;
import model.MazeGrid;
import model.MoveAction;
import model.ScoreRecord;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class MazeFrame extends JFrame {
    private static final String MAPS_CSV = "data/maps.csv";
    private static final String SCORES_CSV = "data/scores.csv";

    private List<MazeGrid> loadedMaps;
    private MazeGrid currentMaze;
    private AVLTree scoreTree;
    private CustomStack<MoveAction> undoStack;

    private Set<Cell> animatedVisited = new HashSet<>();
    private List<Cell> finalPath = null;
    private Timer animationTimer;

    private MazePanel mazePanel;
    private JLabel statusLabel;
    private JComboBox<String> mapSelector;
    private JComboBox<String> modeSelector;
    private JComboBox<String> sortSelector;
    private JTextField playerField;
    private JTextField searchIdField;
    private DefaultTableModel tableModel;
    private int nextScoreId = 106;

    public MazeFrame() {
        setTitle("Labirent Kaçışı & Akıllı Navigasyon Motoru");
        setSize(1080, 680);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        undoStack = new CustomStack<>();
        scoreTree = new AVLTree();
        loadedMaps = CsvManager.loadMaps(MAPS_CSV);
        List<ScoreRecord> initialScores = CsvManager.loadScores(SCORES_CSV);
        for (ScoreRecord sr : initialScores) {
            scoreTree.insert(sr);
            if (sr.scoreId >= nextScoreId) nextScoreId = sr.scoreId + 1;
        }

        currentMaze = loadedMaps.isEmpty()
                ? MazeGenerator.generatePrimMaze(15, 15, "Rastgele_Harita_15x15")
                : cloneMaze(loadedMaps.get(0));

        initTopBar();
        initMazeArea();
        initRightSide();
        refreshScoreTable();
    }

    private void initTopBar() {
        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        topBar.setBackground(new Color(30, 34, 42));

        JLabel lblMap = new JLabel("Harita:");
        lblMap.setForeground(Color.WHITE);
        mapSelector = new JComboBox<>();
        for (MazeGrid m : loadedMaps) mapSelector.addItem(m.mapName);
        mapSelector.addActionListener(e -> {
            int idx = mapSelector.getSelectedIndex();
            if (idx >= 0 && idx < loadedMaps.size()) {
                stopAnimation();
                currentMaze = cloneMaze(loadedMaps.get(idx));
                undoStack.clear();
                clearOverlay();
                setStatus("Harita seçildi: " + currentMaze.mapName);
            }
        });

        JButton btnNewMap = new JButton("Yeni Labirent Üret");
        btnNewMap.addActionListener(e -> {
            stopAnimation();
            currentMaze = MazeGenerator.generatePrimMaze(15, 15, "Ozel_Labirent_15x15");
            undoStack.clear();
            clearOverlay();
            setStatus("Yeni rastgele labirent oluşturuldu!");
        });

        JButton btnUndo = new JButton("Hamleyi Geri Al");
        btnUndo.addActionListener(e -> undoLastEdit());

        JLabel lblPlayer = new JLabel("Oyuncu:");
        lblPlayer.setForeground(Color.WHITE);
        playerField = new JTextField("Furkan", 8);

        topBar.add(lblMap);
        topBar.add(mapSelector);
        topBar.add(btnNewMap);
        topBar.add(btnUndo);
        topBar.add(lblPlayer);
        topBar.add(playerField);

        add(topBar, BorderLayout.NORTH);
    }

    private void initMazeArea() {
        mazePanel = new MazePanel();
        mazePanel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 5));
        add(mazePanel, BorderLayout.CENTER);
    }

    private void initRightSide() {
        JPanel rightPanel = new JPanel(new BorderLayout(8, 10));
        rightPanel.setPreferredSize(new Dimension(430, 0));
        rightPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 10));

        // 1. Üst Kart: Oyun Kontrolü
        JPanel controlCard = new JPanel(new GridLayout(3, 1, 6, 6));
        controlCard.setBorder(BorderFactory.createTitledBorder("Navigasyon & Oyun Kontrolü"));

        JPanel modeRow = new JPanel(new BorderLayout(6, 0));
        modeRow.add(new JLabel("Rota Modu:"), BorderLayout.WEST);
        modeSelector = new JComboBox<>(new String[]{
                "En Akıllı Yol (A*)",
                "En Ucuz Yol (Dijkstra)",
                "En Az Adım (BFS)",
                "Derinlik Keşfi (DFS)"
        });
        modeRow.add(modeSelector, BorderLayout.CENTER);

        JPanel actionRow = new JPanel(new GridLayout(1, 2, 6, 0));
        JButton btnSolve = new JButton("Çıkış Yolunu Bul");
        btnSolve.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnSolve.addActionListener(e -> startSelectedMode());

        JButton btnCompare = new JButton("Modları Kıyasla");
        btnCompare.addActionListener(e -> compareModesDialog());
        actionRow.add(btnSolve);
        actionRow.add(btnCompare);

        statusLabel = new JLabel("Hazır! Haritada karelere tıklayıp engel koyabilirsin.");
        statusLabel.setForeground(new Color(25, 118, 210));
        statusLabel.setFont(new Font("SansSerif", Font.BOLD, 12));

        controlCard.add(modeRow);
        controlCard.add(actionRow);
        controlCard.add(statusLabel);

        // 2. Orta Kart: Temiz Skor Tablosu
        JPanel scoreCard = new JPanel(new BorderLayout(6, 6));
        scoreCard.setBorder(BorderFactory.createTitledBorder("Skor Tablosu"));

        JPanel filterRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        sortSelector = new JComboBox<>(new String[]{
                "Kayıt Sırası (AVL)",
                "En Yüksek Skor (QuickSort)",
                "En Hızlı Süre (MergeSort)"
        });
        sortSelector.addActionListener(e -> refreshScoreTable());

        searchIdField = new JTextField(4);
        JButton btnSearch = new JButton("ID Bul");
        btnSearch.addActionListener(e -> findScoreById());

        filterRow.add(sortSelector);
        filterRow.add(new JLabel("ID:"));
        filterRow.add(searchIdField);
        filterRow.add(btnSearch);

        String[] cols = {"ID", "Oyuncu", "Mod", "Adım", "Maliyet", "Süre(µs)", "Skor"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable scoreTable = new JTable(tableModel);
        scoreTable.setRowHeight(22);
        JScrollPane tableScroll = new JScrollPane(scoreTable);

        scoreCard.add(filterRow, BorderLayout.NORTH);
        scoreCard.add(tableScroll, BorderLayout.CENTER);

        // 3. Alt Bilgi
        JLabel legend = new JLabel("<html><b>Renk Rehberi:</b> Yeşil: Başlangıç | Kırmızı: Çıkış | Koyu: Duvar | Kahve: Bataklık (+5) | Sarı: Rota</html>");
        legend.setFont(new Font("SansSerif", Font.PLAIN, 11));

        rightPanel.add(controlCard, BorderLayout.NORTH);
        rightPanel.add(scoreCard, BorderLayout.CENTER);
        rightPanel.add(legend, BorderLayout.SOUTH);

        add(rightPanel, BorderLayout.EAST);
    }

    private void startSelectedMode() {
        stopAnimation();
        clearOverlay();

        int idx = modeSelector.getSelectedIndex();
        SearchResult res;
        if (idx == 0) res = PathFinder.solveAStar(currentMaze);
        else if (idx == 1) res = PathFinder.solveDijkstra(currentMaze);
        else if (idx == 2) res = PathFinder.solveBFS(currentMaze);
        else res = PathFinder.solveDFS(currentMaze);

        if (res.path.isEmpty()) {
            setStatus("Çıkışa ulaşan bir yol bulunamadı!");
            return;
        }

        String player = playerField.getText().trim().isEmpty() ? "Oyuncu" : playerField.getText().trim();
        ScoreRecord record = new ScoreRecord(nextScoreId++, player, currentMaze.mapName,
                res.algorithmName, res.path.size() - 1, res.totalCost, res.durationMicros);
        scoreTree.insert(record);
        CsvManager.appendScore(SCORES_CSV, record);
        refreshScoreTable();

        setStatus(String.format("Tamamlandı! Adım: %d | Maliyet: %d | Kazanılan Skor: %d",
                res.path.size() - 1, res.totalCost, record.calculateScore()));

        animateSearch(res);
    }

    private void compareModesDialog() {
        SearchResult astar = PathFinder.solveAStar(currentMaze);
        SearchResult dij = PathFinder.solveDijkstra(currentMaze);
        SearchResult bfs = PathFinder.solveBFS(currentMaze);
        SearchResult dfs = PathFinder.solveDFS(currentMaze);

        String msg = String.format(
                "Harita: %s\n\n" +
                "• A* (En Akıllı):   Adım = %d | Maliyet = %d | Gezilen Kare = %d | Süre = %d µs\n" +
                "• Dijkstra:         Adım = %d | Maliyet = %d | Gezilen Kare = %d | Süre = %d µs\n" +
                "• BFS (En Az Adım): Adım = %d | Maliyet = %d | Gezilen Kare = %d | Süre = %d µs\n" +
                "• DFS (Keşif):      Adım = %d | Maliyet = %d | Gezilen Kare = %d | Süre = %d µs",
                currentMaze.mapName,
                Math.max(0, astar.path.size() - 1), astar.totalCost, astar.visitedOrder.size(), astar.durationMicros,
                Math.max(0, dij.path.size() - 1), dij.totalCost, dij.visitedOrder.size(), dij.durationMicros,
                Math.max(0, bfs.path.size() - 1), bfs.totalCost, bfs.visitedOrder.size(), bfs.durationMicros,
                Math.max(0, dfs.path.size() - 1), dfs.totalCost, dfs.visitedOrder.size(), dfs.durationMicros
        );
        JOptionPane.showMessageDialog(this, msg, "Rota Modları Performans Özeti", JOptionPane.INFORMATION_MESSAGE);
    }

    private void refreshScoreTable() {
        List<ScoreRecord> list = scoreTree.inOrderList();
        int sortIdx = sortSelector.getSelectedIndex();
        if (sortIdx == 1 && !list.isEmpty()) {
            SortAndSearch.quickSortByScore(list, 0, list.size() - 1);
        } else if (sortIdx == 2) {
            list = SortAndSearch.mergeSortByTime(list);
        }

        tableModel.setRowCount(0);
        for (ScoreRecord sr : list) {
            tableModel.addRow(new Object[]{
                    sr.scoreId, sr.playerName, sr.algorithm,
                    sr.steps, sr.totalCost, sr.timeMicros, sr.calculateScore()
            });
        }
    }

    private void findScoreById() {
        String txt = searchIdField.getText().trim();
        if (txt.isEmpty()) return;
        try {
            int id = Integer.parseInt(txt);
            ScoreRecord found = SortAndSearch.binarySearchById(scoreTree.inOrderList(), id);
            if (found != null) {
                JOptionPane.showMessageDialog(this,
                        "Kayıt Bulundu (Binary Search):\n" + found,
                        "Skor Detayı", JOptionPane.INFORMATION_MESSAGE);
            } else {
                setStatus("ID #" + id + " bulunamadı.");
            }
        } catch (NumberFormatException ex) {
            setStatus("Lütfen geçerli bir sayı girin.");
        }
    }

    private void animateSearch(SearchResult res) {
        final int[] idx = {0};
        animationTimer = new Timer(20, e -> {
            if (idx[0] < res.visitedOrder.size()) {
                animatedVisited.add(res.visitedOrder.get(idx[0]++));
                mazePanel.repaint();
            } else {
                ((Timer) e.getSource()).stop();
                finalPath = res.path;
                mazePanel.repaint();
            }
        });
        animationTimer.start();
    }

    private void undoLastEdit() {
        if (undoStack.isEmpty()) {
            setStatus("Geri alınacak harita değişikliği yok.");
            return;
        }
        MoveAction last = undoStack.pop();
        currentMaze.setCellType(last.row, last.col, last.previousType);
        clearOverlay();
        setStatus("Son harita değişikliği geri alındı.");
    }

    private void setStatus(String text) { statusLabel.setText(text); }
    private void stopAnimation() { if (animationTimer != null && animationTimer.isRunning()) animationTimer.stop(); }
    private void clearOverlay() { animatedVisited.clear(); finalPath = null; mazePanel.repaint(); }

    private MazeGrid cloneMaze(MazeGrid src) {
        MazeGrid copy = new MazeGrid(src.mapId, src.mapName, src.rows, src.cols,
                src.startRow, src.startCol, src.endRow, src.endCol);
        for (int r = 0; r < src.rows; r++) {
            for (int c = 0; c < src.cols; c++) {
                copy.grid[r][c] = new Cell(r, c, src.grid[r][c].type);
            }
        }
        return copy;
    }

    private class MazePanel extends JPanel {
        MazePanel() {
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    int size = Math.min(getWidth() / currentMaze.cols, getHeight() / currentMaze.rows);
                    int c = e.getX() / size;
                    int r = e.getY() / size;

                    if (!currentMaze.isValid(r, c)) return;
                    if ((r == currentMaze.startRow && c == currentMaze.startCol) ||
                        (r == currentMaze.endRow && c == currentMaze.endCol)) return;

                    int oldType = currentMaze.getCell(r, c).type;
                    int nextType = (oldType + 1) % 3;
                    currentMaze.setCellType(r, c, nextType);
                    undoStack.push(new MoveAction(r, c, oldType, nextType));
                    clearOverlay();
                    String typeName = (nextType == 1) ? "Duvar" : (nextType == 2 ? "Bataklık" : "Açık Yol");
                    setStatus(String.format("Kare (%d,%d) -> %s yapıldı.", r, c, typeName));
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            int size = Math.min(getWidth() / currentMaze.cols, getHeight() / currentMaze.rows);

            for (int r = 0; r < currentMaze.rows; r++) {
                for (int c = 0; c < currentMaze.cols; c++) {
                    Cell cell = currentMaze.getCell(r, c);
                    if (r == currentMaze.startRow && c == currentMaze.startCol) {
                        g.setColor(new Color(46, 204, 113));
                    } else if (r == currentMaze.endRow && c == currentMaze.endCol) {
                        g.setColor(new Color(231, 76, 60));
                    } else if (finalPath != null && finalPath.contains(cell)) {
                        g.setColor(new Color(241, 196, 15));
                    } else if (animatedVisited.contains(cell)) {
                        g.setColor(new Color(93, 173, 226));
                    } else if (cell.type == Cell.WALL) {
                        g.setColor(new Color(44, 62, 80));
                    } else if (cell.type == Cell.SWAMP) {
                        g.setColor(new Color(160, 110, 60));
                    } else {
                        g.setColor(Color.WHITE);
                    }

                    g.fillRect(c * size, r * size, size, size);
                    g.setColor(new Color(220, 220, 220));
                    g.drawRect(c * size, r * size, size, size);
                }
            }
        }
    }
}
