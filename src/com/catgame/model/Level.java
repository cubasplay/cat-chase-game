package com.catgame.model;

import java.util.ArrayList;
import java.util.List;

public class Level {
    private int width;
    private int height;
    private TileType[][] grid;
    private List<Entity> entities;
    private Player player; // Helper reference
    private Enemy enemy;   // Helper reference

    public Level(int width, int height) {
        this.width = width;
        this.height = height;
        this.grid = new TileType[width][height];
        this.entities = new ArrayList<>();

        // Default to FLOOR
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                grid[x][y] = TileType.FLOOR;
            }
        }
    }

    public int getWidth() { return width; }
    public int getHeight() { return height; }

    public TileType getTile(int x, int y) {
        if (x < 0 || x >= width || y < 0 || y >= height) {
            return TileType.WALL; // Out of bounds is wall
        }
        return grid[x][y];
    }

    public void setTile(int x, int y, TileType type) {
        if (x >= 0 && x < width && y >= 0 && y < height) {
            grid[x][y] = type;
        }
    }

    public List<Entity> getEntities() {
        return entities;
    }

    public void addEntity(Entity e) {
        entities.add(e);
        if (e instanceof Player) player = (Player) e;
        if (e instanceof Enemy) enemy = (Enemy) e;
    }

    public void removeEntity(Entity e) {
        entities.remove(e);
        if (e == player) player = null;
        if (e == enemy) enemy = null;
    }

    public Entity getEntityAt(int x, int y) {
        for (Entity e : entities) {
            if (e.getX() == x && e.getY() == y) {
                return e;
            }
        }
        return null;
    }

    public Player getPlayer() { return player; }
    public Enemy getEnemy() { return enemy; }
}
