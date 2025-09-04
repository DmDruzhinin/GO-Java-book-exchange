package org.bookswap.volumehub.repository;

import org.bookswap.volumehub.entity.Volume;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface VolumeRepository extends JpaRepository<Volume, Long> {
    List<Volume> findByAvailableTrue();
    List<Volume> findByGenre(String genre);
    List<Volume> findByTitleContainingIgnoreCase(String title);
    List<Volume> findByOwnerId(Long ownerId);
}
