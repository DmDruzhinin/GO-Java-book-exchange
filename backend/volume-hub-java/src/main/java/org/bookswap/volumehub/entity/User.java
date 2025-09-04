package org.bookswap.volumehub.entity;

import jakarta.persistence.*;
import java.util.List;

@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String username;
    private String email;
    private String displayName;
    @OneToMany(mappedBy = "owner")
    private List<Volume> volumes;
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }
    @com.fasterxml.jackson.annotation.JsonIgnore
    public java.util.List<Volume> getVolumes() { return volumes; }
    @com.fasterxml.jackson.annotation.JsonIgnore
    public void setVolumes(java.util.List<Volume> volumes) { this.volumes = volumes; }
}
