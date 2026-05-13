package com.jheicanama.freelancer.dto.job;

import com.jheicanama.freelancer.model.user.Contractor;
import lombok.Data;

@Data
public class JobRequest {
    private String title;
    private String description;
    private Double wage;
    private String area;
    private Contractor contractor;
}
