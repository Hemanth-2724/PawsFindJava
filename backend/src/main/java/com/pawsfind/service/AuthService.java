package com.pawsfind.service;

import com.pawsfind.dto.AuthRequest;
import com.pawsfind.dto.AuthResponse;
import com.pawsfind.dto.RegisterRequest;
import com.pawsfind.entity.Adopter;
import com.pawsfind.entity.Shelter;
import com.pawsfind.entity.User;
import com.pawsfind.repository.AdopterRepository;
import com.pawsfind.repository.ShelterRepository;
import com.pawsfind.repository.UserRepository;
import com.pawsfind.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ShelterRepository shelterRepository;

    @Autowired
    private AdopterRepository adopterRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    @Transactional
    public AuthResponse register(RegisterRequest req) {
        if (userRepository.existsByEmail(req.getEmail())) {
            throw new RuntimeException("This email is already registered. Please log in instead.");
        }

        // 1. Create Base User
        User user = new User();
        user.setEmail(req.getEmail());
        user.setPassword(passwordEncoder.encode(req.getPassword()));
        String role = req.getRole() != null ? req.getRole().toLowerCase() : "adopter";
        user.setRole(role);
        user.setName(role.equals("shelter") ? (req.getShelterName() != null ? req.getShelterName() : req.getName()) : req.getName());
        user.setPhone(req.getPhone());
        user.setAddress(req.getAddress());
        user.setCity(req.getCity());
        user.setState(req.getState());
        user.setCityPIN(req.getCityPIN());
        user.setShelterName(req.getShelterName());
        user.setOwnerName(req.getOwnerName());

        User saved = userRepository.save(user);

        // 2. Create specific profile based on role (matching Firestore rules / collections)
        if ("shelter".equals(role)) {
            Shelter shelter = new Shelter();
            shelter.setId(saved.getId());
            shelter.setName(req.getShelterName() != null ? req.getShelterName() : req.getName());
            shelter.setOwnerName(req.getOwnerName());
            shelter.setEmail(req.getEmail());
            shelter.setPhone(req.getPhone());
            shelter.setAddress(req.getAddress());
            shelter.setCity(req.getCity());
            shelter.setState(req.getState());
            shelter.setCitypin(req.getCityPIN());
            shelterRepository.save(shelter);
        } else {
            Adopter adopter = new Adopter();
            adopter.setId(saved.getId());
            adopter.setName(req.getName());
            adopter.setEmail(req.getEmail());
            adopter.setPhone(req.getPhone());
            adopter.setAddress(req.getAddress());
            adopter.setCity(req.getCity());
            adopter.setState(req.getState());
            adopter.setCitypin(req.getCityPIN());
            adopterRepository.save(adopter);
        }

        String token = jwtUtil.generateToken(saved.getEmail(), saved.getId(), saved.getRole());
        return new AuthResponse(token, saved);
    }

    public AuthResponse login(AuthRequest req) {
        Optional<User> optionalUser = userRepository.findByEmail(req.getEmail());
        if (optionalUser.isEmpty()) {
            throw new RuntimeException("Invalid email or password.");
        }

        User user = optionalUser.get();
        if (!passwordEncoder.matches(req.getPassword(), user.getPassword())) {
            throw new RuntimeException("Invalid email or password.");
        }

        String token = jwtUtil.generateToken(user.getEmail(), user.getId(), user.getRole());
        return new AuthResponse(token, user);
    }

    public User getProfile(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    @Transactional
    public User updateProfile(String email, User updates) {
        User user = getProfile(email);
        if (updates.getName() != null) user.setName(updates.getName());
        if (updates.getPhone() != null) user.setPhone(updates.getPhone());
        if (updates.getAddress() != null) user.setAddress(updates.getAddress());
        if (updates.getCity() != null) user.setCity(updates.getCity());
        if (updates.getState() != null) user.setState(updates.getState());
        if (updates.getCityPIN() != null) user.setCityPIN(updates.getCityPIN());
        if (updates.getShelterName() != null) user.setShelterName(updates.getShelterName());
        if (updates.getOwnerName() != null) user.setOwnerName(updates.getOwnerName());
        User saved = userRepository.save(user);

        if ("shelter".equalsIgnoreCase(saved.getRole())) {
            shelterRepository.findById(saved.getId()).ifPresent(s -> {
                if (updates.getShelterName() != null) s.setName(updates.getShelterName());
                else if (updates.getName() != null) s.setName(updates.getName());
                if (updates.getOwnerName() != null) s.setOwnerName(updates.getOwnerName());
                if (updates.getPhone() != null) s.setPhone(updates.getPhone());
                if (updates.getAddress() != null) s.setAddress(updates.getAddress());
                if (updates.getCity() != null) s.setCity(updates.getCity());
                if (updates.getState() != null) s.setState(updates.getState());
                if (updates.getCityPIN() != null) s.setCitypin(updates.getCityPIN());
                shelterRepository.save(s);
            });
        } else {
            adopterRepository.findById(saved.getId()).ifPresent(a -> {
                if (updates.getName() != null) a.setName(updates.getName());
                if (updates.getPhone() != null) a.setPhone(updates.getPhone());
                if (updates.getAddress() != null) a.setAddress(updates.getAddress());
                if (updates.getCity() != null) a.setCity(updates.getCity());
                if (updates.getState() != null) a.setState(updates.getState());
                if (updates.getCityPIN() != null) a.setCitypin(updates.getCityPIN());
                adopterRepository.save(a);
            });
        }

        return saved;
    }
}
