package org.bookswap.volumehub.service;

import org.bookswap.volumehub.entity.SwapRequest;
import org.bookswap.volumehub.repository.SwapRequestRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class SwapRequestService {
    private final SwapRequestRepository swapRequestRepository;

    public SwapRequestService(SwapRequestRepository swapRequestRepository) {
        this.swapRequestRepository = swapRequestRepository;
    }

    public List<SwapRequest> getRequestsByUser(Long userId) {
        return swapRequestRepository.findByRequesterId(userId);
    }
    public List<SwapRequest> getRequestsByOwner(Long ownerId) {
        return swapRequestRepository.findByRequestedVolume_Owner_Id(ownerId);
    }
    public List<SwapRequest> getRequestsByStatus(String status) {
        return swapRequestRepository.findByStatus(status);
    }
    public SwapRequest save(SwapRequest request) {
        return swapRequestRepository.save(request);
    }

    public SwapRequest getById(Long id) {
        return swapRequestRepository.findById(id).orElse(null);
    }
}
