package org.bookswap.volumehub.entity;

import jakarta.persistence.*;

@Entity
public class SwapRequest {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne
    @JoinColumn(name = "requester_id", referencedColumnName = "id")
    private User requester;
    @ManyToOne
    private Volume requestedVolume;
    @ManyToOne
    private Volume offeredVolume;
    @ManyToOne
    private SwapPoint swapPoint;
    private String status; // PENDING, APPROVED, REJECTED, COMPLETED
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public User getRequester() { return requester; }
    public void setRequester(User requester) { this.requester = requester; }
    public Volume getRequestedVolume() { return requestedVolume; }
    public void setRequestedVolume(Volume requestedVolume) { this.requestedVolume = requestedVolume; }
    public Volume getOfferedVolume() { return offeredVolume; }
    public void setOfferedVolume(Volume offeredVolume) { this.offeredVolume = offeredVolume; }
    public SwapPoint getSwapPoint() { return swapPoint; }
    public void setSwapPoint(SwapPoint swapPoint) { this.swapPoint = swapPoint; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
