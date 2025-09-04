package org.bookswap.volumehub.dto;

public class SwapRequestDto {
    public Long id;
    public Long requesterId;
    public String requesterDisplayName;
    public Long requestedVolumeId;
    public String requestedVolumeTitle;
    public Long offeredVolumeId;
    public String offeredVolumeTitle;
    public Long swapPointId;
    public String swapPointName;
    public String status;
    public Long ownerId;
    public String ownerDisplayName;
}
