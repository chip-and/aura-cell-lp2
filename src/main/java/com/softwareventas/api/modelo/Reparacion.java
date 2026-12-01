package com.softwareventas.api.modelo;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "reparaciones")
public class Reparacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_reparacion")
    private Long idReparacion;

    @Column(name = "codigo", length = 24, unique = true)
    private String codigo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_cliente", nullable = false)
    private Cliente cliente;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_tecnico")
    private Usuario tecnico;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "creado_por", nullable = false)
    private Usuario creadoPor;

    @Column(name = "id_venta_garantia")
    private Integer idVentaGarantia;

    @Column(name = "tipo_equipo", nullable = false, length = 80)
    private String tipoEquipo;

    @Column(name = "marca", length = 80)
    private String marca;

    @Column(name = "modelo", length = 120)
    private String modelo;

    @Column(name = "accesorios_entregados", length = 500)
    private String accesoriosEntregados;

    @Column(name = "falla_reportada", nullable = false, columnDefinition = "TEXT")
    private String fallaReportada;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_atencion", nullable = false, length = 16)
    private TipoAtencion tipoAtencion = TipoAtencion.REPARACION;

    @Column(name = "referencia_garantia", length = 100)
    private String referenciaGarantia;

    @Enumerated(EnumType.STRING)
    @Column(name = "decision_garantia", nullable = false, length = 16)
    private DecisionGarantia decisionGarantia = DecisionGarantia.NO_APLICA;

    @Column(name = "diagnostico", columnDefinition = "TEXT")
    private String diagnostico;

    @Column(name = "trabajo_realizado", columnDefinition = "TEXT")
    private String trabajoRealizado;

    @Column(name = "repuestos_usados", columnDefinition = "TEXT")
    private String repuestosUsados;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, length = 30)
    private Estado estado = Estado.RECIBIDA;

    @Enumerated(EnumType.STRING)
    @Column(name = "prioridad", nullable = false, length = 16)
    private Prioridad prioridad = Prioridad.NORMAL;

    @Column(name = "costo_estimado", precision = 12, scale = 2)
    private BigDecimal costoEstimado;

    @Column(name = "costo_final", precision = 12, scale = 2)
    private BigDecimal costoFinal;

    @Column(name = "fecha_ingreso", nullable = false)
    private LocalDateTime fechaIngreso;

    @Column(name = "fecha_prometida")
    private LocalDate fechaPrometida;

    @Column(name = "fecha_lista")
    private LocalDateTime fechaLista;

    @Column(name = "fecha_entrega")
    private LocalDateTime fechaEntrega;

    @Column(name = "fecha_actualizacion", nullable = false)
    private LocalDateTime fechaActualizacion;

    @PrePersist
    protected void alCrear() {
        LocalDateTime ahora = LocalDateTime.now();
        if (fechaIngreso == null) fechaIngreso = ahora;
        fechaActualizacion = ahora;
    }

    @PreUpdate
    protected void alActualizar() {
        fechaActualizacion = LocalDateTime.now();
    }

    public enum Estado {
        RECIBIDA, EN_DIAGNOSTICO, ESPERA_REPUESTO, EN_REPARACION, LISTA, NO_REPARABLE, ENTREGADA, ANULADA
    }

    public enum TipoAtencion { REPARACION, GARANTIA }
    public enum DecisionGarantia { NO_APLICA, PENDIENTE, APROBADA, RECHAZADA }
    public enum Prioridad { NORMAL, ALTA, URGENTE }

    public Long getIdReparacion() { return idReparacion; }
    public void setIdReparacion(Long idReparacion) { this.idReparacion = idReparacion; }
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public Cliente getCliente() { return cliente; }
    public void setCliente(Cliente cliente) { this.cliente = cliente; }
    public Usuario getTecnico() { return tecnico; }
    public void setTecnico(Usuario tecnico) { this.tecnico = tecnico; }
    public Usuario getCreadoPor() { return creadoPor; }
    public void setCreadoPor(Usuario creadoPor) { this.creadoPor = creadoPor; }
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
    public TipoAtencion getTipoAtencion() { return tipoAtencion; }
    public void setTipoAtencion(TipoAtencion tipoAtencion) { this.tipoAtencion = tipoAtencion; }
    public String getReferenciaGarantia() { return referenciaGarantia; }
    public void setReferenciaGarantia(String referenciaGarantia) { this.referenciaGarantia = referenciaGarantia; }
    public DecisionGarantia getDecisionGarantia() { return decisionGarantia; }
    public void setDecisionGarantia(DecisionGarantia decisionGarantia) { this.decisionGarantia = decisionGarantia; }
    public String getDiagnostico() { return diagnostico; }
    public void setDiagnostico(String diagnostico) { this.diagnostico = diagnostico; }
    public String getTrabajoRealizado() { return trabajoRealizado; }
    public void setTrabajoRealizado(String trabajoRealizado) { this.trabajoRealizado = trabajoRealizado; }
    public String getRepuestosUsados() { return repuestosUsados; }
    public void setRepuestosUsados(String repuestosUsados) { this.repuestosUsados = repuestosUsados; }
    public Estado getEstado() { return estado; }
    public void setEstado(Estado estado) { this.estado = estado; }
    public Prioridad getPrioridad() { return prioridad; }
    public void setPrioridad(Prioridad prioridad) { this.prioridad = prioridad; }
    public BigDecimal getCostoEstimado() { return costoEstimado; }
    public void setCostoEstimado(BigDecimal costoEstimado) { this.costoEstimado = costoEstimado; }
    public BigDecimal getCostoFinal() { return costoFinal; }
    public void setCostoFinal(BigDecimal costoFinal) { this.costoFinal = costoFinal; }
    public LocalDateTime getFechaIngreso() { return fechaIngreso; }
    public void setFechaIngreso(LocalDateTime fechaIngreso) { this.fechaIngreso = fechaIngreso; }
    public LocalDate getFechaPrometida() { return fechaPrometida; }
    public void setFechaPrometida(LocalDate fechaPrometida) { this.fechaPrometida = fechaPrometida; }
    public LocalDateTime getFechaLista() { return fechaLista; }
    public void setFechaLista(LocalDateTime fechaLista) { this.fechaLista = fechaLista; }
    public LocalDateTime getFechaEntrega() { return fechaEntrega; }
    public void setFechaEntrega(LocalDateTime fechaEntrega) { this.fechaEntrega = fechaEntrega; }
    public LocalDateTime getFechaActualizacion() { return fechaActualizacion; }
    public void setFechaActualizacion(LocalDateTime fechaActualizacion) { this.fechaActualizacion = fechaActualizacion; }
}
