import React, {useState, useEffect} from "react";
import { pictureApi } from "../api/picture.js";

const AuthenticatedImage = ({
                                src,
                                alt = "Authenticated Image",
                                className = "",
                            }) => {
    const [imageUrl, setImageUrl] = useState(null);
    const [error, setError] = useState(false);

    useEffect(() => {
        setImageUrl(null);
        setError(false);

        if (!src) {
            setImageUrl(null);
            return;
        }

        const loadImage = async () => {
            try {
                const response = await pictureApi.getProfilePicture(src)
                const objectURL = URL.createObjectURL(response.data);
                setImageUrl(objectURL);
            } catch (e) {
                console.error("Failed to load image", e);
                setError(true);
                setImageUrl(null);
            }
        };
        loadImage();

        return () => {
            if (imageUrl && imageUrl !== null) {
                URL.revokeObjectURL(imageUrl);
            }
        };
    }, [src])

    if (!imageUrl) {
        return (
          <div>Loading image...</div>
        );
    }

    return (
        <img
            src={imageUrl}
            alt={alt}
            className={className}
            onError={() => setError(true)}
        />
    );
};

export default AuthenticatedImage;
