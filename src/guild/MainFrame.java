package guild;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.File;
import java.io.IOException;

/**
 * The main window of the game (the "view").
 * It shows the data from GuildData and forwards the player's actions to the GuildController.
 */
public class MainFrame extends JFrame {

    /** How often the passive income is added, in milliseconds (1000 ms = 1 second). */
    private static final int TICK_MILLIS = 1000;

    private final GuildController controller;

    private JLabel goldLabel;
    private JLabel incomeLabel;

    private JTable mercenaryTable;
    private MercenaryTableModel tableModel;

    /** The "game clock". A field, so we can stop/restart it later (e.g. while saving). */
    private Timer gameTimer;

    public MainFrame(GuildController controller) {
        super("Kalandozó Céh");
        this.controller = controller;

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 600);
        setMinimumSize(new Dimension(600, 400));
        setLocationRelativeTo(null);

        setJMenuBar(createMenuBar());
        setContentPane(createContentPanel());

        refresh(); // show the starting values right away
        startGameTimer();
    }

    /** Builds the top menu bar: Fájl -> Mentés, Betöltés, Kilépés. */
    private JMenuBar createMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        JMenu fileMenu = new JMenu("Fájl");

        JMenuItem saveItem = new JMenuItem("Mentés");
        JMenuItem loadItem = new JMenuItem("Betöltés");
        JMenuItem exitItem = new JMenuItem("Kilépés");

        saveItem.addActionListener(e -> onSave());
        loadItem.addActionListener(e -> onLoad());
        exitItem.addActionListener(e -> dispose());

        fileMenu.add(saveItem);
        fileMenu.add(loadItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);

        menuBar.add(fileMenu);
        return menuBar;
    }

    /** Main area: gold display and quest button on top, mercenary table in the middle. */
    private JPanel createContentPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(createTopPanel(), BorderLayout.NORTH);
        panel.add(createMercenaryPanel(), BorderLayout.CENTER);
        return panel;
    }

    /** Top strip: gold and income on the left, "Küldetés teljesítése" button on the right. */
    private JPanel createTopPanel() {
        JPanel top = new JPanel(new BorderLayout());
        top.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        goldLabel = new JLabel();
        goldLabel.setFont(goldLabel.getFont().deriveFont(Font.BOLD, 20f));
        incomeLabel = new JLabel();

        JPanel labels = new JPanel(new GridLayout(2, 1));
        labels.add(goldLabel);
        labels.add(incomeLabel);

        JButton questButton = new JButton("Küldetés teljesítése");
        questButton.addActionListener(e -> {
            controller.completeQuest();
            refresh();
        });

        top.add(labels, BorderLayout.WEST);
        top.add(questButton, BorderLayout.EAST);
        return top;
    }

    /** The mercenary table with a "Felbérlés" button under it. */
    private JPanel createMercenaryPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 10)); // 10 px vertical gap between parts
        panel.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));

        // 1. The model holds the data, the JTable draws it.
        tableModel = new MercenaryTableModel(controller.getData().getMercenaries());
        mercenaryTable = new JTable(tableModel);
        mercenaryTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION); // only one row at a time
        mercenaryTable.setRowHeight(28);
        mercenaryTable.getTableHeader().setReorderingAllowed(false); // columns can't be dragged around
        mercenaryTable.setRowSelectionInterval(0, 0); // select the first row at start

        // 2. A JScrollPane is needed for the header row to appear (and for scrolling if the list grows).
        panel.add(new JScrollPane(mercenaryTable), BorderLayout.CENTER);

        // 3. The hire button under the table.
        JButton hireButton = new JButton("Felbérlés");
        hireButton.addActionListener(e -> onHireClicked());
        panel.add(hireButton, BorderLayout.SOUTH);

        return panel;
    }

    /** Hires one unit of the mercenary in the selected row. */
    private void onHireClicked() {
        int row = mercenaryTable.getSelectedRow(); // -1 if nothing is selected
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Válassz ki egy zsoldost a táblázatban!");
            return;
        }

        AbstractMercenary selected = tableModel.getMercenaryAt(row);
        boolean success = controller.hire(selected);
        if (!success) {
            JOptionPane.showMessageDialog(this,
                    "Nincs elég aranyad! (" + selected.getName() + " ára: " + selected.getCost() + ")",
                    "Sikertelen felbérlés", JOptionPane.WARNING_MESSAGE);
        }
        refresh();
    }

    /** Creates a file dialog that shows only .dat files. */
    private JFileChooser createFileChooser() {
        JFileChooser chooser = new JFileChooser(new File(System.getProperty("user.dir"))); // start in the program's folder
        chooser.setFileFilter(new FileNameExtensionFilter("Játékállás (*.dat)", "dat"));
        chooser.setSelectedFile(new File(SaveManager.DEFAULT_FILE_NAME));
        return chooser;
    }

    /** Fájl -> Mentés: pause, choose a file, save, report the result, resume. */
    private void onSave() {
        gameTimer.stop(); // pause: no gold changes while we save
        try {
            JFileChooser chooser = createFileChooser();
            if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
                return; // the player pressed Cancel
            }
            File file = chooser.getSelectedFile();
            if (!file.getName().toLowerCase().endsWith(".dat")) {
                file = new File(file.getPath() + ".dat"); // add the extension if it's missing
            }

            SaveManager.save(controller.getData(), file);
            JOptionPane.showMessageDialog(this, "Sikeres mentés:\n" + file.getAbsolutePath());
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "A mentés nem sikerült:\n" + ex.getMessage(),
                    "Hiba", JOptionPane.ERROR_MESSAGE);
        } finally {
            gameTimer.start(); // resume, whether the save worked, failed or was cancelled
        }
    }

    /** Fájl -> Betöltés: pause, choose a file, load it, replace the current state, resume. */
    private void onLoad() {
        gameTimer.stop();
        try {
            JFileChooser chooser = createFileChooser();
            if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
                return;
            }

            GuildData loaded = SaveManager.load(chooser.getSelectedFile());
            controller.setData(loaded);                         // 1. the controller uses the new state
            tableModel.setMercenaries(loaded.getMercenaries()); // 2. the table shows the new list
            if (tableModel.getRowCount() > 0) {
                mercenaryTable.setRowSelectionInterval(0, 0);   //    (setMercenaries cleared the selection)
            }
            refresh();                                          // 3. labels show the new numbers
            JOptionPane.showMessageDialog(this, "Sikeres betöltés.");
        } catch (IOException | ClassNotFoundException ex) {
            // The current game is untouched if loading fails: we only replace it after a successful read.
            JOptionPane.showMessageDialog(this, "A betöltés nem sikerült:\n" + ex.getMessage(),
                    "Hiba", JOptionPane.ERROR_MESSAGE);
        } finally {
            gameTimer.start();
        }
    }

    /**
     * Creates and starts the timer that runs once every second.
     * javax.swing.Timer runs its action on the Event Dispatch Thread,
     * so it is safe to change the labels from inside it.
     */
    private void startGameTimer() {
        gameTimer = new Timer(TICK_MILLIS, e -> {
            controller.tick(); // 1. mercenaries produce gold
            refresh();         // 2. show the new amount
        });
        gameTimer.start();
    }

    /** Copies everything shown on screen from the model. Call it after every change. */
    private void refresh() {
        GuildData data = controller.getData();
        // Gold: show only whole coins (5.5 -> 5). The fraction is still kept in the model.
        goldLabel.setText("Arany: " + (long) Math.floor(data.getGold()));
        // Income: one decimal place, e.g. "16.5"
        incomeLabel.setText(String.format("Bevétel: %.1f arany/mp", data.getIncomePerSecond()));
        tableModel.refresh();
    }
}