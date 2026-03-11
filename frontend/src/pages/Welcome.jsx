import { Link } from 'react-router-dom';
import "../css/welcome.css";
import { useAuth } from "../context/authContext.jsx";


const Welcome = () => {
    const {currentUser} = useAuth();

    return (
      <div className="welcome-container">
          <h1>Welcome to match-me</h1>
          <p>Find and connect people who share your interests</p>

          {currentUser ? (
              <div className="auth-buttons">
                  <Link to="/match_finder" className="btn btn-primary">Find a match</Link>
                  <Link to="/chats" className="btn btn-primary">Chat</Link>
                  <Link to="/profile" className="btn btn-primary">Profile</Link>
              </div>
          ) : (
              <div className="auth-buttons">
                  <Link to="/login" className="btn btn-primary">Login</Link>
                  <Link to="/register" className="btn btn-secondary">Register</Link>
              </div>
          )}


      </div>
    );
};
export default Welcome;