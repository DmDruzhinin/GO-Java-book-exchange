package org.bookswap.volumehub.controller;

import org.bookswap.volumehub.repository.VolumeRepository;
import org.bookswap.volumehub.repository.SwapRequestRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/stats")
public class StatsController {
    private final VolumeRepository volumeRepository;
    private final SwapRequestRepository swapRequestRepository;

    @Autowired
    public StatsController(VolumeRepository volumeRepository, SwapRequestRepository swapRequestRepository) {
        this.volumeRepository = volumeRepository;
        this.swapRequestRepository = swapRequestRepository;
    }

    @GetMapping
    public Map<String, Object> getStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalVolumes", volumeRepository.count());
        stats.put("totalSwaps", swapRequestRepository.count());
        stats.put("pendingSwaps", swapRequestRepository.findByStatus("PENDING").size());
        stats.put("completedSwaps", swapRequestRepository.findByStatus("COMPLETED").size());
        return stats;
    }
}
