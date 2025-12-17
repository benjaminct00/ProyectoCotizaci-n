package org.uv.miniquote.dto.request;

public class CotizacionDecisionRequest {
    private String motivo; // opcional

    public CotizacionDecisionRequest() {}

    public String getMotivo() { return motivo; }
    public void setMotivo(String motivo) { this.motivo = motivo; }
}
