package org.bookswap.volumehub.repository;

import org.bookswap.volumehub.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Long> {
    List<Review> findByVolumeId(Long volumeId);
}
