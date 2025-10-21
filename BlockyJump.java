import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Random;

public class BlockyJump extends JPanel implements ActionListener, KeyListener {

    final int WIDTH = 800, HEIGHT = 400;
    final int FLOOR_Y = 300;
    final int PLAYER_SIZE = 40;
    final int OBSTACLE_WIDTH = 30, OBSTACLE_HEIGHT = 40;
    final int GRAVITY = 1, JUMP_STRENGTH = -15;

    int playerX = 100, playerY = FLOOR_Y;
    int velocityY = 0;
    boolean isJumping = false;
    boolean gameOver = false;
    boolean paused = false;
    boolean started = false;
    int score = 0;

    ArrayList<Rectangle> obstacles = new ArrayList<>();
    Timer timer;

    public BlockyJump() {
        JFrame frame = new JFrame("Blocky Jump");
        frame.setSize(WIDTH, HEIGHT);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.add(this);
        frame.addKeyListener(this);
        frame.setVisible(true);

        timer = new Timer(20, this);
        timer.start();
    }

    public void paintComponent(Graphics g) {
        super.paintComponent(g);

        // Sky
        g.setColor(new Color(135, 206, 235));
        g.fillRect(0, 0, WIDTH, HEIGHT);

        // Sun
        g.setColor(Color.YELLOW);
        g.fillOval(650, 50, 80, 80);

        // Clouds
        g.setColor(Color.WHITE);
        g.fillOval(100, 60, 60, 40);
        g.fillOval(130, 50, 70, 50);
        g.fillOval(160, 60, 60, 40);
        g.fillOval(400, 80, 60, 40);
        g.fillOval(430, 70, 70, 50);
        g.fillOval(460, 80, 60, 40);

        // Birds
        g.setColor(Color.BLACK);
        g.drawLine(200, 100, 210, 90);
        g.drawLine(210, 90, 220, 100);
        g.drawLine(500, 120, 510, 110);
        g.drawLine(510, 110, 520, 120);

        // Ground
        g.setColor(Color.GREEN);
        g.fillRect(0, FLOOR_Y + PLAYER_SIZE, WIDTH, HEIGHT - FLOOR_Y);

        if (!started) {
            g.setColor(Color.BLACK);
            g.setFont(new Font("Arial", Font.BOLD, 36));
            g.drawString("Blocky Jump", WIDTH / 2 - 120, HEIGHT / 2 - 40);
            g.setFont(new Font("Arial", Font.PLAIN, 20));
            g.drawString("Press ENTER to start", WIDTH / 2 - 100, HEIGHT / 2);
            return;
        }

        // Player
        g.setColor(Color.RED);
        g.fillRect(playerX, playerY, PLAYER_SIZE, PLAYER_SIZE);

        // Obstacles
        g.setColor(Color.BLACK);
        for (Rectangle obs : obstacles) {
            g.fillRect(obs.x, obs.y, obs.width, obs.height);
        }

        // Score
        g.setColor(Color.BLACK);
        g.drawString("Score: " + score, 10, 20);
        g.drawString("SPACE = jump | P = pause", 10, 40);

        // Game Over
        if (gameOver) {
            g.setFont(new Font("Arial", Font.BOLD, 30));
            g.drawString("Game Over!", WIDTH / 2 - 100, HEIGHT / 2);
            timer.stop();
        }
    }

    public void actionPerformed(ActionEvent e) {
        if (!started || paused || gameOver) return;

        velocityY += GRAVITY;
        playerY += velocityY;

        if (playerY >= FLOOR_Y) {
            playerY = FLOOR_Y;
            velocityY = 0;
            isJumping = false;
        }
        System.out.println("Obstacles: " + obstacles.size());


        for (int i = 0; i < obstacles.size(); i++) {
            Rectangle obs = obstacles.get(i);
            obs.x -= 5;

            if (obs.x + obs.width < 0) {
                obstacles.remove(i);
                i--; // adjust index after removal
                score++;
                spawnObstacle();
                continue;
            }

            Rectangle playerRect = new Rectangle(playerX, playerY, PLAYER_SIZE, PLAYER_SIZE);
            if (playerRect.intersects(obs)) {
                gameOver = true;
            }
        }


        repaint();
    }

    public void spawnObstacle() {
        Random rand = new Random();
        int x = WIDTH + rand.nextInt(200);
        obstacles.add(new Rectangle(x, FLOOR_Y, OBSTACLE_WIDTH, OBSTACLE_HEIGHT));
    }

    public void keyPressed(KeyEvent e) {
        if (!started && e.getKeyCode() == KeyEvent.VK_ENTER) {
            started = true;
            spawnObstacle();
        }
        if (started && !gameOver) {
            if (e.getKeyCode() == KeyEvent.VK_SPACE && !isJumping && !paused) {
                velocityY = JUMP_STRENGTH;
                isJumping = true;
            }
            if (e.getKeyCode() == KeyEvent.VK_P) {
                paused = !paused;
            }
        }
    }

    public void keyReleased(KeyEvent e) {}
    public void keyTyped(KeyEvent e) {}

    public static void main(String[] args) {
        new BlockyJump();
    }
}
