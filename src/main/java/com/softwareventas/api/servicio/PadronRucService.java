package com.softwareventas.api.servicio;

import com.softwareventas.api.modelo.PadronRuc;
import com.softwareventas.api.repositorio.PadronRucRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.stream.Collectors;

@Service
public class PadronRucService {
    private final PadronRucRepository repository;

    public PadronRucService(PadronRucRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public ConsultaRuc buscar(String numero) {
        String ruc = numero == null ? "" : numero.trim();
        if (!ruc.matches("\\d{11}")) {
            throw new IllegalArgumentException("Ingresa un RUC de 11 dígitos.");
        }
        PadronRuc registro = repository.findById(ruc).orElse(null);
        if (registro == null) return null;
        return new ConsultaRuc(registro.getRuc(), registro.getRazonSocial(), registro.getEstadoContribuyente(),
                registro.getCondicionDomicilio(), registro.getUbigeo(), direccionCompleta(registro));
    }

    private String direccionCompleta(PadronRuc registro) {
        String direccion = Arrays.asList(registro.getTipoVia(), registro.getNombreVia(),
                        prefijo("N.°", registro.getNumero()), prefijo("Int.", registro.getInterior()),
                        prefijo("Dpto.", registro.getDepartamento()), prefijo("Lote", registro.getLote()),
                        prefijo("Mz.", registro.getManzana()),
                        prefijo("Km.", registro.getKilometro()), registro.getTipoZona(), registro.getCodigoZona())
                .stream()
                .filter(this::presente)
                .collect(Collectors.joining(" "));
        return direccion.isBlank() ? null : direccion;
    }

    private String prefijo(String prefijo, String valor) {
        return presente(valor) ? prefijo + " " + valor.trim() : null;
    }

    private boolean presente(String valor) {
        return valor != null && !valor.isBlank() && !"-".equals(valor.trim());
    }

    public record ConsultaRuc(String ruc, String razonSocial, String estadoContribuyente,
                              String condicionDomicilio, String ubigeo, String direccion) {}
}
