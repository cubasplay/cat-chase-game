package com.catgame.tests;

import com.catgame.Main;
import java.awt.Robot;
import java.awt.event.KeyEvent;
import java.awt.Rectangle;
import java.awt.Toolkit;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.File;

public class VisualTest {
    public static void main(String[] args) throws Exception {
        new Thread(() -> Main.main(new String[]{})).start();

        Thread.sleep(2000); // Wait for start

        Robot robot = new Robot();
        robot.setAutoDelay(200);

        // Move Right 3 times
        robot.keyPress(KeyEvent.VK_D); robot.keyRelease(KeyEvent.VK_D);
        robot.keyPress(KeyEvent.VK_D); robot.keyRelease(KeyEvent.VK_D);
        robot.keyPress(KeyEvent.VK_D); robot.keyRelease(KeyEvent.VK_D);

        Thread.sleep(1000);

        // Take screenshot
        Rectangle screenRect = new Rectangle(Toolkit.getDefaultToolkit().getScreenSize());
        BufferedImage screenFullImage = robot.createScreenCapture(screenRect);
        ImageIO.write(screenFullImage, "png", new File("game_screenshot.png"));

        System.out.println("Screenshot saved to game_screenshot.png");
        System.exit(0);
    }
}
