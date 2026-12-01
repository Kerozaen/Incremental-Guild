package guild;

import java.io.Serializable;

/**
 * Common base class of every mercenary type.
 * It stores what all mercenaries have in common (name, price, how many we own),
 * and leaves HOW the income is calculated to the subclasses.
 * Serializable: every subclass inherits this, so all mercenaries can be saved.
 */
public abstract class AbstractMercenary implements Serializable {

    private static final long serialVersionUID = 1L;

    /** How much the price grows with each hire: 1.15 = +15% per unit. */
    public static final double COST_MULTIPLIER = 1.15;

    private final String name;      // e.g. "Paraszt"
    private final long baseCost;    // price of the very first unit
    private final long baseIncome;  // gold per second produced by ONE unit
    private int count;              // how many we own

    protected AbstractMercenary(String name, long baseCost, long baseIncome) {
        this.name = name;
        this.baseCost = baseCost;
        this.baseIncome = baseIncome;
        this.count = 0;
    }

    public String getName()      { return name; }
    public long getBaseCost()    { return baseCost; }
    public long getBaseIncome()  { return baseIncome; }
    public int getCount()        { return count; }

    /**
     * Price of the NEXT unit: baseCost * 1.15^count, rounded up.
     * 0 owned -> baseCost, 1 owned -> baseCost*1.15, 2 owned -> baseCost*1.3225, ...
     */
    public long getCost() {
        return (long) Math.ceil(baseCost * Math.pow(COST_MULTIPLIER, count));
    }

    /** Increases the owned amount by one. Paying is NOT done here, that's the controller's job. */
    public void addOne() {
        count++;
    }

    /**
     * Gold per second produced by ALL units of this type.
     * Abstract: every subclass must decide how it calculates this (polymorphism).
     * double, because some types (e.g. RangedMercenary) can produce fractions.
     */
    public abstract double getIncomePerSecond();
}