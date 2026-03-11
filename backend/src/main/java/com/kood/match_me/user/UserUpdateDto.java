package com.kood.match_me.user;

import com.kood.match_me.enums.Gender;
import com.kood.match_me.enums.GenderPreference;
import com.kood.match_me.enums.Relationship;
import jakarta.validation.constraints.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

@Data
@NoArgsConstructor
public class UserUpdateDto {

    @Size(max = 50, message = "First name is too long")
    @Pattern(regexp = "^[a-zA-Z]+([ -][a-zA-Z]+)*$", message = "First name must contain only letters, 1 consecutive space, or hyphen")
    private String firstName;

    @Size(max = 50, message = "Last name is too long")
    @Pattern(regexp = "^[a-zA-Z]+$", message = "Last name must only contain letters")
    private String lastName;

    @Min(value = 18, message = "Age must be at least 18")
    @Max(value = 130, message = "Age cannot exceed 130")
    private Integer age;

    @Min(value = 18, message = "Age preference must be at least 18")
    @Max(value = 130, message = "Age preference cannot exceed 130")
    private Integer minAgePreference;

    @Min(value = 18, message = "Age preference must be at least 18")
    @Max(value = 130, message = "Age preference cannot exceed 130")
    private Integer maxAgePreference;

    private Gender gender;
    private GenderPreference genderPreference;
    private Relationship relationshipPreference;

    @Size(max = 500, message = "About me must be 500 characters or less")
    private String aboutMe;

    @Min(value = 5, message = "Max radius must be at least 5")
    @Max(value = 500, message = "Max radius cannot exceed 500")
    private Integer maxRadius;

    private Set<String> interests;
}
