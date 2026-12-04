package tn.fss.cowork.soap.model;

import java.math.BigDecimal;

/**
 * MODEL - The membership plan of a member. It decides the discount on the invoice.
 * BigDecimal is used for money because double has rounding errors (0.1 + 0.2 != 0.3).
 */
public enum Plan {
    PAY_AS_YOU_GO("0"),    // no discount
    MONTHLY("0.15"),       // 15% off
    STUDENT("0.30");       // 30% off

    public final BigDecimal discountRate;

    Plan(String discountRate) {
        this.discountRate = new BigDecimal(discountRate);
    }
}
