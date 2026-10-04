package pl.lucki.furniture_api.infrastructure.persistence.repository.material;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pl.lucki.furniture_api.infrastructure.persistence.entity.material.BoardVariantEntity;

@Repository
public interface BoardVariantRepository extends JpaRepository<BoardVariantEntity, Long> {

    /**
     * Finds a board variant by material code, thickness, color, varnish flag and creator.
     */
    @Query("""
            SELECT bv FROM BoardVariantEntity bv
            JOIN bv.material m
            WHERE m.code = :materialCode
              AND bv.thicknessMm = :thicknessMm
              AND bv.colorCode = :colorCode
              AND bv.varnished = :isVarnished
              AND bv.createdBy.id = :createdById
              AND bv.active = true
            """)
    Optional<BoardVariantEntity> findByMaterialCodeAndParams(
            String materialCode, int thicknessMm, String colorCode, boolean isVarnished, Long createdById);

    /**
     * Finds all active board variants for a given material.
     */
    @Query("""
            SELECT bv FROM BoardVariantEntity bv
            WHERE bv.material.id = :materialId
              AND bv.active = true
            ORDER BY bv.thicknessMm, bv.colorCode
            """)
    List<BoardVariantEntity> findByMaterialId(Long materialId);

    /**
     * Finds all board variants visible to a user: own active variants + system variants that are NOT shadowed by any
     * user-owned record (active or inactive).
     * <p>
     * Shadow pattern: when a user edits or hides a GLOBAL board, a corresponding OWN record is created. The NOT EXISTS
     * subquery ensures the GLOBAL is excluded in that case.
     * </p>
     */
    @Query("""
            SELECT bv FROM BoardVariantEntity bv
            JOIN bv.material m
            WHERE bv.active = true
              AND (
                bv.createdBy.id = :userId
                OR (
                  bv.createdBy.id = :systemUserId
                  AND NOT EXISTS (
                    SELECT 1 FROM BoardVariantEntity shadow
                    WHERE shadow.createdBy.id = :userId
                      AND shadow.material.id = bv.material.id
                      AND shadow.thicknessMm = bv.thicknessMm
                      AND shadow.colorCode = bv.colorCode
                      AND shadow.varnished = bv.varnished
                  )
                )
              )
            ORDER BY m.code, bv.thicknessMm, bv.colorCode
            """)
    List<BoardVariantEntity> findAllForUser(Long userId, Long systemUserId);

    /**
     * Finds an existing user-owned board variant by board signature, regardless of active flag. Used to detect shadow
     * records and avoid unique-constraint violations when creating overrides.
     */
    @Query("""
            SELECT bv FROM BoardVariantEntity bv
            JOIN bv.material m
            WHERE m.code = :materialCode
              AND bv.thicknessMm = :thicknessMm
              AND bv.colorCode = :colorCode
              AND bv.varnished = :isVarnished
              AND bv.createdBy.id = :createdById
            """)
    Optional<BoardVariantEntity> findOwnByMaterialCodeAndParams(
            String materialCode, int thicknessMm, String colorCode, boolean isVarnished, Long createdById);

    /**
     * Finds all system board variants.
     */
    @Query("""
            SELECT bv FROM BoardVariantEntity bv
            JOIN bv.material m
            WHERE bv.active = true
              AND bv.createdBy.id = :systemUserId
            ORDER BY m.code, bv.thicknessMm, bv.colorCode
            """)
    List<BoardVariantEntity> findAllSystemVariants(Long systemUserId);

    /**
     * Finds all board variants with pagination.
     */
    @Query("""
            SELECT bv FROM BoardVariantEntity bv
            JOIN FETCH bv.material m
            LEFT JOIN FETCH bv.createdBy
            ORDER BY m.code, bv.thicknessMm
            """)
    Page<BoardVariantEntity> findAllPaged(Pageable pageable);

    /**
     * Finds active board variants with pagination.
     */
    @Query("""
            SELECT bv FROM BoardVariantEntity bv
            JOIN FETCH bv.material m
            LEFT JOIN FETCH bv.createdBy
            WHERE bv.active = true
            ORDER BY m.code, bv.thicknessMm
            """)
    Page<BoardVariantEntity> findAllActivePaged(Pageable pageable);

    /**
     * Searches board variants by material code.
     */
    @Query("""
            SELECT bv FROM BoardVariantEntity bv
            JOIN FETCH bv.material m
            LEFT JOIN FETCH bv.createdBy
            WHERE LOWER(m.code) LIKE LOWER(CONCAT('%', :materialCode, '%'))
            ORDER BY m.code, bv.thicknessMm
            """)
    Page<BoardVariantEntity> searchByMaterialCode(@Param("materialCode") String materialCode, Pageable pageable);

    /**
     * Searches active board variants by material code. The active flag is applied in the query, before pagination.
     */
    @Query("""
            SELECT bv FROM BoardVariantEntity bv
            JOIN FETCH bv.material m
            LEFT JOIN FETCH bv.createdBy
            WHERE LOWER(m.code) LIKE LOWER(CONCAT('%', :materialCode, '%'))
              AND bv.active = true
            ORDER BY m.code, bv.thicknessMm
            """)
    Page<BoardVariantEntity> searchActiveByMaterialCode(@Param("materialCode") String materialCode,
            Pageable pageable);
}
