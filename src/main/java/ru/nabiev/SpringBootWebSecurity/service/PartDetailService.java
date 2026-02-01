package ru.nabiev.SpringBootWebSecurity.service;

import ru.nabiev.SpringBootWebSecurity.entity.PartDetail;

import java.util.List;
import java.util.Optional;

public interface PartDetailService {

    List<PartDetail> findAll();

    List<PartDetail> findAllByOwnerEmail(String email);

    Optional<PartDetail> findById(Long id);

    PartDetail save(PartDetail detail);

    void deleteById(Long id);
}
