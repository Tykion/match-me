import React, { useEffect, useState} from "react";
import "../css/interests.css";

export default function Interests( { userInterests, onInterestsChange }) {
    const [currentInterest, setCurrentInterest] = useState("");
    const [interests, setInterests] = useState(userInterests);
    const [error, setError] = useState("");

    useEffect(() => {
        setInterests(userInterests);
    }, [userInterests]);

    const handleAddInterest = () => {
        const newInterest = currentInterest.trim().toLowerCase();

        if (!newInterest) {
            return;
        }

        if (interests.some(interest => interest === newInterest)) {
            setError("This interest has already been added");
            setTimeout(() => setError(""), 5000);
            return;
        }

        const newInterests = [...interests, newInterest];
        setInterests(newInterests);
        setCurrentInterest("");
        setError("");
        onInterestsChange(newInterests);
        console.log(newInterests);
    };

    const handleKeyPress = (e) => {
        if (e.key === "Enter") {
            e.preventDefault();
            handleAddInterest();
        }
    };

    const removeInterest = (index) => {
        const newInterests = interests.filter((_, i) => i !== index);
        setInterests(newInterests);
        onInterestsChange(newInterests);
    }

    return (
      <div className="interest-container">
          <label>Interests</label>
          <h4>* Enter interests in singular form and add each separately to enhance match finding</h4>
          <div className="input-group">
              <input
                  type="text"
                  value={currentInterest}
                  onChange={(e) => setCurrentInterest(e.target.value)}
                  onKeyPress={handleKeyPress}
                  placeholder="example: sport"
                  className="interest-input"
              />
              <button
                  type="button"
                  onClick={handleAddInterest}
                  className="btn btn-primary"
              >Add</button>
          </div>

          {error && <div className="error-message">{error}</div>}

          <div className="interests-tags">
              {interests.map((interest, index) => (
                  <div key={index} className="interest-tag">
                      {interest}
                      <button className="remove-interest" onClick={() => removeInterest(index)}>×</button>
                  </div>
              ))}
          </div>
      </div>
    );
}