package com.softwareventas.api.servicio;

import com.softwareventas.api.modelo.Proveedor;
import com.softwareventas.api.repositorio.ProveedorRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Locale;

@Service
public class ProveedorService {
    private final ProveedorRepository repository;
    public ProveedorService(ProveedorRepository repository) { this.repository = repository; }

    @Transactional(readOnly = true)
    public List<Proveedor> listar() { return repository.findAll(); }

    @Transactional
    public Proveedor crear(Proveedor proveedor) {
        prepararDatos(proveedor);
        normalizarYValidarDocumento(proveedor);
        if (repository.existsByDocumento(proveedor.getDocumento())) throw new IllegalArgumentException("El documento ya está registrado");
        proveedor.setActivo(true);
        return repository.save(proveedor);
    }

    @Transactional
    public Proveedor actualizar(Integer id, Proveedor datos) {
        prepararDatos(datos);
        normalizarYValidarDocumento(datos);
        Proveedor actual = repository.findById(id).orElseThrow(() -> new EntityNotFoundException("Proveedor no encontrado"));
        if (repository.existsByDocumentoAndIdNot(datos.getDocumento(), id)) throw new IllegalArgumentException("El documento ya está registrado");
        actual.setEmpresa(datos.getEmpresa()); actual.setContacto(datos.getContacto());
        actual.setTipoDocumento(datos.getTipoDocumento()); actual.setDocumento(datos.getDocumento());
        actual.setCategoria(datos.getCategoria()); actual.setTelefono(datos.getTelefono());
        actual.setEmail(datos.getEmail()); actual.setDireccion(datos.getDireccion());
        actual.setDistrito(datos.getDistrito()); actual.setProvincia(datos.getProvincia());
        actual.setDepartamento(datos.getDepartamento()); actual.setActivo(datos.getActivo());
        return repository.save(actual);
    }

    private void prepararDatos(Proveedor proveedor) {
        proveedor.setEmpresa(limpiar(proveedor.getEmpresa()));
        proveedor.setContacto(limpiar(proveedor.getContacto()));
        proveedor.setDocumento(limpiar(proveedor.getDocumento()));
        proveedor.setTelefono(limpiar(proveedor.getTelefono()));
        proveedor.setEmail(limpiar(proveedor.getEmail()));
        proveedor.setDireccion(limpiar(proveedor.getDireccion()));
        proveedor.setDistrito(limpiar(proveedor.getDistrito()));
        proveedor.setProvincia(limpiar(proveedor.getProvincia()));
        proveedor.setDepartamento(limpiar(proveedor.getDepartamento()));
    }

    private String limpiar(String texto) {
        return texto == null || texto.isBlank() ? null : texto.trim();
    }

    private void normalizarYValidarDocumento(Proveedor proveedor) {
        String tipo = proveedor.getTipoDocumento() == null ? "RUC" : proveedor.getTipoDocumento().trim().toUpperCase(Locale.ROOT);
        String documento = proveedor.getDocumento() == null ? "" : proveedor.getDocumento().trim();
        boolean valido = switch (tipo) {
            case "RUC" -> documento.matches("\\d{11}");
            case "DNI" -> documento.matches("\\d{8}");
            case "CE" -> documento.matches("[A-Za-z0-9.-]{6,20}");
            default -> false;
        };
        if (!valido) {
            throw new IllegalArgumentException(switch (tipo) {
                case "RUC" -> "El RUC debe contener exactamente 11 dígitos.";
                case "DNI" -> "El DNI debe contener exactamente 8 dígitos.";
                case "CE" -> "El CE debe contener entre 6 y 20 letras o números.";
                default -> "Selecciona un tipo de documento válido (RUC, DNI o CE).";
            });
        }
        proveedor.setTipoDocumento(tipo);
        proveedor.setDocumento(documento);
    }

    @Transactional
    public void desactivar(Integer id) {
        Proveedor proveedor = repository.findById(id).orElseThrow(() -> new EntityNotFoundException("Proveedor no encontrado"));
        proveedor.setActivo(false);
    }
}
