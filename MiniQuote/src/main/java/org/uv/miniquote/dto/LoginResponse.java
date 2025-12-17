/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package org.uv.miniquote.dto;

/**
 *
 * @author erick
 */
public class LoginResponse {

    private boolean ok;
    private String mensaje;
    private Long userId;
    private String correo;
    private String rol;
    private boolean otpRequired;

    public LoginResponse() {}

    // Constructor rápido para errores
    public LoginResponse(boolean ok, String mensaje) {
        this.ok = ok;
        this.mensaje = mensaje;
    }

    // Getters y setters
    public boolean isOk() { return ok; }
    public void setOk(boolean ok) { this.ok = ok; }

    public String getMensaje() { return mensaje; }
    public void setMensaje(String mensaje) { this.mensaje = mensaje; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }

    public String getRol() { return rol; }
    public void setRol(String rol) { this.rol = rol; }

    public boolean isOtpRequired() { return otpRequired; }
    public void setOtpRequired(boolean otpRequired) { this.otpRequired = otpRequired; }
}
