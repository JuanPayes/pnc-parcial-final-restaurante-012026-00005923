package com.uca.pncparcialfinalrestaurante.services.sucursal;

import com.uca.pncparcialfinalrestaurante.entities.dto.request.SucursalRequest;
import com.uca.pncparcialfinalrestaurante.entities.dto.response.SucursalResponse;
import com.uca.pncparcialfinalrestaurante.entities.model.Sucursal;
import com.uca.pncparcialfinalrestaurante.exceptions.ResourceNotFoundException;
import com.uca.pncparcialfinalrestaurante.helpers.mappers.SucursalMapper;
import com.uca.pncparcialfinalrestaurante.repository.SucursalRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class SucursalServiceImpl implements SucursalService {

    private final SucursalRepository sucursalRepository;
    private final SucursalMapper sucursalMapper;

    @Override
    @Transactional(readOnly = true)
    public List<SucursalResponse> listar() {
        return sucursalRepository.findAll().stream()
                .map(sucursalMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public SucursalResponse obtenerPorId(Long id) {
        return sucursalMapper.toResponse(buscarPorId(id));
    }

    @Override
    public SucursalResponse crear(SucursalRequest request) {
        Sucursal sucursal = sucursalMapper.toEntity(request);
        return sucursalMapper.toResponse(sucursalRepository.save(sucursal));
    }

    @Override
    public SucursalResponse actualizar(Long id, SucursalRequest request) {
        Sucursal sucursal = buscarPorId(id);
        sucursal.setNombre(request.nombre());
        sucursal.setDireccion(request.direccion());
        sucursal.setTelefono(request.telefono());
        return sucursalMapper.toResponse(sucursalRepository.save(sucursal));
    }

    @Override
    public SucursalResponse desactivar(Long id) {
        Sucursal sucursal = buscarPorId(id);
        sucursal.setActiva(false);
        return sucursalMapper.toResponse(sucursalRepository.save(sucursal));
    }

    private Sucursal buscarPorId(Long id) {
        return sucursalRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Sucursal", id));
    }
}
