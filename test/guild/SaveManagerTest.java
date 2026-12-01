package guild;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/** Tests for saving and loading. */
class SaveManagerTest {

    private static final double DELTA = 1e-9;

    /**
     * JUnit creates an empty temporary folder for each test and deletes it afterwards,
     * so the tests never leave files behind.
     */
    @TempDir
    Path tempDir;

    @Test
    void savedGameLoadsBackTheSame() throws Exception {
        GuildData original = new GuildData();
        GuildController controller = new GuildController(original);
        original.addGold(100000);
        for (int i = 0; i < 5; i++) controller.hire(original.getMercenaries().get(0));
        for (int i = 0; i < 3; i++) controller.hire(original.getMercenaries().get(1));
        controller.hire(original.getMercenaries().get(3));

        File file = tempDir.resolve("savegame.dat").toFile();
        SaveManager.save(original, file);
        GuildData loaded = SaveManager.load(file);

        assertNotSame(original, loaded); // a new object...
        assertEquals(original.getGold(), loaded.getGold(), DELTA); // ...with the same content
        assertEquals(original.getIncomePerSecond(), loaded.getIncomePerSecond(), DELTA);
        for (int i = 0; i < original.getMercenaries().size(); i++) {
            AbstractMercenary a = original.getMercenaries().get(i);
            AbstractMercenary b = loaded.getMercenaries().get(i);
            assertEquals(a.getName(), b.getName());
            assertEquals(a.getCount(), b.getCount());
            assertEquals(a.getClass(), b.getClass()); // the subclass type survives too
        }
    }

    @Test
    void loadedMageSeesTheLoadedList() throws Exception {
        GuildData original = new GuildData();
        File file = tempDir.resolve("mage.dat").toFile();
        SaveManager.save(original, file);

        GuildData loaded = SaveManager.load(file);
        MagicMercenary mage = (MagicMercenary) loaded.getMercenaries().get(3);
        loaded.getMercenaries().get(0).addOne(); // a Paraszt in the LOADED game

        assertEquals(1, mage.countOtherUnits());
    }

    @Test
    void loadingMissingFileThrows() {
        File missing = tempDir.resolve("nincs_ilyen.dat").toFile();
        assertThrows(IOException.class, () -> SaveManager.load(missing));
    }

    @Test
    void loadingDamagedFileThrows() throws Exception {
        File bad = tempDir.resolve("rossz.dat").toFile();
        try (FileOutputStream out = new FileOutputStream(bad)) {
            out.write("ez nem mentés".getBytes());
        }
        assertThrows(IOException.class, () -> SaveManager.load(bad));
    }
}