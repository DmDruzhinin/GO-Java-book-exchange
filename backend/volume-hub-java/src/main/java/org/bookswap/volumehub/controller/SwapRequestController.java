package org.bookswap.volumehub.controller;

import org.bookswap.volumehub.dto.SwapRequestDto;
import org.bookswap.volumehub.entity.SwapRequest;
import org.bookswap.volumehub.entity.User;
import org.bookswap.volumehub.entity.Volume;
import org.bookswap.volumehub.entity.SwapPoint;
import org.bookswap.volumehub.service.SwapRequestService;
import org.bookswap.volumehub.service.UserService;
import org.bookswap.volumehub.service.VolumeService;
import org.bookswap.volumehub.service.SwapPointService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/swaprequests")
public class SwapRequestController {
    private final SwapRequestService swapRequestService;
    private final UserService userService;
    private final VolumeService volumeService;
    private final SwapPointService swapPointService;

    @Autowired
    public SwapRequestController(SwapRequestService swapRequestService, UserService userService, VolumeService volumeService, SwapPointService swapPointService) {
        this.swapRequestService = swapRequestService;
        this.userService = userService;
        this.volumeService = volumeService;
        this.swapPointService = swapPointService;
    }

    @GetMapping("/user/{userId}")
    public List<SwapRequestDto> getUserRequests(@PathVariable Long userId) {
        return swapRequestService.getRequestsByUser(userId).stream().map(this::toDto).collect(Collectors.toList());
    }

    // Новый эндпоинт для владельца книги
    @GetMapping("/owner/{ownerId}")
    public List<SwapRequestDto> getOwnerRequests(@PathVariable Long ownerId) {
        return swapRequestService.getRequestsByOwner(ownerId).stream().map(this::toDto).collect(Collectors.toList());
    }

    @GetMapping("/status/{status}")
    public List<SwapRequestDto> getByStatus(@PathVariable String status) {
        return swapRequestService.getRequestsByStatus(status).stream().map(this::toDto).collect(Collectors.toList());
    }

    @PostMapping
    public SwapRequestDto createRequest(@RequestBody SwapRequestDto dto) {
        try {
            System.out.println("[SwapRequestController] createRequest dto: " + dto);
            if (dto.requesterId == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "requesterId is null");
            if (dto.requestedVolumeId == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "requestedVolumeId is null");
            User requester = userService.getById(dto.requesterId).orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Requester not found: " + dto.requesterId));
            System.out.println("requester: " + requester);
            Volume requestedVolume = volumeService.getById(dto.requestedVolumeId);
            System.out.println("requestedVolume: " + requestedVolume);
            if (requestedVolume == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Requested volume not found: " + dto.requestedVolumeId);
            System.out.println("requestedVolume.owner: " + (requestedVolume.getOwner() != null ? requestedVolume.getOwner().toString() : "null"));
            if (requestedVolume.getOwner() != null && requestedVolume.getOwner().getId().equals(dto.requesterId)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Нельзя отправить заявку на свою же книгу");
            }
            if (requestedVolume.getOwner() != null && requestedVolume.getOwner().getId().equals(requester.getId())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "You cannot propose a swap for your own book.");
            }
            Volume offeredVolume = dto.offeredVolumeId != null ? volumeService.getById(dto.offeredVolumeId) : null;
            System.out.println("offeredVolume: " + offeredVolume);
            SwapPoint swapPoint = null;
            if (dto.swapPointId != null) {
                swapPoint = swapPointService.getAll().stream().filter(sp -> sp.getId().equals(dto.swapPointId)).findFirst().orElse(null);
            } else if (dto.swapPointName != null && !dto.swapPointName.isBlank()) {
                swapPoint = swapPointService.getAll().stream().filter(sp -> sp.getName().equalsIgnoreCase(dto.swapPointName.trim())).findFirst().orElse(null);
                if (swapPoint == null) {
                    swapPoint = new org.bookswap.volumehub.entity.SwapPoint();
                    swapPoint.setName(dto.swapPointName.trim());
                    swapPoint = swapPointService.save(swapPoint);
                }
            }
            System.out.println("swapPoint: " + swapPoint);
            SwapRequest req = new SwapRequest();
            req.setRequester(requester);
            req.setRequestedVolume(requestedVolume);
            req.setOfferedVolume(offeredVolume);
            req.setSwapPoint(swapPoint);
            req.setStatus("PENDING");
            SwapRequest saved = swapRequestService.save(req);
            System.out.println("saved swap request: " + saved);
            SwapRequestDto resultDto = toDto(saved);
            System.out.println("resultDto: " + resultDto);
            return resultDto;
        } catch (ResponseStatusException e) {
            throw e;
        } catch (Exception e) {
            e.printStackTrace();
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Ошибка при создании заявки: " + e.getMessage(), e);
        }
    }

    private SwapRequestDto toDto(SwapRequest r) {
        SwapRequestDto dto = new SwapRequestDto();
        dto.id = r.getId();
        dto.requesterId = r.getRequester() != null ? r.getRequester().getId() : null;
        dto.requesterDisplayName = r.getRequester() != null ? r.getRequester().getDisplayName() : null;
        dto.requestedVolumeId = r.getRequestedVolume() != null ? r.getRequestedVolume().getId() : null;
        dto.requestedVolumeTitle = r.getRequestedVolume() != null ? r.getRequestedVolume().getTitle() : null;
        dto.offeredVolumeId = r.getOfferedVolume() != null ? r.getOfferedVolume().getId() : null;
        dto.offeredVolumeTitle = r.getOfferedVolume() != null ? r.getOfferedVolume().getTitle() : null;
        dto.swapPointId = r.getSwapPoint() != null ? r.getSwapPoint().getId() : null;
        dto.swapPointName = r.getSwapPoint() != null ? r.getSwapPoint().getName() : null;
        dto.status = r.getStatus();
        dto.ownerId = r.getRequestedVolume() != null && r.getRequestedVolume().getOwner() != null ? r.getRequestedVolume().getOwner().getId() : null;
        dto.ownerDisplayName = r.getRequestedVolume() != null && r.getRequestedVolume().getOwner() != null ? r.getRequestedVolume().getOwner().getDisplayName() : null;
        return dto;
    }

    @PutMapping("/{id}/confirm")
    public SwapRequestDto confirmSwapRequest(@PathVariable Long id, @RequestParam Long ownerId) {
        SwapRequest req = swapRequestService.getById(id);
        if (req == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Swap request not found");
        if (req.getRequestedVolume() == null || req.getRequestedVolume().getOwner() == null || !req.getRequestedVolume().getOwner().getId().equals(ownerId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only the owner can confirm this swap request");
        }
        req.setStatus("APPROVED");
        // Установить временного владельца (holder)
        if (req.getRequestedVolume() != null && req.getRequester() != null) {
            Volume volume = req.getRequestedVolume();
            volume.setHolder(req.getRequester());
            volumeService.save(volume);
        }
        return toDto(swapRequestService.save(req));
    }

    @PutMapping("/{id}/reject")
    public SwapRequestDto rejectSwapRequest(@PathVariable Long id, @RequestParam Long ownerId) {
        SwapRequest req = swapRequestService.getById(id);
        if (req == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Swap request not found");
        if (req.getRequestedVolume() == null || req.getRequestedVolume().getOwner() == null || !req.getRequestedVolume().getOwner().getId().equals(ownerId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only the owner can reject this swap request");
        }
        req.setStatus("REJECTED");
        return toDto(swapRequestService.save(req));
    }
}
