import React, { useState, useRef, useEffect } from 'react';

import "../css/ageSlider.css"

const AgeRangeSlider = ({min, max, onMinChange, onMaxChange}) => {
    const [minAge, setMinAge] = useState(min ? min : 18);
    const [maxAge, setMaxAge] = useState(max ? max : 130);
    const sliderRef = useRef(null);
    const minHandleRef = useRef(null);
    const maxHandleRef = useRef(null);
    const [sliderWidth, setSliderWidth] = useState(0);
    const [isMinDragging, setIsMinDragging] = useState(false);
    const [isMaxDragging, setIsMaxDragging] = useState(false);

    const minAgePercentage = ((minAge - 18) / (130 - 18)) * 100;
    const maxAgePercentage = ((maxAge - 18) / (130 - 18)) * 100;

    useEffect(() => {
        if (sliderRef.current) {
            setSliderWidth(sliderRef.current.offsetWidth);
        }
        const handleResize = () => {
            if (sliderRef.current) {
                setSliderWidth(sliderRef.current.offsetWidth);
            }
        };
        window.addEventListener('resize', handleResize);
        return () => window.removeEventListener('resize', handleResize);
    }, []);

    const valueToPosition = (value) => {
        return ((value - 18) / (130 - 18)) * sliderWidth;
    };

    const positionToValue = (position) => {
        const percentage = (position / sliderWidth) * 100;
        return Math.round(percentage * (130 - 18) / 100 + 18);
    };

    const handleMinDragStart = (e) => {
        setIsMinDragging(true);
    };

    const handleMaxDragStart = (e) => {
        setIsMaxDragging(true);
    };

    const handleDrag = (e) => {
        let clientX;
        if (e.touches) {
            clientX = e.touches[0].clientX;
        } else {
            clientX = e.clientX;
        }

        if (sliderRef.current && isMinDragging) {
            const sliderRect = sliderRef.current.getBoundingClientRect();
            let newPosition = clientX - sliderRect.left;
            newPosition = Math.max(0, Math.min(newPosition, valueToPosition(maxAge)));
            const newValue = positionToValue(newPosition);
            setMinAge(newValue);
            onMinChange(newValue);
        }

        if (sliderRef.current && isMaxDragging) {
            const sliderRect = sliderRef.current.getBoundingClientRect();
            let newPosition = clientX - sliderRect.left;
            newPosition = Math.max(valueToPosition(minAge), Math.min(newPosition, sliderWidth));
            const newValue = positionToValue(newPosition);
            setMaxAge(newValue);
            onMaxChange(newValue);
        }
    };

    const handleDragEnd = () => {
        setIsMinDragging(false);
        setIsMaxDragging(false);
    };

    useEffect(() => {
        const handleMove = (e) => {
            handleDrag(e);
        };
        const handleUp = (e) => {
            handleDragEnd();
        };

        window.addEventListener('mousemove', handleMove);
        window.addEventListener('mouseup', handleUp);
        window.addEventListener('touchmove', handleMove, { passive: false });
        window.addEventListener('touchend', handleUp);
        window.addEventListener('touchcancel', handleUp);

        return () => {
            window.removeEventListener('mousemove', handleMove);
            window.removeEventListener('mouseup', handleUp);
            window.removeEventListener('touchmove', handleMove);
            window.removeEventListener('touchend', handleUp);
            window.removeEventListener('touchcancel', handleUp);
        };
    }, [isMinDragging, isMaxDragging, minAge, maxAge, sliderWidth, valueToPosition, positionToValue, handleDrag, handleDragEnd]);

    return (
        <div className="age-range-slider">
            <div className="slider-container" ref={sliderRef}>
                <div
                    ref={minHandleRef}
                    className="slider-handle min-handle"
                    style={{ left: `${minAgePercentage}%` }}
                    onMouseDown={handleMinDragStart}
                    onTouchStart={handleMinDragStart}
                >
                </div>
                <div
                    ref={maxHandleRef}
                    className="slider-handle max-handle"
                    style={{ left: `${maxAgePercentage}%` }}
                    onMouseDown={handleMaxDragStart}
                    onTouchStart={handleMaxDragStart}
                >
                </div>
                <div
                    className="slider-track"
                    style={{
                        left: `${minAgePercentage}%`,
                        right: `${100 - maxAgePercentage}%`,
                    }}
                ></div>
            </div>
            <div className="age-values">
                <span>Min Age: {minAge}</span>
                <span>Max Age: {maxAge}</span>
            </div>
        </div>
    );
};

export default AgeRangeSlider;