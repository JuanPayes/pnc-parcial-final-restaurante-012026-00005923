package com.uca.pncparcialfinalrestaurante.services.mesa;

import com.uca.pncparcialfinalrestaurante.entities.dto.request.MesaRequest;
import com.uca.pncparcialfinalrestaurante.entities.dto.response.MesaResponse;
import com.uca.pncparcialfinalrestaurante.entities.model.Mesa;
import com.uca.pncparcialfinalrestaurante.entities.model.Sucursal;
import com.uca.pncparcialfinalrestaurante.exceptions.DuplicateResourceException;
import com.uca.pncparcialfinalrestaurante.exceptions.ResourceNotFoundException;
import com.uca.pncparcialfinalrestaurante.helpers.enums.EstadoMesa;
import com.uca.pncparcialfinalrestaurante.helpers.mappers.MesaMapper;
import com.uca.pncparcialfinalrestaurante.repository.MesaRepository;
import com.uca.pncparcialfinalrestaurante.repository.SucursalRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
@Transactional
public class MesaServiceImpl implements MesaService {

    private final MesaRepository mesaRepository;
    private final SucursalRepository sucursalRepository;
    private final MesaMapper mesaMapper;

    @Override
    @Transactional(readOnly = true)
    public List<MesaResponse> listarPorSucursal(Long sucursalId) {
        return mesaRepository.findBySucursalId(sucursalId).stream()
                .map(mesaMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public MesaResponse obtenerPorId(Long id) {
        return mesaMapper.toResponse(buscarPorId(id));
    }

    @Override
    public MesaResponse crear(MesaRequest request) {
        Sucursal sucursal = buscarSucursal(request.sucursalId());

        if (mesaRepository.existsByNumeroAndSucursalId(request.numero(), request.sucursalId())) {
            throw new DuplicateResourceException(
                    "Ya existe una mesa con el numero " + request.numero() + " en esa sucursal");
        }

        Mesa mesa = mesaMapper.toEntity(request, sucursal);
        return mesaMapper.toResponse(mesaRepository.save(mesa));
    }

    @Override
    public MesaResponse actualizar(Long id, MesaRequest request) {
        Mesa mesa = buscarPorId(id);
        Sucursal sucursal = buscarSucursal(request.sucursalId());

        boolean cambioUbicacion = !Objects.equals(mesa.getNumero(), request.numero())
                || !Objects.equals(mesa.getSucursal().getId(), request.sucursalId());

        if (cambioUbicacion && mesaRepository.existsByNumeroAndSucursalId(request.numero(), request.sucursalId())) {
            throw new DuplicateResourceException(
                    "Ya existe una mesa con el numero " + request.numero() + " en esa sucursal");
        }

        mesa.setNumero(request.numero());
        mesa.setCapacidad(request.capacidad());
        mesa.setSucursal(sucursal);
        if (request.estado() != null) {
            mesa.setEstado(request.estado());
        }

        return mesaMapper.toResponse(mesaRepository.save(mesa));
    }

    @Override
    public MesaResponse cambiarEstado(Long id, EstadoMesa estado) {
        Mesa mesa = buscarPorId(id);
        mesa.setEstado(estado);
        return mesaMapper.toResponse(mesaRepository.save(mesa));
    }

    private Sucursal buscarSucursal(Long sucursalId) {
        return sucursalRepository.findById(sucursalId)
                .orElseThrow(() -> ResourceNotFoundException.of("Sucursal", sucursalId));
    }

    private Mesa buscarPorId(Long id) {
        return mesaRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Mesa", id));
    }
}
