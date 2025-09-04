package org.bookswap.volumehub.service;

import org.bookswap.volumehub.entity.Review;
import org.bookswap.volumehub.repository.ReviewRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class ReviewService {
    private final ReviewRepository reviewRepository;

    public ReviewService(ReviewRepository reviewRepository) {
        this.reviewRepository = reviewRepository;
    }

    public List<Review> getReviewsByVolume(Long volumeId) {
        return reviewRepository.findByVolumeId(volumeId);
    }
    public Review save(Review review) {
        return reviewRepository.save(review);
    }
}
