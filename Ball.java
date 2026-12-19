/**
 * Resource class for the ball.
 * Uses doubles for position and speed so the movement is smooth.
 */
public class Ball {

    // data fields
    private double x;
    private double y;
    private double dx;   // how far it moves left/right each frame
    private double dy;   // how far it moves up/down each frame
    private int size;

    // constants
    private final double START_SPEED = 5.0;
    private final double MAX_SPEED = 13.0;
    private final double SPEED_UP = 1.07;   // 7% faster after every paddle hit

    public Ball(int size) {
        this.size = size;
        x = 0;
        y = 0;
        dx = 0;
        dy = 0;
    }

    /**
     * Puts the ball in the middle and sends it toward one side.
     * direction: 1 = right, -1 = left
     */
    public void serve(int screenWidth, int screenHeight, int direction) {
        x = (screenWidth - size) / 2.0;
        y = (screenHeight - size) / 2.0;
        dx = START_SPEED * direction;
        dy = Math.random() * 6 - 3;   // random number from -3 to 3 (Math.random from Unit 2B)
    }

    public void move() {
        x += dx;
        y += dy;
    }

    // bounce off the top and bottom walls
    public void bounceOffWalls(int screenHeight) {
        if (y < 0) {
            y = 0;
            dy = -dy;
        }
        else if (y + size > screenHeight) {
            y = screenHeight - size;
            dy = -dy;
        }
    }

    // true if the ball is overlapping the paddle (compound boolean, Unit 3B)
    public boolean touches(Paddle p) {
        return x < p.getX() + p.getWidth()
            && x + size > p.getX()
            && y < p.getY() + p.getHeight()
            && y + size > p.getY();
    }

    /**
     * Bounce off a paddle. The ball speeds up, and WHERE it hits the paddle
     * decides the angle: near the top sends it up, near the bottom sends it down.
     */
    public void bounceOff(Paddle p) {
        // reverse direction and speed up
        dx = -dx * SPEED_UP;

        // don't go faster than the max speed
        if (Math.abs(dx) > MAX_SPEED) {
            if (dx > 0) {
                dx = MAX_SPEED;
            }
            else {
                dx = -MAX_SPEED;
            }
        }

        // offset is -1.0 at the top edge of the paddle, 0 in the middle, 1.0 at the bottom edge
        double offset = (getCenterY() - p.getCenterY()) / (p.getHeight() / 2.0);
        dy = offset * 6;

        // move the ball just outside the paddle so it can't hit twice
        if (dx > 0) {
            x = p.getX() + p.getWidth();
        }
        else {
            x = p.getX() - size;
        }
    }

    public boolean isMovingRight() {
        return dx > 0;
    }

    public void draw(GameWindow window) {
        window.fillCircle((int) x, (int) y, size);   // type casting double -> int
    }

    // getters
    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public int getSize() {
        return size;
    }

    public double getCenterY() {
        return y + size / 2.0;
    }

    public String toString() {
        return "Ball at (" + (int) x + ", " + (int) y + ") moving " + dx + ", " + dy;
    }
}
