# Pong in Java

A classic Pong game written in Java. You can play against a CPU (easy, medium or hard) or against a friend on the same keyboard.

I built it while taking AP Computer Science A. The goal was to write the game logic using only what we had covered in class by then (Units 1–4): classes and objects, `if`/`else`, boolean logic, `while` and `for` loops, `Math.random()`, String methods, Scanner input and common loop algorithms.

![Gameplay](../assets/pong-gameplay.png)

## Features

- **1 player vs CPU** with three difficulty levels, or **2 players** on one keyboard
- **Ball speeds up** by 7% on every paddle hit, up to a speed limit
- **Aim your shots:** the spot where the ball hits your paddle sets the bounce angle
- **Custom game:** players' names and the points to win (1–21) are entered at the start
- **Short pause before each serve**, plus a live rally counter
- **Stats after the game:** total hits, longest rally and average hits per point

## How to run

You need Java (JDK 11 or newer).

```bash
javac *.java
java PongGame
```

Answer the setup questions in the console. The game then opens in a window; click on the window so it picks up your keys.

**In Eclipse or IntelliJ:** put all four `.java` files in the `src` folder (default package) and run `PongGame`.

## Controls

| Key | Action |
|---|---|
| `W` / `S` | Move the left paddle |
| `↑` / `↓` | Move the right paddle (2-player mode) |
| `Space` | Start / pause |
| `R` | Restart |
| `Esc` | Quit and show stats |

## How the code is organized

| File | What it does |
|---|---|
| `PongGame.java` | Main application: Scanner setup, the game loop, scoring, CPU movement and stats |
| `Ball.java` | Ball class: movement, wall bounces, paddle collisions, speed-up and the hit angle |
| `Paddle.java` | Paddle class: position, movement and keeping the paddle on screen |
| `GameWindow.java` | Helper class that opens the window, draws shapes and text, and reads the keyboard (Java Swing) |

### Concepts used

- **Classes and objects:** `Ball` and `Paddle` have private fields, overloaded constructors, getters and `toString()`
- **Game loop:** a `while` loop runs about 60 times a second; each pass reads input, updates positions and redraws the screen
- **Collision detection:** a compound boolean (`&&`) checks whether two rectangles overlap
- **Input validation:** `while` loops re-ask until the answer is valid
- **Loop algorithms:** count (total hits), max (longest rally) and average (hits per point, using a `(double)` cast)
- **Edge detection:** the game compares this frame's Space key with the last frame's, so one tap pauses exactly once

## What I'd add next

- Power-ups (bigger paddle, multi-ball)
- Sound effects
- A smarter CPU that predicts where the ball will land
