package com.collincorp.marketplace.repository;

import com.collincorp.marketplace.entity.Phone;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface PhoneRepository extends JpaRepository<Phone, Long>, JpaSpecificationExecutor<Phone> {

    @Query("SELECT p FROM Phone p LEFT JOIN FETCH p.images LEFT JOIN FETCH p.reviews")
    Page<Phone> findAllWithRelations(Pageable pageable);

    /**
     * Find phone by ID ignoring the @Where(deleted=false) filter.
     * Used to verify existence before soft-delete.
     */
    @Query(value = "SELECT * FROM phones WHERE id = :id", nativeQuery = true)
    Optional<Phone> findByIdIgnoreFilter(@Param("id") Long id);

    /**
     * Directly soft-delete without relying on @SQLDelete cascading through JPA deleteById
     * (which can fail if the entity is not in the session with deleted=false).
     */
    @Modifying
    @Query(value = "UPDATE phones SET deleted = true WHERE id = :id", nativeQuery = true)
    void softDeleteById(@Param("id") Long id);
}
