package com.catgame.model;

public class Enemy extends Entity {
    public Enemy(int x, int y) {
        super(x, y);
    }

    @Override
    public boolean isPushable() {
        return false; // Can't push the cat directly, you have to catch it.
        // Wait, instructions say: "Коробкой сдавить другого кота нельзя." (Cannot squash cat with box)
        // "Mark can push boxes."
        // "Purpose is to catch the cat."
        // Does "Catch" mean move into its tile? Yes.
    }
}
