package Models.Vectors;

@SuppressWarnings("unused")

// represents a 3d vector along with providing some math to use and default values
public class Vector3
{
    private double x;
    private double y;
    private double z;

    public static final Vector3 UP = new Vector3(0, 1, 0);
    public static final Vector3 DOWN = new Vector3(0, -1, 0);
    public static final Vector3 LEFT = new Vector3(-1, 0, 0);
    public static final Vector3 RIGHT = new Vector3(1, 0, 0);
    public static final Vector3 FORWARD = new Vector3(0, 0, 1);
    public static final Vector3 BACKWARD = new Vector3(0, 0, -1);
    public static final Vector3 ZERO = new Vector3(0, 0, 0);


    public Vector3(double x, double y, double z)
    {
        this.x = x;
        this.y = y;
        this.z = z;
    }


    public Vector3(Vector3 initialPoint, Vector3 finalPoint)
    {
        this.x = finalPoint.x - initialPoint.x;
        this.y = finalPoint.y - initialPoint.y;
        this.z = finalPoint.z - initialPoint.z;
    }


    @Override
    public String toString()
    {
        return "Models.Vectors.Vector3{x=" + x + ", y=" + y + ", z=" + z + '}';
    }


    @Override
    public boolean equals(Object obj)
    {
        if (!(obj instanceof Vector3 vector3))
        {
            return false;
        }
        return x == vector3.x && y == vector3.y && z == vector3.z;
    }


    public boolean equals(Vector3 vector3, double tolerance)
    {
        return Math.abs(this.x - vector3.x) <= tolerance &&
                Math.abs(this.y - vector3.y) <= tolerance &&
                Math.abs(this.z - vector3.z) <= tolerance;
    }


    public double X()
    {
        return x;
    }


    public double Y()
    {
        return y;
    }


    public double Z()
    {
        return z;
    }


    public double Magnitude()
    {
        return Math.sqrt((x * x) + (y * y) + (z * z));
    }


    public Vector3 Normalize()
    {
        double magnitude = Magnitude();
        if (magnitude == 0.0)
        {
            return ZERO;
        }
        return new Vector3(x / magnitude, y / magnitude, z / magnitude);
    }


    public void Set(double x, double y, double z)
    {
        this.x = x;
        this.y = y;
        this.z = z;
    }


    public void Set(Vector3 newPoint)
    {
        this.x = newPoint.x;
        this.y = newPoint.y;
        this.z = newPoint.z;
    }


    public static double Distance(Vector3 vector1, Vector3 vector2)
    {
        double deltaX = vector1.x - vector2.x;
        double deltaY = vector1.y - vector2.y;
        double deltaZ = vector1.z - vector2.z;
        return Math.sqrt((deltaX * deltaX) + (deltaY * deltaY) + (deltaZ * deltaZ));
    }


    public static Vector3 Cross(Vector3 vector1, Vector3 vector2)
    {
        double crossX = vector1.y * vector2.z - vector1.z * vector2.y;
        double crossY = vector1.z * vector2.x - vector1.x * vector2.z;
        double crossZ = vector1.x * vector2.y - vector1.y * vector2.x;
        return new Vector3(crossX, crossY, crossZ);
    }


    public static double Dot(Vector3 vector1, Vector3 vector2)
    {
        double dotX = vector1.x * vector2.x;
        double dotY = vector1.y * vector2.y;
        double dotZ = vector1.z * vector2.z;
        return dotX + dotY + dotZ;
    }


    public static double Angle(Vector3 vector1, Vector3 vector2)
    {
        double dotProduct = Dot(vector1, vector2);
        double magnitudeProduct = vector1.Magnitude() * vector2.Magnitude();
        return Math.acos(dotProduct / magnitudeProduct);
    }


    public Vector3 Clone()
    {
        return new Vector3(this.x, this.y, this.z);
    }
}