import React, {useEffect, useState} from 'react';
import AuthenticatedImage from "./AuthenticatedImage";
import { userApi } from "../api/user.js";
import "../css/match.css";

const MatchCard = ({ user }) => {
    const [showAbout, setShowAbout] = useState(false);
    const profilePicture = user?.profilePictureUrl;
    const [seeMore, setSeeMore] = useState(false)
    const [aboutMe, setAboutMe] = useState('')
    //console.log(user)
    
    useEffect(() => {
        const fetchUserProfile = async () => {
            //if(!user?.userId) return;

            try {
                const response = await userApi.getUserProfile(user.userId)
                //console.log(response.data.aboutMe)
                setAboutMe(response.data.aboutMe || '')
            } catch (err) {
                console.error('Error fetching aboutme:', err)
                setAboutMe('')
            }
        }
        fetchUserProfile()
    },[user?.userId])

    // about me length (letters)
    const previewLength = 60;

    const toggleAbout = (e) => {
        e.stopPropagation();
        setShowAbout(!showAbout);
        setSeeMore(false)
    };

    const toggleSeeMore = (e) => {
        e.stopPropagation()
        setSeeMore(!seeMore)
    }

    const displayText = seeMore || aboutMe.length <= previewLength
        ? aboutMe
        : aboutMe.substring(0, previewLength) + '...';

    return (
        <div className={profilePicture ? "match-card" : "match-card-no-image"}>
            <div className="avatar-container">
                { profilePicture ? (
                    <AuthenticatedImage
                        src={profilePicture}
                        alt="match"
                        className="match-avatar"
                    />
                ) : (
                    <div className="match-avatar-placeholder">
                        {user?.firstName.charAt(0) || user?.lastName.charAt(0) || "?"}
                    </div>
                )}
                <div className="match-profile-info">
                    <h2>{user?.firstName}, {user?.age}</h2>

                    {aboutMe && (
                    <div className='match-profile-about'>
                        <p className='about-me'>{displayText}</p>
                        {aboutMe.length > previewLength && (
                            <button 
                                className='see-more-btn'
                                onClick={toggleSeeMore}
                                >
                                    {seeMore ? "See less" : "See more"}
                            </button>
                        )}
                    </div>
                )}
                </div>
            </div>
        </div>
    )
}
export default MatchCard;