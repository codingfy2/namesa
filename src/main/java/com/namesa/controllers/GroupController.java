package com.namesa.controllers;

import com.namesa.domain.organization.group.dto.GroupRequest;
import com.namesa.domain.organization.group.dto.GroupResponse;
import com.namesa.domain.organization.group.dto.GroupOwnerResponse;
import com.namesa.services.GroupService;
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
@RequestMapping("/api/v1/groups")
public class GroupController {
    private final GroupService groups;

    public GroupController(GroupService groups) {
        this.groups = groups;
    }

    @PostMapping
    public ResponseEntity<GroupResponse> create(@RequestBody GroupRequest request) {
        GroupResponse created = groups.create(request);
        return ResponseEntity.created(URI.create("/api/v1/groups/" + created.id())).body(created);
    }

    @GetMapping
    public List<GroupResponse> list() {
        return groups.list();
    }

    @GetMapping("/{id}")
    public GroupResponse get(@PathVariable UUID id) {
        return groups.get(id);
    }

    @GetMapping("/{id}/owners")
    public List<GroupOwnerResponse> owners(@PathVariable UUID id) {
        return groups.owners(id);
    }

    @PutMapping("/{id}")
    public GroupResponse update(@PathVariable UUID id, @RequestBody GroupRequest request) {
        return groups.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        groups.delete(id);
        return ResponseEntity.noContent().build();
    }
}
