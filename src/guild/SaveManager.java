package guild;

import java.io.*;

/**
 * Writes the game state to a file and reads it back, using Java's built-in serialization.
 * Only static methods: there is nothing to store between calls, so we never create a SaveManager object.
 */
public final class SaveManager {

    /** The suggested file name in the save dialog. */
    public static final String DEFAULT_FILE_NAME = "savegame.dat";

    private SaveManager() {
        // private constructor: nobody can write "new SaveManager()"
    }

    /**
     * Saves the whole GuildData object (gold + every mercenary) into a binary file.
     * @throws IOException if the file can't be written (no permission, disk full, ...)
     */
    public static void save(GuildData data, File file) throws IOException {
        // try-with-resources: the streams are closed automatically at the end, even if an error happens.
        // Each stream is its own resource, so the file is closed even if creating the
        // ObjectOutputStream fails.
        try (FileOutputStream fileOut = new FileOutputStream(file);
             ObjectOutputStream out = new ObjectOutputStream(fileOut)) {
            out.writeObject(data);
        }
    }

    /**
     * Reads a GuildData object back from a file made by save().
     * @throws IOException            if the file can't be read or is damaged
     * @throws ClassNotFoundException if the file contains a class this program doesn't know
     */
    public static GuildData load(File file) throws IOException, ClassNotFoundException {
        // Two separate resources: if the file isn't a valid save, the ObjectInputStream constructor
        // throws, but fileIn was already opened and listed here, so it still gets closed.
        try (FileInputStream fileIn = new FileInputStream(file);
             ObjectInputStream in = new ObjectInputStream(fileIn)) {
            Object obj = in.readObject();
            // readObject returns a plain Object, so we check that it really is a GuildData
            if (!(obj instanceof GuildData)) {
                throw new IOException("A fájl nem érvényes játékállás.");
            }
            return (GuildData) obj;
        }
    }
}