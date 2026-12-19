/**
 * Resource class for a paddle.
 * A paddle knows where it is, how big it is, and how fast it moves.
 */
public class Paddle {

    // data fields (private to protect encapsulation)
    private int x;
    private int y;
    private int width;
    private int height;
    private int speed;

    // 2-arg constructor: normal speed paddle
    public Paddle(int x, int y) {
        this.x = x;
        this.y = y;
        width = 12;
        height = 80;
        speed = 7;
    }

    // 3-arg constructor (overloaded): lets us pick the speed (used for the CPU)
    public Paddle(int x, int y, int speed) {
        this.x = x;
        this.y = y;
        width = 12;
        height = 80;
        this.speed = speed;
    }

    // move up, but never past the top of the screen
    public void moveUp() {
        y -= speed;
        if (y < 0) {
            y = 0;
        }
    }

    // move down, but never past the bottom of the screen
    public void moveDown(int screenHeight) {
        y += speed;
        if (y + height > screenHeight) {
            y = screenHeight - height;
        }
    }

    // put the paddle back in the middle (used when restarting)
    public void center(int screenHeight) {
        y = screenHeight / 2 - height / 2;
    }

    public void draw(GameWindow window) {
        window.fillRect(x, y, width, height);
    }

    // getters
    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public double getCenterY() {
        return y + height / 2.0;
    }

    public String toString() {
        return "Paddle at (" + x + ", " + y + ") speed " + speed;
    }
}
