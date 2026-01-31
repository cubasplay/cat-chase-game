package com.catgame.tests;

import com.catgame.view.AssetManager;
import javax.imageio.ImageIO;
import java.io.File;

public class TestAssets {
    public static void main(String[] args) throws Exception {
        AssetManager.load();

        System.out.println("Tiles loaded: " + AssetManager.tiles.length);
        if (AssetManager.tiles.length == 0) throw new RuntimeException("No tiles");

        System.out.println("Player sprite: " + AssetManager.playerSprite.getWidth() + "x" + AssetManager.playerSprite.getHeight());
        System.out.println("Enemy sprite: " + AssetManager.enemySprite.getWidth() + "x" + AssetManager.enemySprite.getHeight());

        // Save debug images
        ImageIO.write(AssetManager.tiles[1], "png", new File("debug_tile_1.png"));

        System.out.println("Debug images saved.");
    }
}
