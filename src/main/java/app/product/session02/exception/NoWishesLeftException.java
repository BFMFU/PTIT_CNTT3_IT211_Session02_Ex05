package app.product.session02.exception;

public class NoWishesLeftException extends RuntimeException {
    public NoWishesLeftException(String message) {
        super(message);
    }
}

