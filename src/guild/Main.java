package guild;

import javax.swing.SwingUtilities;

/** Entry point of the program. */
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            GuildData data = new GuildData();                       // 1. the game state (model)
            GuildController controller = new GuildController(data); // 2. the rules (controller)
            MainFrame frame = new MainFrame(controller);            // 3. the window (view)
            frame.setVisible(true);
        });
    }
}