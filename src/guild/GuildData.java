package guild;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Holds the state of the game (the "model"): the gold and the mercenaries.
 * This class knows nothing about Swing, so it can be tested with JUnit on its own.
 * Serializable: the whole object (with its mercenary list) can be written to a file.
 */
public class GuildData implements Serializable {

    /** Version number of the saved format. Change it if you change the fields in an incompatible way. */
    private static final long serialVersionUID = 1L;

    /** How much gold one click on "Küldetés teljesítése" gives. */
    public static final long CLICK_REWARD = 1;

    /** double, because passive income can be a fraction (e.g. 5.5 gold/s). Shown rounded down. */
    private double gold;

    /** Every mercenary type in the game. The declared type is the abstract base class (polymorphic list). */
    private final List<AbstractMercenary> mercenaries = new ArrayList<>();

    /** A new game: 0 gold, and the list of hireable mercenary types. */
    public GuildData() {
        this.gold = 0;
        //                                 name       cost  income/s
        mercenaries.add(new MeleeMercenary("Paraszt", 10,   1));
        mercenaries.add(new RangedMercenary("Íjász",  100,  5));
        mercenaries.add(new MeleeMercenary("Lovag",   1100, 40));
        // The mage gets the list itself, so it can count the other units for its synergy bonus.
        mercenaries.add(new MagicMercenary("Mágus",   12000, 100, mercenaries));
    }

    public double getGold() {
        return gold;
    }

    /** Adds gold to the treasury. Negative amounts are not allowed. */
    public void addGold(double amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Az összeg nem lehet negatív: " + amount);
        }
        gold += amount;
    }

    /**
     * Takes gold out of the treasury if there is enough.
     * @return true if the gold was spent, false if there wasn't enough (then nothing changes)
     */
    public boolean spendGold(long amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Az összeg nem lehet negatív: " + amount);
        }
        if (gold < amount) {
            return false;
        }
        gold -= amount;
        return true;
    }

    /** Read-only view of the mercenary list: others can look at it, but can't add or remove items. */
    public List<AbstractMercenary> getMercenaries() {
        return Collections.unmodifiableList(mercenaries);
    }

    /** Total passive income: the sum of every mercenary type's income. */
    public double getIncomePerSecond() {
        double total = 0;
        for (AbstractMercenary m : mercenaries) {
            total += m.getIncomePerSecond(); // polymorphism: each type uses its own formula
        }
        return total;
    }
}