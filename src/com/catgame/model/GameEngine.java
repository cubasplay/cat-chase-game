package com.catgame.model;

import java.io.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

public class GameEngine {
    private Level level;
    private GameState state;
    private Random random = new Random();
    private GameEventListener listener;

    public GameEngine(Level level) {
        this.level = level;
        this.state = GameState.PLAYING;
    }

    public void setEventListener(GameEventListener listener) {
        this.listener = listener;
    }

    private void triggerEvent(String event) {
        if (listener != null) listener.onGameEvent(event);
    }

    public Level getLevel() { return level; }
    public GameState getState() { return state; }
    public void setState(GameState state) { this.state = state; }

    public boolean move(Entity actor, Direction dir) {
        if (state != GameState.PLAYING) return false;

        int targetX = actor.getX() + dir.dx;
        int targetY = actor.getY() + dir.dy;

        // Check bounds and walls
        TileType targetTile = level.getTile(targetX, targetY);
        if (!targetTile.isWalkable && !(actor instanceof Box)) {
            // Non-walkers (cats) blocked by non-walkable tiles (Walls, Water)
            // But wait, Box CAN move into Water.
            // So if actor is Box, it might be allowed.
            // If actor is Cat, and tile is WATER, Block.
            return false;
        }

        // Special case: Box moving into Water
        boolean boxIntoWater = false;
        if (actor instanceof Box && targetTile == TileType.WATER) {
            boxIntoWater = true;
        } else if (actor instanceof Box && !targetTile.isWalkable) {
             return false; // Box hits Wall
        }

        // Check entities at target
        Entity targetEntity = level.getEntityAt(targetX, targetY);

        if (targetEntity != null) {
            if (actor instanceof Player && targetEntity instanceof Enemy) {
                // Player caught Enemy!
                // Move player there, remove enemy, Win.
                actor.setX(targetX);
                actor.setY(targetY);
                level.removeEntity(targetEntity);
                state = GameState.WON;
                triggerEvent("WIN");
                return true;
            }

            if (actor instanceof Enemy && targetEntity instanceof Player) {
                // Enemy bumps into player - usually shouldn't happen by AI, but just block.
                return false;
            }

            if (targetEntity instanceof Box) {
                // Actor pushing Box
                if (actor instanceof Box) {
                    return false; // Box pushing Box -> Block (2 boxes don't push)
                }

                // Try to push the box
                if (pushBox((Box) targetEntity, dir)) {
                    // Box moved, so Actor can move
                    actor.setX(targetX);
                    actor.setY(targetY);
                    triggerEvent("PUSH");
                    return true;
                } else {
                    return false; // Box couldn't be pushed
                }
            }

            // Any other entity collision? (e.g. Enemy hits Enemy, Player hits Player??)
            return false;
        }

        // Empty tile
        if (boxIntoWater) {
             // Box disappears, Tile becomes BRIDGE
             level.setTile(targetX, targetY, TileType.BRIDGE);
             level.removeEntity(actor); // actor is the Box
             triggerEvent("SPLASH");
             return true;
             // Wait, if I call move(box), the caller expects the box to move?
             // But here I'm handling the box movement internally?
             // No, move(Entity) is generic.
             // If I pushBox, pushBox calls move(box).
        }

        // Normal move
        actor.setX(targetX);
        actor.setY(targetY);
        if (actor instanceof Player) triggerEvent("STEP");
        return true;
    }

    private boolean pushBox(Box box, Direction dir) {
        // Recursive check logic
        int targetX = box.getX() + dir.dx;
        int targetY = box.getY() + dir.dy;

        TileType targetTile = level.getTile(targetX, targetY);
        Entity targetEntity = level.getEntityAt(targetX, targetY);

        if (targetEntity != null) {
            return false; // Cannot squash cat or push 2 boxes
        }

        if (targetTile == TileType.WATER) {
            // Box falls into water
            level.setTile(targetX, targetY, TileType.BRIDGE);
            level.removeEntity(box);
            triggerEvent("SPLASH");
            return true;
        }

        if (!targetTile.isWalkable) {
            return false; // Wall
        }

        // Move box
        box.setX(targetX);
        box.setY(targetY);
        return true;
    }

    public void updateAI() {
        if (state != GameState.PLAYING) return;

        Enemy enemy = level.getEnemy();
        Player player = level.getPlayer();

        if (enemy == null || player == null) return;

        // Find best move
        List<Direction> validMoves = new ArrayList<>();

        // Check all 4 directions
        for (Direction dir : Direction.values()) {
            int tx = enemy.getX() + dir.dx;
            int ty = enemy.getY() + dir.dy;

            // Check basic validity (bounds, walls, water, other entities)
            TileType tt = level.getTile(tx, ty);
            if (!tt.isWalkable) continue;

            Entity e = level.getEntityAt(tx, ty);
            if (e != null) {
                if (e instanceof Box) {
                   // Mark CAN push boxes
                   // Check if box can be pushed
                   int bx = tx + dir.dx;
                   int by = ty + dir.dy;
                   TileType bt = level.getTile(bx, by);
                   Entity be = level.getEntityAt(bx, by);
                   if (be != null || (!bt.isWalkable && bt != TileType.WATER)) {
                       // Box blocked
                       continue;
                   }
                } else {
                    // Blocked by Player or other (not box)
                    continue;
                }
            }

            validMoves.add(dir);
        }

        if (validMoves.isEmpty()) return; // Stuck

        // Sort by distance to player (Descending)
        // We want to maximize distance
        validMoves.sort((d1, d2) -> {
            double dist1 = getDistance(enemy.getX() + d1.dx, enemy.getY() + d1.dy, player.getX(), player.getY());
            double dist2 = getDistance(enemy.getX() + d2.dx, enemy.getY() + d2.dy, player.getX(), player.getY());
            return Double.compare(dist2, dist1); // Descending
        });

        // Pick best. If there are multiple 'best', pick random among them?
        // For now, just pick the first one.
        // Wait, what if the best move is to push a box?
        // My move() logic handles pushing.

        Direction bestDir = validMoves.get(0);

        // To add randomness if multiple moves are good:
        // Filter those with similar scores.
        double bestDist = getDistance(enemy.getX() + bestDir.dx, enemy.getY() + bestDir.dy, player.getX(), player.getY());
        List<Direction> bestCandidates = new ArrayList<>();
        for (Direction d : validMoves) {
             double dist = getDistance(enemy.getX() + d.dx, enemy.getY() + d.dy, player.getX(), player.getY());
             if (Math.abs(dist - bestDist) < 0.01) {
                 bestCandidates.add(d);
             }
        }

        move(enemy, bestCandidates.get(random.nextInt(bestCandidates.size())));
    }

    private double getDistance(int x1, int y1, int x2, int y2) {
        return Math.sqrt(Math.pow(x1 - x2, 2) + Math.pow(y1 - y2, 2));
    }

    public void saveLevel(String path) {
        try (PrintWriter out = new PrintWriter(new FileWriter(path))) {
            out.println(level.getWidth() + " " + level.getHeight());
            for (int y = 0; y < level.getHeight(); y++) {
                for (int x = 0; x < level.getWidth(); x++) {
                    TileType t = level.getTile(x, y);
                    char c = '.';
                    if (t == TileType.WALL) c = 'W';
                    else if (t == TileType.WATER) c = '~';
                    else if (t == TileType.BRIDGE) c = '=';
                    out.print(c);
                }
                out.println();
            }
            out.println("ENTITIES");
            for (Entity e : level.getEntities()) {
                String type = "";
                if (e instanceof Player) type = "PLAYER";
                else if (e instanceof Enemy) type = "ENEMY";
                else if (e instanceof Box) type = "BOX";
                out.println(type + " " + e.getX() + " " + e.getY());
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void loadLevel(String path) {
        try (BufferedReader br = new BufferedReader(new FileReader(path))) {
            String line = br.readLine();
            if (line == null) return;
            String[] dims = line.split(" ");
            int w = Integer.parseInt(dims[0]);
            int h = Integer.parseInt(dims[1]);

            Level newLevel = new Level(w, h);

            for (int y = 0; y < h; y++) {
                line = br.readLine();
                for (int x = 0; x < w && x < line.length(); x++) {
                    char c = line.charAt(x);
                    TileType t = TileType.FLOOR;
                    if (c == 'W') t = TileType.WALL;
                    else if (c == '~') t = TileType.WATER;
                    else if (c == '=') t = TileType.BRIDGE;
                    newLevel.setTile(x, y, t);
                }
            }

            line = br.readLine(); // ENTITIES
            if (line != null && line.trim().equals("ENTITIES")) {
                while ((line = br.readLine()) != null) {
                    String[] parts = line.split(" ");
                    if (parts.length < 3) continue;
                    String type = parts[0];
                    int x = Integer.parseInt(parts[1]);
                    int y = Integer.parseInt(parts[2]);

                    if (type.equals("PLAYER")) newLevel.addEntity(new Player(x, y));
                    else if (type.equals("ENEMY")) newLevel.addEntity(new Enemy(x, y));
                    else if (type.equals("BOX")) newLevel.addEntity(new Box(x, y));
                }
            }

            this.level = newLevel;
            // Reset state?
            this.state = GameState.PLAYING; // Or stay in EDITING if we were editing?

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
