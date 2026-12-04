package tn.fss.cowork.soap.business;

/**
 * BUSINESS - An error in the billing rules (bad dates, invoice not found...).
 * It has a code (NOT_FOUND, INVALID_PERIOD...) and a message.
 * It knows nothing about SOAP: the service layer turns it into a SOAP Fault.
 */
public class BillingException extends RuntimeException {
    public final String code;

    public BillingException(String code, String message) {
        super(message);
        this.code = code;
    }
}
