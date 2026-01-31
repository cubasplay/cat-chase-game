package com.catgame.model;

public enum TileType {
    FLOOR(true),
    WALL(false),
    WATER(false),
    BRIDGE(true);

    public final boolean isWalkable;

    TileType(boolean isWalkable) {
        this.isWalkable = isWalkable;
    }
}
