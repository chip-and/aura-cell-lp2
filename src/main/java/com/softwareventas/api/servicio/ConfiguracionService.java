package com.softwareventas.api.servicio;

import com.softwareventas.api.modelo.Configuracion;
import com.softwareventas.api.repositorio.ConfiguracionRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ConfiguracionService {

    @Autowired
    private ConfiguracionRepository configuracionRepository;

    @Transactional(readOnly = true)
    public List<Configuracion> listar() {
        return configuracionRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Configuracion obtenerPorClave(String clave) {
        return configuracionRepository.findByClave(clave)
            .orElseThrow(() -> new EntityNotFoundException("Configuraci\u00f3n no encontrada con clave: " + clave));
    }

    @Transactional(readOnly = true)
    public String obtenerValor(String clave) {
        return obtenerPorClave(clave).getValor();
    }

    @Transactional(readOnly = true)
    public Boolean obtenerValorBoolean(String clave) {
        return obtenerPorClave(clave).getValorBoolean();
    }

    @Transactional(readOnly = true)
    public Integer obtenerValorInteger(String clave) {
        return obtenerPorClave(clave).getValorInteger();
    }

    @Transactional(readOnly = true)
    public Double obtenerValorDouble(String clave) {
        return obtenerPorClave(clave).getValorDouble();
    }

    @Transactional
    public Configuracion crear(Configuracion config) {
        if (configuracionRepository.existsByClave(config.getClave())) {
            throw new IllegalArgumentException("Ya existe una configuraci\u00f3n con esa clave");
        }
        return configuracionRepository.save(config);
    }

    @Transactional
    public Configuracion actualizar(String clave, String nuevoValor) {
        Configuracion existente = obtenerPorClave(clave);
        if (!Boolean.TRUE.equals(existente.getEditable())) {
            throw new IllegalArgumentException("Esta configuración no se puede editar");
        }
        if (nuevoValor == null) {
            throw new IllegalArgumentException("El valor es obligatorio");
        }
        existente.setValor(nuevoValor);
        return configuracionRepository.save(existente);
    }

    @Transactional
    public void eliminar(String clave) {
        Configuracion existente = obtenerPorClave(clave);
        if (!Boolean.TRUE.equals(existente.getEditable())) {
            throw new IllegalArgumentException("Esta configuración no se puede eliminar");
        }
        configuracionRepository.deleteById(existente.getIdConfiguracion());
    }
}
