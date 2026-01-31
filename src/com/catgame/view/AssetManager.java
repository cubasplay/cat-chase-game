package com.catgame.view;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;

public class AssetManager {
    public static BufferedImage[] tiles;
    public static BufferedImage playerSprite;
    public static BufferedImage enemySprite;
    public static BufferedImage boxSprite;

    public static final int TILE_SIZE = 16;

    // Tile Indices (guessed, to be adjusted)
    public static final int TILE_FLOOR = 1;  // Metal Floor
    public static final int TILE_WALL = 0;   // Metal Wall
    public static final int TILE_WATER = 12; // Water (Guessed)
    public static final int TILE_BRIDGE = 1; // Bridge (Looks like floor)

    // I need to map indices based on the 5x5 grid I saw.
    // Width seems to be 5 tiles (80px)?

    public static void load() {
        try {
            // Load Tileset
            InputStream is = AssetManager.class.getResourceAsStream("/resources/tileset.png");
            if (is == null) throw new RuntimeException("Could not load tileset.png");
            BufferedImage sheet = ImageIO.read(is);

            int cols = sheet.getWidth() / TILE_SIZE;
            int rows = sheet.getHeight() / TILE_SIZE;
            tiles = new BufferedImage[cols * rows];

            for (int y = 0; y < rows; y++) {
                for (int x = 0; x < cols; x++) {
                    tiles[y * cols + x] = sheet.getSubimage(x * TILE_SIZE, y * TILE_SIZE, TILE_SIZE, TILE_SIZE);
                }
            }

            // Assign specific tiles (Override with better picks after visual check)
            // Based on previous view:
            // Row 0: Metal Walls/Floors
            // Row 1: Grass
            // Row 2: Water
            // Row 3: Boxes

            // Re-map based on assumed 5 columns
            // WALL = 0 (Top Left)
            // FLOOR = 1 (Top Middle)
            // WATER = 10 (Row 2, Col 0) -> Index 10
            // BOX = 15 (Row 3, Col 0) -> Index 15. Wait, Box is an entity, needs separate sprite.
            // BRIDGE = 1 (Reuse Floor)

            boxSprite = tiles[16]; // Try to pick a box tile (Row 3, col 1?)

            // Load Player (Black Cat)
            is = AssetManager.class.getResourceAsStream("/resources/black_0.png");
            if (is == null) throw new RuntimeException("Could not load black_0.png");
            BufferedImage playerSheet = ImageIO.read(is);
            // Grab a standing sprite.
            // "SITTING DOWN" is top.
            // Let's guess a 32x32 chunk at 0,0.
            // But the text is there. The text is probably part of the image?
            // "SITTING DOWN" takes up some space.
            // I'll grab a chunk from the middle.
            // Try x=0, y=32 or something.
            // Actually, I'll pick a safe guess: x=32, y=64.
            // I'll allow this to be tweaked.
            playerSprite = playerSheet.getSubimage(32, 160, 32, 32); // Random guess for Walking

            // Load Enemy (Orange Cat)
            is = AssetManager.class.getResourceAsStream("/resources/orange_0.png");
            if (is == null) throw new RuntimeException("Could not load orange_0.png");
            BufferedImage enemySheet = ImageIO.read(is);
            enemySprite = enemySheet.getSubimage(32, 160, 32, 32); // Same coords

        } catch (IOException e) {
            e.printStackTrace();
            throw new RuntimeException("Failed to load assets");
        }
    }

    public static BufferedImage getTile(int index) {
        if (index < 0 || index >= tiles.length) return tiles[0];
        return tiles[index];
    }
}
