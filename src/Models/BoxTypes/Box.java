package Models.BoxTypes;

import Models.Triangle.Triangle;
import Models.Vectors.Vector3;

import java.awt.*;

@SuppressWarnings("unused")

public abstract class Box
{
    protected boolean visibility;
    protected boolean active;

    protected Vector3 point1;
    protected Vector3 point2;

    protected final Vector3 initialPoint1;
    protected final Vector3 initialPoint2;

    protected Color color;

    protected Triangle[] triangles = new Triangle[12];

    protected double maxX;
    protected double minX;
    protected double maxY;
    protected double minY;
    protected double maxZ;
    protected double minZ;

    protected static final double increaseBounding = 2.5;

    protected String specialTag = null;


    public Box(boolean visibility, boolean active, Vector3 point1, Vector3 point2, Color color, String specialTag)
    {
        this.visibility = visibility;
        this.active = active;
        this.color = color;

        // reference type issues moment
        this.initialPoint1 = point1;
        this.initialPoint2 = point2;
        this.point1 = point1.Clone();
        this.point2 = point2.Clone();

        this.specialTag = specialTag;

        CreateMinMaxPoints();
        CreateTriangles();
    }


    public boolean IsVisible()
    {
        return visibility;
    }


    public void SetVisibility(boolean visibility)
    {
        this.visibility = visibility;
    }


    public boolean IsActive()
    {
        return active;
    }


    public void SetActive(boolean active)
    {
        this.active = active;
    }


    public Vector3 GetPoint1()
    {
        return point1;
    }


    public Vector3 GetInitialPoint1()
    {
        return initialPoint1;
    }


    public void SetPoint1(Vector3 point1)
    {
        this.point1 = point1;
        CreateMinMaxPoints();
        CreateTriangles();
    }


    public Vector3 GetPoint2()
    {
        return point2;
    }


    public Vector3 GetInitialPoint2()
    {
        return initialPoint2;
    }


    public void SetPoint2(Vector3 point2)
    {
        this.point2 = point2;
        CreateMinMaxPoints();
        CreateTriangles();
    }


    public Color GetColor()
    {
        return color;
    }


    public void SetColor(Color color)
    {
        this.color = color;
    }


    private void CreateMinMaxPoints()
    {
        maxX = Math.max(point1.X(), point2.X());
        minX = Math.min(point1.X(), point2.X());
        maxY = Math.max(point1.Y(), point2.Y());
        minY = Math.min(point1.Y(), point2.Y());
        maxZ = Math.max(point1.Z(), point2.Z());
        minZ = Math.min(point1.Z(), point2.Z());
    }


    // generates all the triangles for a platform and stores them for when other methods ask for the data
    private void CreateTriangles()
    {
        Vector3[] points = {
                new Vector3(maxX, maxY, maxZ),
                new Vector3(maxX, maxY, minZ),
                new Vector3(maxX, minY, maxZ),
                new Vector3(maxX, minY, minZ),
                new Vector3(minX, maxY, maxZ),
                new Vector3(minX, maxY, minZ),
                new Vector3(minX, minY, maxZ),
                new Vector3(minX, minY, minZ)
        };

        triangles = new Triangle[]{
                new Triangle(points[2], points[0], points[1]),
                new Triangle(points[1], points[3], points[2]),
                new Triangle(points[6], points[2], points[3]),
                new Triangle(points[3], points[7], points[6]),
                new Triangle(points[4], points[6], points[7]),
                new Triangle(points[7], points[5], points[4]),
                new Triangle(points[0], points[4], points[5]),
                new Triangle(points[5], points[1], points[0]),
                new Triangle(points[4], points[0], points[2]),
                new Triangle(points[2], points[6], points[4]),
                new Triangle(points[5], points[7], points[3]),
                new Triangle(points[3], points[1], points[5])
        };
    }


    public Triangle[] GetTriangles()
    {
        return triangles;
    }


    public double GetHighestPoint()
    {
        return maxY;
    }


    public boolean CheckIfColliding(Vector3 checkPoint)
    {
        return this.active &&
                (minX - increaseBounding) <= checkPoint.X() && checkPoint.X() <= (maxX + increaseBounding) &&
                (minY - increaseBounding) <= checkPoint.Y() && checkPoint.Y() <= (maxY + increaseBounding) &&
                (minZ - increaseBounding) <= checkPoint.Z() && checkPoint.Z() <= (maxZ + increaseBounding);
    }


    public void MoveXBy(double xDelta)
    {
        point1.Set(initialPoint1.X() + xDelta, point1.Y(), point1.Z());
        point2.Set(initialPoint2.X() + xDelta, point2.Y(), point2.Z());

        CreateMinMaxPoints();
        CreateTriangles();
    }


    public void MoveYBy(double yDelta)
    {
        point1.Set(point1.X(), initialPoint1.Y() + yDelta, point1.Z());
        point2.Set(point2.X(), initialPoint2.Y() + yDelta, point2.Z());

        CreateMinMaxPoints();
        CreateTriangles();
    }


    public void MoveZBy(double zDelta)
    {
        point1.Set(point1.X(), point1.Y(), initialPoint1.Z() + zDelta);
        point2.Set(point2.X(), point2.Y(), initialPoint2.Z() + zDelta);

        CreateMinMaxPoints();
        CreateTriangles();
    }


    public String GetSpecialTag()
    {
        return specialTag;
    }


    public void SetSpecialTag(String specialTag)
    {
        this.specialTag = specialTag;
    }
}