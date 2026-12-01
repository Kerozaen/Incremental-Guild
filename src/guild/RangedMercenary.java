package guild;

/**
 * A ranged mercenary (e.g. Íjász).
 * Special rule: every new archer produces BONUS_PER_UNIT more than the previous one.
 * With baseIncome 5 and bonus 0.5:
 *   1st archer: 5.0,  2nd: 5.5,  3rd: 6.0,  4th: 6.5 ...
 *   total with 3 archers = 5.0 + 5.5 + 6.0 = 16.5 gold/s
 */
public class RangedMercenary extends AbstractMercenary {

    private static final long serialVersionUID = 1L;

    /** How much more each new archer produces than the previous one. */
    public static final double BONUS_PER_UNIT = 0.5;

    public RangedMercenary(String name, long baseCost, long baseIncome) {
        super(name, baseCost, baseIncome);
    }

    /**
     * Total income of all archers.
     * Base part:  count * baseIncome            (every archer gets the base)
     * Bonus part: 0.5 * (0 + 1 + 2 + ... + (count-1))
     *           = 0.5 * count * (count - 1) / 2  (sum of 0..n-1, Gauss formula)
     */
    @Override
    public double getIncomePerSecond() {
        int n = getCount();
        double basePart = n * getBaseIncome();
        double bonusPart = BONUS_PER_UNIT * n * (n - 1) / 2.0;
        return basePart + bonusPart;
    }
}