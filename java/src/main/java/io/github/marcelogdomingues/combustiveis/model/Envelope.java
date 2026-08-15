package io.github.marcelogdomingues.combustiveis.model;

/** The envelope every DGEG endpoint wraps its payload in. */
public class Envelope<T> {
    public boolean status;
    public String mensagem;
    public T resultado;
    public String token;
}
