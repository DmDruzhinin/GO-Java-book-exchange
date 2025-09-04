package org.bookswap.volumehub.service;

import org.bookswap.volumehub.entity.SwapRequest;
import org.bookswap.volumehub.repository.SwapRequestRepository;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class SwapRequestServiceTest {
    @Test
    void testFindById() {
        SwapRequestRepository repo = mock(SwapRequestRepository.class);
        SwapRequestService service = new SwapRequestService(repo);
        SwapRequest req = new SwapRequest();
        req.setId(1L);
        when(repo.findById(1L)).thenReturn(Optional.of(req));
        SwapRequest found = service.getById(1L);
        assertNotNull(found);
        assertEquals(1L, found.getId());
    }

    @Test
    void testFindByRequesterId() {
        SwapRequestRepository repo = mock(SwapRequestRepository.class);
        SwapRequestService service = new SwapRequestService(repo);
        SwapRequest req = new SwapRequest();
        req.setId(2L);
        when(repo.findByRequesterId(5L)).thenReturn(java.util.List.of(req));
        var result = service.getRequestsByUser(5L);
        assertEquals(1, result.size());
        assertEquals(2L, result.get(0).getId());
    }

    @Test
    void testFindByOwnerId() {
        SwapRequestRepository repo = mock(SwapRequestRepository.class);
        SwapRequestService service = new SwapRequestService(repo);
        SwapRequest req = new SwapRequest();
        req.setId(3L);
        when(repo.findByRequestedVolume_Owner_Id(10L)).thenReturn(java.util.List.of(req));
        var result = service.getRequestsByOwner(10L);
        assertEquals(1, result.size());
        assertEquals(3L, result.get(0).getId());
    }

    @Test
    void testFindByStatus() {
        SwapRequestRepository repo = mock(SwapRequestRepository.class);
        SwapRequestService service = new SwapRequestService(repo);
        SwapRequest req = new SwapRequest();
        req.setId(4L);
        when(repo.findByStatus("PENDING")).thenReturn(java.util.List.of(req));
        var result = service.getRequestsByStatus("PENDING");
        assertEquals(1, result.size());
        assertEquals(4L, result.get(0).getId());
    }

    @Test
    void testSave() {
        SwapRequestRepository repo = mock(SwapRequestRepository.class);
        SwapRequestService service = new SwapRequestService(repo);
        SwapRequest req = new SwapRequest();
        req.setId(5L);
        when(repo.save(req)).thenReturn(req);
        var saved = service.save(req);
        assertEquals(5L, saved.getId());
    }
}

