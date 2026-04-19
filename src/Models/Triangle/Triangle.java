package Models.Triangle;

import Models.Vectors.Vector3;

@SuppressWarnings("unused")

// represents a triangle in 3d space along with its normal
public class Triangle
{
    private Vector3 point1;
    private Vector3 point2;
    private Vector3 point3;
    private Vector3 normal;


    public Triangle(Vector3 point1, Vector3 point2, Vector3 point3)
    {
        this.point1 = point1;
        this.point2 = point2;
        this.point3 = point3;
        CreateNormal();
    }


    public Vector3 Normal()
    {
        return normal;
    }


    private void CreateNormal()
    {
        Vector3 side1 = new Vector3(point1.X() - point2.X(), point1.Y() - point2.Y(), point1.Z() - point2.Z());
        Vector3 side2 = new Vector3(point3.X() - point2.X(), point3.Y() - point2.Y(), point3.Z() - point2.Z());
        normal = Vector3.Cross(side1, side2).Normalize();
    }


    public void SetPoint1(Vector3 point1)
    {
        this.point1 = point1;
        CreateNormal();
    }


    public Vector3 GetPoint1()
    {
        return point1;
    }


    public void SetPoint2(Vector3 point2)
    {
        this.point2 = point2;
        CreateNormal();
    }


    public Vector3 GetPoint2()
    {
        return point2;
    }


    public void SetPoint3(Vector3 point3)
    {
        this.point3 = point3;
        CreateNormal();
    }


    public Vector3 GetPoint3()
    {
        return point3;
    }


    public Vector3[] ToArray()
    {
        return new Vector3[]{point1, point2, point3};
    }
}