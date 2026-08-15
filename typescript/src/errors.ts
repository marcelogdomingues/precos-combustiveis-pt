/** Thrown when the DGEG API returns a non-2xx response or a `status: false` envelope. */
export class DgegError extends Error {
  /** HTTP status code (0 for network/timeout, or a 2xx with `status: false`). */
  readonly status: number;
  /** The `mensagem` from the envelope, when present. */
  readonly apiMessage?: string;
  /** The raw response body (parsed JSON or text). */
  readonly body: unknown;

  constructor(message: string, status: number, body: unknown = null, apiMessage?: string) {
    super(message);
    this.name = "DgegError";
    this.status = status;
    this.body = body;
    this.apiMessage = apiMessage;
  }
}
