package org.example.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Сущность «Проект» — результат работы конструктора над зарегистрированным ТЗ.
 * Содержит стоимости проектирования и строительства, ведущего конструктора,
 * бригаду и счета.
 *
 * <p>Для удобства конструирования предоставляется вложенный {@link Builder}
 * (реализация шаблона GoF Builder).</p>
 */
@Entity
@Table(name = "projects")
public class Project {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tz_id", nullable = false, unique = true)
    private TechnicalAssignment technicalAssignment;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "lead_constructor_id", nullable = false)
    private User leadConstructor;

    @Column(nullable = false)
    private Double designCost;

    @Column(nullable = false)
    private Double constructionCost;

    @Column(nullable = false)
    private Double totalCost;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ProjectStatus status;

    private LocalDateTime createdDate;

    @OneToMany(mappedBy = "project", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ProjectTeam> teamMembers = new ArrayList<>();

    @OneToMany(mappedBy = "project")
    private List<Invoice> invoices = new ArrayList<>();

    @PrePersist
    void onCreate() {
        this.createdDate = LocalDateTime.now();
        if (this.status == null) {
            this.status = ProjectStatus.CREATED;
        }
        this.totalCost = (designCost != null ? designCost : 0) + (constructionCost != null ? constructionCost : 0);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public TechnicalAssignment getTechnicalAssignment() {
        return technicalAssignment;
    }

    public void setTechnicalAssignment(TechnicalAssignment technicalAssignment) {
        this.technicalAssignment = technicalAssignment;
    }

    public User getLeadConstructor() {
        return leadConstructor;
    }

    public void setLeadConstructor(User leadConstructor) {
        this.leadConstructor = leadConstructor;
    }

    public Double getDesignCost() {
        return designCost;
    }

    public void setDesignCost(Double designCost) {
        this.designCost = designCost;
    }

    public Double getConstructionCost() {
        return constructionCost;
    }

    public void setConstructionCost(Double constructionCost) {
        this.constructionCost = constructionCost;
    }

    public Double getTotalCost() {
        return totalCost;
    }

    public void setTotalCost(Double totalCost) {
        this.totalCost = totalCost;
    }

    public ProjectStatus getStatus() {
        return status;
    }

    public void setStatus(ProjectStatus status) {
        this.status = status;
    }

    public LocalDateTime getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(LocalDateTime createdDate) {
        this.createdDate = createdDate;
    }

    public List<ProjectTeam> getTeamMembers() {
        return teamMembers;
    }

    public void setTeamMembers(List<ProjectTeam> teamMembers) {
        this.teamMembers = teamMembers;
    }

    public List<Invoice> getInvoices() {
        return invoices;
    }

    public void setInvoices(List<Invoice> invoices) {
        this.invoices = invoices;
    }

    /** Точка входа для построения проекта по шаблону GoF Builder. */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Реализация шаблона GoF <b>Builder</b>: пошаговое конструирование {@link Project}
     * с обязательными полями, проверяемыми в {@link #build()}.
     */
    public static final class Builder {
        private TechnicalAssignment technicalAssignment;
        private User leadConstructor;
        private Double designCost;
        private Double constructionCost;

        public Builder technicalAssignment(TechnicalAssignment tz) {
            this.technicalAssignment = tz;
            return this;
        }

        public Builder leadConstructor(User constructor) {
            this.leadConstructor = constructor;
            return this;
        }

        public Builder designCost(Double designCost) {
            this.designCost = designCost;
            return this;
        }

        public Builder constructionCost(Double constructionCost) {
            this.constructionCost = constructionCost;
            return this;
        }

        public Project build() {
            if (technicalAssignment == null || leadConstructor == null
                    || designCost == null || constructionCost == null) {
                throw new IllegalStateException(
                        "Не заполнены обязательные поля проекта: tz, leadConstructor, designCost, constructionCost");
            }
            Project p = new Project();
            p.technicalAssignment = technicalAssignment;
            p.leadConstructor = leadConstructor;
            p.designCost = designCost;
            p.constructionCost = constructionCost;
            p.totalCost = designCost + constructionCost;
            return p;
        }
    }
}
