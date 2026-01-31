package com.catgame.model;

public class Player extends Entity {
    public Player(int x, int y) {
        super(x, y);
    }

    @Override
    public boolean isPushable() {
        return false;
    }
}
