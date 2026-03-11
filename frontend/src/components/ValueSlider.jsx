import { useState, useEffect, useRef } from "react";
import "../css/slider.css";

export default function ValueSlider({
                                        min = 0,
                                        max = 100,
                                        current = null,
                                        onValueChange,
    label = null,
}) {
    const [value, setValue] = useState(min)
    const [isDragging, setIsDragging] = useState(false);
    const progressRef = useRef(null);

    useEffect(() => {
        if (current !== null) {
            setValue(current);
        }
    }, [current]);

    useEffect(() => {
        if (progressRef.current) {
            const percentage = ((value - min) / (max - min) * 100);
            progressRef.current.style.width = `${percentage}%`;
        }
    }, [value, min, max]);

    const handleSliderChange = (e) => {
        const newValue = parseInt(e.target.value, 10);
        setValue(newValue);
        onValueChange(newValue);
    };

    const percentage = ((value - min) / (max - min)) * 100;

    return (
        <div className="value-slider-container">
            <div>
                {label && (
                    <label htmlFor="valueSlider" className="value-slider-label">
                        {label} ({min}-{max})
                    </label>
                )}

                <div className="value-slider-controls">
                    <div className="value-slider-track-container">
                        <div
                            className="value-slider-progress"
                            ref={progressRef}
                            style={{ width: `${percentage}%` }}
                        ></div>
                        <input
                            type="range"
                            id="valueSlider"
                            className="value-slider"
                            min={min}
                            max={max}
                            value={value}
                            onChange={handleSliderChange}
                            onMouseDown={() => setIsDragging(true)}
                            onMouseUp={() => setIsDragging(false)}
                            onTouchStart={() => setIsDragging(true)}
                            onTouchEnd={() => setIsDragging(false)}
                        />

                        {isDragging && (
                            <div
                                className="value-slider-tooltip"
                                style={{ left: `${percentage}%` }}
                            >
                                {value}
                            </div>
                        )}
                    </div>
                </div>
            </div>
        </div>
    );
}