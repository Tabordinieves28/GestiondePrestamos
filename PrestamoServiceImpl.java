package com.biblioteca.biblioteca.service.impl;

import com.biblioteca.biblioteca.entity.*;
import com.biblioteca.biblioteca.repository.*;
import com.biblioteca.biblioteca.service.PrestamoService;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class PrestamoServiceImpl implements PrestamoService {

    private final PrestamoRepository prestamoRepository;
    private final UsuarioRepository usuarioRepository;
    private final EjemplarRepository ejemplarRepository;
    private final MultaRepository multaRepository;
    private final PrecioMultaRepository precioMultaRepository;

    public PrestamoServiceImpl(PrestamoRepository prestamoRepository,
                               UsuarioRepository usuarioRepository,
                               EjemplarRepository ejemplarRepository,
                               MultaRepository multaRepository,
                               PrecioMultaRepository precioMultaRepository) {
        this.prestamoRepository = prestamoRepository;
        this.usuarioRepository = usuarioRepository;
        this.ejemplarRepository = ejemplarRepository;
        this.multaRepository = multaRepository;
        this.precioMultaRepository = precioMultaRepository;
    }

    @Override
    @Transactional
    public Prestamo crear(@NonNull Prestamo prestamo) {
        // Validar existencia usuario y ejemplar
        Long usuarioId = prestamo.getUsuario() != null ? prestamo.getUsuario().getId() : null;
        Long ejemplarId = prestamo.getEjemplar() != null ? prestamo.getEjemplar().getId() : null;
        
        if (usuarioId == null) {
            throw new RuntimeException("Usuario no puede ser null");
        }
        if (ejemplarId == null) {
            throw new RuntimeException("Ejemplar no puede ser null");
        }
        
        usuarioRepository.findById(usuarioId).orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        Ejemplar e = ejemplarRepository.findById(ejemplarId).orElseThrow(() -> new RuntimeException("Ejemplar no encontrado"));

        if (!Boolean.TRUE.equals(e.getDisponible())) {
            throw new RuntimeException("Ejemplar no disponible");
        }

        prestamo.setFechaPrestamo(LocalDate.now());
        prestamo.setFechaDevolucion(LocalDate.now().plusDays(15)); // regla +15 días
        prestamo.setDevuelto(false);
        Prestamo p = prestamoRepository.save(prestamo);

        // Marcar ejemplar como no disponible
        e.setDisponible(false);
        ejemplarRepository.save(e);
        
        return p;
    }

    @Override
    public Prestamo obtenerPorId(@NonNull Long id) {
        return prestamoRepository.findById(id).orElse(null);
    }

    @Override
    public List<Prestamo> listar() {
        return prestamoRepository.findAll();
    }

    @Override
    @Transactional
    public Prestamo actualizar(@NonNull Long id, @NonNull Prestamo prestamo) {
        Prestamo existente = prestamoRepository.findById(id).orElseThrow(() -> new RuntimeException("Prestamo no encontrado"));
        // actualizar campos permitidos
        existente.setDevuelto(prestamo.getDevuelto());
        return prestamoRepository.save(existente);
    }

    @Override
    @Transactional
    public void eliminar(@NonNull Long id) {
        if (prestamoRepository.existsById(id)) {
            prestamoRepository.deleteById(id);
        }
    }

    @Override
    @Transactional
    public Prestamo devolverLibro(@NonNull Long idPrestamo) {
        Prestamo p = prestamoRepository.findById(idPrestamo).orElseThrow(() -> new RuntimeException("Prestamo no encontrado"));

        if (Boolean.TRUE.equals(p.getDevuelto())) {
            throw new RuntimeException("Ya fue devuelto");
        }

        // Guardar fecha de devolución original antes de actualizarla
        LocalDate fechaDevolucionOriginal = p.getFechaDevolucion();
        
        // marcar devuelto y liberar ejemplar
        p.setDevuelto(true);
        p.setFechaDevolucion(LocalDate.now());
        Ejemplar e = p.getEjemplar();
        e.setDisponible(true);
        ejemplarRepository.save(e);

        // calcular multa si aplica (usando la fecha original de devolución esperada)
        LocalDate esperado = fechaDevolucionOriginal;
        LocalDate real = LocalDate.now();
        if (real.isAfter(esperado)) {
            long dias = ChronoUnit.DAYS.between(esperado, real);
            // calcular monto según PrecioMulta vigente
            PrecioMulta precio = precioMultaRepository.findTopByOrderByVigenteDesdeDesc();
            double monto = (precio != null ? precio.getValorPorDia() : 1.0) * dias;

            Multa m = new Multa();
            m.setMonto(monto);
            m.setFechaGeneracion(LocalDate.now());
            m.setPrestamo(p);
            multaRepository.save(m);

            p.setMulta(m);
        }

        return prestamoRepository.save(p);
    }

    // método auxiliar para job: marcar vencidos y generar multas
    @Transactional
    public void procesarVencidos() {
        List<Prestamo> list = prestamoRepository.findByDevueltoFalseAndFechaDevolucionBefore(LocalDate.now());
        for (Prestamo p : list) {
            // si no tiene multa generar
            if (p.getMulta() == null) {
                long dias = ChronoUnit.DAYS.between(p.getFechaDevolucion(), LocalDate.now());
                PrecioMulta precio = precioMultaRepository.findTopByOrderByVigenteDesdeDesc();
                double monto = (precio != null ? precio.getValorPorDia() : 1.0) * dias;

                Multa m = new Multa();
                m.setMonto(monto);
                m.setFechaGeneracion(LocalDate.now());
                m.setPrestamo(p);
                multaRepository.save(m);
                p.setMulta(m);
                prestamoRepository.save(p);
            }
        }
    }
}
