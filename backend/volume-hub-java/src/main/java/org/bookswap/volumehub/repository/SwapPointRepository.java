package org.bookswap.volumehub.repository;

import org.bookswap.volumehub.entity.SwapPoint;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SwapPointRepository extends JpaRepository<SwapPoint, Long> {
}
