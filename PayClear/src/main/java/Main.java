import VistaPrincipal.VistaPrincipal;
import com.formdev.flatlaf.FlatLightLaf;

/**
 * @author Equipo PayClear
 */
public class Main {

    public static void main(String[] args) {
        FlatLightLaf.setup();
        java.awt.EventQueue.invokeLater(() -> new VistaPrincipal().setVisible(true));
    }
}
