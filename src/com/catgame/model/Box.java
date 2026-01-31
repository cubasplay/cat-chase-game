package com.catgame.model;

public class Box extends Entity {
    public Box(int x, int y) {
        super(x, y);
    }

    @Override
    public boolean isPushable() {
        return true;
    }
}
