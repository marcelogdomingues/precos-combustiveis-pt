package io.github.marcelogdomingues.combustiveis;

/** Thrown on a non-2xx response or a {@code status: false} DGEG envelope. */
public class DgegException extends RuntimeException {

    private final int status;
    private final String apiMessage;
    private final String body;

    public DgegException(String message, int status, String apiMessage, String body) {
        super(message);
        this.status = status;
        this.apiMessage = apiMessage;
        this.body = body;
    }

    /** HTTP status code (0 for network/timeout, or a 2xx with status:false). */
    public int getStatus() {
        return status;
    }

    /** The {@code mensagem} from the envelope, when present. */
    public String getApiMessage() {
        return apiMessage;
    }

    public String getBody() {
        return body;
    }
}
