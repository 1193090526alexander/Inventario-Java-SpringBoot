package com.helmer.inventario.usecase.despacho;

import com.helmer.inventario.DespachoEntity;
import com.helmer.inventario.DespachoHistorialEstadoEntity;
import com.helmer.inventario.DespachoHistorialEstadoRepository;
import com.helmer.inventario.EstadoDespacho;
import org.springframework.stereotype.Component;

import java.util.Date;

/**
 * Escribe una fila de auditoría por cada cambio de estado del despacho
 * (regla de negocio: "todo cambio de estado debe quedar registrado"). El
 * diseño original proponía hacer esto vía eventos de dominio
 * (ApplicationEventPublisher + listener); se simplificó a una llamada
 * directa desde cada caso de uso porque el volumen de use cases del módulo
 * ya es alto y esto evita una capa de indirección adicional sin perder la
 * garantía de auditoría — sigue siendo un solo punto de escritura,
 * reutilizado por todos.
 */
@Component
public class HistorialDespachoRegistrador {

    private final DespachoHistorialEstadoRepository despachoHistorialEstadoRepository;

    public HistorialDespachoRegistrador(DespachoHistorialEstadoRepository despachoHistorialEstadoRepository) {
        this.despachoHistorialEstadoRepository = despachoHistorialEstadoRepository;
    }

    public void registrar(DespachoEntity despacho, EstadoDespacho estadoAnterior, String usuario, String observaciones) {
        DespachoHistorialEstadoEntity historial = new DespachoHistorialEstadoEntity();
        historial.setDespacho(despacho);
        historial.setEstadoanterior(estadoAnterior);
        historial.setEstadonuevo(despacho.getEstado());
        historial.setUsuario(usuario);
        historial.setFecha(new Date());
        historial.setObservaciones(observaciones);
        historial.setEmpresa(despacho.getEmpresa());
        despachoHistorialEstadoRepository.save(historial);
    }
}
