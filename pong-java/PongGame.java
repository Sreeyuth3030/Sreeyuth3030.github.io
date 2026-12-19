import java.util.Scanner;

/**
 * Application class for Pong. Run this one.
 *
 * Setup happens in the console with Scanner, then the game opens in a window.
 * When you close the window, your stats get printed in the console.
 */
public class PongGame {

    public static void main(String[] args) {
        final int WIDTH = 800;
        final int HEIGHT = 500;

        // ---------- SETUP (Scanner, Unit 1C) ----------
        Scanner scan = new Scanner(System.in);
        System.out.println("========== PONG ==========");

        // input validation with a while loop (Unit 4A)
        System.out.print("How many players? (1 or 2): ");
        int players = scan.nextInt();
        while (players != 1 && players != 2) {
            System.out.print("Please type 1 or 2: ");
            players = scan.nextInt();
        }
        scan.nextLine();   // clear the leftover \n in the Scanner buffer (Unit 1D)

        String name1 = askForName(scan, "Player 1");
        String name2 = "CPU";
        int cpuSpeed = 5;

        if (players == 2) {
            name2 = askForName(scan, "Player 2");
        }
        else {
            System.out.print("CPU difficulty (easy, medium, hard): ");
            String level = scan.nextLine().trim();
            // comparing Strings with .equals, never == (Unit 3C)
            if (level.equalsIgnoreCase("easy")) {
                cpuSpeed = 4;
            }
            else if (level.equalsIgnoreCase("hard")) {
                cpuSpeed = 7;
            }
            else {
                cpuSpeed = 5;
                System.out.println("Going with medium.");
            }
        }

        System.out.print("Points to win (1-21): ");
        int winScore = scan.nextInt();
        while (winScore < 1 || winScore > 21) {
            System.out.print("Pick a number from 1 to 21: ");
            winScore = scan.nextInt();
        }

        System.out.println("Game window is open. Click on it if the keys don't work!");

        // ---------- CREATE OBJECTS (Unit 2C) ----------
        GameWindow window = new GameWindow("Pong", WIDTH, HEIGHT);
        Paddle left = new Paddle(30, HEIGHT / 2 - 40);
        Paddle right;
        if (players == 1) {
            right = new Paddle(WIDTH - 42, HEIGHT / 2 - 40, cpuSpeed);
        }
        else {
            right = new Paddle(WIDTH - 42, HEIGHT / 2 - 40);
        }
        Ball ball = new Ball(14);
        ball.serve(WIDTH, HEIGHT, 1);

        // ---------- GAME VARIABLES ----------
        int score1 = 0;
        int score2 = 0;
        String winner = "";          // stays empty until someone wins
        boolean paused = true;
        boolean spaceWasDown = false;
        int serveDelay = 0;          // frames to wait before the ball moves after a point

        // stats (count, max and average algorithms, Unit 4C)
        int rallyHits = 0;
        int totalHits = 0;
        int longestRally = 0;
        int pointsPlayed = 0;

        // ---------- GAME LOOP: runs about 60 times per second ----------
        while (window.isOpen()) {

            // --- keys that work any time ---
            // only toggle pause the moment space is first pressed, not while it's held
            boolean spaceDown = window.isKeyDown("SPACE");
            if (spaceDown && !spaceWasDown && winner.equals("")) {
                paused = !paused;
            }
            spaceWasDown = spaceDown;

            if (window.isKeyDown("R")) {
                score1 = 0;
                score2 = 0;
                winner = "";
                paused = true;
                rallyHits = 0;
                left.center(HEIGHT);
                right.center(HEIGHT);
                ball.serve(WIDTH, HEIGHT, 1);
            }

            if (window.isKeyDown("ESCAPE")) {
                window.close();
            }

            // --- update the game (only when it's being played) ---
            if (!paused && winner.equals("")) {

                // left paddle: W / S
                if (window.isKeyDown("W")) {
                    left.moveUp();
                }
                if (window.isKeyDown("S")) {
                    left.moveDown(HEIGHT);
                }

                // right paddle: arrow keys or CPU
                if (players == 2) {
                    if (window.isKeyDown("UP")) {
                        right.moveUp();
                    }
                    if (window.isKeyDown("DOWN")) {
                        right.moveDown(HEIGHT);
                    }
                }
                else {
                    moveCpu(right, ball, HEIGHT);
                }

                // the ball waits a moment after each point
                if (serveDelay > 0) {
                    serveDelay--;
                }
                else {
                    ball.move();
                    ball.bounceOffWalls(HEIGHT);

                    // paddle hits (only bounce if the ball is heading toward that paddle)
                    if (ball.touches(left) && !ball.isMovingRight()) {
                        ball.bounceOff(left);
                        rallyHits++;
                        totalHits++;
                    }
                    else if (ball.touches(right) && ball.isMovingRight()) {
                        ball.bounceOff(right);
                        rallyHits++;
                        totalHits++;
                    }

                    // did someone score?
                    boolean pointOver = false;
                    if (ball.getX() + ball.getSize() < 0) {          // went off the left side
                        score2++;
                        pointOver = true;
                        ball.serve(WIDTH, HEIGHT, -1);
                    }
                    else if (ball.getX() > WIDTH) {                  // went off the right side
                        score1++;
                        pointOver = true;
                        ball.serve(WIDTH, HEIGHT, 1);
                    }

                    if (pointOver) {
                        // max algorithm: keep the biggest rally
                        if (rallyHits > longestRally) {
                            longestRally = rallyHits;
                        }
                        rallyHits = 0;
                        pointsPlayed++;
                        serveDelay = 45;   // about 3/4 of a second

                        if (score1 >= winScore) {
                            winner = name1;
                        }
                        else if (score2 >= winScore) {
                            winner = name2;
                        }
                    }
                }
            }

            // --- draw everything ---
            window.clear("black");
            window.setColor("white");

            // dashed center line with a for loop (Unit 4B)
            for (int y = 0; y < HEIGHT; y += 30) {
                window.fillRect(WIDTH / 2 - 2, y, 4, 15);
            }

            left.draw(window);
            right.draw(window);
            ball.draw(window);

            // scores and names
            window.drawText("" + score1, WIDTH / 4, 60, 48);
            window.drawText("" + score2, WIDTH * 3 / 4, 60, 48);
            window.setColor("gray");
            window.drawText(name1, WIDTH / 4, 85, 16);
            window.drawText(name2, WIDTH * 3 / 4, 85, 16);
            window.drawText("Rally: " + rallyHits, WIDTH / 2, HEIGHT - 15, 14);

            // messages
            window.setColor("yellow");
            if (!winner.equals("")) {
                window.drawText(winner.toUpperCase() + " WINS!", WIDTH / 2, HEIGHT / 2 - 20, 44);
                window.setColor("white");
                window.drawText("Press R to play again or Esc to quit", WIDTH / 2, HEIGHT / 2 + 25, 18);
            }
            else if (paused) {
                window.drawText("PRESS SPACE", WIDTH / 2, HEIGHT / 2 - 30, 24);
                window.setColor("white");
                if (players == 2) {
                    window.drawText(name1 + ": W / S     " + name2 + ": Up / Down", WIDTH / 2, HEIGHT / 2 + 45, 15);
                }
                else {
                    window.drawText("W / S to move", WIDTH / 2, HEIGHT / 2 + 45, 15);
                }
                window.drawText("First to " + winScore + " wins", WIDTH / 2, HEIGHT / 2 + 70, 15);
            }

            window.show();
            window.pause(16);   // 16 milliseconds is about 60 frames per second
        }

        // ---------- STATS after the window closes ----------
        System.out.println();
        System.out.println("===== GAME STATS =====");
        System.out.println(name1 + " " + score1 + " - " + score2 + " " + name2);
        System.out.println("Points played: " + pointsPlayed);
        System.out.println("Total paddle hits: " + totalHits);
        System.out.println("Longest rally: " + longestRally + " hits");
        if (pointsPlayed > 0) {
            // average algorithm: cast to double so we don't lose the decimal (Unit 1C)
            double average = (double) totalHits / pointsPlayed;
            average = (int) (average * 10) / 10.0;   // round down to 1 decimal place
            System.out.println("Average hits per point: " + average);
        }
        System.out.println("Thanks for playing!");
    }

    /**
     * Asks for a player's name. Uses String methods from Unit 2D.
     * If they type nothing, use the default name. Long names get cut to 10 letters.
     */
    public static String askForName(Scanner scan, String defaultName) {
        System.out.print(defaultName + " name: ");
        String name = scan.nextLine().trim();
        if (name.length() == 0) {
            return defaultName;
        }
        if (name.length() > 10) {
            name = name.substring(0, 10);
        }
        return name;
    }

    /**
     * Simple CPU: only moves when the ball is coming toward it,
     * and tries to line up its center with the ball.
     */
    public static void moveCpu(Paddle cpu, Ball ball, int screenHeight) {
        if (ball.isMovingRight()) {
            if (ball.getCenterY() < cpu.getCenterY() - 10) {
                cpu.moveUp();
            }
            else if (ball.getCenterY() > cpu.getCenterY() + 10) {
                cpu.moveDown(screenHeight);
            }
        }
    }
}
