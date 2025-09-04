package org.bookswap.volumehub.entity;

import jakarta.persistence.*;
import org.bookswap.volumehub.entity.User;
import java.util.List;

@Entity
public class Volume {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String title;
    private String author;
    private String genre;
    private String description;
    private String coverUrl;
    private boolean available = true;
    @ManyToOne
    @JoinColumn(name = "owner_id", referencedColumnName = "id")
    private User owner;

    // Временный владелец (арендатор)
    @ManyToOne
    @JoinColumn(name = "holder_id", referencedColumnName = "id")
    private User holder;
    @OneToMany(mappedBy = "volume")
    private List<Review> reviews;
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }
    public String getGenre() { return genre; }
    public void setGenre(String genre) { this.genre = genre; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getCoverUrl() { return coverUrl; }
    public void setCoverUrl(String coverUrl) { this.coverUrl = coverUrl; }
    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }
    public User getOwner() { return owner; }
    public void setOwner(User owner) { this.owner = owner; }

    public User getHolder() { return holder; }
    public void setHolder(User holder) { this.holder = holder; }
    public java.util.List<Review> getReviews() { return reviews; }
    public void setReviews(java.util.List<Review> reviews) { this.reviews = reviews; }
}
