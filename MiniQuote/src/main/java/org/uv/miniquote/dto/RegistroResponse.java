package org.uv.miniquote.dto.response;

public class RegistroResponse {
    private Long userId;
    private String correo;
    private String rol;

    public RegistroResponse() {}

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }

    public String getRol() { return rol; }
    public void setRol(String rol) { this.rol = rol; }
}
