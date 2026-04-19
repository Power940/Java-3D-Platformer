package Managers;

import Models.BoxTypes.Platform;
import Models.BoxTypes.TriggerBox;
import Models.Camera;
import Models.Vectors.Vector3;

import java.awt.event.KeyEvent;
import java.util.HashSet;

@SuppressWarnings("unused")

public class Player
{
    private static final HashSet<String> effectCheckSkip = new HashSet<>();

    // takes in all keys currently held, where you are, movement speed, where you're looking, and all platforms
    // creates a Vector3 to represent how your movement should change
    // normalizes that vector so the player isn't faster diagonally then multiplies that by movement speed
    // finally does some collision checks
    public static Vector3 HorizontalMovement(HashSet<Integer> heldKeys, Vector3 cameraPos, double moveSpeed, double mouseX, Platform[] platforms)
    {
        Vector3 deltaMove = Vector3.ZERO;

        if (heldKeys.contains(KeyEvent.VK_W))
        {
            deltaMove = new Vector3(Math.sin(mouseX), 0, Math.cos(mouseX));
        }
        if (heldKeys.contains(KeyEvent.VK_A))
        {
            deltaMove = new Vector3(deltaMove.X() + Math.cos(mouseX), 0, deltaMove.Z() - Math.sin(mouseX));
        }
        if (heldKeys.contains(KeyEvent.VK_S))
        {
            deltaMove = new Vector3(deltaMove.X() - Math.sin(mouseX), 0, deltaMove.Z() - Math.cos(mouseX));
        }
        if (heldKeys.contains(KeyEvent.VK_D))
        {
            deltaMove = new Vector3(deltaMove.X() - Math.cos(mouseX), 0, deltaMove.Z() + Math.sin(mouseX));
        }

        deltaMove = deltaMove.Normalize();

        Vector3 newPos = new Vector3(cameraPos.X() + deltaMove.X() * moveSpeed, cameraPos.Y(), cameraPos.Z() + deltaMove.Z() * moveSpeed);

        for (Platform platform : platforms)
        {
            if (!platform.IsActive())
            {
                continue;
            }
            if (platform.CheckIfColliding(newPos))
            {
                newPos = platform.GetClosestOutsidePoint(newPos);
                break;
            }
        }

        return newPos;
    }


    public static double TryJump(HashSet<Integer> heldKeys, double yVelocity, double jumpForce, Camera camera, double yOffset, Platform[] platforms)
    {
        if (heldKeys.contains(KeyEvent.VK_SPACE) && IsOnGround(camera.GetPos(), yOffset, platforms))
        {
            camera.SetPos(new Vector3(camera.GetPos().X(), camera.GetPos().Y() + yOffset, camera.GetPos().Z()));
            return yVelocity + jumpForce;
        }
        else
        {
            return yVelocity;
        }
    }


    public static boolean IsOnGround(Vector3 cameraPos, double yOffset, Platform[] platforms)
    {
        double pointAdjust = 0.1;
        Vector3 bottomPlayerPoint1 = new Vector3(cameraPos.X() + pointAdjust, cameraPos.Y() - yOffset, cameraPos.Z() + pointAdjust);
        Vector3 bottomPlayerPoint2 = new Vector3(cameraPos.X() + pointAdjust, cameraPos.Y() - yOffset, cameraPos.Z() - pointAdjust);
        Vector3 bottomPlayerPoint3 = new Vector3(cameraPos.X() - pointAdjust, cameraPos.Y() - yOffset, cameraPos.Z() + pointAdjust);
        Vector3 bottomPlayerPoint4 = new Vector3(cameraPos.X() - pointAdjust, cameraPos.Y() - yOffset, cameraPos.Z() - pointAdjust);

        for (Platform platform : platforms)
        {
            if (platform.CheckIfColliding(bottomPlayerPoint1) && platform.CheckIfColliding(bottomPlayerPoint2) && platform.CheckIfColliding(bottomPlayerPoint3) && platform.CheckIfColliding(bottomPlayerPoint4))
            {
                cameraPos.Set(cameraPos.X(), platform.GetHighestPoint() + yOffset, cameraPos.Z());
                return true;
            }
        }

        return false;
    }


    public static double ApplyGravityAndYVelocity(double gravity, double yVelocity, double yOffset, Vector3 cameraPos, Platform[] platforms)
    {
        if (!IsOnGround(cameraPos, yOffset, platforms))
        {
            yVelocity += gravity;
            cameraPos.Set(cameraPos.X(), cameraPos.Y() + yVelocity, cameraPos.Z());
        }
        else
        {
            yVelocity = 0;
        }

        return yVelocity;
    }


    public static void GetNewTriggerBoxPlayerEffects(TriggerBox[] triggerBoxes, Vector3 cameraPos, HashSet<String> activeEffects, double playerHeight)
    {
        effectCheckSkip.clear();

        Vector3 lowestPoint = new Vector3(cameraPos.X(), cameraPos.Y() - playerHeight, cameraPos.Z());
        for (TriggerBox triggerBox : triggerBoxes)
        {
            if (!triggerBox.IsActive() || effectCheckSkip.contains(triggerBox.getEffect()))
            {
                continue;
            }

            if (triggerBox.CheckIfColliding(cameraPos) || triggerBox.CheckIfColliding(lowestPoint))
            {
                activeEffects.add(triggerBox.getEffect());
                effectCheckSkip.add(triggerBox.getEffect());
            }
            else
            {
                activeEffects.remove(triggerBox.getEffect());
            }
        }
    }
}