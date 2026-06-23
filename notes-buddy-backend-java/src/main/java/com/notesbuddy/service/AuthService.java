package com.notesbuddy.service;

import com.notesbuddy.dto.request.SignupRequest;
import com.notesbuddy.dto.response.AuthResponse;
import com.notesbuddy.dto.response.RegistrationTokenResponse;
import com.notesbuddy.entity.College;
import com.notesbuddy.entity.Course;
import com.notesbuddy.entity.User;
import com.notesbuddy.security.JwtTokenProvider;
import io.jsonwebtoken.Claims;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final UserService userService;
    private final CollegeService collegeService;
    private final CourseService courseService;
    private final JwtTokenProvider jwtTokenProvider;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;
    private final OtpCacheService otpCacheService;

    @Value("${notesbuddy.admin.username}")
    private String adminUsername;

    @Value("${notesbuddy.admin.password}")
    private String adminPassword;

    public AuthResponse login(String email, String password) {
        // Admin login check
        if (email.equals(adminUsername) && password.equals(adminPassword)) {
            String token = jwtTokenProvider.generateTokenWithClaims(
                    Map.of("role", "admin", "email", email));
            return new AuthResponse(token);
        }

        User user = userService.findByEmail(email);
        if (user == null) {
            throw new RuntimeException("No user exists with the mentioned email.");
        }
        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new RuntimeException("Invalid Password");
        }

        String token = jwtTokenProvider.generateToken(user.getId(), user.getEmail());
        return new AuthResponse(token);
    }

    public AuthResponse signup(SignupRequest data) {
        try {
            Claims claims = jwtTokenProvider.getClaims(data.getRegistrationToken());
            String email = claims.get("email", String.class);

            College college = collegeService.saveCollege(
                    data.getCollegeName().toLowerCase(), data.getCollegeCode());
            Course course = courseService.saveCourse(data.getCourse());

            User user = new User();
            user.setName(data.getName());
            user.setEmail(email);
            user.setPassword(data.getPassword());
            user.setCollege(college);
            user.setCourse(course);
            user.setStartYear(data.getStartYear());
            user.setEndYear(data.getEndYear());

            User dbUser = userService.register(user);

            String token = jwtTokenProvider.generateToken(dbUser.getId(), dbUser.getEmail());
            return new AuthResponse(token);
        } catch (Exception e) {
            throw new RuntimeException("Registration Token is Invalid or expired.");
        }
    }

    public boolean sendOTP(String email) {
        String otp = generateOtp();
        emailService.sendOtpEmail(email, otp);
        otpCacheService.storeOtp(email, otp);
        return true;
    }

    public RegistrationTokenResponse verifyOTP(String email, String otp) {
        String cachedOtp = otpCacheService.getOtp(email);
        if (cachedOtp == null) {
            throw new RuntimeException("No OTP associated with this email.");
        }
        if (!cachedOtp.equals(otp)) {
            throw new RuntimeException("Invalid OTP is provided.");
        }

        String regToken = jwtTokenProvider.generateTokenWithClaims(
                Map.of("email", email, "otp", otp));
        return new RegistrationTokenResponse(regToken);
    }

    private String generateOtp() {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        StringBuilder otp = new StringBuilder();
        for (int i = 0; i < 8; i++) {
            otp.append(chars.charAt((int) (Math.random() * chars.length())));
        }
        return otp.toString();
    }
}
