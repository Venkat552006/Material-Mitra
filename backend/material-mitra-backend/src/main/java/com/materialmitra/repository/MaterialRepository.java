package com.materialmitra.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.materialmitra.entity.Material;

import jakarta.persistence.LockModeType;

@Repository
public interface MaterialRepository extends JpaRepository<Material, Long> {

    List<Material> findByOwnerEmailOrderByCreatedAtDesc(String email);

    List<Material> findByOwnerEmail(String email);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT m FROM Material m WHERE m.id = :id")
    Optional<Material> findByIdForUpdate(@Param("id") Long id);

    @Query("SELECT m FROM Material m WHERE "
            + "(:name IS NULL OR LOWER(m.name) LIKE LOWER(CONCAT('%', :name, '%'))) "
            + "AND (:category IS NULL OR LOWER(m.category) = LOWER(:category)) "
            + "AND (:type IS NULL OR LOWER(m.type) = LOWER(:type))")
    List<Material> search(
            @Param("name") String name,
            @Param("category") String category,
            @Param("type") String type);

    @Query("SELECT m FROM Material m WHERE (m.status IN ('ACTIVE', 'RESERVED') OR m.status IS NULL) "
            + "AND (:q IS NULL OR LOWER(m.name) LIKE LOWER(CONCAT('%', :q, '%')) "
            + "OR LOWER(COALESCE(m.description, '')) LIKE LOWER(CONCAT('%', :q, '%')) "
            + "OR LOWER(COALESCE(m.category, '')) LIKE LOWER(CONCAT('%', :q, '%')) "
            + "OR LOWER(COALESCE(m.composition, '')) LIKE LOWER(CONCAT('%', :q, '%'))) "
            + "AND (:category IS NULL OR UPPER(m.category) = UPPER(:category)) "
            + "AND (:type IS NULL OR UPPER(m.type) = UPPER(:type)) "
            + "AND (:condition IS NULL OR UPPER(m.condition) = UPPER(:condition)) "
            + "AND (:minQuantity IS NULL OR COALESCE(m.availableQuantity, m.quantity) >= :minQuantity) "
            + "AND (:location IS NULL OR LOWER(COALESCE(m.location, '')) LIKE LOWER(CONCAT('%', :location, '%'))) "
            + "AND (:pickup IS NULL OR LOWER(COALESCE(m.pickupWindow, '')) LIKE LOWER(CONCAT('%', :pickup, '%')))")
    Page<Material> searchPublic(
            @Param("q") String q,
            @Param("category") String category,
            @Param("type") String type,
            @Param("condition") String condition,
            @Param("minQuantity") Integer minQuantity,
            @Param("location") String location,
            @Param("pickup") String pickup,
            Pageable pageable);
}
