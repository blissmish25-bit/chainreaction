import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;


public class ChainReactionGUI extends JFrame {

    private static final int SIZE = 7; 
   private final MusicPlayer musicPlayer = new MusicPlayer();
    // ---- Neon color palette ----
    private static final Color BG_DARK        = new Color(10, 12, 20);
    private static final Color PANEL_DARK     = new Color(16, 18, 28);
    private static final Color GRID_LINE      = new Color(40, 46, 64);
    private static final Color GRID_LINE_HOVER = new Color(80, 200, 255, 120);

    private static final Color PLAYER1_COLOR  = new Color(255, 60, 90);   // neon red/pink
    private static final Color PLAYER1_GLOW   = new Color(255, 60, 90, 140);
    private static final Color PLAYER2_COLOR  = new Color(60, 230, 200);  // neon cyan/teal
    private static final Color PLAYER2_GLOW   = new Color(60, 230, 200, 140);

    private final CellPanel[][] cellPanels = new CellPanel[SIZE][SIZE];
    private final JLabel statusLabel;
    private final JLabel subtitleLabel;

    private int currentPlayer = 1; // 1 = R, 2 = G
    private boolean gameOver = false;

   
    private float pulsePhase = 0f;
    private final Timer animationTimer;

    public ChainReactionGUI() {
        super("CHAIN REACTION");

        
        game.initCriticalMass();

        getContentPane().setBackground(BG_DARK);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Top status panel
        JPanel topPanel = new JPanel();
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));
        topPanel.setBackground(BG_DARK);
        topPanel.setBorder(BorderFactory.createEmptyBorder(18, 0, 10, 0));

        JLabel titleLabel = new JLabel("CHAIN REACTION", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Consolas", Font.BOLD, 26));
        titleLabel.setForeground(new Color(120, 200, 255));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        statusLabel = new JLabel("PLAYER 1 TURN", SwingConstants.CENTER);
        statusLabel.setFont(new Font("Consolas", Font.BOLD, 18));
        statusLabel.setForeground(PLAYER1_COLOR);
        statusLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        statusLabel.setBorder(BorderFactory.createEmptyBorder(8, 0, 4, 0));

        subtitleLabel = new JLabel("click a cell to deploy an orb", SwingConstants.CENTER);
        subtitleLabel.setFont(new Font("Consolas", Font.PLAIN, 12));
        subtitleLabel.setForeground(new Color(110, 120, 140));
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        topPanel.add(titleLabel);
        topPanel.add(statusLabel);
        topPanel.add(subtitleLabel);
        add(topPanel, BorderLayout.NORTH);

        //  Board grid 
        JPanel boardWrapper = new JPanel(new BorderLayout());
        boardWrapper.setBackground(BG_DARK);
        boardWrapper.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));



        JPanel boardPanel = new JPanel(new GridLayout(SIZE, SIZE, 4, 4));
        boardPanel.setBackground(BG_DARK);
       boardPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
boardPanel.setPreferredSize(new Dimension(700, 700));

        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                CellPanel cell = new CellPanel(r, c);
                cellPanels[r][c] = cell;
                boardPanel.add(cell);
            }
        }
       boardWrapper.add(boardPanel, BorderLayout.CENTER);
        add(boardWrapper, BorderLayout.CENTER);

        //  Bottom controls 
        JPanel bottomPanel = new JPanel();
        bottomPanel.setBackground(BG_DARK);
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(8, 0, 16, 0));
        
        JButton muteButton = makeNeonButton("MUTE");  // mute button
muteButton.addActionListener(e -> musicPlayer.toggleMute());
bottomPanel.add(muteButton);
        JButton restartButton = makeNeonButton("RESTART");// restart button
        restartButton.addActionListener(e -> restartGame());
        bottomPanel.add(restartButton);
        add(bottomPanel, BorderLayout.SOUTH);

       setMinimumSize(new Dimension(640, 760));
        setSize(900, 1000);
        setLocationRelativeTo(null);
        setVisible(true);
       
        animationTimer = new Timer(33, e -> {
            pulsePhase += 0.06f;
            if (pulsePhase > Math.PI * 2) pulsePhase -= (float) (Math.PI * 2);
            refreshBoard();
        });
        animationTimer.start();
        musicPlayer.play("music.wav");
    }

   
    private JButton makeNeonButton(String text) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isRollover() ? new Color(30, 36, 52) : PANEL_DARK);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 10, 10));
                g2.setColor(new Color(120, 200, 255));
                g2.setStroke(new BasicStroke(1.5f));
                g2.draw(new RoundRectangle2D.Float(1, 1, getWidth() - 2, getHeight() - 2, 10, 10));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        button.setFont(new Font("Consolas", Font.BOLD, 13));
        button.setForeground(new Color(160, 210, 255));
        button.setContentAreaFilled(false);
        button.setBorder(BorderFactory.createEmptyBorder(10, 24, 10, 24));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }

   
    private void handleMove(int r, int c) {
        if (gameOver) return;

        boolean ok = game.makeMove(r, c, currentPlayer);
        if (!ok) {
            JOptionPane.showMessageDialog(this, "Invalid move - that cell belongs to the other player.");
            return;
        }

        refreshBoard();

        int winner = game.gmowner();
        if (winner == 1 || winner == 2) {
            gameOver = true;
            musicPlayer.stop();
            animationTimer.stop();
            statusLabel.setText("PLAYER " + winner + " WINS");
            statusLabel.setForeground(winner == 1 ? PLAYER1_COLOR : PLAYER2_COLOR);
            subtitleLabel.setText("game over - press restart to play again");
            JOptionPane.showMessageDialog(this, "Player " + winner + " wins the game!");
            return;
        }

        currentPlayer = (currentPlayer == 1) ? 2 : 1;
        statusLabel.setText("PLAYER " + currentPlayer + " TURN");
        statusLabel.setForeground(currentPlayer == 1 ? PLAYER1_COLOR : PLAYER2_COLOR);
    }

    private void refreshBoard() {
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                cellPanels[r][c].repaint();
            }
        }
    }

    
    private void restartGame() {
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                game.a[r][c] = null;
                game.owner[r][c] = 0;
            }
        }
        game.movesByPlayer1 = 0;
        game.movesByPlayer2 = 0;
        currentPlayer = 1;
        gameOver = false;
        statusLabel.setText("PLAYER 1 TURN");
        statusLabel.setForeground(PLAYER1_COLOR);
        subtitleLabel.setText("click a cell to deploy an orb");
        refreshBoard();
        musicPlayer.play("music.wav");
        if (!animationTimer.isRunning()) animationTimer.start();
    }

    
    private class CellPanel extends JPanel {
        private final int row;
        private final int col;
        private boolean hovering = false;

        CellPanel(int row, int col) {
            this.row = row;
            this.col = col;
            setOpaque(false);
             setPreferredSize(new Dimension(110, 110));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    handleMove(row, col);
                }

                @Override
                public void mouseEntered(MouseEvent e) {
                    hovering = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovering = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            int arc = 12;

            String label = game.a[row][col]; // e.g. "R1", "G3", "R12", or null
            int owner = game.owner[row][col];
            int count = (label == null) ? 0 : Integer.parseInt(label.substring(1));
            int criticalMass = game.cot[row][col];
            boolean aboutToExplode = (count > 0) && (count == criticalMass - 1);

            g2.setColor(PANEL_DARK);
            g2.fill(new RoundRectangle2D.Float(0, 0, w, h, arc, arc));

            if (aboutToExplode) {
                float glowStrength = (float) (0.4 + 0.4 * Math.sin(pulsePhase));
                Color warn = new Color(255, 200, 40, (int) (glowStrength * 160));
                g2.setColor(warn);
                g2.setStroke(new BasicStroke(3f));
                g2.draw(new RoundRectangle2D.Float(2, 2, w - 4, h - 4, arc, arc));
            }

            // Border (neon, brighter on hover) 
            g2.setColor(hovering && !gameOver ? GRID_LINE_HOVER : GRID_LINE);
            g2.setStroke(new BasicStroke(1.2f));
            g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, w - 1, h - 1, arc, arc));

            
            if (count > 0) {
                Color baseColor = (owner == 1) ? PLAYER1_COLOR : PLAYER2_COLOR;
                Color glowColor = (owner == 1) ? PLAYER1_GLOW : PLAYER2_GLOW;

                int[][] positions = getOrbPositions(count, w, h);
                float pulse = (float) (0.5 + 0.5 * Math.sin(pulsePhase)); 

                for (int[] pos : positions) {
                    int x = pos[0], y = pos[1], size = pos[2];
                    int cx = x + size / 2;
                    int cy = y + size / 2;

                    // Soft outer glow halo (scales gently with pulse)
                    int glowSize = (int) (size * (1.6f + 0.3f * pulse));
                    RadialGradientPaint glowPaint = new RadialGradientPaint(
                            new Point(cx, cy), glowSize / 2f,
                            new float[]{0f, 1f},
                            new Color[]{glowColor, new Color(glowColor.getRed(), glowColor.getGreen(), glowColor.getBlue(), 0)}
                    );
                    g2.setPaint(glowPaint);
                    g2.fillOval(cx - glowSize / 2, cy - glowSize / 2, glowSize, glowSize);

                    // Core orb with a bright gradient for a glossy look
                    RadialGradientPaint orbPaint = new RadialGradientPaint(
                            new Point(cx - size / 6, cy - size / 6), size,
                            new float[]{0f, 0.6f, 1f},
                            new Color[]{
                                    brighten(baseColor, 0.6f),
                                    baseColor,
                                    baseColor.darker()
                            }
                    );
                    g2.setPaint(orbPaint);
                    g2.fillOval(x, y, size, size);
                }
            }

            g2.dispose();
        }

        /** Lightens a color toward white by the given amount (0..1). */
        private Color brighten(Color c, float amount) {
            int r = (int) (c.getRed() + (255 - c.getRed()) * amount);
            int g = (int) (c.getGreen() + (255 - c.getGreen()) * amount);
            int b = (int) (c.getBlue() + (255 - c.getBlue()) * amount);
            return new Color(Math.min(r, 255), Math.min(g, 255), Math.min(b, 255));
        }

       
        private int[][] getOrbPositions(int count, int w, int h) {
            if (count <= 0) return new int[0][];

            int cols = (int) Math.ceil(Math.sqrt(count));
            int rows = (int) Math.ceil((double) count / cols);

            int padding = 10;
            int usableW = w - 2 * padding;
            int usableH = h - 2 * padding;

            int cellW = usableW / cols;
            int cellH = usableH / rows;

            int size = (int) (Math.min(cellW, cellH) * 0.72);
            size = Math.max(size, 6);

            int[][] positions = new int[count][3];
            int gridW = cols * cellW;
            int gridH = rows * cellH;
            int startX = padding + (usableW - gridW) / 2;
            int startY = padding + (usableH - gridH) / 2;

            for (int i = 0; i < count; i++) {
                int r = i / cols;
                int c = i % cols;

                int itemsInThisRow = Math.min(cols, count - r * cols);
                int rowWidth = itemsInThisRow * cellW;
                int rowStartX = startX + (gridW - rowWidth) / 2;

                int cellCenterX = rowStartX + c * cellW + cellW / 2;
                int cellCenterY = startY + r * cellH + cellH / 2;

                positions[i][0] = cellCenterX - size / 2;
                positions[i][1] = cellCenterY - size / 2;
                positions[i][2] = size;
            }

            return positions;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(ChainReactionGUI::new);
    }
}
