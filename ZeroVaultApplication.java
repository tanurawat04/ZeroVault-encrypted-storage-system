package com.zerovault.repository;

import com.zerovault.model.AppUser;
import com.zerovault.model.StoredFile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StoredFileRepository extends JpaRepository<StoredFile, Long> {

    List<StoredFile> findByUserOrderByUploadedAtDesc(AppUser user);

    Optional<StoredFile> findByIdAndUser(Long id, AppUser user);

    boolean existsByUserAndOriginalName(AppUser user, String originalName);
}
