package com.velora.config;

import com.velora.entity.Bike;
import com.velora.entity.BikeStatus;
import com.velora.entity.BikeType;
import com.velora.entity.Role;
import com.velora.entity.User;
import com.velora.repository.BikeRepository;
import com.velora.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Idempotent seed for the six VELORA fleet bikes and, when enabled, the demo accounts.
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final BikeRepository bikeRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${velora.seed.admin-password}")
    private String adminPassword;

    @Value("${velora.seed.demo-password}")
    private String demoPassword;

    @Value("${velora.seed.accounts-enabled}")
    private boolean accountsEnabled;

    public DataSeeder(UserRepository userRepository,
                      BikeRepository bikeRepository,
                      PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.bikeRepository = bikeRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (accountsEnabled) {
            seedUser("Velora Admin", "admin@velora.com", "+10000000000",
                    Role.ADMIN, adminPassword);
            seedUser("Demo Rider", "demo@velora.com", "+10000000001",
                    Role.USER, demoPassword);
        }

        if (bikeRepository.count() > 0) {
            return;
        }
        bikeRepository.saveAll(List.of(
                bike("Sky Drift", BikeType.CITY,
                        "Step-through city cruiser with fenders, front rack, kickstand and a belt drive.",
                        "9.00", "49.00", BikeStatus.AVAILABLE,
                        "/models/city.glb", "/images/aqua-drift.jpg",
                        List.of("#38BDF8", "#7DD3FC", "#FFFFFF", "#050505"),
                        specs(
                                "frameColor", "#38BDF8",
                                "accentColor", "#7DD3FC",
                                "wheelDiameter", "0.70 m",
                                "tireWidth", "40 mm",
                                "wheelbase", "1.08 m",
                                "headTubeAngle", "71 deg",
                                "seatTubeAngle", "73 deg",
                                "bottomBracketHeight", "0.29 m",
                                "crankLength", "0.170 m",
                                "handlebarWidth", "0.60 m",
                                "saddleHeight", "0.92 m",
                                "saddleLength", "0.27 m",
                                "stemLength", "0.09 m",
                                "overallLength", "1.75 m",
                                "totalHeight", "1.10 m")),

                bike("Sky Drift Pearl", BikeType.CITY,
                        "Pearl-white city cruiser with the same light-line frame and a comfort saddle.",
                        "10.00", "55.00", BikeStatus.AVAILABLE,
                        "/models/city.glb", "/images/aqua-drift-pearl.jpg",
                        List.of("#FFFFFF", "#38BDF8", "#7DD3FC", "#050505"),
                        specs(
                                "frameColor", "#FFFFFF",
                                "accentColor", "#38BDF8",
                                "wheelDiameter", "0.70 m",
                                "tireWidth", "40 mm",
                                "wheelbase", "1.08 m",
                                "headTubeAngle", "71 deg",
                                "seatTubeAngle", "73 deg",
                                "bottomBracketHeight", "0.29 m",
                                "crankLength", "0.170 m",
                                "handlebarWidth", "0.60 m",
                                "saddleHeight", "0.92 m",
                                "saddleLength", "0.27 m",
                                "stemLength", "0.09 m",
                                "overallLength", "1.75 m",
                                "totalHeight", "1.10 m")),

                bike("Cobalt Ridge", BikeType.MOUNTAIN,
                        "Hardtail trail bike with white suspension stanchions, 160 mm rotors and knobby tires.",
                        "14.00", "79.00", BikeStatus.AVAILABLE,
                        "/models/mountain.glb", "/images/ember-ridge.jpg",
                        List.of("#0284C7", "#F8FAFC", "#050505", "#FFFFFF"),
                        specs(
                                "frameColor", "#0284C7",
                                "accentColor", "#F8FAFC",
                                "wheelDiameter", "0.74 m (29 in)",
                                "tireWidth", "58 mm",
                                "wheelbase", "1.12 m",
                                "headTubeAngle", "68 deg",
                                "seatTubeAngle", "73 deg",
                                "bottomBracketHeight", "0.29 m",
                                "crankLength", "0.170 m",
                                "handlebarWidth", "0.76 m",
                                "saddleHeight", "0.92 m",
                                "saddleLength", "0.27 m",
                                "stemLength", "0.09 m",
                                "brakeRotorDiameter", "0.16 m",
                                "overallLength", "1.75 m",
                                "totalHeight", "1.10 m")),

                bike("Cobalt Ridge Midnight", BikeType.MOUNTAIN,
                        "Midnight-painted trail hardtail with the same suspension fork and turbine chainring.",
                        "15.00", "85.00", BikeStatus.AVAILABLE,
                        "/models/mountain.glb", "/images/ember-ridge-midnight.jpg",
                        List.of("#050505", "#0284C7", "#F8FAFC", "#FFFFFF"),
                        specs(
                                "frameColor", "#050505",
                                "accentColor", "#0284C7",
                                "wheelDiameter", "0.74 m (29 in)",
                                "tireWidth", "58 mm",
                                "wheelbase", "1.12 m",
                                "headTubeAngle", "68 deg",
                                "seatTubeAngle", "73 deg",
                                "bottomBracketHeight", "0.29 m",
                                "crankLength", "0.170 m",
                                "handlebarWidth", "0.76 m",
                                "saddleHeight", "0.92 m",
                                "saddleLength", "0.27 m",
                                "stemLength", "0.09 m",
                                "brakeRotorDiameter", "0.16 m",
                                "overallLength", "1.75 m",
                                "totalHeight", "1.10 m")),

                bike("Midnight Volt", BikeType.ELECTRIC,
                        "Electric bolt with integrated battery, hub motor, headlight and handlebar display.",
                        "19.00", "109.00", BikeStatus.AVAILABLE,
                        "/models/electric.glb", "/images/volt-violet.jpg",
                        List.of("#1E293B", "#0F172A", "#7DD3FC", "#050505"),
                        specs(
                                "frameColor", "#1E293B",
                                "accentColor", "#0F172A",
                                "wheelDiameter", "0.72 m",
                                "tireWidth", "62 mm",
                                "wheelbase", "1.10 m",
                                "headTubeAngle", "71 deg",
                                "seatTubeAngle", "73 deg",
                                "bottomBracketHeight", "0.29 m",
                                "crankLength", "0.170 m",
                                "handlebarWidth", "0.68 m",
                                "saddleHeight", "0.92 m",
                                "saddleLength", "0.27 m",
                                "stemLength", "0.09 m",
                                "batterySegments", "5",
                                "overallLength", "1.75 m",
                                "totalHeight", "1.10 m")),

                bike("Midnight Volt Lime", BikeType.ELECTRIC,
                        "Second electric bolt with a sky-blue anodised accent and the same battery system.",
                        "20.00", "115.00", BikeStatus.MAINTENANCE,
                        "/models/electric.glb", "/images/volt-violet-lime.jpg",
                        List.of("#1E293B", "#7DD3FC", "#0F172A", "#050505"),
                        specs(
                                "frameColor", "#1E293B",
                                "accentColor", "#7DD3FC",
                                "wheelDiameter", "0.72 m",
                                "tireWidth", "62 mm",
                                "wheelbase", "1.10 m",
                                "headTubeAngle", "71 deg",
                                "seatTubeAngle", "73 deg",
                                "bottomBracketHeight", "0.29 m",
                                "crankLength", "0.170 m",
                                "handlebarWidth", "0.68 m",
                                "saddleHeight", "0.92 m",
                                "saddleLength", "0.27 m",
                                "stemLength", "0.09 m",
                                "batterySegments", "5",
                                "overallLength", "1.75 m",
                                "totalHeight", "1.10 m"))
        ));
    }

    private void seedUser(String fullName, String email, String phone,
                          Role role, String rawPassword) {
        String normalised = email.trim().toLowerCase(Locale.ROOT);
        if (userRepository.existsByEmail(normalised)) {
            return;
        }
        User user = new User();
        user.setFullName(fullName);
        user.setEmail(normalised);
        user.setPhone(phone);
        user.setRole(role);
        user.setPasswordHash(passwordEncoder.encode(rawPassword));
        userRepository.save(user);
    }

    private Bike bike(String name, BikeType type, String description,
                      String hourlyRate, String dailyRate, BikeStatus status,
                      String modelUrl, String imageUrl,
                      List<String> colors, Map<String, String> specs) {
        Bike bike = new Bike();
        bike.setName(name);
        bike.setType(type);
        bike.setDescription(description);
        bike.setPricePerHour(new BigDecimal(hourlyRate));
        bike.setPricePerDay(new BigDecimal(dailyRate));
        bike.setColorOptions(new ArrayList<>(colors));
        bike.setModelUrl(modelUrl);
        bike.setImageUrl(imageUrl);
        bike.setStatus(status);
        bike.setSpecs(specs);
        return bike;
    }

    private static Map<String, String> specs(String... keyValues) {
        if (keyValues.length % 2 != 0) {
            throw new IllegalArgumentException("Bike specs must be key/value pairs");
        }
        Map<String, String> specs = new LinkedHashMap<>();
        for (int i = 0; i < keyValues.length; i += 2) {
            specs.put(keyValues[i], keyValues[i + 1]);
        }
        return specs;
    }
}
