package com.pawsfind.config;

import com.pawsfind.entity.*;
import com.pawsfind.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ShelterRepository shelterRepository;

    @Autowired
    private AdopterRepository adopterRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Bean
    public CommandLineRunner initDatabase() {
        return args -> {
            if (userRepository.count() > 0) {
                return; // Database already seeded
            }

            // 1. Seed Shelter User & Profile
            User shelterUser = new User();
            shelterUser.setEmail("shelter@pawsfind.com");
            shelterUser.setPassword(passwordEncoder.encode("shelter123"));
            shelterUser.setRole("shelter");
            shelterUser.setName("Happy Paws Rescue");
            shelterUser.setShelterName("Happy Paws Rescue");
            shelterUser.setOwnerName("Sarah Jenkins");
            shelterUser.setPhone("9876543210");
            shelterUser.setAddress("42 Blossom Valley Lane");
            shelterUser.setCity("Seattle");
            shelterUser.setState("Washington");
            shelterUser.setCityPIN("98101");
            User savedShelterUser = userRepository.save(shelterUser);

            Shelter shelterProfile = new Shelter();
            shelterProfile.setId(savedShelterUser.getId());
            shelterProfile.setName("Happy Paws Rescue");
            shelterProfile.setOwnerName("Sarah Jenkins");
            shelterProfile.setEmail("shelter@pawsfind.com");
            shelterProfile.setPhone("9876543210");
            shelterProfile.setAddress("42 Blossom Valley Lane");
            shelterProfile.setCity("Seattle");
            shelterProfile.setState("Washington");
            shelterProfile.setCitypin("98101");
            shelterRepository.save(shelterProfile);

            // 2. Seed Adopter User & Profile
            User adopterUser = new User();
            adopterUser.setEmail("adopter@pawsfind.com");
            adopterUser.setPassword(passwordEncoder.encode("adopter123"));
            adopterUser.setRole("adopter");
            adopterUser.setName("Alex Rivera");
            adopterUser.setPhone("9123456780");
            adopterUser.setAddress("742 Evergreen Terrace");
            adopterUser.setCity("Seattle");
            adopterUser.setState("Washington");
            adopterUser.setCityPIN("98104");
            User savedAdopterUser = userRepository.save(adopterUser);

            Adopter adopterProfile = new Adopter();
            adopterProfile.setId(savedAdopterUser.getId());
            adopterProfile.setName("Alex Rivera");
            adopterProfile.setEmail("adopter@pawsfind.com");
            adopterProfile.setPhone("9123456780");
            adopterProfile.setAddress("742 Evergreen Terrace");
            adopterProfile.setCity("Seattle");
            adopterProfile.setState("Washington");
            adopterProfile.setCitypin("98104");
            adopterRepository.save(adopterProfile);
        };
    }
}
