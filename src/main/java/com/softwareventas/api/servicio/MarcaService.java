package com.softwareventas.api.servicio;

import com.softwareventas.api.modelo.Marca;
import com.softwareventas.api.repositorio.MarcaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class MarcaService {

    @Autowired
    private MarcaRepository marcaRepository;

    public List<Marca> listarTodos() {
        return marcaRepository.findAll();
    }

    public List<Marca> listarActivas() {
        return marcaRepository.findByActivoTrue();
    }

    public Optional<Marca> buscarPorId(Integer id) {
        return marcaRepository.findById(id);
    }

    public Optional<Marca> buscarPorNombre(String nombre) {
        return marcaRepository.findByNombreIgnoreCase(nombre);
    }

    public List<Marca> buscarPorNombreParcial(String nombre) {
        return marcaRepository.buscarPorNombre(nombre);
    }

    public Marca guardar(Marca marca) {
        return marcaRepository.save(marca);
    }

    public Marca actualizar(Integer id, Marca marcaDetalles) {
        Marca marca = marcaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Marca no encontrada con id: " + id));

        marca.setNombre(marcaDetalles.getNombre());
        marca.setPaisOrigen(marcaDetalles.getPaisOrigen());
        marca.setActivo(marcaDetalles.getActivo());

        return marcaRepository.save(marca);
    }

    public void eliminar(Integer id) {
        Marca marca = marcaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Marca no encontrada con id: " + id));
        marca.setActivo(false);
        marcaRepository.save(marca);
    }

    public void eliminarFisicamente(Integer id) {
        marcaRepository.deleteById(id);
    }

    public boolean existePorNombre(String nombre) {
        return marcaRepository.existsByNombreIgnoreCase(nombre);
    }
}