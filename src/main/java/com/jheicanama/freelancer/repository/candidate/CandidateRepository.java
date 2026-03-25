package com.jheicanama.freelancer.repository.candidate;

import com.jheicanama.freelancer.enums.Role;
import com.jheicanama.freelancer.model.user.Candidate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CandidateRepository extends JpaRepository<Candidate,Long> {
    Candidate findByEmail(String email);
    Candidate findByCpf(String cpf);
    Candidate findByEmailAndRole(String email, Role role);
}
