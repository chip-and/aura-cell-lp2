package com.softwareventas.api.dto;

import com.softwareventas.api.modelo.Reparacion;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public final class ReparacionDtos {
    private ReparacionDtos() {}

    public record ClienteOpcion(Integer idCliente, String nombre, String telefono) {}
    public record TecnicoOpcion(Integer idUsuario, String nombre) {}
    public record Catalogos(List<ClienteOpcion> clientes, List<TecnicoOpcion> tecnicos) {}
    public record Historial(LocalDateTime fecha, String usuario, Reparacion.Estado estadoAnterior,
                            Reparacion.Estado estadoNuevo, String detalle) {}
    public record Fila(Long idReparacion, String codigo, String cliente, String telefonoCliente,
                       Integer idTecnico, String tecnico, String tipoEquipo, String marca, String modelo,
                       String fallaReportada, Reparacion.TipoAtencion tipoAtencion, String referenciaGarantia,
                       Reparacion.DecisionGarantia decisionGarantia, Reparacion.Estado estado, Reparacion.Prioridad prioridad,
                       BigDecimal costoEstimado, BigDecimal costoFinal, LocalDate fechaPrometida,
                       LocalDateTime fechaIngreso, LocalDateTime fechaActualizacion) {}
    public record Detalle(Fila orden, String accesoriosEntregados, String diagnostico,
                          String trabajoRealizado, String repuestosUsados, LocalDateTime fechaLista,
                          LocalDateTime fechaEntrega, List<Historial> historial) {}

    public static class CrearRequest {
        @NotNull private Integer idCliente;
        private Integer idTecnico;
        private Integer idVentaGarantia;
        @NotBlank @Size(max = 80) private String tipoEquipo;
        @Size(max = 80) private String marca;
        @Size(max = 120) private String modelo;
        @Size(max = 500) private String accesoriosEntregados;
        @NotBlank @Size(max = 4000) private String fallaReportada;
        private Reparacion.TipoAtencion tipoAtencion;
        @Size(max = 100) private String referenciaGarantia;
        private Reparacion.Prioridad prioridad;
        @DecimalMin("0.00") private BigDecimal costoEstimado;
        private LocalDate fechaPrometida;
        @Size(max = 1000) private String notaIngreso;

        public Integer getIdCliente() { return idCliente; }
        public void setIdCliente(Integer idCliente) { this.idCliente = idCliente; }
        public Integer getIdTecnico() { return idTecnico; }
        public void setIdTecnico(Integer idTecnico) { this.idTecnico = idTecnico; }
        public Integer getIdVentaGarantia() { return idVentaGarantia; }
        public void setIdVentaGarantia(Integer idVentaGarantia) { this.idVentaGarantia = idVentaGarantia; }
        public String getTipoEquipo() { return tipoEquipo; }
        public void setTipoEquipo(String tipoEquipo) { this.tipoEquipo = tipoEquipo; }
        public String getMarca() { return marca; }
        public void setMarca(String marca) { this.marca = marca; }
        public String getModelo() { return modelo; }
        public void setModelo(String modelo) { this.modelo = modelo; }
        public String getAccesoriosEntregados() { return accesoriosEntregados; }
        public void setAccesoriosEntregados(String accesoriosEntregados) { this.accesoriosEntregados = accesoriosEntregados; }
        public String getFallaReportada() { return fallaReportada; }
        public void setFallaReportada(String fallaReportada) { this.fallaReportada = fallaReportada; }
        public Reparacion.TipoAtencion getTipoAtencion() { return tipoAtencion; }
        public void setTipoAtencion(Reparacion.TipoAtencion tipoAtencion) { this.tipoAtencion = tipoAtencion; }
        public String getReferenciaGarantia() { return referenciaGarantia; }
        public void setReferenciaGarantia(String referenciaGarantia) { this.referenciaGarantia = referenciaGarantia; }
        public Reparacion.Prioridad getPrioridad() { return prioridad; }
        public void setPrioridad(Reparacion.Prioridad prioridad) { this.prioridad = prioridad; }
        public BigDecimal getCostoEstimado() { return costoEstimado; }
        public void setCostoEstimado(BigDecimal costoEstimado) { this.costoEstimado = costoEstimado; }
        public LocalDate getFechaPrometida() { return fechaPrometida; }
        public void setFechaPrometida(LocalDate fechaPrometida) { this.fechaPrometida = fechaPrometida; }
        public String getNotaIngreso() { return notaIngreso; }
        public void setNotaIngreso(String notaIngreso) { this.notaIngreso = notaIngreso; }
    }

    public static class AvanceRequest {
        @NotNull private Reparacion.Estado estado;
        private Reparacion.DecisionGarantia decisionGarantia;
        @Size(max = 4000) private String diagnostico;
        @Size(max = 4000) private String trabajoRealizado;
        @Size(max = 2000) private String repuestosUsados;
        @DecimalMin("0.00") private BigDecimal costoFinal;
        @Size(max = 1000) private String comentario;

        public Reparacion.Estado getEstado() { return estado; }
        public void setEstado(Reparacion.Estado estado) { this.estado = estado; }
        public Reparacion.DecisionGarantia getDecisionGarantia() { return decisionGarantia; }
        public void setDecisionGarantia(Reparacion.DecisionGarantia decisionGarantia) { this.decisionGarantia = decisionGarantia; }
        public String getDiagnostico() { return diagnostico; }
        public void setDiagnostico(String diagnostico) { this.diagnostico = diagnostico; }
        public String getTrabajoRealizado() { return trabajoRealizado; }
        public void setTrabajoRealizado(String trabajoRealizado) { this.trabajoRealizado = trabajoRealizado; }
        public String getRepuestosUsados() { return repuestosUsados; }
        public void setRepuestosUsados(String repuestosUsados) { this.repuestosUsados = repuestosUsados; }
        public BigDecimal getCostoFinal() { return costoFinal; }
        public void setCostoFinal(BigDecimal costoFinal) { this.costoFinal = costoFinal; }
        public String getComentario() { return comentario; }
        public void setComentario(String comentario) { this.comentario = comentario; }
    }

    public static class AsignarRequest {
        @NotNull private Integer idTecnico;
        public Integer getIdTecnico() { return idTecnico; }
        public void setIdTecnico(Integer idTecnico) { this.idTecnico = idTecnico; }
    }
}
