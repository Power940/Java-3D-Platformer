package Managers;

import java.awt.*;

@SuppressWarnings("unused")

public class CustomMath
{
    public static double pausingTriangleWave(double angle)
    {
        double reducedAngle = ((angle % 360) + 360) % 360;

        if (0 <= reducedAngle && reducedAngle <= 80)
        {
            return reducedAngle / 80;
        }
        else if (100 <= reducedAngle && reducedAngle <= 260)
        {
            return (-reducedAngle / 80) + 2.25;
        }
        else if (280 <= reducedAngle && reducedAngle <= 360)
        {
            return (reducedAngle / 80) - 4.5;
        }
        else if (80 <= reducedAngle && reducedAngle <= 100)
        {
            return 1;
        }
        else
        {
            return -1;
        }
    }


    // just in case I want to map stuff I guess
    public static double Map(double value, double initialMin, double initialMax, double finalMin, double finalMax)
    {
        if (Double.isNaN(value))
        {
            return finalMin;
        }
        return (value - initialMin) / (initialMax - initialMin) * (finalMax - finalMin) + finalMin;
    }


    public static Color MultColor(Color color, double mult)
    {
        return new Color((int) (color.getRed() * mult), (int) (color.getGreen() * mult), (int) (color.getBlue() * mult));
    }
}