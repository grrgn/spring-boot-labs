package ru.nabiev.SpringBootWebSecurity.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.nabiev.SpringBootWebSecurity.entity.PartDetail;
import ru.nabiev.SpringBootWebSecurity.repository.PartDetailRepository;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class PartDetailServiceImpl implements PartDetailService {

    private final PartDetailRepository partDetailRepository;

    public PartDetailServiceImpl(PartDetailRepository partDetailRepository) {
        this.partDetailRepository = partDetailRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<PartDetail> findAll() {
        return partDetailRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<PartDetail> findAllByOwnerEmail(String email) {
        return partDetailRepository.findByOwnerEmail(email);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<PartDetail> findById(Long id) {
        return partDetailRepository.findById(id);
    }

    @Override
    public PartDetail save(PartDetail detail) {
        return partDetailRepository.save(detail);
    }

    @Override
    public void deleteById(Long id) {
        partDetailRepository.deleteById(id);
    }
}
