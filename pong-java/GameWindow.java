import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.image.BufferedImage;

/**
 * ===================== THE NEW STUFF =====================
 * This class uses things you haven't learned yet (Swing, arrays,
 * anonymous classes, threads). You don't need to understand the inside.
 * Treat it like Scanner: you just USE its methods.
 *
 *   GameWindow window = new GameWindow("Title", width, height);
 *
 *   window.clear("black")                    fill the whole screen with a color
 *   window.setColor("white")                 pick the color for the next shapes/text
 *   window.fillRect(x, y, width, height)     draw a filled rectangle
 *   window.fillCircle(x, y, size)            draw a filled circle
 *   window.drawText(text, centerX, y, size)  draw text centered on centerX
 *   window.show()                            put everything you drew on the screen
 *
 *   window.isKeyDown("W")                    true while that key is held down
 *                                            ("UP", "DOWN", "SPACE", "ESCAPE", letters...)
 *   window.pause(16)                         wait 16 milliseconds
 *   window.isOpen()                          false once the window is closed
 *   window.close()                           close the window
 *
 * Colors: black, white, gray, red, green, blue, yellow, orange, pink, cyan
 *
 * Coordinates: (0, 0) is the TOP-LEFT corner. y gets bigger going DOWN.
 * =========================================================
 */
public class GameWindow {

    private JFrame frame;
    private BufferedImage drawImage;     // we draw here first...
    private BufferedImage screenImage;   // ...then copy it here when show() is called
    private Graphics2D pen;
    private Graphics2D screenPen;
    private boolean[] keysDown = new boolean[1024];
    private int width;
    private int height;
    private final Object lock = new Object();

    public GameWindow(String title, int width, int height) {
        this.width = width;
        this.height = height;

        drawImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        screenImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        pen = drawImage.createGraphics();
        pen.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        pen.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        screenPen = screenImage.createGraphics();
        pen.setColor(Color.WHITE);

        try {
            SwingUtilities.invokeAndWait(() -> buildWindow(title));
        }
        catch (Exception e) {
            throw new RuntimeException("Could not open the game window", e);
        }
    }

    private void buildWindow(String title) {
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                synchronized (lock) {
                    g.drawImage(screenImage, 0, 0, null);
                }
            }
        };
        panel.setPreferredSize(new Dimension(width, height));

        frame = new JFrame(title);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setResizable(false);
        frame.add(panel);
        frame.pack();
        frame.setLocationRelativeTo(null);

        frame.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                setKey(e.getKeyCode(), true);
            }

            @Override
            public void keyReleased(KeyEvent e) {
                setKey(e.getKeyCode(), false);
            }
        });

        // if you click off the window, let go of every key so nothing gets "stuck"
        frame.addWindowFocusListener(new WindowAdapter() {
            @Override
            public void windowLostFocus(WindowEvent e) {
                synchronized (keysDown) {
                    for (int i = 0; i < keysDown.length; i++) {
                        keysDown[i] = false;
                    }
                }
            }
        });

        frame.setVisible(true);
        frame.toFront();
        frame.requestFocus();
    }

    private void setKey(int code, boolean down) {
        if (code >= 0 && code < keysDown.length) {
            synchronized (keysDown) {
                keysDown[code] = down;
            }
        }
    }

    // ---------------- drawing ----------------

    public void clear(String colorName) {
        setColor(colorName);
        pen.fillRect(0, 0, width, height);
    }

    public void setColor(String colorName) {
        pen.setColor(toColor(colorName));
    }

    public void fillRect(int x, int y, int w, int h) {
        pen.fillRect(x, y, w, h);
    }

    public void fillCircle(int x, int y, int size) {
        pen.fillOval(x, y, size, size);
    }

    public void drawText(String text, int centerX, int y, int size) {
        pen.setFont(new Font("Monospaced", Font.BOLD, size));
        int textWidth = pen.getFontMetrics().stringWidth(text);
        pen.drawString(text, centerX - textWidth / 2, y);
    }

    public void show() {
        synchronized (lock) {
            screenPen.drawImage(drawImage, 0, 0, null);
        }
        if (frame != null) {
            frame.repaint();
        }
    }

    // ---------------- keys, timing, window ----------------

    public boolean isKeyDown(String keyName) {
        KeyStroke stroke = KeyStroke.getKeyStroke(keyName.toUpperCase());
        if (stroke == null) {
            return false;   // not a real key name
        }
        int code = stroke.getKeyCode();
        if (code < 0 || code >= keysDown.length) {
            return false;
        }
        synchronized (keysDown) {
            return keysDown[code];
        }
    }

    public void pause(int milliseconds) {
        try {
            Thread.sleep(milliseconds);
        }
        catch (InterruptedException e) {
            // ignore
        }
    }

    public boolean isOpen() {
        return frame != null && frame.isDisplayable();
    }

    public void close() {
        if (frame != null) {
            frame.dispose();
        }
    }

    private Color toColor(String name) {
        String n = name.toLowerCase();
        if (n.equals("black")) return Color.BLACK;
        if (n.equals("gray") || n.equals("grey")) return Color.GRAY;
        if (n.equals("red")) return Color.RED;
        if (n.equals("green")) return Color.GREEN;
        if (n.equals("blue")) return new Color(60, 120, 255);
        if (n.equals("yellow")) return Color.YELLOW;
        if (n.equals("orange")) return Color.ORANGE;
        if (n.equals("pink")) return Color.PINK;
        if (n.equals("cyan")) return Color.CYAN;
        return Color.WHITE;
    }
}
