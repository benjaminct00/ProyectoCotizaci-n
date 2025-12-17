package org.uv.miniquote.dto.request;

public class OtpVerificarRequest {
    private String correo;
    private String codigo;

    public OtpVerificarRequest() {}

    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
}
