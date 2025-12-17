package org.uv.miniquote.dto;

import java.math.BigDecimal;

public class CotizacionDetalleResponse {

    // Identificadores
    private Long productoId;

    // Datos del producto
    private String descripcion;

    // Cantidad solicitada
    private Integer cantidad;

    // Precio en el momento de cotizar
    private BigDecimal precioUnitario;

    // precioUnitario * cantidad
    private BigDecimal totalLinea;

    // =====================
    // getters / setters
    // =====================

    public Long getProductoId() {
        return productoId;
    }

    public void setProductoId(Long productoId) {
        this.productoId = productoId;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public Integer getCantidad() {
        return cantidad;
    }

    public void setCantidad(Integer cantidad) {
        this.cantidad = cantidad;
    }

    public BigDecimal getPrecioUnitario() {
        return precioUnitario;
    }

    public void setPrecioUnitario(BigDecimal precioUnitario) {
        this.precioUnitario = precioUnitario;
    }

    public BigDecimal getTotalLinea() {
        return totalLinea;
    }

    public void setTotalLinea(BigDecimal totalLinea) {
        this.totalLinea = totalLinea;
    }
}

