package com.jheicanama.freelancer.dto.candidacy;

import com.jheicanama.freelancer.enums.StatusCandidatura;
import lombok.Data;

@Data
public class CandidacyResponse {
    private Long id;
    private String candidateName;
    private String jobTitle;
    private String jobDescription;
    private Double jobWage;
    private String jobArea;
    private String contractorName;
    private String contractorEmpresa;
    private StatusCandidatura status;

    public CandidacyResponse(Long id, String candidateName, String jobTitle, String contractorName, StatusCandidatura status) {
        this.id = id;
        this.candidateName = candidateName;
        this.jobTitle = jobTitle;
        this.contractorName = contractorName;
        this.status = status;
    }


}
