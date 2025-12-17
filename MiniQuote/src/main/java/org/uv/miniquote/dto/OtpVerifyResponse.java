package org.uv.miniquote.dto.response;

public class OtpVerifyResponse {
    private boolean verificado;
    private String mensaje;

    public OtpVerifyResponse() {}

    public OtpVerifyResponse(boolean verificado, String mensaje) {
        this.verificado = verificado;
        this.mensaje = mensaje;
    }

    public boolean isVerificado() { return verificado; }
    public void setVerificado(boolean verificado) { this.verificado = verificado; }

    public String getMensaje() { return mensaje; }
    public void setMensaje(String mensaje) { this.mensaje = mensaje; }
}
