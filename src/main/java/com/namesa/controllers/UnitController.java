package com.namesa.controllers;

import com.namesa.domain.organization.unit.dto.UnitRequest;
import com.namesa.domain.organization.unit.dto.UnitResponse;
import com.namesa.domain.organization.unit.dto.UnitEmployeeResponse;
import com.namesa.services.UnitService;
import java.net.URI;
import java.util.List;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/units")
public class UnitController {
    private final UnitService units;

    public UnitController(UnitService units) {
        this.units = units;
    }

    @PostMapping
    public ResponseEntity<UnitResponse> create(@RequestBody UnitRequest request) {
        UnitResponse created = units.create(request);
        return ResponseEntity.created(URI.create("/api/v1/units/" + created.id())).body(created);
    }

    @GetMapping
    public List<UnitResponse> list() {
        return units.list();
    }

    @GetMapping("/{id}")
    public UnitResponse get(@PathVariable UUID id) {
        return units.get(id);
    }

    @GetMapping("/{id}/employees")
    public List<UnitEmployeeResponse> employees(@PathVariable UUID id) {
        return units.employees(id);
    }

    @PutMapping("/{id}")
    public UnitResponse update(@PathVariable UUID id, @RequestBody UnitRequest request) {
        return units.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        units.delete(id);
        return ResponseEntity.noContent().build();
    }
}
