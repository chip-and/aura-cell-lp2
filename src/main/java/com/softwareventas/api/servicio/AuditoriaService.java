package com.softwareventas.api.servicio;

import com.softwareventas.api.modelo.Auditoria;
import com.softwareventas.api.repositorio.AuditoriaRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class AuditoriaService {
    private final AuditoriaRepository repository;
    public AuditoriaService(AuditoriaRepository repository) { this.repository = repository; }
    public void registrar(String accion, String entidad, Integer entidadId, String detalle) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Auditoria registro = new Auditoria();
        registro.setUsuario(auth == null ? "sistema" : auth.getName());
        registro.setAccion(accion);
        registro.setEntidad(entidad);
        registro.setEntidadId(entidadId);
        registro.setDetalle(detalle);
        repository.save(registro);
    }
}
