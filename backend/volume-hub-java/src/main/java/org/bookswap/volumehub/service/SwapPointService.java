package org.bookswap.volumehub.service;

import org.bookswap.volumehub.entity.SwapPoint;
import org.bookswap.volumehub.repository.SwapPointRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class SwapPointService {
    private final SwapPointRepository swapPointRepository;

    public SwapPointService(SwapPointRepository swapPointRepository) {
        this.swapPointRepository = swapPointRepository;
    }

    public List<SwapPoint> getAll() {
        return swapPointRepository.findAll();
    }
    public SwapPoint save(SwapPoint swapPoint) {
        return swapPointRepository.save(swapPoint);
    }
}
