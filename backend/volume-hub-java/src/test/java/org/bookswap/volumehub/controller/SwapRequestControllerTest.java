package org.bookswap.volumehub.controller;

import org.bookswap.volumehub.dto.SwapRequestDto;
import org.bookswap.volumehub.entity.SwapRequest;
import org.bookswap.volumehub.repository.SwapRequestRepository;
import org.bookswap.volumehub.service.SwapRequestService;
import org.bookswap.volumehub.service.UserService;
import org.bookswap.volumehub.service.VolumeService;
import org.bookswap.volumehub.service.SwapPointService;
import org.bookswap.volumehub.entity.User;
import org.bookswap.volumehub.entity.Volume;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.mockito.Mockito.*;
import static org.hamcrest.Matchers.*;
import com.fasterxml.jackson.databind.ObjectMapper;

@WebMvcTest(SwapRequestController.class)
class SwapRequestControllerTest {
    @Autowired
    private MockMvc mockMvc;
    @MockBean
    private SwapRequestService swapRequestService;
    @MockBean
    private UserService userService;
    @MockBean
    private VolumeService volumeService;
    @MockBean
    private SwapPointService swapPointService;

    @Test
    void createRequest_returns201() throws Exception {
        SwapRequestDto dto = new SwapRequestDto();
        dto.requesterId = 2L;
        dto.requestedVolumeId = 1L;
        User requester = new User(); requester.setId(2L);
        Volume requestedVolume = new Volume(); requestedVolume.setId(1L);
        User owner = new User(); owner.setId(3L); requestedVolume.setOwner(owner);
        when(userService.getById(2L)).thenReturn(java.util.Optional.of(requester));
        when(volumeService.getById(1L)).thenReturn(requestedVolume);
        when(swapRequestService.save(any())).thenReturn(new SwapRequest());
        mockMvc.perform(post("/api/swaprequests")
                .contentType(MediaType.APPLICATION_JSON)
                .content(new ObjectMapper().writeValueAsString(dto)))
                .andExpect(status().isOk());
    }

    @Test
    void createRequest_ownBook_returns400() throws Exception {
        SwapRequestDto dto = new SwapRequestDto();
        dto.requesterId = 1L;
        dto.requestedVolumeId = 1L;
        User requester = new User(); requester.setId(1L);
        Volume requestedVolume = new Volume(); requestedVolume.setId(1L); requestedVolume.setOwner(requester);
        when(userService.getById(1L)).thenReturn(java.util.Optional.of(requester));
        when(volumeService.getById(1L)).thenReturn(requestedVolume);
        mockMvc.perform(post("/api/swaprequests")
                .contentType(MediaType.APPLICATION_JSON)
                .content(new ObjectMapper().writeValueAsString(dto)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void confirmSwapRequest_byOwner_returns200() throws Exception {
        SwapRequest req = new SwapRequest(); req.setId(10L);
        Volume v = new Volume(); v.setId(1L);
        User owner = new User(); owner.setId(3L); v.setOwner(owner);
        req.setRequestedVolume(v);
        when(swapRequestService.getById(10L)).thenReturn(req);
        when(swapRequestService.save(any())).thenReturn(req);
        mockMvc.perform(put("/api/swaprequests/10/confirm?ownerId=3") )
                .andExpect(status().isOk());
    }

    @Test
    void rejectSwapRequest_byOwner_returns200() throws Exception {
        SwapRequest req = new SwapRequest(); req.setId(11L);
        Volume v = new Volume(); v.setId(2L);
        User owner = new User(); owner.setId(4L); v.setOwner(owner);
        req.setRequestedVolume(v);
        when(swapRequestService.getById(11L)).thenReturn(req);
        when(swapRequestService.save(any())).thenReturn(req);
        mockMvc.perform(put("/api/swaprequests/11/reject?ownerId=4") )
                .andExpect(status().isOk());
    }

    @Test
    void confirmSwapRequest_byNotOwner_returns403() throws Exception {
        SwapRequest req = new SwapRequest(); req.setId(12L);
        Volume v = new Volume(); v.setId(3L);
        User owner = new User(); owner.setId(5L); v.setOwner(owner);
        req.setRequestedVolume(v);
        when(swapRequestService.getById(12L)).thenReturn(req);
        mockMvc.perform(put("/api/swaprequests/12/confirm?ownerId=99") )
                .andExpect(status().isForbidden());
    }

    @Test
    void rejectSwapRequest_byNotOwner_returns403() throws Exception {
        SwapRequest req = new SwapRequest(); req.setId(13L);
        Volume v = new Volume(); v.setId(4L);
        User owner = new User(); owner.setId(6L); v.setOwner(owner);
        req.setRequestedVolume(v);
        when(swapRequestService.getById(13L)).thenReturn(req);
        mockMvc.perform(put("/api/swaprequests/13/reject?ownerId=100") )
                .andExpect(status().isForbidden());
    }
}

