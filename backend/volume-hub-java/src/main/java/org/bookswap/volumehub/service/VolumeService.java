package org.bookswap.volumehub.service;

import org.bookswap.volumehub.entity.Volume;
import org.bookswap.volumehub.repository.VolumeRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class VolumeService {
    private final VolumeRepository volumeRepository;

    public VolumeService(VolumeRepository volumeRepository) {
        this.volumeRepository = volumeRepository;
    }

    public List<Volume> getAllAvailableVolumes() {
        return volumeRepository.findByAvailableTrue();
    }
    public List<Volume> searchByTitle(String title) {
        return volumeRepository.findByTitleContainingIgnoreCase(title);
    }
    public List<Volume> filterByGenre(String genre) {
        return volumeRepository.findByGenre(genre);
    }
    public Volume save(Volume volume) {
        return volumeRepository.save(volume);
    }
    public Volume getById(Long id) {
        return volumeRepository.findById(id).orElse(null);
    }

    public List<Volume> getVolumesByOwner(Long ownerId) {
        return volumeRepository.findByOwnerId(ownerId);
    }
}
