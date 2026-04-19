package Models.Triangle;

import Models.Vectors.Vector2;

import java.awt.*;
import java.awt.geom.Path2D;

@SuppressWarnings("unused")

public class DrawTriangle
{
    private Vector2 point1;
    private Vector2 point2;
    private Vector2 point3;
    private double depth;
    private Color color;


    public DrawTriangle(Vector2 point1, Vector2 point2, Vector2 point3, double depth, Color color)
    {
        this.point1 = point1;
        this.point2 = point2;
        this.point3 = point3;
        this.depth = depth;
        this.color = color;
    }


    // draws the triangle to the screen with the 3 points and color
    public void Draw(Graphics2D graphics2D)
    {
        Path2D.Double triangle = new Path2D.Double();
        triangle.moveTo(point1.X(), point1.Y());
        triangle.lineTo(point2.X(), point2.Y());
        triangle.lineTo(point3.X(), point3.Y());
        triangle.closePath();

        graphics2D.setColor(color);
        graphics2D.fill(triangle);
    }


    public void SetPoint1(Vector2 point1)
    {
        this.point1 = point1;
    }


    public void SetPoint2(Vector2 point2)
    {
        this.point2 = point2;
    }


    public void SetPoint3(Vector2 point3)
    {
        this.point3 = point3;
    }


    public void SetDepth(double depth)
    {
        this.depth = depth;
    }


    public double GetDepth()
    {
        return depth;
    }


    public void SetColor(Color color)
    {
        this.color = color;
    }
}