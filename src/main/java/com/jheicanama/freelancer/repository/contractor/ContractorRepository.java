package com.jheicanama.freelancer.repository.contractor;

import com.jheicanama.freelancer.enums.Role;
import com.jheicanama.freelancer.model.user.Contractor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ContractorRepository extends JpaRepository<Contractor,Long> {
    Contractor findByEmail(String email);
    Contractor findByCnpj(String cnpj);
    Contractor findByEmailAndRole(String email, Role role);
}
