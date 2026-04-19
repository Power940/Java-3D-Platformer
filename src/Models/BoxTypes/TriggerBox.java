package Models.BoxTypes;

import Models.Vectors.Vector3;

import java.awt.*;

@SuppressWarnings("unused")

public class TriggerBox extends Box
{
    private String effect;


    public TriggerBox(boolean visibility, boolean active, Vector3 point1, Vector3 point2, Color color, String specialTag, String effect)
    {
        super(visibility, active, point1, point2, color, specialTag);
        this.effect = effect;
    }


    public String getEffect()
    {
        return effect;
    }


    public void setEffect(String effect)
    {
        this.effect = effect;
    }
}