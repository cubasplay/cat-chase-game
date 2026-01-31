package com.catgame.tests;

import com.catgame.model.*;

public class TestLogic {
    public static void main(String[] args) {
        int passed = 0;
        int failed = 0;

        // Test 1: Player moves to empty floor
        {
            Level level = new Level(5, 5);
            GameEngine engine = new GameEngine(level);
            Player p = new Player(1, 1);
            level.addEntity(p);

            boolean moved = engine.move(p, Direction.RIGHT);
            if (moved && p.getX() == 2 && p.getY() == 1) {
                System.out.println("Test 1 Passed: Player move");
                passed++;
            } else {
                System.out.println("Test 1 Failed: Player move");
                failed++;
            }
        }

        // Test 2: Player blocked by Wall
        {
            Level level = new Level(5, 5);
            GameEngine engine = new GameEngine(level);
            Player p = new Player(1, 1);
            level.addEntity(p);
            level.setTile(2, 1, TileType.WALL);

            boolean moved = engine.move(p, Direction.RIGHT);
            if (!moved && p.getX() == 1 && p.getY() == 1) {
                System.out.println("Test 2 Passed: Wall block");
                passed++;
            } else {
                System.out.println("Test 2 Failed: Wall block");
                failed++;
            }
        }

        // Test 3: Player pushes Box
        {
            Level level = new Level(5, 5);
            GameEngine engine = new GameEngine(level);
            Player p = new Player(1, 1);
            Box b = new Box(2, 1);
            level.addEntity(p);
            level.addEntity(b);

            boolean moved = engine.move(p, Direction.RIGHT);
            if (moved && p.getX() == 2 && b.getX() == 3) {
                System.out.println("Test 3 Passed: Push Box");
                passed++;
            } else {
                System.out.println("Test 3 Failed: Push Box. P:" + p.getX() + " B:" + b.getX());
                failed++;
            }
        }

        // Test 4: Player blocked by Box -> Wall
        {
            Level level = new Level(5, 5);
            GameEngine engine = new GameEngine(level);
            Player p = new Player(1, 1);
            Box b = new Box(2, 1);
            level.addEntity(p);
            level.addEntity(b);
            level.setTile(3, 1, TileType.WALL);

            boolean moved = engine.move(p, Direction.RIGHT);
            if (!moved && p.getX() == 1 && b.getX() == 2) {
                System.out.println("Test 4 Passed: Box blocked by Wall");
                passed++;
            } else {
                System.out.println("Test 4 Failed: Box blocked by Wall");
                failed++;
            }
        }

        // Test 5: Box into Water
        {
            Level level = new Level(5, 5);
            GameEngine engine = new GameEngine(level);
            Player p = new Player(1, 1);
            Box b = new Box(2, 1);
            level.addEntity(p);
            level.addEntity(b);
            level.setTile(3, 1, TileType.WATER);

            boolean moved = engine.move(p, Direction.RIGHT);
            if (moved && p.getX() == 2 && level.getTile(3, 1) == TileType.BRIDGE && level.getEntityAt(3, 1) == null) {
                System.out.println("Test 5 Passed: Box into Water");
                passed++;
            } else {
                System.out.println("Test 5 Failed: Box into Water");
                System.out.println("PlayerX: " + p.getX());
                System.out.println("Tile at 3,1: " + level.getTile(3, 1));
                System.out.println("Entity at 3,1: " + level.getEntityAt(3, 1));
                failed++;
            }
        }

        // Test 6: Box -> Box (Block)
        {
            Level level = new Level(5, 5);
            GameEngine engine = new GameEngine(level);
            Player p = new Player(1, 1);
            Box b1 = new Box(2, 1);
            Box b2 = new Box(3, 1);
            level.addEntity(p);
            level.addEntity(b1);
            level.addEntity(b2);

            boolean moved = engine.move(p, Direction.RIGHT);
            if (!moved && p.getX() == 1 && b1.getX() == 2 && b2.getX() == 3) {
                System.out.println("Test 6 Passed: Double Box Block");
                passed++;
            } else {
                System.out.println("Test 6 Failed: Double Box Block");
                failed++;
            }
        }

        // Test 7: AI Flee
        {
            Level level = new Level(10, 10);
            GameEngine engine = new GameEngine(level);
            Player p = new Player(2, 5);
            Enemy e = new Enemy(5, 5);
            level.addEntity(p);
            level.addEntity(e);

            // Player is to the Left of Enemy. Enemy should move Right (6, 5) or maybe Up/Down if distance logic favors it.
            // Right (6,5) dist from (2,5) = 4
            // Left (4,5) dist = 2 (Bad)
            // Up (5,4) dist = sqrt(3^2 + 1^2) = sqrt(10) = 3.16
            // Down (5,6) dist = 3.16
            // Best is Right.

            engine.updateAI();

            if (e.getX() == 6 && e.getY() == 5) {
                System.out.println("Test 7 Passed: AI Flee Right");
                passed++;
            } else {
                System.out.println("Test 7 Failed: AI Flee. Enemy at " + e.getX() + "," + e.getY());
                failed++;
            }
        }

        System.out.println("Passed: " + passed + "/" + (passed + failed));
        if (failed > 0) System.exit(1);
    }
}
