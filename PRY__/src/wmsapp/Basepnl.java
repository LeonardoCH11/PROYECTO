package wmsapp;

import java.awt.Color;
import javax.swing.JPanel;

public class Basepnl extends JPanel implements Rfrsh {
    protected Usuario ses;

    public Basepnl(Usuario ses) {
        this.ses = ses;
        setBackground(Color.WHITE);
    }

    public void rfr() {
    }
}
