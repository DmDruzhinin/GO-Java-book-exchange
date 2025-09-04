package org.bookswap.volumehub.controller;

import org.bookswap.volumehub.dto.ReviewDto;
import org.bookswap.volumehub.entity.Review;
import org.bookswap.volumehub.service.ReviewService;
import org.bookswap.volumehub.service.VolumeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/reviews")
public class ReviewController {
    private final ReviewService reviewService;
    private final VolumeService volumeService;

    @Autowired
    public ReviewController(ReviewService reviewService, VolumeService volumeService) {
        this.reviewService = reviewService;
        this.volumeService = volumeService;
    }

    @GetMapping("/volume/{volumeId}")
    public List<ReviewDto> getByVolume(@PathVariable Long volumeId) {
        return reviewService.getReviewsByVolume(volumeId).stream().map(this::toDto).collect(Collectors.toList());
    }

    @PostMapping
    public ReviewDto add(@RequestBody ReviewDto dto) {
        Review review = new Review();
        review.setComment(dto.comment);
        review.setRating(dto.rating);
        review.setReviewer(null); // TODO: assign from auth
        if (dto.volumeId != null) {
            review.setVolume(volumeService.getById(dto.volumeId));
        } else {
            review.setVolume(null);
        }
        return toDto(reviewService.save(review));
    }

    private ReviewDto toDto(Review r) {
        ReviewDto dto = new ReviewDto();
        dto.id = r.getId();
        dto.comment = r.getComment();
        dto.rating = r.getRating();
        dto.reviewerName = r.getReviewer() != null ? r.getReviewer().getDisplayName() : null;
        dto.volumeId = r.getVolume() != null ? r.getVolume().getId() : null;
        return dto;
    }
}
