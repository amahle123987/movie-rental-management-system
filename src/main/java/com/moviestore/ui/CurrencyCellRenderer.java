package com.moviestore.ui;

import javax.swing.table.DefaultTableCellRenderer;
import java.math.BigDecimal;
import java.text.NumberFormat;

public class CurrencyCellRenderer extends DefaultTableCellRenderer {

    private static final NumberFormat FORMAT = NumberFormat.getCurrencyInstance();

    public CurrencyCellRenderer() {
        setHorizontalAlignment(RIGHT);
    }

    @Override
    protected void setValue(Object value) {
        if (value instanceof BigDecimal bd) {
            setText(FORMAT.format(bd));
        } else if (value instanceof Number n) {
            setText(FORMAT.format(n));
        } else {
            super.setValue(value);
        }
    }
}
