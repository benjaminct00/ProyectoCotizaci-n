package org.uv.miniquote.dto.request;

public class CotizacionDetalleRequest {

    private Long productoId;
    private Integer cantidad;

    public CotizacionDetalleRequest() {}

    public Long getProductoId() {
        return productoId;
    }

    public void setProductoId(Long productoId) {
        this.productoId = productoId;
    }

    public Integer getCantidad() {
        return cantidad;
    }

    public void setCantidad(Integer cantidad) {
        this.cantidad = cantidad;
    }

    

}
