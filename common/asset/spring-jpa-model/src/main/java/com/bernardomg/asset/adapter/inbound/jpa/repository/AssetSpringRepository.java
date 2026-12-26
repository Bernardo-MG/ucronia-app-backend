
package com.bernardomg.asset.adapter.inbound.jpa.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.bernardomg.asset.adapter.inbound.jpa.model.AssetEntity;
import com.bernardomg.asset.domain.model.AssetType;

public interface AssetSpringRepository extends JpaRepository<AssetEntity, Long> {

    public void deleteByNumber(final long number);

    public void deleteByTypeAndNumber(final AssetType type, final long number);

    public boolean existsByFolderNumber(final long folderNumber);

    public boolean existsByNameAndFolderIsNull(final String name);

    public boolean existsByNameAndFolderNumber(final String name, final long folderNumber);

    public boolean existsByNameAndFolderNumberAndNumberNot(final String name, final long folderNumber,
            final long excludedNumber);

    public boolean existsByNameAndNumberNotAndFolderIsNull(final String name, final long excludedNumber);

    public boolean existsByNumber(final long number);

    public Page<AssetEntity> findAllByFolderIsNull(final Pageable pageable);

    public Page<AssetEntity> findAllByFolderIsNullAndPublicAccessTrue(final Pageable pageable);

    public Page<AssetEntity> findAllByFolderNumber(final long folderNumber, final Pageable pageable);

    public Page<AssetEntity> findAllByFolderNumberAndPublicAccessTrue(final long folderNumber, final Pageable pageable);

    public Page<AssetEntity> findAllByPublicAccessTrue(final Pageable pageable);

    public Page<AssetEntity> findAllByType(final AssetType type, final Pageable pageable);

    public Page<AssetEntity> findAllByTypeAndPublicAccessTrue(final AssetType type, final Pageable pageable);

    public Optional<AssetEntity> findByNumber(final long number);

    public Optional<AssetEntity> findByTypeAndNumber(final AssetType type, final long number);

    @Query("SELECT COALESCE(MAX(a.number), 0) + 1 FROM Asset a")
    public Long findNextAvailableNumber();

    @Transactional(propagation = Propagation.MANDATORY)
    public default Long findNextNumber() {
        lockNumberGeneration();
        return findNextAvailableNumber();
    }

    @Transactional(propagation = Propagation.MANDATORY)
    @Query(value = "SELECT 1 FROM pg_advisory_xact_lock(1128352844, 17)", nativeQuery = true)
    public Integer lockNumberGeneration();

}
