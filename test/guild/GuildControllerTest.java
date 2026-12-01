package guild;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Tests for the controller: clicking, passive income and successful / failed hiring. */
class GuildControllerTest {

    private static final double DELTA = 1e-9;

    private GuildData data;
    private GuildController controller;
    private AbstractMercenary paraszt;

    @BeforeEach
    void setUp() {
        data = new GuildData();
        controller = new GuildController(data);
        paraszt = data.getMercenaries().get(0); // costs 10, gives 1/s
    }

    @Test
    void completeQuestGivesClickReward() {
        controller.completeQuest();
        controller.completeQuest();
        assertEquals(2 * GuildData.CLICK_REWARD, data.getGold(), DELTA);
    }

    @Test
    void successfulHirePaysAndAddsUnit() {
        data.addGold(25);

        assertTrue(controller.hire(paraszt));
        assertEquals(15.0, data.getGold(), DELTA); // 25 - 10
        assertEquals(1, paraszt.getCount());
        assertEquals(12, paraszt.getCost());        // the next one is more expensive
    }

    @Test
    void failedHireChangesNothing() {
        data.addGold(9); // one short

        assertFalse(controller.hire(paraszt));
        assertEquals(9.0, data.getGold(), DELTA);
        assertEquals(0, paraszt.getCount());
        assertEquals(10, paraszt.getCost());
    }

    @Test
    void secondHireFailsWhenPriceRoseAboveGold() {
        data.addGold(20);
        assertTrue(controller.hire(paraszt));  // 20 - 10 = 10 left, next costs 12
        assertFalse(controller.hire(paraszt));
        assertEquals(1, paraszt.getCount());
        assertEquals(10.0, data.getGold(), DELTA);
    }

    @Test
    void tickWithoutMercenariesGivesNothing() {
        controller.tick();
        assertEquals(0.0, data.getGold(), DELTA);
    }

    @Test
    void tickAddsIncomeOncePerCall() {
        data.addGold(22);
        controller.hire(paraszt); // 10
        controller.hire(paraszt); // 12 -> gold is 0, income 2/s

        controller.tick();
        controller.tick();
        controller.tick();
        assertEquals(6.0, data.getGold(), DELTA);
    }

    @Test
    void setDataRejectsNull() {
        assertThrows(IllegalArgumentException.class, () -> controller.setData(null));
    }
}