import React, {useState, useEffect} from "react";
import {useAuth} from "../context/authContext";
import MatchCard from "../components/MatchCard";
import {recommendationApi} from "../api/recommendation.js";
import {connectionApi} from "../api/connection.js";
import {userApi} from "../api/user";
import "../css/match.css"
import {useNotification} from "../context/notificationContext.jsx";

const MatchFinder = () => {
    const {currentUser} = useAuth();
    const { connectionsRefreshTrigger, setHasConnectionNotification } = useNotification();
    const [currentRecommendedUser, setCurrentRecommendedUser] = useState(null);
    const [recommendations, setRecommendations] = useState([]);
    const [index, setIndex] = useState(0);

    useEffect(() => {
        if (currentRecommendedUser) {
            setHasConnectionNotification(true);
        } else {
            setHasConnectionNotification(false);
        }
    }, [currentRecommendedUser]);

    useEffect(() => {
        fetchRecommendations();
    }, [connectionsRefreshTrigger]);

    const fetchRecommendations = async () => {
        try {
            const response = await connectionApi.getPendings();
            handleNextRecommendation(response.data[0]);
            setRecommendations(response.data);
        } catch (err) {
            console.error("Failed to fetch recommendations", err);
        }
    }

    const handleNextRecommendation = async (response) => {
        const userId = response ? response : recommendations[index];
        if (userId === null || userId === undefined) {
            setCurrentRecommendedUser(null);
            return;
        }
        try {
            const user = await userApi.getUser(userId);
            const userBio = await userApi.getUserBio(userId);

            const combined = Object.assign({}, user.data, userBio.data);
            // console.log("combined: ", combined);
            setCurrentRecommendedUser(combined);

            setIndex(index + 1);
        } catch (err) {
            console.error("Failed to fetch recommended user", err);
        }
    }

    // useEffect(() => {
    //     if (recommendations.length > 0) {
    //         handleNextRecommendation();
    //     }
    // }, [recommendations]);

    const accept = () => {
        const acceptedUserId = currentRecommendedUser.userId

        try {
            connectionApi.accept(acceptedUserId);
            handleNextRecommendation();
        } catch (err) {
            console.log("Could not accept user", err);
        }
    }

    const dismiss = () => {
        const dismissedUserId = currentRecommendedUser.userId

        try {
            recommendationApi.dismiss(dismissedUserId);
            handleNextRecommendation();
        } catch (err) {
            console.log("Could not dismiss user", err);
        }
    }

    const matchedUser = {
        firstName: "John",
        lastName: "Doe",
        profilePictureUrl: "http://localhost:8080/man.jpg",
        age: 28
    }

    return (
        <div className="matches-container">
            <div className="matches-header">
                <h1>Your pending requests</h1>
            </div>
            {currentRecommendedUser ? (
                <>
                    <div className="matches-card-container">
                        <MatchCard user={currentRecommendedUser}></MatchCard>
                    </div>

                    <div className="match-buttons">
                        <button className="match-dismiss-btn match-btn" onClick={dismiss}>
                            &times;
                        </button>
                        <button
                            className="match-accept-btn match-btn"
                            onClick={accept}>
                            ❤️
                        </button>
                    </div>
                </>
            ) : (
                <h1 className="matches-card-container">No requests yet 😔</h1>
            )
            }

        </div>
    );
}
export default MatchFinder;