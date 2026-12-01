package guild;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Tests for the model: gold handling and total income. */
class GuildDataTest {

    /** Allowed rounding difference when comparing doubles. */
    private static final double DELTA = 1e-9;

    private GuildData data;

    /** Runs before EVERY test, so each test starts from a fresh, new game. */
    @BeforeEach
    void setUp() {
        data = new GuildData();
    }

    @Test
    void newGameStartsWithZeroGold() {
        assertEquals(0.0, data.getGold(), DELTA);
    }

    @Test
    void newGameHasFourMercenaryTypesWithNoneOwned() {
        assertEquals(4, data.getMercenaries().size());
        for (AbstractMercenary m : data.getMercenaries()) {
            assertEquals(0, m.getCount(), m.getName() + " should start at 0");
        }
    }

    @Test
    void addGoldIncreasesGold() {
        data.addGold(10);
        data.addGold(5.5);
        assertEquals(15.5, data.getGold(), DELTA);
    }

    @Test
    void addGoldRejectsNegativeAmount() {
        assertThrows(IllegalArgumentException.class, () -> data.addGold(-1));
    }

    @Test
    void spendGoldSucceedsWhenEnoughGold() {
        data.addGold(100);
        assertTrue(data.spendGold(30));
        assertEquals(70.0, data.getGold(), DELTA);
    }

    @Test
    void spendGoldSucceedsWithExactAmount() {
        data.addGold(50);
        assertTrue(data.spendGold(50));
        assertEquals(0.0, data.getGold(), DELTA);
    }

    @Test
    void spendGoldFailsAndChangesNothingWhenNotEnoughGold() {
        data.addGold(20);
        assertFalse(data.spendGold(30));
        assertEquals(20.0, data.getGold(), DELTA);
    }

    @Test
    void mercenaryListCannotBeModifiedFromOutside() {
        assertThrows(UnsupportedOperationException.class,
                () -> data.getMercenaries().clear());
    }

    @Test
    void incomeIsZeroWithNoMercenaries() {
        assertEquals(0.0, data.getIncomePerSecond(), DELTA);
    }

    @Test
    void totalIncomeIsSumOfAllTypes() {
        AbstractMercenary paraszt = data.getMercenaries().get(0);
        AbstractMercenary ijasz = data.getMercenaries().get(1);
        paraszt.addOne();
        paraszt.addOne(); // 2 Paraszt: 2 * 1 = 2
        ijasz.addOne();   // 1 Íjász: 5
        assertEquals(7.0, data.getIncomePerSecond(), DELTA);
    }
}