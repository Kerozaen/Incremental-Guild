package guild;

/**
 * The "controller": carries out the player's actions on the model.
 * The window calls these methods, and they contain the game rules.
 */
public class GuildController {

    /** Not final: loading a save replaces it with the loaded object. */
    private GuildData data;

    public GuildController(GuildData data) {
        this.data = data;
    }

    public GuildData getData() {
        return data;
    }

    /** Replaces the whole game state, e.g. with one loaded from a file. */
    public void setData(GuildData newData) {
        if (newData == null) {
            throw new IllegalArgumentException("A játékállapot nem lehet null.");
        }
        this.data = newData;
    }

    /** The player clicked "Küldetés teljesítése". */
    public void completeQuest() {
        data.addGold(GuildData.CLICK_REWARD);
    }

    /**
     * One second of game time has passed: every mercenary delivers its income.
     * The timer in the window calls this once per second.
     */
    public void tick() {
        data.addGold(data.getIncomePerSecond());
    }

    /**
     * Tries to hire one unit of the given mercenary.
     * @return true if the hire succeeded, false if there wasn't enough gold
     */
    public boolean hire(AbstractMercenary mercenary) {
        long cost = mercenary.getCost();   // 1. what does it cost right now?
        if (!data.spendGold(cost)) {       // 2. try to pay
            return false;                  //    not enough gold -> nothing happens
        }
        mercenary.addOne();                // 3. paid -> we own one more (so the price goes up)
        return true;
    }
}