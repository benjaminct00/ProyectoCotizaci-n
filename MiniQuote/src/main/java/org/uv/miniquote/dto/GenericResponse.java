package org.uv.miniquote.dto.response;

public class GenericResponse {
    private boolean ok;
    private String mensaje;

    public GenericResponse() {}

    public GenericResponse(boolean ok, String mensaje) {
        this.ok = ok;
        this.mensaje = mensaje;
    }

    public boolean isOk() { return ok; }
    public void setOk(boolean ok) { this.ok = ok; }

    public String getMensaje() { return mensaje; }
    public void setMensaje(String mensaje) { this.mensaje = mensaje; }
}
