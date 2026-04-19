package Managers;

import Models.*;
import Models.Triangle.DrawTriangle;
import Models.Vectors.Vector3;
import Models.BoxTypes.Box;
import View.PlatformerFrame;
import Comparator.EffectSort;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionListener;
import java.awt.image.BufferedImage;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

@SuppressWarnings("unused")

public class GameManager extends JFrame implements MouseMotionListener, KeyListener
{
    private static final int SCREEN_WIDTH = 1920;
    private static final int SCREEN_HEIGHT = 1080;
    private static final int FPS = 120;
    private static final double SENSITIVITY_X = 0.25;
    private static final double SENSITIVITY_Y = 0.25;
    private static final int FOV = 110; // in degrees (FOV % 360 < 180 = normal | FOV % 360 == 180 = nothing | FOV % 360 > 180 = flipped)
    private static final double MOVE_SPEED = 0.5;
    private static final double PLAYER_HEIGHT = 7.5;
    private static final double GRAVITY = -0.015;
    private static final double JUMP_FORCE = 0.8;

    private static final BufferedImage CURSOR_IMG = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB); // invisible cursor image
    private static final Cursor INVISIBLE_CURSOR = Toolkit.getDefaultToolkit().createCustomCursor(CURSOR_IMG, new Point(0, 0), "invisible"); // invisible cursor setting


    private static PlatformerFrame platformerFrame; // frame that holds the game
    private static Camera camera; // handles the rendering math and where the character is
    private static Level level; // holds the level

    private static Robot robot; // for adding mouse locking
    private static double mouseDeltaX = 0; // how much the mouse moves x per frame
    private static double mouseDeltaY = 0; // how much the mouse moves y per frame
    private static double mouseX; // holds the x rotation of the character
    private static double mouseY; // holds the y rotation of the character

    private static double playerYVelocity = 0;
    private static Vector3 playerSpawnPoint;
    private static final HashSet<String> playerEffects = new HashSet<>();
    private static final HashSet<Integer> heldKeys = new HashSet<>(); // contains all currently held keys

    private static long startTime = 0;
    private static double time = 0;
    private static double finishTime = 0;
    private static long frameCount = 0;

    private static boolean levelFinish;
    private static int currentLevel = 0;

    private static boolean flyMode = false;


    public static void Run()
    {
        Setup();

        new Thread(() ->
        {
            final double NSPerFrame = 1000000000.0 / FPS;

            startTime = System.nanoTime();
            long lastFrameTime = startTime;

            while (true)
            {
                long now = System.nanoTime();

                if (now - lastFrameTime >= NSPerFrame)
                {
                    time = (now - startTime) / 1000000000.0;

                    if (!levelFinish)
                    {
                        finishTime = time;
                    }

                    GenerateFacingAndUpVector(camera);
                    Update();
                    Render();

                    frameCount++;
                    lastFrameTime += (long) NSPerFrame;
                }
            }
        }).start();
    }


    // sets up a bunch of values to what they should be on startup
    // bad comment above
    private static void Setup()
    {
        // singleton thing to add mouse and key stuff
        GameManager instance = new GameManager();
        camera = new Camera(Vector3.ZERO, Vector3.FORWARD, Vector3.UP, Math.toRadians(FOV), SCREEN_WIDTH, SCREEN_HEIGHT);
        // main frame
        JFrame frame = new JFrame();
        frame.setSize(SCREEN_WIDTH, SCREEN_HEIGHT);
        frame.setTitle("3D_Platformer");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setFocusable(true);
        frame.setVisible(true);

        platformerFrame = new PlatformerFrame();
        frame.add(platformerFrame);
        Toolkit.getDefaultToolkit().sync();

        frame.requestFocusInWindow();
        frame.addMouseMotionListener(instance);
        frame.addKeyListener(instance);

        platformerFrame.setCursor(INVISIBLE_CURSOR);

        try
        {
            robot = new Robot();
        } catch (AWTException e)
        {
            e.printStackTrace(); // who needs better logging when you can just not error in the first place? think about that one Java
            System.exit(1);
        }

        UpdateCurrentLevel();
    }


    private static void Update()
    {
        if (flyMode)
        {
            if (heldKeys.contains(KeyEvent.VK_SPACE))
            {
                camera.SetPos(new Vector3(
                        camera.GetPos().X(),
                        camera.GetPos().Y() + 0.5,
                        camera.GetPos().Z()
                ));
            }
            if (heldKeys.contains(KeyEvent.VK_CONTROL))
            {
                camera.SetPos(new Vector3(
                        camera.GetPos().X(),
                        camera.GetPos().Y() - 0.5,
                        camera.GetPos().Z()
                ));
            }
        }
        else
        {
            playerYVelocity = Player.ApplyGravityAndYVelocity(GRAVITY, playerYVelocity, PLAYER_HEIGHT, camera.GetPos(), level.GetLevelDataPlatformOnly());
            playerYVelocity = Player.TryJump(heldKeys, playerYVelocity, JUMP_FORCE, camera, PLAYER_HEIGHT, level.GetLevelDataPlatformOnly());
        }

        // get the horizontal movement the player should have based on key presses and where they are looking
        camera.SetPos(Player.HorizontalMovement(heldKeys, camera.GetPos(), MOVE_SPEED, mouseX, level.GetLevelDataPlatformOnly()));

        Player.GetNewTriggerBoxPlayerEffects(level.GetLevelDataTriggerBoxOnly(), camera.GetPos(), playerEffects, PLAYER_HEIGHT);

        ApplyPlayerEffects();
        ApplySpecialTags();

        if (levelFinish)
        {
            LevelFinishEffects();
        }
    }


    // gets all the triangles that makes up platforms, turns those into 2d triangles,
    // then sends all that data to the drawing system
    private static void Render()
    {
        DrawTriangle[] frameData = camera.Generate2DTriangleData(level.GetLevelData(), level.GetLightPoint());
        platformerFrame.SetDrawData(frameData, finishTime, currentLevel);
    }


    private static void ApplyPlayerEffects()
    {
        List<String> sortedPlayerEffects = new ArrayList<>(playerEffects);
        sortedPlayerEffects.sort(new EffectSort());

        for (String effect : sortedPlayerEffects)
        {
            if (effect.equals("finish"))
            {
                levelFinish = true;
            }
            else if (effect.equals("respawn"))
            {
                camera.SetPos(playerSpawnPoint);
            }
            else if (effect.startsWith("jump"))
            {
                playerYVelocity = Double.parseDouble(effect.substring(4));
            }
            else if (effect.startsWith("down"))
            {
                playerYVelocity = -Double.parseDouble(effect.substring(4));
            }
            else if (effect.equals("checkpoint1_1:1") && playerSpawnPoint.equals(SpawnPoints.DEFAULT.GetPoint()))
            {
                playerSpawnPoint = SpawnPoints.POINT1_1_1.GetPoint();
            }
            else if (effect.equals("checkpoint1_2:1") && playerSpawnPoint.equals(SpawnPoints.DEFAULT.GetPoint()))
            {
                playerSpawnPoint = SpawnPoints.POINT1_2_1.GetPoint();
            }
            else if (effect.equals("checkpoint1_3:1") && playerSpawnPoint.equals(SpawnPoints.DEFAULT.GetPoint()))
            {
                playerSpawnPoint = SpawnPoints.POINT1_3_1.GetPoint();
            }
            else if (effect.equals("checkpoint1_0:1") && playerSpawnPoint.equals(SpawnPoints.DEFAULT.GetPoint()))
            {
                playerSpawnPoint = SpawnPoints.POINT1_0_1.GetPoint();
            }
            else if (effect.startsWith("portal"))
            {
                String[] portalData = effect.split(":");
                camera.GetPos().Set(
                        Double.parseDouble(portalData[1]),
                        Double.parseDouble(portalData[2]),
                        Double.parseDouble(portalData[3])
                );
                if (portalData.length > 4 && portalData[4].equals("flip_y"))
                {
                    playerYVelocity = -playerYVelocity;
                }
            }
        }
    }


    private static void ApplySpecialTags()
    {
        for (Box box : level.GetLevelDataSpecialPlatformOnly())
        {
            String[] platformData = box.GetSpecialTag().split(":");

            if (platformData[0].equalsIgnoreCase("move_x"))
            {
                box.MoveXBy(
                        CustomMath.pausingTriangleWave(
                                (frameCount + Double.parseDouble(platformData[3])) / Double.parseDouble(platformData[2])
                        ) * Double.parseDouble(platformData[1])
                );
            }

            if (platformData[0].equalsIgnoreCase("move_y"))
            {
                box.MoveYBy(
                        CustomMath.pausingTriangleWave(
                                (frameCount + Double.parseDouble(platformData[3])) / Double.parseDouble(platformData[2])
                        ) * Double.parseDouble(platformData[1])
                );
            }

            if (platformData[0].equalsIgnoreCase("move_z"))
            {
                box.MoveZBy(
                        CustomMath.pausingTriangleWave(
                                (frameCount + Double.parseDouble(platformData[3])) / Double.parseDouble(platformData[2])
                        ) * Double.parseDouble(platformData[1])
                );
            }

            if (platformData[0].equalsIgnoreCase("move_xyz"))
            {
                double value = CustomMath.pausingTriangleWave(
                        (frameCount + Double.parseDouble(platformData[3])) / Double.parseDouble(platformData[2])
                ) * Double.parseDouble(platformData[1]);

                box.MoveXBy(value);
                box.MoveYBy(value);
                box.MoveZBy(value);
            }

            if (platformData[0].equalsIgnoreCase("clock_xy"))
            {
                box.MoveYBy(
                        Math.sin(
                                Math.toRadians(
                                        (frameCount + Double.parseDouble(platformData[3])) / Double.parseDouble(platformData[2])
                                )
                        ) * Double.parseDouble(platformData[1])
                );
                box.MoveXBy(
                        Math.cos(
                                Math.toRadians(
                                        (frameCount + Double.parseDouble(platformData[3])) / Double.parseDouble(platformData[2])
                                )
                        ) * Double.parseDouble(platformData[1])
                );
            }
        }
    }


    private static void UpdateCurrentLevel()
    {
        level = new Level("src/Levels/level" + currentLevel + ".txt");
        playerSpawnPoint = SpawnPoints.DEFAULT.GetPoint();
        camera.SetPos(playerSpawnPoint);
        playerEffects.clear();
        levelFinish = false;
        platformerFrame.SetBackgroundColor(new Color(200, 200, 200));
        startTime = System.nanoTime();
        frameCount = 0;
    }


    private static void LevelFinishEffects()
    {
        platformerFrame.SetBackgroundColor(new Color(130, 200, 230));

        for (Box box : level.GetLevelData())
        {
            Color currentBoxColor = box.GetColor();
            int[] RGBValues = {currentBoxColor.getRed(), currentBoxColor.getGreen(), currentBoxColor.getBlue()};
            float[] HSBValues = Color.RGBtoHSB(RGBValues[0], RGBValues[1], RGBValues[2], null);

            HSBValues[0] += 0.003f;
            if (HSBValues[0] >= 1.0)
            {
                HSBValues[0] = 0;
            }

            Color newBoxColor = Color.getHSBColor(HSBValues[0], HSBValues[1], HSBValues[2]);
            box.SetColor(newBoxColor);
        }
    }


    // gets how much the mouse moves in the x and y directions then moves the mouse back to the center
    private static void MouseDeltaCalc(MouseEvent e)
    {
        int centerX = platformerFrame.getLocationOnScreen().x + platformerFrame.getWidth() / 2;
        int centerY = platformerFrame.getLocationOnScreen().y + platformerFrame.getHeight() / 2;

        mouseDeltaX += e.getXOnScreen() - centerX;
        mouseDeltaY += e.getYOnScreen() - centerY;

        robot.mouseMove(centerX, centerY);
    }


    // turns the mouse x and y delta values into a rotation value (0 <= x < 2Pi, -Pi/2_ish < y < Pi/2_ish),
    // then takes those values and turns that into a Models.Vectors.Vector3 to represent where the user is looking
    // also gives camera a relative up compared to where the user is looking
    private static void GenerateFacingAndUpVector(Camera camera)
    {
        mouseX -= Math.toRadians(mouseDeltaX) * SENSITIVITY_X;
        mouseY -= Math.toRadians(mouseDeltaY) * SENSITIVITY_Y;

        if (mouseX >= (2 * Math.PI))
        {
            mouseX = mouseX - (2 * Math.PI);
        }
        if (mouseX < 0)
        {
            mouseX = mouseX + (2 * Math.PI);
        }
        mouseY = Math.clamp(mouseY, -(Math.PI / 2 - 0.01), Math.PI / 2 - 0.01);

        double vectorY = Math.sin(mouseY);

        double vectorX = Math.sin(mouseX) * (1 - Math.abs(vectorY));
        double vectorZ = Math.cos(mouseX) * (1 - Math.abs(vectorY));

        Vector3 facing = new Vector3(vectorX, vectorY, vectorZ).Normalize();

        Vector3 right = Vector3.Cross(Vector3.UP, facing).Normalize();
        Vector3 up = Vector3.Cross(facing, right).Normalize();

        camera.SetFacing(facing);
        camera.SetUp(up);

        mouseDeltaX = mouseDeltaY = 0;
    }


    // keyPressed and keyReleased manage a set of which keys are currently pressed
    @Override
    public void keyPressed(KeyEvent e)
    {
        heldKeys.add(e.getKeyCode());

        if (e.getKeyCode() == KeyEvent.VK_J)
        {
            flyMode = !flyMode;
        }
    }


    @Override
    public void keyReleased(KeyEvent e)
    {
        heldKeys.remove(e.getKeyCode());

        if (e.getKeyCode() == KeyEvent.VK_LEFT && currentLevel - 1 >= 0)
        {
            currentLevel--;
            UpdateCurrentLevel();
        }
        if (e.getKeyCode() == KeyEvent.VK_RIGHT && currentLevel + 1 <= 3)
        {
            currentLevel++;
            UpdateCurrentLevel();
        }
    }


    @Override
    public void keyTyped(KeyEvent e)
    {
        // certified key typed moment
    }


    // mouseDragged and mouseMoved call MouseDeltaCalc to avoid repetition
    @Override
    public void mouseDragged(MouseEvent e)
    {
        MouseDeltaCalc(e);
    }


    @Override
    public void mouseMoved(MouseEvent e)
    {
        MouseDeltaCalc(e);
    }
}