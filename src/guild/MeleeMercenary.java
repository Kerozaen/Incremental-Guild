package guild;

/**
 * A mercenary with linear income: every unit produces the same amount.
 * 3 units with baseIncome 2 -> 6 gold per second.
 * Paraszt, Íjász and Lovag will all be MeleeMercenary objects with different numbers.
 */
public class MeleeMercenary extends AbstractMercenary {

    private static final long serialVersionUID = 1L;

    public MeleeMercenary(String name, long baseCost, long baseIncome) {
        super(name, baseCost, baseIncome); // let the base class store the common data
    }

    @Override
    public double getIncomePerSecond() {
        return getCount() * getBaseIncome();
    }
}