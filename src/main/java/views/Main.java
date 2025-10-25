/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */
package views;

import com.formdev.flatlaf.FlatLightLaf;
import com.formdev.flatlaf.fonts.roboto.FlatRobotoFont;
import java.awt.*;
import javax.swing.*;

/**
 *
 * @author becke
 */
public class Main {

    public static void main(String[] args) {
        try {
            FlatRobotoFont.install(); 
            UIManager.put("defaultFont", new Font("Roboto", Font.PLAIN, 14));
            UIManager.put("Component.arc", 8);
            UIManager.put("TextComponent.arc", 10);
            UIManager.put("Button.arc", 10);
            UIManager.put("Component.focusWidth", 1);
            UIManager.put("TextComponent.margin", new Insets(10, 14, 10, 14));
            FlatLightLaf.setup(); 
        } catch (Exception e) {
            e.printStackTrace();
        }
        Login ventanaLogin = new Login();
        ventanaLogin.setLocationRelativeTo(null);
        ventanaLogin.setVisible(true);
        ventanaLogin.setTitle("Inicio de sesion");
    }
}
