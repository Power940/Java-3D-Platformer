// Dominick M's OPP Final Project
// All Java 3D Platformer

// W - Move Forward
// A - Move Left
// S - Move Backward
// D - Move Right
// Space - Jump | (Fly Mode) -> Move Up
// Control - (Fly Mode) -> Move Down
// J - Toggle Fly Mode

package Managers;

import javax.swing.*;

public class Main
{
    public static void main(String[] args)
    {
        // invoke later to fix draw issues
        SwingUtilities.invokeLater(GameManager::Run);
    }
}



// Last Checked 3/4/2026 | 2:25 PM
// Code Line Count:         ~1784
// Levels(1-3) Line Count:  ~503
// Total Line Count:        ~2287