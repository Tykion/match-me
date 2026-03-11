import React, {useEffect, useState} from "react";
import {useAuth} from "../context/authContext.jsx";
import "../css/profile.css";
import "../css/editProfile.css"
import AgeRangeSlider from "../components/AgeRangeSlider";
import ProfilePictureUpload from "../components/ProfilePictureUpload.jsx";
import {userApi} from "../api/user.js";
import {useLocation} from "react-router-dom";
import LocationComponent from "../components/LocationComponent.jsx";
import {locationApi} from "../api/location.js";
import ValueSlider from "../components/ValueSlider.jsx";
import Interests from "../components/Interests.jsx";

const EditProfile = () => {
    const {currentUser} = useAuth();
    const [firstName, setFirstName] = useState(null);
    const [lastName, setLastName] = useState(null);
    const [aboutMe, setAboutMe] = useState(null);
    const [age, setAge] = useState(null);
    const [minAgePreference, setMinAgePreference] = useState(null);
    const [maxAgePreference, setMaxAgePreference] = useState(null);
    const [gender, setGender] = useState(null);
    const [genderPreference, setGenderPreference] = useState(null);
    const [relationshipPreference, setRelationshipPreference] = useState(null);
    const [showAgePreference, setShowAgePreference] = useState(false);
    const [showGenderPreference, setShowGenderPreference] = useState(false);
    const [showRelationshipPreference, setShowRelationshipPreference] = useState(false);
    const [maxRadius, setMaxRadius] = useState(5);
    const [currentData, setCurrentData] = useState(null);
    const [interests, setInterests] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);
    const location = useLocation();
    const [hasLocation, setHasLocation] = useState(false);
    const {isProfileCompleted} = location.state || true
    const [profileSaveSuccess, setProfileSaveSuccess] = useState(false);

    useEffect(() => {
        if (currentUser.firstName) {
            setFirstName(currentUser.firstName);
        }
        if (currentUser.lastName) {
            setLastName(currentUser.lastName);
        }

        const fetchData = async () => {
            try {
                const aboutMeResponse = await userApi.getCurrentUserProfile();
                if (aboutMeResponse.data?.aboutMe) {
                    setAboutMe(aboutMeResponse.data.aboutMe);
                }
            } catch (err) {
                console.log(err);
                setError("Failed to fetch about me");
            }

            try {
                const bioResponse = await userApi.getCurrentUserBio();
                if (bioResponse.data) {
                    const bio = bioResponse.data;
                    if (bio.age) setAge(bio.age);
                    if (bio.minAgePreference) {
                        setMinAgePreference(bio.minAgePreference);
                        setShowAgePreference(true);
                    }
                    if (bio.maxAgePreference) {
                        setMaxAgePreference(bio.maxAgePreference);
                        setShowAgePreference(true);
                    }
                    if (bio.gender) setGender(bio.gender);
                    if (bio.genderPreference === "MALE" || bio.genderPreference === "FEMALE") {
                        setGenderPreference(bio.genderPreference);
                        setShowGenderPreference(true);
                    }
                    if (bio.relationshipPreference === "FRIEND" || bio.relationshipPreference === "PARTNER") {
                        setRelationshipPreference(bio.relationshipPreference);
                        setShowRelationshipPreference(true);
                    }
                }
            } catch (err) {
                if (isProfileCompleted) {
                    console.log(err);
                    setError(err?.response?.data?.message);
                }
            }

            try {
                const maxRadiusResponse = await locationApi.getCurrentUserMaxRadius();
                if (maxRadiusResponse.data) {
                    setMaxRadius(maxRadiusResponse.data.maxRadius);
                }

            } catch (err) {
                if (isProfileCompleted) {
                    console.log(err);
                    setError(err?.response?.data?.message);
                }
            }

            try {
                const interestsResponse = await userApi.getCurrentUserInterests();
                if (interestsResponse.data) {
                    setInterests(interestsResponse.data);
                }
            } catch (err) {
                if (isProfileCompleted) {
                    console.log(err);
                    setError(err?.response?.data?.message);
                }
            }
        }

        fetchData();
        setLoading(false);

    }, []);

    function allData() {
        return {
            firstName: firstName,
            lastName: lastName,
            aboutMe: aboutMe,
            age: age,
            minAgePreference: minAgePreference,
            maxAgePreference: maxAgePreference,
            gender: gender,
            genderPreference: genderPreference,
            relationshipPreference: relationshipPreference,
            showAgePreference: showAgePreference,
            showGenderPreference: showGenderPreference,
            showRelationshipPreference: showRelationshipPreference,
            maxRadius: maxRadius,
            interests: interests,
        }
    }

    const handleMaxRadiusChange = (e) => {
        let newValue;
        if (e?.target?.value) {
            newValue = e.target.value;
        } else {
            newValue = e;
        }

        if (newValue === null || newValue === "" || newValue < 5 || newValue > 500) {
            setMaxRadius(5);
            return;
        }
        setMaxRadius(newValue);
    }

    const handleSubmit = async (e) => {
        e.preventDefault();

        if (loading || JSON.stringify(currentData) === JSON.stringify(allData())) return;

        setLoading(true);
        setProfileSaveSuccess(false);

        let data = {};

        if (firstName) {
            data.firstName = firstName;
        } else {
            console.error("First name is required");
            setError("First name is required");
            return;
        }
        if (lastName) data.lastName = lastName;
        if (aboutMe) data.aboutMe = aboutMe;
        if (age) data.age = age;
        if (showAgePreference) {
            data.minAgePreference = minAgePreference;
            data.maxAgePreference = maxAgePreference;
        }
        if (gender) data.gender = gender;
        if (showGenderPreference) {
            data.genderPreference = genderPreference;
        } else data.genderPreference = "ANY";
        if (showRelationshipPreference) {
            data.relationshipPreference = relationshipPreference;
        } else data.relationshipPreference = "ANY";
        if (maxRadius) data.maxRadius = maxRadius;
        else {
            setError("Max radius is required");
            setLoading(false);
            return;
        }

        if (hasLocation === false) {
            setError("Please update your location")
            setLoading(false);
            return;
        }
        if (interests) data.interests = interests;
        else data.interests = [];

        try {
            await userApi.patchCurrentUser(data);
            currentUser.firstName = firstName;
        } catch (error) {
            console.log(error);
            setError(error.response?.data?.message ? error.response.data.message : "Error");
        } finally {
            setError(null);
            setCurrentData(allData());
            setLoading(false);
            setProfileSaveSuccess(true);
        }
    }

    return (
        <div className="profile-container enable-body-overflow">
            <div className="profile-header">
                <h1>Edit Profile</h1>
            </div>

            <div className="edit-profile-card">
                <div className="edit-profile-left">
                    <div className="edit-profile-item">
                        <div className="edit-profile-picture">
                            <ProfilePictureUpload/>
                        </div>
                    </div>
                </div>
                <div className="edit-profile-right">
                    <form onSubmit={handleSubmit}>
                        <div className="edit-form">
                            <label>First name</label>
                            <input type="text"
                                   defaultValue={firstName}
                                   id="firstName"
                                   name="firstName"
                                   onChange={(e) => {
                                       setFirstName(e.target.value)
                                   }}
                                   required
                            />

                            <label>Last name</label>
                            <input type="text"
                                   defaultValue={lastName}
                                   id="lastName"
                                   onChange={(e) => {
                                       setLastName(e.target.value)
                                   }}
                                   name="lastName"
                            />

                            <label>About me</label>
                            <input type="text"
                                   defaultValue={aboutMe}
                                   id="aboutMe"
                                   name="aboutMe"
                                   onChange={(e) => setAboutMe(e.target.value)}
                            />

                            <label>Age</label>
                            <select
                                id="age-select"
                                value={age ? age : ""}
                                onChange={(e) => setAge(e.target.value)}
                                required
                            >
                                <option value="" disabled></option>
                                {Array.from({length: 113}, (_, i) => i + 18).map(number => (
                                    <option key={number} value={number}>
                                        {number}
                                    </option>
                                ))}
                            </select>

                            <div className="age-pref">
                                <label>Age preference</label>
                                <label className="toggle-switch small">
                                    <input
                                        type="checkbox"
                                        id="showAgePref"
                                        checked={showAgePreference}
                                        onChange={() => setShowAgePreference(!showAgePreference)}
                                        required={showAgePreference}
                                    />
                                    <span className="toggle-slider"></span>
                                </label>
                                {showAgePreference && (
                                    <AgeRangeSlider
                                        min={minAgePreference}
                                        max={maxAgePreference}
                                        onMinChange={(e) => setMinAgePreference(e)}
                                        onMaxChange={(e) => setMaxAgePreference(e)}
                                    />
                                )}

                            </div>

                            <label>Gender</label>
                            <select
                                id="gender-select"
                                value={gender ? gender : ""}
                                onChange={(e) => setGender(e.target.value)}
                                required
                            >
                                <option value="" disabled></option>
                                <option value="MALE">Male</option>
                                <option value="FEMALE">Female</option>
                                <option value="OTHER">Other</option>
                            </select>

                            <div className="gender-pref">
                                <label>Gender preference</label>

                                <label className="toggle-switch small">
                                    <input
                                        type="checkbox"
                                        id="showGenderPref"
                                        checked={showGenderPreference}
                                        onChange={() => setShowGenderPreference(!showGenderPreference)}
                                        required={showGenderPreference}
                                    />
                                    <span className="toggle-slider"></span>
                                </label>
                            </div>

                            {showGenderPreference &&
                                <select
                                    id="gender-pref-select"
                                    value={genderPreference ? genderPreference : ""}
                                    onChange={(e) => setGenderPreference(e.target.value)}
                                    required
                                >
                                    <option value="" disabled></option>
                                    <option value="MALE">Male</option>
                                    <option value="FEMALE">Female</option>
                                </select>
                            }

                            <div className="relationship-pref">
                                <label>Relationship preference</label>
                                <label className="toggle-switch small">
                                    <input
                                        type="checkbox"
                                        id="showRelationshipPref"
                                        checked={showRelationshipPreference}
                                        onChange={() => setShowRelationshipPreference(!showRelationshipPreference)}
                                    />
                                    <span className="toggle-slider"></span>
                                </label>
                            </div>

                            {showRelationshipPreference &&
                                <select
                                    id="relationship-pref-select"
                                    value={relationshipPreference ? relationshipPreference : ""}
                                    onChange={(e) => setRelationshipPreference(e.target.value)}
                                    required
                                >
                                    <option value="" disabled></option>
                                    <option value="FRIEND">Friend</option>
                                    <option value="PARTNER">Partner</option>
                                </select>
                            }

                            <div className="max-range">
                                <label>Search range</label>
                                <input
                                    type="number"
                                    value={maxRadius}
                                    onChange={handleMaxRadiusChange}
                                    className="value-slider-input"
                                    aria-label="Enter value directly"
                                    min={5}
                                    max={500}
                                    required
                                />
                                <label>km</label>
                                <div className="max-range-slider">
                                    <ValueSlider
                                        min={5}
                                        max={500}
                                        current={maxRadius}
                                        onValueChange={handleMaxRadiusChange}
                                    />
                                </div>

                            </div>

                            <LocationComponent
                                setHasLocation={setHasLocation}
                            />

                            <Interests
                                userInterests={interests}
                                onInterestsChange={setInterests}
                            />

                            <button className="btn btn-primary" type="submit" disabled={loading}>
                                {profileSaveSuccess ? "Saved ✅" : "Save"}
                            </button>


                            {error && <div className="error-message">{error}</div>}
                        </div>
                    </form>
                </div>

            </div>
        </div>
    );
}
export default EditProfile;