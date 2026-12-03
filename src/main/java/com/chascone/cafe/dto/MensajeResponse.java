package com.chascone.cafe.dto;

import com.chascone.cafe.model.MensajeContacto;

public record MensajeResponse(
        Long id,
        String nombre,
        String correo,
        String mensaje,
        String estado,
        String fecha,
        String fechaISO,
        String usuario) {

    public static MensajeResponse from(MensajeContacto mensaje) {
        return new MensajeResponse(
                mensaje.getId(),
                mensaje.getNombre(),
                mensaje.getCorreo(),
                mensaje.getMensaje(),
                mensaje.getEstado(),
                mensaje.getFecha(),
                mensaje.getFechaISO(),
                mensaje.getUsuario());
    }
}
