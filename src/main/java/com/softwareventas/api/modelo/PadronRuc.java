package com.softwareventas.api.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "padron_reducido_ruc")
public class PadronRuc {
    @Id
    @Column(name = "ruc", columnDefinition = "CHAR(11)", length = 11)
    private String ruc;

    @Column(name = "razon_social", nullable = false, length = 255)
    private String razonSocial;

    @Column(name = "estado_contribuyente", length = 40)
    private String estadoContribuyente;

    @Column(name = "condicion_domicilio", length = 40)
    private String condicionDomicilio;

    @Column(name = "ubigeo", length = 10)
    private String ubigeo;

    @Column(name = "tipo_via", length = 80)
    private String tipoVia;

    @Column(name = "nombre_via", length = 180)
    private String nombreVia;

    @Column(name = "codigo_zona", length = 30)
    private String codigoZona;

    @Column(name = "tipo_zona", length = 80)
    private String tipoZona;

    @Column(name = "numero", length = 30)
    private String numero;

    @Column(name = "interior", length = 30)
    private String interior;

    @Column(name = "lote", length = 30)
    private String lote;

    @Column(name = "departamento", length = 30)
    private String departamento;

    @Column(name = "manzana", length = 30)
    private String manzana;

    @Column(name = "kilometro", length = 30)
    private String kilometro;

    protected PadronRuc() {}

    public String getRuc() { return ruc; }
    public String getRazonSocial() { return razonSocial; }
    public String getEstadoContribuyente() { return estadoContribuyente; }
    public String getCondicionDomicilio() { return condicionDomicilio; }
    public String getUbigeo() { return ubigeo; }
    public String getTipoVia() { return tipoVia; }
    public String getNombreVia() { return nombreVia; }
    public String getCodigoZona() { return codigoZona; }
    public String getTipoZona() { return tipoZona; }
    public String getNumero() { return numero; }
    public String getInterior() { return interior; }
    public String getLote() { return lote; }
    public String getDepartamento() { return departamento; }
    public String getManzana() { return manzana; }
    public String getKilometro() { return kilometro; }
}
