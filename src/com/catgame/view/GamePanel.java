package com.catgame.view;

import com.catgame.model.*;
import javax.swing.JPanel;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.image.BufferedImage;

public class GamePanel extends JPanel implements KeyListener, MouseListener {
    private GameEngine engine;
    private int selectedType = 1; // 1: Wall, 2: Floor, 3: Water, 4: Box, 5: Player, 6: Enemy
    public static final int TILE_SIZE = 16;
    public static final int SCALE = 3;
    public static final int SCALED_SIZE = TILE_SIZE * SCALE;

    public GamePanel(GameEngine engine) {
        this.engine = engine;
        this.setPreferredSize(new Dimension(
            engine.getLevel().getWidth() * SCALED_SIZE,
            engine.getLevel().getHeight() * SCALED_SIZE
        ));
        this.setBackground(Color.BLACK);
        this.setDoubleBuffered(true);
        this.addKeyListener(this);
        this.addMouseListener(this);
        this.setFocusable(true);
    }

    @Override
    public void mouseClicked(MouseEvent e) {}

    @Override
    public void mousePressed(MouseEvent e) {
        if (engine.getState() != GameState.EDITING) return;

        int x = e.getX() / SCALED_SIZE;
        int y = e.getY() / SCALED_SIZE;

        if (x < 0 || x >= engine.getLevel().getWidth() || y < 0 || y >= engine.getLevel().getHeight()) return;

        if (e.getButton() == MouseEvent.BUTTON3) {
            // Right click: Erase (Set to Floor, remove entity)
            engine.getLevel().setTile(x, y, TileType.FLOOR);
            Entity ent = engine.getLevel().getEntityAt(x, y);
            if (ent != null) engine.getLevel().removeEntity(ent);
            repaint();
            return;
        }

        // Left Click: Place selected
        switch (selectedType) {
            case 1: engine.getLevel().setTile(x, y, TileType.WALL); break;
            case 2: engine.getLevel().setTile(x, y, TileType.FLOOR); break;
            case 3: engine.getLevel().setTile(x, y, TileType.WATER); break;
            case 4:
                removeEntityAt(x, y);
                engine.getLevel().addEntity(new Box(x, y));
                break;
            case 5:
                removeEntityAt(x, y);
                // Remove existing player if any?
                if (engine.getLevel().getPlayer() != null) engine.getLevel().removeEntity(engine.getLevel().getPlayer());
                engine.getLevel().addEntity(new Player(x, y));
                break;
            case 6:
                removeEntityAt(x, y);
                if (engine.getLevel().getEnemy() != null) engine.getLevel().removeEntity(engine.getLevel().getEnemy());
                engine.getLevel().addEntity(new Enemy(x, y));
                break;
        }
        repaint();
    }

    private void removeEntityAt(int x, int y) {
        Entity e = engine.getLevel().getEntityAt(x, y);
        if (e != null) engine.getLevel().removeEntity(e);
    }

    @Override
    public void mouseReleased(MouseEvent e) {}
    @Override
    public void mouseEntered(MouseEvent e) {}
    @Override
    public void mouseExited(MouseEvent e) {}

    @Override
    public void keyTyped(KeyEvent e) {}

    @Override
    public void keyPressed(KeyEvent e) {
        if (engine.getState() == GameState.WON) return;

        int code = e.getKeyCode();
        Direction dir = null;

        if (code == KeyEvent.VK_W || code == KeyEvent.VK_UP) dir = Direction.UP;
        if (code == KeyEvent.VK_S || code == KeyEvent.VK_DOWN) dir = Direction.DOWN;
        if (code == KeyEvent.VK_A || code == KeyEvent.VK_LEFT) dir = Direction.LEFT;
        if (code == KeyEvent.VK_D || code == KeyEvent.VK_RIGHT) dir = Direction.RIGHT;

        if (dir != null) {
            boolean moved = engine.move(engine.getLevel().getPlayer(), dir);
            if (moved) {
                engine.updateAI();
                repaint();
            }
        }

        if (code == KeyEvent.VK_E) {
            if (engine.getState() == GameState.PLAYING) engine.setState(GameState.EDITING);
            else if (engine.getState() == GameState.EDITING) engine.setState(GameState.PLAYING);
            repaint();
        }

        if (engine.getState() == GameState.EDITING) {
            if (code >= KeyEvent.VK_1 && code <= KeyEvent.VK_6) {
                selectedType = code - KeyEvent.VK_0;
                repaint();
            }
            if (code == KeyEvent.VK_S) engine.saveLevel("level.txt");
            if (code == KeyEvent.VK_L) {
                engine.loadLevel("level.txt");
                // Resize panel if needed? Not implementing resize for now.
                repaint();
            }
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {}

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g;
        // Nearest neighbor scaling for pixel art
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);

        Level level = engine.getLevel();

        // Draw Grid
        for (int y = 0; y < level.getHeight(); y++) {
            for (int x = 0; x < level.getWidth(); x++) {
                TileType type = level.getTile(x, y);
                BufferedImage img = getTileImage(type);
                g2.drawImage(img, x * SCALED_SIZE, y * SCALED_SIZE, SCALED_SIZE, SCALED_SIZE, null);

                // Draw Grid Lines (Optional, maybe subtle)
                g2.setColor(new Color(0, 0, 0, 50));
                g2.drawRect(x * SCALED_SIZE, y * SCALED_SIZE, SCALED_SIZE, SCALED_SIZE);
            }
        }

        // Draw Entities
        for (Entity e : level.getEntities()) {
            BufferedImage img = getEntityImage(e);
            // Draw centered? Or just fill tile?
            // Entities are 32x32 (Cats), Tiles are 16x16.
            // So Cats should be drawn larger?
            // Or scaled to fit?
            // If Cats are 32x32 pixels in source, and tiles are 16x16.
            // If we draw tile at SCALED_SIZE (48px).
            // We should draw Cat at ... well, if 32px is "2 tiles high" in original...
            // But here grid is 1 tile per entity.
            // I'll scale entity to fit the tile, or maybe slightly larger and centered.
            // Let's try drawing them at SCALED_SIZE first.

            g2.drawImage(img, e.getX() * SCALED_SIZE, e.getY() * SCALED_SIZE, SCALED_SIZE, SCALED_SIZE, null);
        }

        // Draw UI Overlay
        if (engine.getState() == GameState.EDITING) {
            g2.setColor(Color.RED);
            g2.setFont(new Font("Monospaced", Font.BOLD, 20));
            g2.drawString("EDITOR MODE", 10, 20);

            String sel = "";
            switch(selectedType) {
                case 1: sel = "WALL"; break;
                case 2: sel = "FLOOR"; break;
                case 3: sel = "WATER"; break;
                case 4: sel = "BOX"; break;
                case 5: sel = "PLAYER"; break;
                case 6: sel = "ENEMY"; break;
            }
            g2.drawString("Selected: " + sel + " [1-6]", 10, 40);
            g2.drawString("[S] Save [L] Load", 10, 60);
        } else if (engine.getState() == GameState.WON) {
            g2.setColor(Color.GREEN);
            g2.setFont(new Font("Monospaced", Font.BOLD, 40));
            g2.drawString("YOU CAUGHT MARK!", 50, 100);
        }
    }

    private BufferedImage getTileImage(TileType type) {
        switch (type) {
            case WALL: return AssetManager.getTile(AssetManager.TILE_WALL);
            case WATER: return AssetManager.getTile(AssetManager.TILE_WATER);
            case BRIDGE: return AssetManager.getTile(AssetManager.TILE_BRIDGE);
            case FLOOR:
            default: return AssetManager.getTile(AssetManager.TILE_FLOOR);
        }
    }

    private BufferedImage getEntityImage(Entity e) {
        if (e instanceof Player) return AssetManager.playerSprite;
        if (e instanceof Enemy) return AssetManager.enemySprite;
        if (e instanceof Box) return AssetManager.boxSprite;
        return null;
    }
}
