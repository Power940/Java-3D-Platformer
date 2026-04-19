package Comparator;

import java.util.Comparator;

@SuppressWarnings("unused")

public class EffectSort implements Comparator<String>
{
    @Override
    public int compare(String o1, String o2)
    {
        byte string1 = (byte) ((o1.equals("finish")) ? 0 : (o1.startsWith("checkpoint")) ? 1 : (o1.equals("respawn")) ? 2 : (o1.startsWith("jump")) ? 3 : (o1.startsWith("down")) ? 4 : (o1.startsWith("portal")) ? 5 : 6);
        byte string2 = (byte) ((o2.equals("finish")) ? 0 : (o2.startsWith("checkpoint")) ? 1 : (o2.equals("respawn")) ? 2 : (o2.startsWith("jump")) ? 3 : (o2.startsWith("down")) ? 4 : (o2.startsWith("portal")) ? 5 : 6);
        return string1 - string2;
    }
}