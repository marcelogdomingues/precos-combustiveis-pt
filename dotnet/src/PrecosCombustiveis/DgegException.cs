namespace PrecosCombustiveis;

/// <summary>Thrown on a non-2xx response or a <c>status: false</c> DGEG envelope.</summary>
public sealed class DgegException : Exception
{
    /// <summary>HTTP status code (0 for network/timeout, or a 2xx with status:false).</summary>
    public int Status { get; }

    /// <summary>The <c>mensagem</c> from the envelope, when present.</summary>
    public string? ApiMessage { get; }

    public string? Body { get; }

    public DgegException(string message, int status, string? apiMessage = null, string? body = null)
        : base(message)
    {
        Status = status;
        ApiMessage = apiMessage;
        Body = body;
    }
}
