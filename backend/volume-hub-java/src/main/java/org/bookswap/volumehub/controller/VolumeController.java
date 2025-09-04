package org.bookswap.volumehub.controller;

import org.bookswap.volumehub.dto.VolumeDto;
import org.bookswap.volumehub.entity.Volume;
import org.bookswap.volumehub.service.VolumeService;
import org.bookswap.volumehub.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/volumes")
public class VolumeController {
    private final VolumeService volumeService;
    private final UserService userService;

    @Autowired
    public VolumeController(VolumeService volumeService, UserService userService) {
        this.volumeService = volumeService;
        this.userService = userService;
    }

    @GetMapping
    public List<VolumeDto> getAllAvailable() {
        return volumeService.getAllAvailableVolumes().stream().map(this::toDto).collect(Collectors.toList());
    }

    @GetMapping("/search")
    public List<VolumeDto> searchByTitle(@RequestParam String title) {
        return volumeService.searchByTitle(title).stream().map(this::toDto).collect(Collectors.toList());
    }

    @GetMapping("/genre/{genre}")
    public List<VolumeDto> filterByGenre(@PathVariable String genre) {
        return volumeService.filterByGenre(genre).stream().map(this::toDto).collect(Collectors.toList());
    }

    @PostMapping
    public VolumeDto offerBook(@RequestBody VolumeDto dto) {
        if (dto.ownerId == null) {
            throw new RuntimeException("ownerId is required");
        }
        Volume volume = new Volume();
        volume.setTitle(dto.title);
        volume.setAuthor(dto.author);
        volume.setGenre(dto.genre);
        volume.setDescription(dto.description);
        volume.setCoverUrl(dto.coverUrl);
        volume.setAvailable(true);
        // Установить владельца
        volume.setOwner(userService.getById(dto.ownerId).orElseThrow(() -> new RuntimeException("User not found")));
        return toDto(volumeService.save(volume));
    }

    @GetMapping("/user/{userId}")
    public List<VolumeDto> getByUser(@PathVariable Long userId) {
        return volumeService.getVolumesByOwner(userId)
            .stream()
            .map(this::toDto)
            .collect(Collectors.toList());
    }

    private VolumeDto toDto(Volume v) {
        VolumeDto dto = new VolumeDto();
        dto.id = v.getId();
        dto.title = v.getTitle();
        dto.author = v.getAuthor();
        dto.genre = v.getGenre();
        dto.description = v.getDescription();
        dto.coverUrl = v.getCoverUrl();
        dto.available = v.isAvailable();
        dto.ownerDisplayName = v.getOwner() != null ? v.getOwner().getUsername() : null;
        dto.ownerId = v.getOwner() != null ? v.getOwner().getId() : null;
        dto.holderId = v.getHolder() != null ? v.getHolder().getId() : null;
        dto.holderDisplayName = v.getHolder() != null ? v.getHolder().getDisplayName() : null;
        return dto;
    }

    @PatchMapping("/{id}/return")
    public VolumeDto returnBook(@PathVariable Long id, @RequestHeader("X-User-Id") Long userId) {
        Volume volume = volumeService.getById(id);
        if (volume == null) throw new RuntimeException("Книга не найдена");
        if (volume.getHolder() == null || !volume.getHolder().getId().equals(userId)) {
            throw new RuntimeException("Вы не являетесь временным владельцем этой книги");
        }
        volume.setHolder(null);
        return toDto(volumeService.save(volume));
    }
}
