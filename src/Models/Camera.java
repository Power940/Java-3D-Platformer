package Models;

import Models.BoxTypes.Box;
import Models.Triangle.DrawTriangle;
import Models.Triangle.Triangle;
import Models.Vectors.Vector2;
import Models.Vectors.Vector3;

import java.awt.*;
import java.util.ArrayList;

import static Managers.CustomMath.*;

@SuppressWarnings("unused")

public class Camera
{
    private Vector3 pos;
    private Vector3 facing;
    private Vector3 up;

    private final double FOV;

    private final int SCREEN_WIDTH;
    private final int SCREEN_HEIGHT;

    private final double ASPECT;


    public Camera(Vector3 pos, Vector3 facing, Vector3 up, double FOV, int screenWidth, int screenHeight)
    {
        this.pos = pos;
        this.facing = facing.Normalize();
        this.up = up;
        this.FOV = FOV;
        this.SCREEN_WIDTH = screenWidth;
        this.SCREEN_HEIGHT = screenHeight;
        this.ASPECT = (double) screenWidth / screenHeight;
    }


    public void SetPos(Vector3 pos)
    {
        this.pos = pos;
    }


    public Vector3 GetPos()
    {
        return pos;
    }


    public void SetFacing(Vector3 facing)
    {
        this.facing = facing.Normalize();
    }


    public Vector3 GetFacing()
    {
        return facing;
    }


    public void SetUp(Vector3 up)
    {
        this.up = up.Normalize();
    }


    // takes in all boxes that need to be drawn
    // generates relative right compared to the camera and scaling values
    //
    // gets the triangles of each box that is visible
    // performs back face culling
    //
    // makes a Models.Triangle.DrawTriangle out of each triangle and gets the avg depth of each triangle
    // depth sorts all DrawTriangles to draw triangles that are further away first and closer ones last
    //
    // Generate2DTriangleData v72.0!!! "9/10 devs think this sucks!" wow so cool
    // I hate rendering
    public DrawTriangle[] Generate2DTriangleData(Box[] boxes, Vector3 lightPoint)
    {
        Vector3 right = Vector3.Cross(facing, up).Normalize();
        double FOVScaling = (1 / Math.tan(FOV / 2));

        ArrayList<DrawTriangle> drawTriangles = new ArrayList<>();

        for (Box box : boxes)
        {
            if (!box.IsVisible())
            {
                continue;
            }

            for (Triangle triangle : box.GetTriangles())
            {
                if (Vector3.Dot(triangle.Normal(), new Vector3(pos, triangle.GetPoint1())) >= 0 &&
                        Vector3.Dot(triangle.Normal(), new Vector3(pos, triangle.GetPoint2())) >= 0 &&
                        Vector3.Dot(triangle.Normal(), new Vector3(pos, triangle.GetPoint3())) >= 0)
                {
                    continue;
                }

                Vector3[] trianglePoints = triangle.ToArray();
                DrawTriangle tempTriangle = new DrawTriangle(Vector2.ZERO, Vector2.ZERO, Vector2.ZERO, 0, platformShadingSystem(box.GetColor(), triangle, lightPoint));

                double zPoint1 = 0;
                double zPoint2 = 0;

                for (int i = 0; i < trianglePoints.length * 3; i++)
                {
                    Vector3 pointVector = new Vector3(pos, trianglePoints[i % 3]);

                    double x = Vector3.Dot(pointVector, right);
                    double y = Vector3.Dot(pointVector, up);
                    double z = Vector3.Dot(pointVector, facing);

                    double px = (x / Math.clamp(z, 0.01, Double.MAX_VALUE)) * FOVScaling / ASPECT;
                    double py = (y / Math.clamp(z, 0.01, Double.MAX_VALUE)) * FOVScaling;

                    double screenX = (px + 1) * 0.5 * SCREEN_WIDTH;
                    double screenY = (1 - py) * 0.5 * SCREEN_HEIGHT;

                    if (i % 3 == 0)
                    {
                        tempTriangle.SetPoint1(new Vector2(screenX, screenY));
                        zPoint1 = z;
                    }
                    else if (i % 3 == 1)
                    {
                        tempTriangle.SetPoint2(new Vector2(screenX, screenY));
                        zPoint2 = z;
                    }
                    else
                    {
                        tempTriangle.SetPoint3(new Vector2(screenX, screenY));
                        tempTriangle.SetDepth((zPoint1 + zPoint2 + z) / 3.0);
                    }
                }
                if (tempTriangle.GetDepth() > 0)
                {
                    drawTriangles.add(tempTriangle);
                }
            }
        }

        drawTriangles.sort(
                (drawTriangle1, drawTriangle2) -> Double.compare(drawTriangle2.GetDepth(), drawTriangle1.GetDepth())
        );

        DrawTriangle[] drawTrianglesReturn = new DrawTriangle[drawTriangles.size()];
        for (int i = 0; i < drawTriangles.size(); i++)
        {
            drawTrianglesReturn[i] = drawTriangles.get(i);
        }

        return drawTrianglesReturn;
    }


    // sets the color of each triangle based on the angle between its normal and the lightPoint, to create a light
    private static Color platformShadingSystem(Color color, Triangle triangle, Vector3 lightPoint)
    {
        return MultColor(color,
                Map(
                        Vector3.Angle(triangle.Normal(), lightPoint),
                        0.0, Math.PI,
                        1.0, 0.1
                )
        );
    }
}