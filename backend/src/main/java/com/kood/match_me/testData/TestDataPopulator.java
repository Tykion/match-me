package com.kood.match_me.testData;

import com.kood.match_me.bio.Bio;
import com.kood.match_me.enums.Gender;
import com.kood.match_me.enums.GenderPreference;
import com.kood.match_me.enums.Relationship;
import com.kood.match_me.enums.Role;
import com.kood.match_me.location.LocationEntity;
import com.kood.match_me.profile.ProfileEntity;
import com.kood.match_me.user.UserEntity;
import com.kood.match_me.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@RequiredArgsConstructor
@Component
public class TestDataPopulator {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    private static final Random random = new Random();
    private static final GeometryFactory geometryFactory = new GeometryFactory();


    private static final String[] MALE_FIRST_NAMES = {
            "James", "John", "Robert", "Michael", "William", "David", "Richard", "Joseph",
            "Thomas", "Charles", "Christopher", "Daniel", "Matthew", "Anthony", "Mark",
            "Donald", "Steven", "Paul", "Andrew", "Joshua"};

    private static final String[] FEMALE_FIRST_NAMES = {
            "Mary", "Patricia", "Jennifer", "Linda", "Elizabeth", "Barbara", "Susan",
            "Jessica", "Sarah", "Karen", "Nancy", "Lisa", "Betty", "Margaret", "Sandra",
            "Ashley", "Kimberly", "Emily", "Donna", "Michelle"};

    private static final String[] LAST_NAMES = {
            "Smith", "Johnson", "Williams", "Jones", "Brown", "Davis", "Miller", "Wilson",
            "Moore", "Taylor", "Anderson", "Thomas", "Jackson", "White", "Harris", "Martin",
            "Thompson", "Garcia", "Martinez", "Robinson"};

    private static final String[] INTERESTS = {
            "hiking", "photography", "cooking", "reading", "gaming", "yoga", "traveling",
            "painting", "music", "dancing", "cycling", "swimming", "writing", "camping",
            "fishing", "gardening", "skiing", "movie", "board game", "running",
            "baking", "crafting", "singing", "climbing", "surfing", "knitting",
            "astronomy", "volunteering", "meditation", "pottery", "chess", "scuba diving"};

    private static final String[] DOMAINS = {
            "gmail.com", "yahoo.com", "outlook.com", "hotmail.com", "aol.com", "example.com"};

    // about the middle of Estonia
    private static final double CENTER_LATITUDE = 58.79787;
    private static final double CENTER_LONGITUDE = 25.680483;
    private static final double MAX_DISTANCE = 0.45; // about 50km
    private String encodedPassword;

    @Transactional
    public void populate(int count) {
        // pre encoding the password because it takes a huge amount of time to do for each user
        encodedPassword = passwordEncoder.encode("password");
        generateAndSaveUsers(count);
    }

    @Transactional
    public void generateAndSaveUsers(int count) {
        List<UserEntity> users = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            UserEntity user = generateUser();
            users.add(user);
            if (users.size() >= 50) {
                userRepository.saveAll(users);
                users.clear();
            }
        }
        if (!users.isEmpty()) {
            userRepository.saveAll(users);
        }
    }

    @Transactional
    public UserEntity generateUser() {

        String gender = getRandomElement(Gender.values()).name();
        String firstName;
        if (gender.equals("MALE")) {
            firstName = getRandomElement(MALE_FIRST_NAMES);
        } else if (gender.equals("FEMALE")) {
            firstName = getRandomElement(FEMALE_FIRST_NAMES);
        } else {
            firstName = random.nextBoolean() ? getRandomElement(MALE_FIRST_NAMES) : getRandomElement(FEMALE_FIRST_NAMES);
        }

        String lastName = getRandomElement(LAST_NAMES);
        String email = generateEmail(firstName, lastName);

        UserEntity user = UserEntity.builder()
                .email(email)
                .password(encodedPassword)
                .profileCompleted(true)
                .online(random.nextBoolean())
                .role(Role.USER)
                .build();

        ProfileEntity profile = ProfileEntity.builder()
                .user(user)
                .firstName(firstName)
                .lastName(lastName)
                .hasProfilePicture(false)
                .build();
        user.setProfile(profile);

        int age = 18 + random.nextInt(82);
        int minAgePref = Math.min(age - random.nextInt(20), 18);
        int maxAgePref = Math.min(age + random.nextInt(20), 130);
        Bio bio = Bio.builder()
                .user(user)
                .gender(gender)
                .genderPreference(getRandomElement(GenderPreference.values()).name())
                .age(age)
                .minAgePreference(minAgePref)
                .maxAgePreference(maxAgePref)
                .relationshipPreference(getRandomElement(Relationship.values()).name())
                .interests(generateRandomInterests())
                .build();
        user.setBio(bio);

        LocationEntity location = LocationEntity.builder()
                .user(user)
                .coordinates(generateRandomPoint())
                .maxRadius(5 + random.nextInt(200))
                .build();
        user.setLocation(location);

        return user;
    }

    private Set<String> generateRandomInterests() {
        Set<String> interests = new HashSet<>();
        for (int i = 0; i < random.nextInt(6); i++) {
            interests.add(getRandomElement(INTERESTS));
        }
        return interests;
    }

    private Point generateRandomPoint() {
        double distance = random.nextDouble() * MAX_DISTANCE;
        double angle = random.nextDouble() * 2 * Math.PI;

        double latOffset = distance * Math.cos(angle);
        double lonOffset = distance * Math.sin(angle);

        double lat = CENTER_LATITUDE + latOffset;
        double lon = CENTER_LONGITUDE + lonOffset;

        return geometryFactory.createPoint(new Coordinate(lon, lat));
    }


    private String generateEmail(String firstName, String lastName) {
        String uuid = UUID.randomUUID().toString().replace("-", "");
        String domain = DOMAINS[random.nextInt(DOMAINS.length)];

        return firstName.toLowerCase() + "." + lastName.toLowerCase() + "_" + uuid + "@" + domain;
    }

    private <T> T getRandomElement(T[] array) {
        return array[random.nextInt(array.length)];
    }
}

