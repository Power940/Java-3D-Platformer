package Models.BoxTypes;

import Models.Vectors.Vector3;

import java.awt.*;

@SuppressWarnings("unused")

public class Platform extends Box
{
    public Platform(boolean visibility, boolean active, Vector3 point1, Vector3 point2, Color color, String specialTag)
    {
        super(visibility, active, point1, point2, color, specialTag);
    }


    public Vector3 GetClosestOutsidePoint(Vector3 checkPoint)
    {
        double maxXDifference = Math.abs((maxX + increaseBounding) - checkPoint.X());
        double minXDifference = Math.abs(checkPoint.X() - (minX - increaseBounding));
        double maxYDifference = Math.abs((maxY + increaseBounding) - checkPoint.Y());
        double minYDifference = Math.abs(checkPoint.Y() - (minY - increaseBounding));
        double maxZDifference = Math.abs((maxZ + increaseBounding) - checkPoint.Z());
        double minZDifference = Math.abs(checkPoint.Z() - (minZ - increaseBounding));

        double min = maxXDifference;
        int i = 0;

        if (minXDifference < min)
        {
            min = minXDifference;
            i = 1;
        }
        if (maxYDifference < min)
        {
            min = maxYDifference;
            i = 2;
        }
        if (minYDifference < min)
        {
            min = minYDifference;
            i = 3;
        }
        if (maxZDifference < min)
        {
            min = maxZDifference;
            i = 4;
        }
        if (minZDifference < min)
        {
            i = 5;
        }

        return switch (i)
        {
            case 0 -> new Vector3((maxX + increaseBounding), checkPoint.Y(), checkPoint.Z());
            case 1 -> new Vector3((minX - increaseBounding), checkPoint.Y(), checkPoint.Z());
            case 2 -> new Vector3(checkPoint.X(), (maxY + increaseBounding), checkPoint.Z());
            case 3 -> new Vector3(checkPoint.X(), (minY - increaseBounding), checkPoint.Z());
            case 4 -> new Vector3(checkPoint.X(), checkPoint.Y(), (maxZ + increaseBounding));
            case 5 -> new Vector3(checkPoint.X(), checkPoint.Y(), (minZ - increaseBounding));
            default -> checkPoint;
        };
    }
}