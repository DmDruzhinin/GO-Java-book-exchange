package org.bookswap.volumehub.controller;

import org.bookswap.volumehub.entity.Volume;
import org.bookswap.volumehub.entity.SwapRequest;
import org.bookswap.volumehub.entity.User;
import org.bookswap.volumehub.dto.SwapRequestDto;
import org.bookswap.volumehub.repository.VolumeRepository;
import org.bookswap.volumehub.repository.SwapRequestRepository;
import org.bookswap.volumehub.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminDeskController {
    private final VolumeRepository volumeRepository;
    private final SwapRequestRepository swapRequestRepository;
    private final UserRepository userRepository;
    private final org.bookswap.volumehub.repository.ReviewRepository reviewRepository;

    @Autowired
    public AdminDeskController(VolumeRepository volumeRepository, SwapRequestRepository swapRequestRepository, UserRepository userRepository, org.bookswap.volumehub.repository.ReviewRepository reviewRepository) {
        this.volumeRepository = volumeRepository;
        this.swapRequestRepository = swapRequestRepository;
        this.userRepository = userRepository;
        this.reviewRepository = reviewRepository;
    }

    @GetMapping("/volumes")
    public List<org.bookswap.volumehub.dto.VolumeDto> getAllVolumes() {
        return volumeRepository.findAll().stream().map(this::toDto).toList();
    }

    private org.bookswap.volumehub.dto.VolumeDto toDto(Volume v) {
        org.bookswap.volumehub.dto.VolumeDto dto = new org.bookswap.volumehub.dto.VolumeDto();
        dto.id = v.getId();
        dto.title = v.getTitle();
        dto.author = v.getAuthor();
        dto.genre = v.getGenre();
        dto.description = v.getDescription();
        dto.coverUrl = v.getCoverUrl();
        dto.available = v.isAvailable();
        dto.ownerId = v.getOwner() != null ? v.getOwner().getId() : null;
        dto.ownerDisplayName = v.getOwner() != null ? v.getOwner().getUsername() : null;
        dto.holderId = v.getHolder() != null ? v.getHolder().getId() : null;
        dto.holderDisplayName = v.getHolder() != null ? v.getHolder().getDisplayName() : null;
        return dto;
    }

    @Transactional
    @DeleteMapping("/volumes/{id}")
    public void deleteVolume(@PathVariable Long id) {
        // Удалить все swap-заявки, связанные с этой книгой
        swapRequestRepository.deleteAll(
            swapRequestRepository.findAll().stream()
                .filter(r -> (r.getRequestedVolume() != null && r.getRequestedVolume().getId().equals(id)) ||
                             (r.getOfferedVolume() != null && r.getOfferedVolume().getId().equals(id)))
                .toList()
        );
        // Удалить отзывы, связанные с книгой
        reviewRepository.deleteAll(reviewRepository.findByVolumeId(id));
        volumeRepository.deleteById(id);
    }

    @DeleteMapping("/volumes/all")
    public void deleteAllVolumes() {
        swapRequestRepository.deleteAll();
        volumeRepository.deleteAll();
    }

    @GetMapping("/users")
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @Transactional
    @DeleteMapping("/users/{id}")
    public void deleteUser(@PathVariable Long id) {
        // Удалить swap-заявки, где пользователь — инициатор
        swapRequestRepository.deleteAll(swapRequestRepository.findByRequesterId(id));
        // Удалить swap-заявки, где пользователь — владелец книги (через requestedVolume)
        swapRequestRepository.deleteAll(swapRequestRepository.findByRequestedVolume_Owner_Id(id));
        // Удалить все книги пользователя (каскадно удалятся отзывы и swap-заявки по книге)
        volumeRepository.findByOwnerId(id).forEach(volume -> {
            // Удалить swap-заявки и отзывы по каждой книге
            swapRequestRepository.deleteAll(
                swapRequestRepository.findAll().stream()
                    .filter(r -> (r.getRequestedVolume() != null && r.getRequestedVolume().getId().equals(volume.getId())) ||
                                 (r.getOfferedVolume() != null && r.getOfferedVolume().getId().equals(volume.getId())))
                    .toList()
            );
            reviewRepository.deleteAll(reviewRepository.findByVolumeId(volume.getId()));
            volumeRepository.deleteById(volume.getId());
        });
        userRepository.deleteById(id);
    }

    @DeleteMapping({"/swaps/all", "/swaps/all/"})
    public void deleteAllSwaps() {
        swapRequestRepository.deleteAll();
    }

    @GetMapping("/swaps")
    public List<SwapRequestDto> getAllSwaps() {
        return swapRequestRepository.findAll().stream().map(this::toSwapDto).toList();
    }

    private SwapRequestDto toSwapDto(SwapRequest r) {
        SwapRequestDto dto = new SwapRequestDto();
        dto.id = r.getId();
        dto.status = r.getStatus();
        // Запрашиваемая книга
        dto.requestedVolumeId = r.getRequestedVolume() != null ? r.getRequestedVolume().getId() : null;
        dto.requestedVolumeTitle = r.getRequestedVolume() != null ? r.getRequestedVolume().getTitle() : null;
        // Книга, предлагаемая в обмен
        dto.offeredVolumeId = r.getOfferedVolume() != null ? r.getOfferedVolume().getId() : null;
        dto.offeredVolumeTitle = r.getOfferedVolume() != null ? r.getOfferedVolume().getTitle() : null;
        // Владелец запрашиваемой книги
        dto.ownerId = r.getRequestedVolume() != null && r.getRequestedVolume().getOwner() != null ? r.getRequestedVolume().getOwner().getId() : null;
        dto.ownerDisplayName = r.getRequestedVolume() != null && r.getRequestedVolume().getOwner() != null ? r.getRequestedVolume().getOwner().getDisplayName() : null;
        // Арендатор (тот, кто сделал заявку)
        dto.requesterId = r.getRequester() != null ? r.getRequester().getId() : null;
        dto.requesterDisplayName = r.getRequester() != null ? r.getRequester().getDisplayName() : null;
        // Точка обмена
        dto.swapPointId = r.getSwapPoint() != null ? r.getSwapPoint().getId() : null;
        dto.swapPointName = r.getSwapPoint() != null ? r.getSwapPoint().getName() : null;
        return dto;
    }

    @PostMapping("/swaps/{id}/approve")
    public SwapRequest approveSwap(@PathVariable Long id) {
        SwapRequest req = swapRequestRepository.findById(id).orElseThrow();
        req.setStatus("APPROVED");
        // Установить временного владельца (holder) книги
        if (req.getRequestedVolume() != null && req.getRequester() != null) {
            Volume volume = req.getRequestedVolume();
            volume.setHolder(req.getRequester());
            volumeRepository.save(volume);
        }
        return swapRequestRepository.save(req);
    }

    @PostMapping("/swaps/{id}/reject")
    public SwapRequest rejectSwap(@PathVariable Long id) {
        SwapRequest req = swapRequestRepository.findById(id).orElseThrow();
        req.setStatus("REJECTED");
        return swapRequestRepository.save(req);
    }
}
