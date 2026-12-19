package uas.laptopcare;
import java.nio.file.Path;
import javax.swing.*;
import uas.laptopcare.gui.App;
import uas.laptopcare.service.Bengkel;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new App(new Bengkel(Path.of("data"))).setVisible(true));
    }
}
