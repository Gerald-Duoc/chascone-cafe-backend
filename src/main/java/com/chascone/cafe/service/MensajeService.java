package com.chascone.cafe.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.chascone.cafe.dto.MensajeRequest;
import com.chascone.cafe.dto.MensajeResponse;
import com.chascone.cafe.exception.RecursoNoEncontradoException;
import com.chascone.cafe.model.MensajeContacto;
import com.chascone.cafe.repository.MensajeContactoRepository;
import com.chascone.cafe.util.Fechas;
import com.chascone.cafe.util.Validaciones;

@Service
public class MensajeService {

    private final MensajeContactoRepository mensajeRepository;

    public MensajeService(MensajeContactoRepository mensajeRepository) {
        this.mensajeRepository = mensajeRepository;
    }

    public List<MensajeResponse> listar() {
        return mensajeRepository.findAllByOrderByIdDesc().stream()
                .map(MensajeResponse::from)
                .toList();
    }

    public MensajeResponse crear(MensajeRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Los datos del mensaje son obligatorios.");
        }

        Validaciones.validarTextoObligatorio(request.nombre(), "El nombre", 3);
        Validaciones.validarCorreo(request.correo());
        Validaciones.validarTextoObligatorio(request.mensaje(), "El mensaje", 10);

        if (request.mensaje().trim().length() > 500) {
            throw new IllegalArgumentException("El mensaje no puede superar los 500 caracteres.");
        }

        MensajeContacto mensaje = new MensajeContacto();
        mensaje.setNombre(request.nombre().trim());
        mensaje.setCorreo(request.correo().trim().toLowerCase());
        mensaje.setMensaje(request.mensaje().trim());
        mensaje.setEstado("Nuevo");
        mensaje.setFecha(Fechas.legible());
        mensaje.setFechaISO(Fechas.iso());
        mensaje.setUsuario(Validaciones.esBlanco(request.usuario()) ? "Invitado" : request.usuario().trim());

        return MensajeResponse.from(mensajeRepository.save(mensaje));
    }

    public MensajeResponse cambiarEstado(Long id, String estado) {
        MensajeContacto mensaje = buscar(id);
        mensaje.setEstado(normalizarEstado(estado));
        return MensajeResponse.from(mensajeRepository.save(mensaje));
    }

    public void eliminar(Long id) {
        MensajeContacto mensaje = buscar(id);
        mensajeRepository.delete(mensaje);
    }

    private String normalizarEstado(String estado) {
        String valor = estado == null ? "" : estado.trim().toLowerCase();
        if (valor.equals("nuevo")) {
            return "Nuevo";
        }
        if (valor.equals("leido") || valor.equals("leído")) {
            return "Leído";
        }
        throw new IllegalArgumentException("Estado de mensaje no válido. Usa Nuevo o Leído.");
    }

    private MensajeContacto buscar(Long id) {
        return mensajeRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Mensaje no encontrado con id " + id));
    }
}
