import java.awt.*;
import java.awt.event.*;
import java.util.LinkedList;
import java.util.Random;
import javax.swing.*;
public class SnakeGame extends JPanel implements ActionListener {

    // ---------- Board settings ----------
    static final int TILE_SIZE = 25;      // size of one grid cell in pixels
    static final int GRID_WIDTH = 20;     // board is 20 tiles wide
    static final int GRID_HEIGHT = 20;    // board is 20 tiles tall
    static final int GAME_SPEED_MS = 120; // lower = faster snake

    // ---------- Snake state ----------
    private LinkedList<Point> snake;      // list of body segments, snake.get(0) = head
    private Point food;                   // current food position
    private char direction = 'R';         // U, D, L, R
    private boolean running = false;
    private int score = 0;

    private Timer timer;
    private Random random;

    public SnakeGame() {
        random = new Random();
        setPreferredSize(new Dimension(TILE_SIZE * GRID_WIDTH, TILE_SIZE * GRID_HEIGHT));
        setBackground(Color.BLACK);
        setFocusable(true);

        // Listen for arrow key presses to change direction
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                int key = e.getKeyCode();

                // Prevent the snake from reversing directly into itself
                if (key == KeyEvent.VK_LEFT && direction != 'R') direction = 'L';
                else if (key == KeyEvent.VK_RIGHT && direction != 'L') direction = 'R';
                else if (key == KeyEvent.VK_UP && direction != 'D') direction = 'U';
                else if (key == KeyEvent.VK_DOWN && direction != 'U') direction = 'D';

                // Press SPACE to restart after Game Over
                if (key == KeyEvent.VK_SPACE && !running) {
                    startGame();
                }
            }
        });

        startGame();
    }

    /** Resets everything to the starting state. */
    private void startGame() {
        snake = new LinkedList<>();
        // Start with a snake of length 3 in the middle of the board
        int startX = GRID_WIDTH / 2;
        int startY = GRID_HEIGHT / 2;
        snake.add(new Point(startX, startY));
        snake.add(new Point(startX - 1, startY));
        snake.add(new Point(startX - 2, startY));

        direction = 'R';
        score = 0;
        running = true;
        spawnFood();

        if (timer != null) timer.stop();
        timer = new Timer(GAME_SPEED_MS, this);
        timer.start();
    }

    /** Places food at a random empty cell. */
    private void spawnFood() {
        int x, y;
        do {
            x = random.nextInt(GRID_WIDTH);
            y = random.nextInt(GRID_HEIGHT);
        } while (snake.contains(new Point(x, y))); // don't spawn on the snake
        food = new Point(x, y);
    }

    /** Moves the snake one step in the current direction. */
    private void move() {
        Point head = snake.getFirst();
        Point newHead;

        switch (direction) {
            case 'U': newHead = new Point(head.x, head.y - 1); break;
            case 'D': newHead = new Point(head.x, head.y + 1); break;
            case 'L': newHead = new Point(head.x - 1, head.y); break;
            default:  newHead = new Point(head.x + 1, head.y); break; // 'R'
        }

        // --- Check collisions BEFORE moving ---
        if (hitsWall(newHead) || hitsSelf(newHead)) {
            running = false;
            timer.stop();
            return;
        }

        snake.addFirst(newHead); // add new head

        if (newHead.equals(food)) {
            score++;
            spawnFood(); // snake grows because we do NOT remove the tail
        } else {
            snake.removeLast(); // normal move: remove tail to keep same length
        }
    }

    private boolean hitsWall(Point p) {
        return p.x < 0 || p.x >= GRID_WIDTH || p.y < 0 || p.y >= GRID_HEIGHT;
    }

    private boolean hitsSelf(Point p) {
        return snake.contains(p);
    }

    // ---------- Drawing ----------
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        // Draw food
        g.setColor(Color.RED);
        g.fillRect(food.x * TILE_SIZE, food.y * TILE_SIZE, TILE_SIZE, TILE_SIZE);

        // Draw snake
        for (int i = 0; i < snake.size(); i++) {
            Point p = snake.get(i);
            g.setColor(i == 0 ? Color.GREEN : Color.GREEN.darker());
            g.fillRect(p.x * TILE_SIZE, p.y * TILE_SIZE, TILE_SIZE - 1, TILE_SIZE - 1);
        }

        // Draw score
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 16));
        g.drawString("Score: " + score, 10, 20);

        // Game over message
        if (!running) {
            g.setColor(Color.WHITE);
            g.setFont(new Font("Arial", Font.BOLD, 24));
            g.drawString("GAME OVER", TILE_SIZE * GRID_WIDTH / 2 - 80, TILE_SIZE * GRID_HEIGHT / 2 - 10);
            g.setFont(new Font("Arial", Font.PLAIN, 14));
            g.drawString("Press SPACE to restart", TILE_SIZE * GRID_WIDTH / 2 - 75, TILE_SIZE * GRID_HEIGHT / 2 + 15);
        }
    }

    // Called automatically by the Timer every GAME_SPEED_MS milliseconds
    @Override
    public void actionPerformed(ActionEvent e) {
        if (running) {
            move();
        }
        repaint(); // triggers paintComponent() to redraw the board
    }

    // ---------- Main entry point ----------
    public static void main(String[] args) {
        JFrame frame = new JFrame("Snake Game (Nokia Style)");
        SnakeGame game = new SnakeGame();

        frame.add(game);
        frame.pack();
        frame.setResizable(false);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}
