package com.collincorp.marketplace.repository;


import com.collincorp.marketplace.entity.Phone;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.domain.Pageable;

public interface PhoneRepository extends JpaRepository<Phone, Long>, JpaSpecificationExecutor<Phone> {
    @Query("SELECT p FROM Phone p LEFT JOIN FETCH p.images LEFT JOIN FETCH p.reviews")
    Page<Phone> findAllWithRelations(Pageable pageable);
}
