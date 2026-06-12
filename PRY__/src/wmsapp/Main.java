package wmsapp;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ex) {
        }
        SwingUtilities.invokeLater(() -> {
            Datastore.init();
            FrmLogin f = new FrmLogin();
            f.setVisible(true);
        });
    }
}
