package app.product.session02.model.entity;

import java.time.LocalDateTime;
import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "wishes")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Wish {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "wish_type", nullable = false)
    private String wishType; // "TECH_HELP", "FINANCE", "HEALTH"

    @Column(name = "wish_content")
    private String wishContent;

    @Column(name = "wish_result", columnDefinition = "TEXT")
    private String wishResult;

    @Column(name = "status", nullable = false)
    private String status; // "SUCCESS", "REJECTED"

    @Column(name = "rejection_reason")
    private String rejectionReason;

    @Column(name = "created_at", nullable = false, updatable = false)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }
}

