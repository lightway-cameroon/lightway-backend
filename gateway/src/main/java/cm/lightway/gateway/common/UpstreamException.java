package cm.lightway.gateway.common;

public class UpstreamException extends RuntimeException {
    private final int status;
    private final byte[] body;

    public UpstreamException(int status, byte[] body) {
        super("Erreur du service interne : HTTP " + status);
        this.status = status;
        this.body = body;
    }

    public int status() { return status; }
    public byte[] body() { return body; }
}
