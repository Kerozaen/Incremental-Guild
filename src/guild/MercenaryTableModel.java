package guild;

import javax.swing.table.AbstractTableModel;
import java.util.List;

/**
 * Tells the JTable WHAT to display: how many rows and columns there are,
 * and what is in each cell. The JTable itself only does the drawing.
 * Each row is one mercenary type.
 */
public class MercenaryTableModel extends AbstractTableModel {

    /** Column headers. The index in this array is the column number. */
    private static final String[] COLUMN_NAMES = {"Zsoldos", "Ár", "Birtokolt", "Bevétel / mp"};

    /** Column numbers as named constants, so the switch below is readable. */
    private static final int COL_NAME = 0;
    private static final int COL_COST = 1;
    private static final int COL_COUNT = 2;
    private static final int COL_INCOME = 3;

    /** Not final: after loading a save we show the loaded list instead. */
    private List<AbstractMercenary> mercenaries;

    public MercenaryTableModel(List<AbstractMercenary> mercenaries) {
        this.mercenaries = mercenaries;
    }

    /** How many rows: one per mercenary type. */
    @Override
    public int getRowCount() {
        return mercenaries.size();
    }

    /** How many columns. */
    @Override
    public int getColumnCount() {
        return COLUMN_NAMES.length;
    }

    /** The header text of a column. */
    @Override
    public String getColumnName(int column) {
        return COLUMN_NAMES[column];
    }

    /**
     * The type of data in a column. The JTable uses it to choose how to draw the cell:
     * numbers (Long, Integer) are right-aligned, text is left-aligned.
     */
    @Override
    public Class<?> getColumnClass(int column) {
        switch (column) {
            case COL_NAME:   return String.class;
            case COL_COST:   return Long.class;
            case COL_COUNT:  return Integer.class;
            case COL_INCOME: return Double.class; // can be a fraction, e.g. 16.5
            default:         return Object.class;
        }
    }

    /** What is in the cell at (row, column). The JTable calls this for every visible cell. */
    @Override
    public Object getValueAt(int row, int column) {
        AbstractMercenary m = mercenaries.get(row);
        switch (column) {
            case COL_NAME:   return m.getName();
            case COL_COST:   return m.getCost();
            case COL_COUNT:  return m.getCount();
            case COL_INCOME: return m.getIncomePerSecond();
            default: throw new IllegalArgumentException("Nincs ilyen oszlop: " + column);
        }
    }

    /**
     * Switches the table to a different list (after loading).
     * Here fireTableDataChanged is the right call: the whole content is new.
     */
    public void setMercenaries(List<AbstractMercenary> mercenaries) {
        this.mercenaries = mercenaries;
        fireTableDataChanged();
    }

    /** Returns the mercenary in the given row (used when the player hires the selected row). */
    public AbstractMercenary getMercenaryAt(int row) {
        return mercenaries.get(row);
    }

    /**
     * Tells the JTable that the values changed and it must redraw them.
     * fireTableRowsUpdated keeps the selected row selected
     * (fireTableDataChanged would clear the selection on every tick).
     */
    public void refresh() {
        if (getRowCount() > 0) {
            fireTableRowsUpdated(0, getRowCount() - 1);
        }
    }
}