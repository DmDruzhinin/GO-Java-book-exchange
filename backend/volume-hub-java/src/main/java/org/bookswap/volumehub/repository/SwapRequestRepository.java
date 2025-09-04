package org.bookswap.volumehub.repository;

import org.bookswap.volumehub.entity.SwapRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SwapRequestRepository extends JpaRepository<SwapRequest, Long> {
    List<SwapRequest> findByRequesterId(Long requesterId);
    List<SwapRequest> findByStatus(String status);
    // Новый метод для поиска заявок, где пользователь — владелец книги
    List<SwapRequest> findByRequestedVolume_Owner_Id(Long ownerId);
}
