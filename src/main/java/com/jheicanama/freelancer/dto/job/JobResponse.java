package com.jheicanama.freelancer.dto.job;

import lombok.Data;

@Data
public class JobResponse {
    private String title;
    private String description;
    private Double wage;
    private String area;
    private Long id;
    private String nameContractor;
    private String empresa;

    public JobResponse(String description, String title, Double wage, String area, Long id, String nameContractor, String empresa) {
        this.description = description;
        this.title = title;
        this.wage = wage;
        this.area = area;
        this.id = id;
        this.nameContractor = nameContractor;
        this.empresa = empresa;
    }
}
