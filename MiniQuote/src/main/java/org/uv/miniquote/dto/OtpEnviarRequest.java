package org.uv.miniquote.dto.request;

public class OtpEnviarRequest {
    private String correo;
    private String telefono;

    public OtpEnviarRequest() {}

    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
}
