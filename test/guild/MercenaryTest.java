package guild;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Tests for the mercenary classes: price calculation and the three income rules. */
class MercenaryTest {

    private static final double DELTA = 1e-9;

    /** Helper: adds n units to a mercenary without paying (we only test the formulas here). */
    private static void addUnits(AbstractMercenary m, int n) {
        for (int i = 0; i < n; i++) {
            m.addOne();
        }
    }

    // ---------- Price (AbstractMercenary.getCost) ----------

    @Test
    void firstUnitCostsBaseCost() {
        MeleeMercenary m = new MeleeMercenary("Teszt", 10, 1);
        assertEquals(10, m.getCost());
    }

    @Test
    void costGrowsExponentiallyAndRoundsUp() {
        MeleeMercenary m = new MeleeMercenary("Teszt", 10, 1);
        m.addOne();
        assertEquals(12, m.getCost()); // 10 * 1.15 = 11.5 -> 12
        m.addOne();
        assertEquals(14, m.getCost()); // 10 * 1.15^2 = 13.225 -> 14
    }

    @Test
    void costNeverDecreases() {
        MeleeMercenary m = new MeleeMercenary("Teszt", 100, 1);
        long previous = m.getCost();
        for (int i = 0; i < 50; i++) {
            m.addOne();
            assertTrue(m.getCost() >= previous);
            previous = m.getCost();
        }
    }

    // ---------- MeleeMercenary: linear ----------

    @Test
    void meleeIncomeIsZeroWithNoUnits() {
        assertEquals(0.0, new MeleeMercenary("Lovag", 1100, 40).getIncomePerSecond(), DELTA);
    }

    @Test
    void meleeIncomeIsLinear() {
        MeleeMercenary m = new MeleeMercenary("Lovag", 1100, 40);
        addUnits(m, 3);
        assertEquals(120.0, m.getIncomePerSecond(), DELTA); // 3 * 40
    }

    // ---------- RangedMercenary: +0.5 for every new archer ----------

    @Test
    void rangedSingleUnitHasNoBonus() {
        RangedMercenary r = new RangedMercenary("Íjász", 100, 5);
        addUnits(r, 1);
        assertEquals(5.0, r.getIncomePerSecond(), DELTA);
    }

    @Test
    void rangedEachNewUnitGivesHalfMore() {
        RangedMercenary r = new RangedMercenary("Íjász", 100, 5);
        addUnits(r, 3);
        assertEquals(16.5, r.getIncomePerSecond(), DELTA); // 5 + 5.5 + 6
        r.addOne();
        assertEquals(23.0, r.getIncomePerSecond(), DELTA); // + 6.5
    }

    // ---------- MagicMercenary: synergy multiplier ----------

    @Test
    void magicMultiplierIsOneWithoutOtherUnits() {
        List<AbstractMercenary> guild = new ArrayList<>();
        MagicMercenary mage = new MagicMercenary("Mágus", 12000, 100, guild);
        guild.add(mage);
        addUnits(mage, 2);

        assertEquals(0, mage.countOtherUnits()); // its own units don't count
        assertEquals(1.0, mage.getMultiplier(), DELTA);
        assertEquals(200.0, mage.getIncomePerSecond(), DELTA);
    }

    @Test
    void magicIncomeGrowsWithOtherUnits() {
        List<AbstractMercenary> guild = new ArrayList<>();
        MeleeMercenary paraszt = new MeleeMercenary("Paraszt", 10, 1);
        MagicMercenary mage = new MagicMercenary("Mágus", 12000, 100, guild);
        guild.add(paraszt);
        guild.add(mage);

        addUnits(paraszt, 50);
        addUnits(mage, 2);

        assertEquals(50, mage.countOtherUnits());
        assertEquals(1.5, mage.getMultiplier(), DELTA);          // 1 + 0.01 * 50
        assertEquals(300.0, mage.getIncomePerSecond(), DELTA);   // 2 * 100 * 1.5
    }

    // ---------- Polymorphism ----------

    @Test
    void sameMethodCallGivesDifferentResultsPerType() {
        // Same base numbers, same count, three different rules.
        List<AbstractMercenary> guild = new ArrayList<>();
        AbstractMercenary melee = new MeleeMercenary("M", 10, 10);
        AbstractMercenary ranged = new RangedMercenary("R", 10, 10);
        AbstractMercenary magic = new MagicMercenary("G", 10, 10, guild);
        guild.add(melee);
        guild.add(ranged);
        guild.add(magic);
        addUnits(melee, 2);
        addUnits(ranged, 2);
        addUnits(magic, 2);

        assertEquals(20.0, melee.getIncomePerSecond(), DELTA);  // 2 * 10
        assertEquals(20.5, ranged.getIncomePerSecond(), DELTA); // 10 + 10.5
        assertEquals(20.8, magic.getIncomePerSecond(), DELTA);  // 2 * 10 * (1 + 0.01 * 4)
    }
}