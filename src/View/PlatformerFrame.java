package View;

import Models.Triangle.DrawTriangle;

import javax.swing.*;
import java.awt.*;

@SuppressWarnings("unused")

public class PlatformerFrame extends JComponent
{
    private DrawTriangle[] frameData;
    private double time;
    private int currentLevel;
    private Color background = new Color(200, 200, 200);


    public PlatformerFrame()
    {
    }


    // the top stuff is how I'm just supposed to use drawing in swing from what I read
    // makes a background then loops through every triangle and draws them
    protected void paintComponent(Graphics graphics)
    {
        super.paintComponent(graphics);
        Graphics2D graphics2D = (Graphics2D) graphics;

        if (frameData == null)
        {
            return;
        }

        graphics.setColor(background);
        graphics.fillRect(0, 0, getWidth(), getHeight());

        for (DrawTriangle triangle : frameData)
        {
            triangle.Draw(graphics2D);
        }

        graphics.setColor(new Color(0, 0, 0));
        graphics.setFont(new Font("SansSerif", Font.PLAIN, 50));
        if (currentLevel != 0)
            graphics.drawString(String.format("%.2f", time), 1725, 75);
        if (currentLevel != 0)
            graphics.drawString("Level: " + currentLevel, 50, 75);
        else
            graphics.drawString("Tutorial Level", 50, 75);
    }


    // gets the Models.Triangle.DrawTriangle data and draws all the data to the screen through paintComponent(Graphics)
    public void SetDrawData(DrawTriangle[] frameData, double time, int currentLevel)
    {
        this.time = time;
        this.frameData = frameData;
        this.currentLevel = currentLevel;
        repaint();
    }


    public void SetBackgroundColor(Color background)
    {
        this.background = background;
    }
}