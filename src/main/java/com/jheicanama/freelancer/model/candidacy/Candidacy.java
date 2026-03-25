package com.jheicanama.freelancer.model.candidacy;

import com.jheicanama.freelancer.enums.StatusCandidatura;
import com.jheicanama.freelancer.model.job.JobVacancies;
import com.jheicanama.freelancer.model.user.Candidate;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity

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

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Candidate getUser() {
        return user;
    }

    public void setUser(Candidate user) {
        this.user = user;
    }

    public JobVacancies getVagas() {
        return vagas;
    }

    public void setVagas(JobVacancies vagas) {
        this.vagas = vagas;
    }

    public LocalDateTime getDataCandidatura() {
        return dataCandidatura;
    }

    public void setDataCandidatura(LocalDateTime dataCandidatura) {
        this.dataCandidatura = dataCandidatura;
    }

    public StatusCandidatura getStatus() {
        return status;
    }

    public void setStatus(StatusCandidatura status) {
        this.status = status;
    }
}
