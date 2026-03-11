package com.kood.match_me.user;

import com.kood.match_me.bio.Bio;
import com.kood.match_me.exception.EmailAlreadyExistsException;
import com.kood.match_me.exception.FieldMissingException;
import com.kood.match_me.exception.ResourceNotFoundException;
import com.kood.match_me.exception.UserNotFoundException;
import com.kood.match_me.location.LocationEntity;
import com.kood.match_me.profile.ProfileEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserEntity createUser(UserEntity user) {

        ProfileEntity profile = user.getProfile();
        profile.setUser(user);

        Bio bio = user.getBio();
        bio.setUser(user);
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new EmailAlreadyExistsException(user.getEmail());
        }
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user = userRepository.save(user);
        return user;
    }

    public UserEntity getUserById(UUID userId) {
        return userRepository.findById(userId).orElseThrow(() -> new UserNotFoundException());
    }

    public Optional<UserDto> getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .map(UserDto::fromEntity);
    }

    public List<UserDto> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(UserDto::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional
    public void updateUser(UserEntity user, UserUpdateDto updateData) {
        ProfileEntity profile = user.getProfile();

        Bio bio = user.getBio();
        if (bio == null) {
            bio = new Bio();
            bio.setUser(user);
            user.setBio(bio);
        }

        if (updateData.getFirstName() != null) {
            String firstName = updateData.getFirstName();
            firstName = capitalizeFirstLetterOfEachWord(firstName);
            profile.setFirstName(firstName);
        } else if (profile.getFirstName() == null) {
            throw new FieldMissingException("First name");
        }
        if (updateData.getLastName() != null) {
            String lastName = updateData.getLastName();
            lastName = lastName.trim();
            lastName = String.valueOf(lastName.charAt(0)).toUpperCase() + lastName.substring(1).toLowerCase();
            profile.setLastName(lastName);
        }
        if(updateData.getAboutMe() != null) {
            profile.setAboutMe(updateData.getAboutMe().trim());
        } else {
            profile.setAboutMe(null);
        }
        if (updateData.getAge() != null) {
            bio.setAge(updateData.getAge());
        } else if (bio.getAge() == null) {
            throw new FieldMissingException("Age");
        }
        if (updateData.getMinAgePreference() != null) {
            bio.setMinAgePreference(updateData.getMinAgePreference());
        } else bio.setMinAgePreference(18);
        if (updateData.getMaxAgePreference() != null) {
            bio.setMaxAgePreference(updateData.getMaxAgePreference());
        } else bio.setMaxAgePreference(130);
        if (updateData.getGender() != null) {
            bio.setGender(updateData.getGender().name());
        } else if (bio.getGender() == null) {
            throw new FieldMissingException("Gender");
        }
        if (updateData.getGenderPreference() != null) {
            bio.setGenderPreference(updateData.getGenderPreference().name());
        } else {
            bio.setGenderPreference("ANY");
        }
        if (updateData.getRelationshipPreference() != null) {
            bio.setRelationshipPreference(updateData.getRelationshipPreference().name());
        } else {
            bio.setRelationshipPreference("ANY");
        }

        LocationEntity location = Optional.ofNullable(user.getLocation())
                .orElseThrow(() -> new FieldMissingException("Location"));

        if (location.getCoordinates() == null) {
            throw new FieldMissingException("Location");
        }

        if (updateData.getMaxRadius() != null) {
            location.setMaxRadius(updateData.getMaxRadius());
        } else if (location.getMaxRadius() < 5) {
            throw new FieldMissingException("Max radius");
        }

        if (updateData.getInterests() != null) {
            bio.setInterests(updateData.getInterests());
        }

        if (!user.isProfileCompleted()) {
            user.setProfileCompleted(true);
        }

        userRepository.save(user);
    }

    public String capitalizeFirstLetterOfEachWord(String input) {
        StringBuilder result = new StringBuilder();
        String[] words = input.split("\\s+");

        for (String word : words) {
            if (!word.isEmpty()) {
                result.append(Character.toUpperCase(word.charAt(0)));
                result.append(word.substring(1));
            }
            result.append(" ");
        }

        if (!result.isEmpty()) {
            result.deleteCharAt(result.length() - 1);
        }

        return result.toString();
    }

    @Transactional
    public void deleteUser(UUID userId) {
        if (!userRepository.existsById(userId)) {
            throw new RuntimeException("User not found");
        }
        userRepository.deleteById(userId);
    }


    @Transactional
    public UserDto updateProfileCompletionStatus(UUID userId, boolean isCompleted) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setProfileCompleted(isCompleted);
        return UserDto.fromEntity(userRepository.save(user));
    }

    public UserEntity findByEmail(String email) {
        return userRepository.findByEmail(email).orElseThrow(() -> new UsernameNotFoundException(email));
    }

    public UserEntity findById(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(UserNotFoundException::new);
    }

    public Bio getUserBio(UserEntity user) {
        return Optional.ofNullable(user.getBio()).
                orElseThrow(() -> new ResourceNotFoundException("User bio not found"));
    }

    public UserProfileDto getUserProfileById(UUID userId) {
        UserEntity user = getUserById(userId);
        if (user.getProfile() == null || user.getProfile().getAboutMe() == null) {
            throw new ResourceNotFoundException("User About me not found");
        }
        return UserProfileDto.fromUser(user);
    }

    public void setUserOnline(UserEntity user, boolean online) {
        user.setOnline(online);
        userRepository.save(user);
    }
}