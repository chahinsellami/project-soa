package tn.fss.cowork.soap.business;

/** Business error, independent of SOAP. The service layer turns it into a SOAP Fault. */
public class BillingException extends RuntimeException {
    public final String code;

    public BillingException(String code, String message) {
        super(message);
        this.code = code;
    }
}
