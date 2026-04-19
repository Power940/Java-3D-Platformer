package Models;

import Models.Vectors.Vector3;

@SuppressWarnings("unused")

public enum SpawnPoints
{
    DEFAULT(new Vector3(0,5,0)),
    POINT1_0_1(new Vector3(0,5,310)),
    POINT1_1_1(new Vector3(20, 100, 110)),
    POINT1_2_1(new Vector3(0, 250, 340)),
    POINT1_3_1(new Vector3(80, 300, 360));

    private final Vector3 point;

    SpawnPoints(Vector3 point)
    {
        this.point = point;
    }

    public Vector3 GetPoint()
    {
        return this.point;
    }
}