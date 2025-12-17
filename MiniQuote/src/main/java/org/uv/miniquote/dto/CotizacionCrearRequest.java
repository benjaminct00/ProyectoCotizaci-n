package org.uv.miniquote.dto.request;

import java.util.List;

public class CotizacionCrearRequest {
    private List<CotizacionDetalleRequest> detalles;

    public CotizacionCrearRequest() {}

    public List<CotizacionDetalleRequest> getDetalles() { return detalles; }
    public void setDetalles(List<CotizacionDetalleRequest> detalles) { this.detalles = detalles; }
}
