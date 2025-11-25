package com.biblioteca.biblioteca.controller;

import com.biblioteca.biblioteca.entity.Prestamo;
import com.biblioteca.biblioteca.service.PrestamoService;
import org.springframework.lang.NonNull;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/prestamos")
@CrossOrigin(origins = "*")
public class PrestamoController {

    private final PrestamoService prestamoService;

    public PrestamoController(PrestamoService prestamoService) {
        this.prestamoService = prestamoService;
    }

    @GetMapping
    public List<Prestamo> listar() {
        return prestamoService.listar();
    }

    @GetMapping("/{id}")
    public Prestamo obtener(@PathVariable @NonNull Long id) {
        return prestamoService.obtenerPorId(id);
    }

    @PostMapping
    public Prestamo crear(@RequestBody @NonNull Prestamo prestamo) {
        return prestamoService.crear(prestamo);
    }

    @PutMapping("/{id}")
    public Prestamo actualizar(@PathVariable @NonNull Long id, @RequestBody @NonNull Prestamo prestamo) {
        return prestamoService.actualizar(id, prestamo);
    }

    @DeleteMapping("/{id}")
    public void eliminar(@PathVariable @NonNull Long id) {
        prestamoService.eliminar(id);
    }
}
