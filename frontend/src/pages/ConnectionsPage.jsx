import React, {useState, useEffect} from "react";
import { useAuth } from "../context/authContext";
import { connectionApi } from "../api/connection.js";
import { userApi } from "../api/user.js";
import '../css/ConnectionsPage.css'
import AuthenticatedImage from "../components/AuthenticatedImage.jsx";


const ConnectionsPage = () => {
    const {currentUser} = useAuth();
    const [connectedUsers, setConnectedUsers] = useState([]);
    const [expandedIndex, setExpandedIndex] = useState(null);

    const previewLength = 60;

    

    useEffect(() => {
        const fetchConnections = async () => {
          try {
            const response = await connectionApi.getConnections();
            //console.log(response.data)
            // filter connections so it only shows accepted connections
            const connections = response.data.filter(connection => connection.status === 'ACCEPTED');

            // filters connection where currentUser is involved


            const usersData = await Promise.all(
                connections.map(async (connection) => {
                    // check if current user is the requester and based on that
                    // assign otherUserId to the receiver or requester
                    // do that so that user2 doesnt see user2 for his connections
                    const otherUserId =
                        connection.requesterId === currentUser.userId
                            ? connection.receiverId
                            : connection.requesterId

                    let userProfileData = {}
                    let userBioData = {}
                    let userBasicData = {}
                    //console.log("otherUserId:", otherUserId, "connection:", connection);
                    //console.log("currentUser.id:", currentUser);
                    try {
                        const userProfile = await userApi.getUserProfile(otherUserId);
                        //console.log(userProfile.data)
                        userProfileData = userProfile.data || {};
                    } catch (e) {
                        console.warn(`Failed to fetch profile for user ${otherUserId}`, e);
                    }

                    try {
                        const userBasic = await userApi.getUser(otherUserId);
                        userBasicData = userBasic.data || {};
                    } catch (e) {
                        console.warn(`Failed to fetch user basic info for user ${otherUserId}`, e);
                    }

                    try {
                        const userBio = await userApi.getUserBio(otherUserId);
                        userBioData = userBio.data || {};
                    } catch (e) {
                        console.warn(`Failed to fetch user bio for user ${otherUserId}`, e);
                    }
                    
                    //const Userage = (await userApi.getUserBio(otherUserId)).data.age
                    //console.log(Userage)

                    return {
                        ...userProfileData,
                        ...userBasicData,
                        ...userBioData,
                        otherUserId,
                        connectId: connection.connectId,
                    };          
                })
            );

        setConnectedUsers(usersData);
        } catch (err) {
            console.error("Failed to fetch connections", err);
        }

    };

    fetchConnections();
    }, [currentUser.id]);

    const handleDisconnect = async (userId, connectId) => {
        try {
            console.log("disconnected with ", userId, "connectionid: ", connectId)

            await connectionApi.disconnectUser(connectId, userId)

            setConnectedUsers(prevUsers => 
                prevUsers.filter(user => user.otherUserId !== userId)
            )
            console.log("Disconnection successful")
        } catch (err) {
            console.error("Failed to disconnect:", err)
        }
    }

    return (
        <div className="connections-list-container">
            <h1>Your Connections</h1>

            {connectedUsers.length === 0 ? (
            <p>No connections yet.</p>
        ) : (
        connectedUsers.map((user, index) => {
            const isExpanded = expandedIndex === index;
            const aboutMe = user.aboutMe || "";
            const displayText =
                isExpanded || aboutMe.length <= previewLength
                    ? aboutMe
                    : aboutMe.slice(0, previewLength) + "...";
            

            return (
                <div key={index} className="connection-strip">
                    <div className="connection-avatar">
                        {user.profilePictureUrl ? (
                        <AuthenticatedImage
                            src={user.profilePictureUrl}
                            alt={`${user.firstName}`}
                            className="avatar-img"
                        />
                    ) : (
                        user.firstName && (
                    <div className="avatar-placeholder">
                        <span className="initials">{user?.firstName?.charAt(0) || user?.lastName?.charAt(0) || "?"}</span>
                    </div>
                        )
                    )}
                </div>

                <div className="connection-info">
                    <div className="connection-name-age">
                    {user.firstName} {user.lastName}, {user.age}
                    </div>

                    {aboutMe && (
                        <div className="connection-about">
                        <p className="about-me">{displayText}</p>
                            {aboutMe.length > previewLength && (
                                <button
                                    className="see-more-btn"
                                    onClick={() =>
                                    setExpandedIndex(isExpanded ? null : index)
                                    }
                                    >
                                    {isExpanded ? "See less" : "See more"}
                                </button>
                            )}
                        </div>
                        )}
                    </div>
                        <div className="disconnect-button-container">
                            <button className="disconnect-btn"
                            onClick={() => handleDisconnect(user.otherUserId, user.connectId)}
                            >Disconnect</button>
                    </div>
                </div>
                );
            })
        )}
    </div>
    );
};

export default ConnectionsPage;