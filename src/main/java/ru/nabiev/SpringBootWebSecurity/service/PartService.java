package ru.nabiev.SpringBootWebSecurity.service;

import ru.nabiev.SpringBootWebSecurity.entity.Part;

import java.util.List;
import java.util.Optional;

public interface PartService {

    List<Part> findAll();

    List<Part> findAllByOwnerEmail(String email);

    Optional<Part> findById(Long id);

    Part save(Part part);

    void deleteById(Long id);
}
