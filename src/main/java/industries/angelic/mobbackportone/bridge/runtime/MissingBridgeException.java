package industries.angelic.mobbackportone.bridge.runtime;

/** Thrown where converted code reaches a 1.20 member the bridge doesn't cover yet. */
public class MissingBridgeException extends UnsupportedOperationException {

    public MissingBridgeException(String message) {
        super(message);
    }
}
