package org.bookswap.volumehub.controller;

import org.bookswap.volumehub.entity.SwapPoint;
import org.bookswap.volumehub.service.SwapPointService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/swappoints")
public class SwapPointController {
    private final SwapPointService swapPointService;

    @Autowired
    public SwapPointController(SwapPointService swapPointService) {
        this.swapPointService = swapPointService;
    }

    @GetMapping
    public List<SwapPoint> getAll() {
        return swapPointService.getAll();
    }

    @PostMapping
    public SwapPoint add(@RequestBody SwapPoint swapPoint) {
        return swapPointService.save(swapPoint);
    }
}
