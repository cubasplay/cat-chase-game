package com.catgame;

import com.catgame.model.*;
import com.catgame.view.*;
import javax.swing.JFrame;
import javax.swing.Timer;

public class Main {
    public static void main(String[] args) {
        // Load Assets
        AssetManager.load();

        // Setup Level
        Level level = new Level(15, 10);
        // Create walls around
        for (int x = 0; x < level.getWidth(); x++) {
            level.setTile(x, 0, TileType.WALL);
            level.setTile(x, level.getHeight() - 1, TileType.WALL);
        }
        for (int y = 0; y < level.getHeight(); y++) {
            level.setTile(0, y, TileType.WALL);
            level.setTile(level.getWidth() - 1, y, TileType.WALL);
        }

        // Add some obstacles
        level.setTile(5, 5, TileType.WALL);
        level.setTile(5, 6, TileType.WALL);

        // Add water
        level.setTile(8, 2, TileType.WATER);
        level.setTile(8, 3, TileType.WATER);
        level.setTile(9, 2, TileType.WATER);

        // Add Entities
        Player p = new Player(2, 2);
        Enemy e = new Enemy(10, 5);
        Box b1 = new Box(6, 2);
        Box b2 = new Box(7, 4);

        level.addEntity(p);
        level.addEntity(e);
        level.addEntity(b1);
        level.addEntity(b2);

        GameEngine engine = new GameEngine(level);

        engine.setEventListener(event -> {
            switch (event) {
                case "STEP": SoundManager.playStep(); break;
                case "PUSH": SoundManager.playPush(); break;
                case "SPLASH": SoundManager.playSplash(); break;
                case "WIN": SoundManager.playWin(); break;
            }
        });

        // Setup UI
        JFrame frame = new JFrame("Cat Game: Catch Mark!");
        GamePanel panel = new GamePanel(engine);

        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.add(panel);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);

        // Game Loop (Repaint)
        Timer timer = new Timer(16, ev -> {
            panel.repaint();
        });
        timer.start();
    }
}
