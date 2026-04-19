package Models.Vectors;

@SuppressWarnings("unused")

// represents a 2d vector along with providing some math to use and default values
public class Vector2
{
    private double x;
    private double y;

    public static final Vector2 UP = new Vector2(0, 1);
    public static final Vector2 DOWN = new Vector2(0, -1);
    public static final Vector2 LEFT = new Vector2(-1, 0);
    public static final Vector2 RIGHT = new Vector2(1, 0);
    public static final Vector2 ZERO = new Vector2(0, 0);


    public Vector2(double x, double y)
    {
        this.x = x;
        this.y = y;
    }


    public Vector2(Vector2 initialPoint, Vector2 finalPoint)
    {
        this.x = finalPoint.x - initialPoint.x;
        this.y = finalPoint.y - initialPoint.y;
    }


    @Override
    public String toString()
    {
        return "Models.Vectors.Vector2{x=" + x + ", y=" + y + '}';
    }


    public double X()
    {
        return x;
    }


    public double Y()
    {
        return y;
    }


    public void Set(double x, double y)
    {
        this.x = x;
        this.y = y;
    }
}