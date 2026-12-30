package ro.paw.cycling.domain.entity;

import jakarta.persistence.*;
import ro.paw.cycling.domain.enums.ChallengeStatus;
import ro.paw.cycling.domain.enums.DifficultyLevel;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "cycling_challenges")
public class CyclingChallenge {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "title", length = 150, nullable = false)
    private String title;

    @Column(name = "description", columnDefinition = "TEXT", nullable = false)
    private String description;

    @Column(name = "location", length = 100, nullable = false)
    private String location;

    @Enumerated(EnumType.STRING)
    @Column(name = "difficulty", length = 20, nullable = false)
    private DifficultyLevel difficulty;

    @Column(name = "route_distance_km", precision = 8, scale = 2, nullable = false)
    private BigDecimal routeDistanceKm;

    @Column(name = "elevation_gain_m", nullable = false)
    private Integer elevationGainM = 0;

    @Column(name = "target_total_km", precision = 10, scale = 2, nullable = false)
    private BigDecimal targetTotalKm;

    @Column(name = "current_total_km", precision = 10, scale = 2, nullable = false)
    private BigDecimal currentTotalKm = BigDecimal.ZERO;

    @Column(name = "participants_count", nullable = false)
    private Integer participantsCount = 0;

    @Column(name = "expires_at", nullable = false)
    private LocalDateTime expiresAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20, nullable = false)
    private ChallengeStatus status = ChallengeStatus.ACTIVE;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "created_by", nullable = false)
    private User createdBy;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @OneToMany(mappedBy = "challenge", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<ChallengeEntry> entries = new ArrayList<>();

    public CyclingChallenge() {
    }

    @PrePersist
    protected void onCreate() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
        if (this.currentTotalKm == null) {
            this.currentTotalKm = BigDecimal.ZERO;
        }
        if (this.participantsCount == null) {
            this.participantsCount = 0;
        }
        if (this.status == null) {
            this.status = ChallengeStatus.ACTIVE;
        }
    }

    public boolean isActiveAt(LocalDateTime now) {
        return this.status == ChallengeStatus.ACTIVE
                && (this.expiresAt == null || !this.expiresAt.isBefore(now));
    }

    public ChallengeStatus effectiveStatus(LocalDateTime now) {
        if (this.status == ChallengeStatus.ACTIVE
                && this.expiresAt != null
                && this.expiresAt.isBefore(now)) {
            return ChallengeStatus.EXPIRED;
        }
        return this.status;
    }

    public void recordEntry(BigDecimal loggedKm) {
        BigDecimal current = this.currentTotalKm != null ? this.currentTotalKm : BigDecimal.ZERO;
        int participants = this.participantsCount != null ? this.participantsCount : 0;
        this.currentTotalKm = current.add(loggedKm);
        this.participantsCount = participants + 1;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public DifficultyLevel getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(DifficultyLevel difficulty) {
        this.difficulty = difficulty;
    }

    public BigDecimal getRouteDistanceKm() {
        return routeDistanceKm;
    }

    public void setRouteDistanceKm(BigDecimal routeDistanceKm) {
        this.routeDistanceKm = routeDistanceKm;
    }

    public Integer getElevationGainM() {
        return elevationGainM;
    }

    public void setElevationGainM(Integer elevationGainM) {
        this.elevationGainM = elevationGainM;
    }

    public BigDecimal getTargetTotalKm() {
        return targetTotalKm;
    }

    public void setTargetTotalKm(BigDecimal targetTotalKm) {
        this.targetTotalKm = targetTotalKm;
    }

    public BigDecimal getCurrentTotalKm() {
        return currentTotalKm;
    }

    public void setCurrentTotalKm(BigDecimal currentTotalKm) {
        this.currentTotalKm = currentTotalKm;
    }

    public Integer getParticipantsCount() {
        return participantsCount;
    }

    public void setParticipantsCount(Integer participantsCount) {
        this.participantsCount = participantsCount;
    }

    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(LocalDateTime expiresAt) {
        this.expiresAt = expiresAt;
    }

    public ChallengeStatus getStatus() {
        return status;
    }

    public void setStatus(ChallengeStatus status) {
        this.status = status;
    }

    public User getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(User createdBy) {
        this.createdBy = createdBy;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public List<ChallengeEntry> getEntries() {
        return entries;
    }

    public void setEntries(List<ChallengeEntry> entries) {
        this.entries = entries;
    }
}
