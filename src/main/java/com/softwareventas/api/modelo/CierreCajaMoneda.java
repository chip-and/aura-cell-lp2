package com.softwareventas.api.modelo;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "cierre_caja_moneda", uniqueConstraints = @UniqueConstraint(name = "uk_cierre_caja_turno_moneda", columnNames = {"id_caja_turno", "moneda"}))
public class CierreCajaMoneda {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_cierre_caja_moneda")
    private Integer idCierreCajaMoneda;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_caja_turno", nullable = false)
    private CajaTurno turno;

    @Column(name = "moneda", nullable = false, length = 3)
    private String moneda;

    @Column(name = "efectivo_esperado", nullable = false, precision = 14, scale = 2)
    private BigDecimal efectivoEsperado;

    @Column(name = "efectivo_contado", nullable = false, precision = 14, scale = 2)
    private BigDecimal efectivoContado;

    @Column(name = "diferencia", nullable = false, precision = 14, scale = 2)
    private BigDecimal diferencia;

    public Integer getIdCierreCajaMoneda() { return idCierreCajaMoneda; }
    public CajaTurno getTurno() { return turno; }
    public void setTurno(CajaTurno turno) { this.turno = turno; }
    public String getMoneda() { return moneda; }
    public void setMoneda(String moneda) { this.moneda = moneda; }
    public BigDecimal getEfectivoEsperado() { return efectivoEsperado; }
    public void setEfectivoEsperado(BigDecimal efectivoEsperado) { this.efectivoEsperado = efectivoEsperado; }
    public BigDecimal getEfectivoContado() { return efectivoContado; }
    public void setEfectivoContado(BigDecimal efectivoContado) { this.efectivoContado = efectivoContado; }
    public BigDecimal getDiferencia() { return diferencia; }
    public void setDiferencia(BigDecimal diferencia) { this.diferencia = diferencia; }
}
