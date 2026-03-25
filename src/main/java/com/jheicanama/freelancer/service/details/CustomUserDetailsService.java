package com.jheicanama.freelancer.service.details;

import com.jheicanama.freelancer.model.user.Candidate;
import com.jheicanama.freelancer.model.user.Contractor;
import com.jheicanama.freelancer.repository.candidate.CandidateRepository;
import com.jheicanama.freelancer.repository.contractor.ContractorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    @Autowired
    private CandidateRepository userRepository;

    @Autowired
    private ContractorRepository contractorRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        // Primeiro tenta candidato
        Candidate candidate = userRepository.findByEmail(email);
        if (candidate != null) {
            return org.springframework.security.core.userdetails.User
                    .withUsername(candidate.getCpf())
                    .password(candidate.getPassWord())
                    .roles("USER")
                    .build();
        }

        // Depois tenta contratante
        Contractor contractor = contractorRepository.findByEmail(email);
        if (contractor != null) {
            return org.springframework.security.core.userdetails.User
                    .withUsername(contractor.getEmail())
                    .password(contractor.getPassWord())
                    .roles("CONTRACTOR")
                    .build();
        }

        throw new UsernameNotFoundException("Usuário não encontrado: " + email);
    }
}