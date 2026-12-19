package com.emptycart.user_service.repository;

import com.emptycart.user_service.domain.Address;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AddressRepository extends JpaRepository<Address,Long> {
    List<Address> findByUserIdAndActiveTrueOrderByIsDefaultDescIdDesc(Long userId);

    Optional<Address> findByIdAndUserIdAndActiveTrue(Long id, Long userId);

    long countByUserIdAndActiveTrue(Long userId);

    Optional<Address> findFirstByUserIdAndActiveTrueOrderByIdDesc(Long userId);

    Optional<Address> findFirstByUserIdAndActiveTrueAndIdNotOrderByIdDesc(Long userId, Long excludedId);

    @Modifying
    @Query("update Address a set a.isDefault = false where a.user.id = :userId and a.active = true and a.isDefault = true")
    int clearAllDefaults(@Param("userId") Long userId);

    @Modifying
    @Query("update Address a set a.isDefault = false where a.user.Id= :userId and a.active = true and a.isDefault = true and a.id <> :excludedId")
    int clearOtherDefaults(@Param("userId") Long userId, @Param("excludedId") Long excludedId);
}
