package ru.nabiev.SpringBootWebSecurity.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.nabiev.SpringBootWebSecurity.entity.Part;
import ru.nabiev.SpringBootWebSecurity.repository.PartRepository;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class PartServiceImpl implements PartService {

    private final PartRepository partRepository;

    public PartServiceImpl(PartRepository partRepository) {
        this.partRepository = partRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Part> findAll() {
        return partRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Part> findAllByOwnerEmail(String email) {
        return partRepository.findByOwnerEmail(email);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Part> findById(Long id) {
        return partRepository.findById(id);
    }

    @Override
    public Part save(Part part) {
        return partRepository.save(part);
    }

    @Override
    public void deleteById(Long id) {
        partRepository.deleteById(id);
    }
}
