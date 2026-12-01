package guild;

import java.util.List;

/**
 * A magic mercenary (e.g. Mágus).
 * Special rule (synergy): the mages' income is multiplied by a bonus
 * that grows with the number of OTHER mercenary units the guild owns.
 *
 *   multiplier = 1 + SYNERGY_PER_UNIT * (number of other units)
 *   income     = count * baseIncome * multiplier
 *
 * Example: 2 mages, baseIncome 100, 50 other units -> 2 * 100 * 1.5 = 300 gold/s
 */
public class MagicMercenary extends AbstractMercenary {

    private static final long serialVersionUID = 1L;

    /** +1% income for every other mercenary unit owned. */
    public static final double SYNERGY_PER_UNIT = 0.01;

    /**
     * The guild's whole mercenary list (this mage is in it too).
     * The mage needs it to count the other units.
     */
    private final List<AbstractMercenary> guild;

    public MagicMercenary(String name, long baseCost, long baseIncome, List<AbstractMercenary> guild) {
        super(name, baseCost, baseIncome);
        this.guild = guild;
    }

    /** How many units the guild owns, not counting this mercenary type. */
    public int countOtherUnits() {
        int total = 0;
        for (AbstractMercenary m : guild) {
            if (m != this) {          // skip ourselves (!= compares object identity here)
                total += m.getCount();
            }
        }
        return total;
    }

    /** The current synergy multiplier, e.g. 1.5 with 50 other units. */
    public double getMultiplier() {
        return 1.0 + SYNERGY_PER_UNIT * countOtherUnits();
    }

    @Override
    public double getIncomePerSecond() {
        return getCount() * getBaseIncome() * getMultiplier();
    }
}