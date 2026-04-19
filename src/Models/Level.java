package Models;

import Models.BoxTypes.Box;
import Models.BoxTypes.Platform;
import Models.BoxTypes.TriggerBox;
import Models.Vectors.Vector3;

import java.awt.*;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;

@SuppressWarnings("unused")

public class Level
{
    private Box[] boxes;
    private Vector3 lightPoint = Vector3.UP.Clone();

    public Level(Box[] boxes, Vector3 lightPoint)
    {
        this.boxes = boxes;
        this.lightPoint = lightPoint;
    }


    // an option to create the level based on a .txt file with all the box data instead
    public Level(String filePath)
    {
        ArrayList<Box> fileBoxes = new ArrayList<>();
        double scale = 1;

        try (BufferedReader reader = new BufferedReader(new FileReader(filePath)))
        {
            String line = reader.readLine();

            while (line != null)
            {
                String[] data = null;
                try
                {
                    data = line.split(",");

                    if (data[0].equalsIgnoreCase("platform"))
                    {
                        fileBoxes.add(new Platform(
                                Boolean.parseBoolean(data[1].strip()),
                                Boolean.parseBoolean(data[2].strip()),
                                new Vector3(
                                        Double.parseDouble(data[3].strip()) * scale, Double.parseDouble(data[4].strip()) * scale, Double.parseDouble(data[5].strip()) * scale
                                ),
                                new Vector3(
                                        Double.parseDouble(data[6].strip()) * scale, Double.parseDouble(data[7].strip()) * scale, Double.parseDouble(data[8].strip()) * scale
                                ),
                                new Color(
                                        Integer.parseInt(data[9].strip()), Integer.parseInt(data[10].strip()), Integer.parseInt(data[11].strip())
                                ),
                                data[12].strip()
                        ));
                    }
                    else if (data[0].equalsIgnoreCase("trigger"))
                    {
                        fileBoxes.add(new TriggerBox(
                                Boolean.parseBoolean(data[1].strip()),
                                Boolean.parseBoolean(data[2].strip()),
                                new Vector3(
                                        Double.parseDouble(data[3].strip()) * scale, Double.parseDouble(data[4].strip()) * scale, Double.parseDouble(data[5].strip()) * scale
                                ),
                                new Vector3(
                                        Double.parseDouble(data[6].strip()) * scale, Double.parseDouble(data[7].strip()) * scale, Double.parseDouble(data[8].strip()) * scale
                                ),
                                new Color(
                                        Integer.parseInt(data[9].strip()), Integer.parseInt(data[10].strip()), Integer.parseInt(data[11].strip())
                                ),
                                data[12].strip(),
                                data[13].strip()
                        ));
                    }
                    else if (data[0].strip().equalsIgnoreCase("scale"))
                    {
                        scale = Double.parseDouble(data[1].strip());
                    }
                    else if (data[0].strip().equalsIgnoreCase("light"))
                    {
                        lightPoint.Set(Double.parseDouble(data[1].strip()), Double.parseDouble(data[2].strip()), Double.parseDouble(data[3].strip()));
                    }

                    line = reader.readLine();
                } catch (Exception e)
                {
                    System.out.println("Fail");
                    System.out.println("line: " + line);
                    System.out.println("Array: " + Arrays.toString(data));
                    line = reader.readLine();
                }
            }
        } catch (IOException e)
        {
            this.boxes = new Box[0];
            return;
        }

        this.boxes = new Box[fileBoxes.size()];

        for (int i = 0; i < fileBoxes.size(); i++)
        {
            this.boxes[i] = fileBoxes.get(i);
        }
    }


    public Box[] GetLevelData()
    {
        return boxes;
    }


    public TriggerBox[] GetLevelDataTriggerBoxOnly()
    {
        ArrayList<TriggerBox> tempTriggerBoxes = new ArrayList<>();
        for (Box box : boxes)
        {
            if (box instanceof TriggerBox)
            {
                tempTriggerBoxes.add((TriggerBox) box);
            }
        }
        return tempTriggerBoxes.toArray(new TriggerBox[0]);
    }


    public Platform[] GetLevelDataPlatformOnly()
    {
        ArrayList<Platform> tempPlatforms = new ArrayList<>();
        for (Box box : boxes)
        {
            if (box instanceof Platform)
            {
                tempPlatforms.add((Platform) box);
            }
        }
        return tempPlatforms.toArray(new Platform[0]);
    }


    public Box[] GetLevelDataSpecialPlatformOnly()
    {
        ArrayList<Box> tempBoxes = new ArrayList<>();
        for (Box box : GetLevelData())
        {
            if (box.GetSpecialTag() != null)
            {
                tempBoxes.add(box);
            }
        }
        return tempBoxes.toArray(new Box[0]);
    }


    public void SetLevelData(Box[] boxes)
    {
        this.boxes = boxes;
    }


    public Vector3 GetLightPoint()
    {
        return lightPoint;
    }
}