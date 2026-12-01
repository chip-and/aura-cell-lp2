package com.softwareventas.api.servicio;

import com.softwareventas.api.modelo.Direccion;
import com.softwareventas.api.modelo.Cliente;
import com.softwareventas.api.repositorio.ClienteRepository;
import com.softwareventas.api.repositorio.DireccionRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DireccionService {

    @Autowired
    private DireccionRepository direccionRepository;

    @Autowired
    private ClienteRepository clienteRepository;

    @Transactional(readOnly = true)
    public List<Direccion> listar() {
        return direccionRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Direccion> listarPorCliente(Integer idCliente) {
        return direccionRepository.findByClienteIdCliente(idCliente);
    }

    @Transactional(readOnly = true)
    public Direccion obtenerPorId(Integer id) {
        return direccionRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Direcci\u00f3n no encontrada con ID: " + id));
    }

    @Transactional
    public Direccion crear(@Valid Direccion direccion) {
        if (direccion.getIdCliente() == null) {
            throw new IllegalArgumentException("El ID del cliente es obligatorio");
        }
        Cliente cliente = clienteRepository.findById(direccion.getIdCliente())
            .orElseThrow(() -> new EntityNotFoundException("Cliente no encontrado con ID: " + direccion.getIdCliente()));
        
        if (direccionRepository.existsByDireccionAndClienteIdClienteAndIdDireccionNot(direccion.getDireccion(), direccion.getIdCliente(), 0)) {
            throw new IllegalArgumentException("Ya existe una direcci\u00f3n igual para este cliente");
        }
        
        direccion.setEstado(true);
        return direccionRepository.save(direccion);
    }

    @Transactional
    public Direccion actualizar(Integer id, @Valid Direccion datos) {
        Direccion existente = obtenerPorId(id);
        
        if (direccionRepository.existsByDireccionAndClienteIdClienteAndIdDireccionNot(datos.getDireccion(), datos.getIdCliente(), id)) {
            throw new IllegalArgumentException("Ya existe otra direcci\u00f3n igual para este cliente");
        }

        existente.setDireccion(datos.getDireccion());
        existente.setDistrito(datos.getDistrito());
        existente.setProvincia(datos.getProvincia());
        existente.setDepartamento(datos.getDepartamento());
        existente.setIdTipoDireccion(datos.getIdTipoDireccion());
        existente.setEstado(datos.getEstado());
        return direccionRepository.save(existente);
    }

    @Transactional
    public void eliminar(Integer id) {
        Direccion existente = obtenerPorId(id);
        existente.setEstado(false);
        direccionRepository.save(existente);
    }
}