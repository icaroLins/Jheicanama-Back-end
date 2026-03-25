package com.jheicanama.freelancer.service.resetPassword;

import com.jheicanama.freelancer.model.resetPassword.ResetPassword;
import com.jheicanama.freelancer.model.user.Candidate;
import com.jheicanama.freelancer.repository.candidate.CandidateRepository;
import com.jheicanama.freelancer.repository.resetPassword.ResetPassworRepository;
import com.jheicanama.freelancer.service.email.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class PasswordResetService {

    private final CandidateRepository userRepository;
    private final ResetPassworRepository tokenRepository;
    private final EmailService emailService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Value("${app.frontend.url:http://127.0.0.1:5500}")
    private String frontendUrl;

    public PasswordResetService(CandidateRepository userRepository,
                                ResetPassworRepository tokenRepository,
                                EmailService emailService) {
        this.userRepository = userRepository;
        this.tokenRepository = tokenRepository;
        this.emailService = emailService;
    }

    public void sendResetLink(String email){
        Candidate user = userRepository.findByEmail(email);

        if(user == null){
            return;
        }

        String token = UUID.randomUUID().toString();
        ResetPassword resetToken = new ResetPassword();

        resetToken.setToken(token);
        resetToken.setUser(user);
        resetToken.setExpirationDate(LocalDateTime.now().plusHours(1));

        tokenRepository.save(resetToken);

        String link = frontendUrl + "/reset-senha.html?token=" + token;
        try{
            emailService.sendResetEmail(user.getEmail(), link);
        }catch(Exception e){
        }

    }


    public void resetPassword(String token, String newPassword){
        ResetPassword resetToken = tokenRepository.findByToken(token)
                .orElseThrow(() -> new RuntimeException("Token inválido"));

        if (resetToken.isExpired()) {
            throw new RuntimeException("Token expirado");
        }

        Candidate user = resetToken.getUser();
        user.setPassWord(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        tokenRepository.delete(resetToken);
    }


}

