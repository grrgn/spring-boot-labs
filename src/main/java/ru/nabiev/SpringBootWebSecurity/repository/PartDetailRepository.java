package ru.nabiev.SpringBootWebSecurity.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.nabiev.SpringBootWebSecurity.entity.PartDetail;

public interface PartDetailRepository extends JpaRepository<PartDetail, Long> {

    java.util.List<PartDetail> findByOwnerEmail(String email);
}
