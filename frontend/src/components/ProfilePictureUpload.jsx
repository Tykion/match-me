import React, {useState, useRef} from "react";
import {useAuth} from "../context/authContext.jsx";
import AuthenticatedImage from "./AuthenticatedImage.jsx";
import { pictureApi} from "../api/picture.js";

const ProfilePictureUpload = () => {
    const {currentUser} = useAuth();
    const [selectedFile, setSelectedFile] = useState(null);
    const [previewUrl, setPreviewUrl] = useState(null);
    const fileInputRef = useRef(null);

    const [isUploading, setIsUploading] = useState(false);
    const [uploadError, setUploadError] = useState(null);
    const [uploadSuccess, setUploadSuccess] = useState(false);

    const handleFileChange = (event) => {
        const file = event.target.files[0];

        setUploadError(null);
        setUploadSuccess(false);

        if (!file) return;

        const validImageTypes = ['image/jpeg', 'image/png', 'image/gif', 'image/webp'];
        if (!validImageTypes.includes(file.type)) {
            setUploadError("Please select a valid image file (JPEG, PNG, GIF or WEBP)")
            return;
        }
        setSelectedFile(file);

        const fileReader = new FileReader();
        fileReader.onload = () => {
            setPreviewUrl(fileReader.result);
        };
        fileReader.readAsDataURL(file);
    };

    const handleButtonClick = () => {
        fileInputRef.current.click();
    };

    const handleSubmit = async (event) => {
        event.preventDefault();

        if (!selectedFile) {
            setUploadError("Please select a profile picture");
            return;
        }

        const formData = new FormData();
        formData.append("file", selectedFile);

        setIsUploading(true);
        setUploadError(null);

        try {
            const response = await pictureApi.postProfilePicture(formData);
            console.log("Upload successful");
            currentUser.profilePictureUrl = response.data;
            setSelectedFile(null);
            setPreviewUrl(null);
            setUploadSuccess(true);
        } catch (error) {
            console.error("Upload failed:", error);

            if (error.response) {
                setUploadError(`Server error: ${error.response.data.message || error.response.statusText}`);
            } else if (error.request) {
                setUploadError("No response from server");
            } else {
                setUploadError(`Error: ${error.message}`);
            }
        } finally {
            setIsUploading(false);
        }

    }
    const handleRemove = async () => {
        if (selectedFile) {
            setSelectedFile(null);
            setPreviewUrl(null);
            fileInputRef.current.value = null;
            return;
        }
        setIsUploading(true);
        setUploadError(null);
        try {
            await pictureApi.deleteProfilePicture();
            currentUser.profilePictureUrl = null;
            setSelectedFile(null);
            setPreviewUrl(null);
        } catch (error) {
            console.error("Profile picture remove failed:", error);
            setUploadError(`Profile picture remove failed, ${error}`);
        } finally {
            setIsUploading(false);
        }
    }

    return (
        <div className="profile-upload-container">
            <form onSubmit={handleSubmit}>
                <input
                    type="file"
                    ref={fileInputRef}
                    onChange={handleFileChange}
                    accept="image/png, image/jpeg, image/gif, image/webp"
                    style={{display: "none"}}
                />

                <div className="preview-area" onClick={handleButtonClick}>
                    {previewUrl ? (
                        <img
                            src={previewUrl}
                            alt="Profile picture preview"
                            className="profile-image"
                        />
                    ) : (
                        currentUser.profilePictureUrl ? (
                            <AuthenticatedImage
                                src={currentUser.profilePictureUrl}
                                alt="Profile picture preview"
                                className="profile-image"
                            />
                        ) : (
                            <div className="profile-image-placeholder">
                                {currentUser?.firstName?.charAt(0) || currentUser?.lastName?.charAt(0) || "?"}
                            </div>
                        )
                    )}
                </div>

                <div className="edit-pfp-buttons">
                    <button
                        className="btn btn-secondary pfp-choose-btn"
                        type="button"
                        onClick={handleButtonClick}
                    >
                        {selectedFile ? 'Change Photo' : 'Select Photo'}
                    </button>

                    {selectedFile && (
                        <button
                            className="btn btn-primary pfp-submit-btn"
                            type="submit"
                        >
                            Upload
                        </button>
                    )}
                    {(currentUser.profilePictureUrl || selectedFile) && (
                        <button
                            className="btn btn-primary pfp-remove-btn"
                            type="button"
                            onClick={handleRemove}
                        >
                            Remove
                        </button>
                    )}
                </div>
            </form>
            {uploadError && (
                <div className="error-message">
                    {uploadError}
                </div>
            )}
        </div>
    );
}

export default ProfilePictureUpload;