/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package clases.gestion.gui;

import java.awt.Image;
import javax.swing.ImageIcon;
import javax.swing.JLabel;

public class UtilImagen {

    public static void colocarLogo(JLabel etiqueta) {

        ImageIcon icono = new ImageIcon(
            UtilImagen.class.getResource("/imagenes/logo.png")
        );

        double escala = Math.min(
            90.0 / icono.getIconWidth(),
            90.0 / icono.getIconHeight()
        );

        int ancho = (int) (icono.getIconWidth() * escala);
        int alto = (int) (icono.getIconHeight() * escala);

        Image imagen = icono.getImage().getScaledInstance(
            ancho, alto, Image.SCALE_SMOOTH
        );

        etiqueta.setIcon(new ImageIcon(imagen));
        etiqueta.setText("");
        etiqueta.setOpaque(false);
    }
}