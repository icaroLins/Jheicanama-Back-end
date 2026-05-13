package com.jheicanama.freelancer.model.job;

import com.jheicanama.freelancer.model.user.Contractor;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter @Setter
public class JobVacancies {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;
    private String description;
    private Double wage;
    private String area;

    @ManyToOne
    @JoinColumn(name = "contractor_id")
    private Contractor contractor;

    public JobVacancies(String title, String description, Double wage, String area, Contractor contractor) {
        this.title = title;
        this.description = description;
        this.wage = wage;
        this.area = area;
        this.contractor = contractor;
    }
    public JobVacancies() {}
}
