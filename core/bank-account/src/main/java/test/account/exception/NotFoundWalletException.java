package test.account.exception;

public class NotFoundWalletException extends RuntimeException {
    public NotFoundWalletException(String message) {
        super(message);
    }
}
