package rpginventory;
import javax.swing.*;
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> { TelaInventario tela = new TelaInventario(); if (tela.getContentPane().getComponentCount() > 0) tela.setVisible(true); });
    }
}
