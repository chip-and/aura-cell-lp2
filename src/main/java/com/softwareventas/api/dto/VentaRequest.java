package com.softwareventas.api.dto;

import com.softwareventas.api.modelo.MovimientoCaja;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.util.List;

public class VentaRequest {

    @NotNull(message = "La serie es obligatoria")
    @Positive(message = "La serie debe ser válida")
    private Integer idserie;

    @NotNull(message = "El tipo de comprobante es obligatorio")
    @Positive(message = "El tipo de comprobante debe ser válido")
    private Integer idtipoComprobante;

    @NotNull(message = "El cliente es obligatorio")
    @Positive(message = "El cliente debe ser válido")
    private Integer idcliente;

    @NotBlank(message = "La moneda es obligatoria")
    @Pattern(regexp = "(?i)PEN|USD", message = "La moneda debe ser PEN o USD")
    private String moneda;

    private MovimientoCaja.MetodoPago metodoPago;

    @NotNull(message = "Debe haber al menos un producto")
    @Size(min = 1, message = "Debe haber al menos un producto")
    @Valid
    private List<DetalleVentaRequest> productos;

    public Integer getIdserie() { return idserie; }
    public void setIdserie(Integer idserie) { this.idserie = idserie; }

    public Integer getIdtipoComprobante() { return idtipoComprobante; }
    public void setIdtipoComprobante(Integer idtipoComprobante) { this.idtipoComprobante = idtipoComprobante; }

    public Integer getIdcliente() { return idcliente; }
    public void setIdcliente(Integer idcliente) { this.idcliente = idcliente; }

    public String getMoneda() { return moneda; }
    public void setMoneda(String moneda) { this.moneda = moneda; }

    public MovimientoCaja.MetodoPago getMetodoPago() { return metodoPago; }
    public void setMetodoPago(MovimientoCaja.MetodoPago metodoPago) { this.metodoPago = metodoPago; }

    public List<DetalleVentaRequest> getProductos() { return productos; }
    public void setProductos(List<DetalleVentaRequest> productos) { this.productos = productos; }
}
