/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package app;

/**
 *
 * @author mmazn
 */
import gui.MainFrame;
import javax.swing.SwingUtilities;
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {

            MainFrame frame = new MainFrame();

            frame.setTitle("Parallel K-Means Clustering");
            frame.setSize(900, 750);
            frame.setLocationRelativeTo(null);
            frame.setDefaultCloseOperation(
                    javax.swing.JFrame.EXIT_ON_CLOSE
            );

            frame.setVisible(true);
        });
    }
}
