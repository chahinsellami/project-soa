package tn.fss.cowork.soap.model;

import java.math.BigDecimal;

/** Membership plan of the member: decides the discount applied on the invoice. */
public enum Plan {
    PAY_AS_YOU_GO("0"),
    MONTHLY("0.15"),
    STUDENT("0.30");

    public final BigDecimal discountRate;

    Plan(String discountRate) {
        this.discountRate = new BigDecimal(discountRate);
    }
}
