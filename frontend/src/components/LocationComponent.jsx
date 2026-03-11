import React, {useState, useEffect} from "react";
import {locationApi} from "../api/location.js";


export const useLocation = () => {
    const [location, setLocation] = useState({
        latitude: null,
        longitude: null,
        error: null,
    });
    const [loading, setLoading] = useState(false);

    const getLocation = () => {
        return new Promise((resolve, reject) => {
            setLoading(true);

            if (!navigator.geolocation) {
                const error = "Geolocation is not supported by your browser";
                setLocation({
                    latitude: null,
                    longitude: null,
                    error,
                });
                setLoading(false);
                reject(error);
                return;
            }

            navigator.geolocation.getCurrentPosition(position => {
                    const newLocation = {
                        latitude: position.coords.latitude,
                        longitude: position.coords.longitude,
                        error: null,
                    };
                    setLocation(newLocation);
                    setLoading(false);
                    resolve(newLocation);
                },
                (error) => {
                    console.log(error);
                    setLocation({
                        latitude: null,
                        longitude: null,
                        error: error,
                    })
                    setLoading(false);
                    reject(error);
                });
        });
    };

    return {
        getLocation,
        location,
        loading
    }
}

const LocationComponent = ({setHasLocation}) => {
    const {getLocation, location, loading} = useLocation();
    const [serverLocation, setServerLocation] = useState(null)
    const [httpError, setHttpError] = useState(null);

    useEffect(() => {
        const fetchLocation = async () => {
            try {
                const response = await locationApi.getCurrentUserLocation();
                setHasLocation(true);
                setServerLocation(response.data);
            } catch (err) {
                if (err.status === 404) return;
                console.error("Failed to fetch location", err);
                setHttpError("Failed to fetch location");
            }
        }
        fetchLocation();
    }, []);

    const sendLocation = async () => {
        setHttpError(null);
        try {
            const currentLocation = await getLocation();
            console.log("current location", currentLocation);

            const locationObject = {
                longitude: currentLocation.longitude,
                latitude: currentLocation.latitude,
            }

            await locationApi.patchCurrentUserLocation(locationObject);
            setServerLocation(locationObject);
            setHasLocation(true);
        } catch (err) {
            console.log("Error sending location", err);
            setHttpError("Error sending location");
        }
    }

    return (
        <div>
            <button
                className="btn btn-primary"
                onClick={sendLocation}
                disabled={loading}
            >
                Update Location
            </button>

            {location.error && (
                <>
                    {location.error.code === 1 ? (
                        <div className="error-message">Please enable location</div>
                    ) : (
                        <div className="error-message">{location.error.message}</div>
                    )}
                </>
            )}

            {httpError && (
                <div className="error-message">{httpError}</div>
            )}

            {serverLocation?.longitude && serverLocation?.latitude && (
                <p>
                    Last saved location: {serverLocation.longitude}, {serverLocation.latitude}
                </p>
            )}
        </div>
    )
}

export default LocationComponent;