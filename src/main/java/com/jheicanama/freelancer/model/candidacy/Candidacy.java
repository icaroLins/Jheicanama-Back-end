package com.jheicanama.freelancer.model.candidacy;

import com.jheicanama.freelancer.enums.StatusCandidatura;
import com.jheicanama.freelancer.model.job.JobVacancies;
import com.jheicanama.freelancer.model.user.Candidate;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Getter @Setter
public class Candidacy {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "candidate_id", nullable=false)
    private Candidate user;

    @ManyToOne
    @JoinColumn(name = "job_vancancy_id", nullable= false)
    private JobVacancies vagas;

    private LocalDateTime dataCandidatura = LocalDateTime.now();

    @Enumerated(EnumType.STRING)
    private StatusCandidatura status = StatusCandidatura.PENDENTE;

    public Candidacy(Candidate user, JobVacancies vagas) {
        this.user = user;
        this.vagas = vagas;
    }

    public Candidacy(){

    }
}
