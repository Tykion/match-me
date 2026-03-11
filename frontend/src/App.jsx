import { BrowserRouter as Router, Routes, Route, Navigate } from "react-router-dom";
import { AuthProvider } from "./context/authContext.jsx";
import { ChatProvider } from "./context/ChatProvider.jsx";
import { Suspense, lazy } from "react";
import PrivateRoute from "./components/PrivateRoute";
import Navbar from "./components/Navbar";
import Welcome from "./pages/Welcome";
import Login from "./pages/Login";
import Register from "./pages/Register";
import LoadingSpinner from "./components/LoadSpinner";
import "./App.css";
import {NotificationProvider} from "./context/notificationContext.jsx";

// Lazy load non-critical route components
const Profile = lazy(() => import("./pages/Profile"));
const EditProfile = lazy(() => import("./pages/EditProfile"));
const MatchFinder = lazy(() => import("./pages/MatchFinder"));
const PendingMatches = lazy(() => import("./pages/PendingPage"))
const ChatPage = lazy(() => import("./pages/ChatPage"));
const YourConnections = lazy(() => import("./pages/ConnectionsPage"))

const ProtectedRoutes = () => {
    return (
        <Routes>
            <Route element={<PrivateRoute />}>
                <Route
                    path="/profile"
                    element={
                        <Suspense fallback={<LoadingSpinner />}>
                            <Profile />
                        </Suspense>
                    }
                />
                <Route
                    path="/edit_profile"
                    element={
                        <Suspense fallback={<LoadingSpinner />}>
                            <EditProfile />
                        </Suspense>
                    }
                />
                <Route
                    path="/match_finder"
                    element={
                        <Suspense fallback={<LoadingSpinner />}>
                            <MatchFinder />
                        </Suspense>
                    }
                />
                <Route
                    path="/pending_matches"
                    element={
                        <Suspense fallback={<LoadingSpinner />}>
                            <PendingMatches />
                        </Suspense>
                    }
                />
                <Route
                    path="/your_connections"
                    element={
                        <Suspense fallback={<LoadingSpinner />}>
                            <YourConnections />
                        </Suspense>
                    }
                />
                <Route
                    path="/chats"
                    element={
                        <Suspense fallback={<LoadingSpinner />}>
                            <ChatPage />
                        </Suspense>
                    }
                />
                {/* Route for individual chats - now passing chatId as a parameter */}
                <Route
                    path="/chats/:chatId"
                    element={
                        <Suspense fallback={<LoadingSpinner />}>
                            <ChatPage />
                        </Suspense>
                    }
                />
            </Route>
            <Route path="*" element={<Navigate to="/" />} />
        </Routes>
    );
};

function App() {
    return (
        <Router>
            <AuthProvider>
                <NotificationProvider>
                    <ChatProvider>
                        <div className="app-container">
                            <Navbar/>
                            <main className="content">
                                <Routes>
                                    <Route path="/" element={<Welcome/>}/>
                                    <Route path="/login" element={<Login/>}/>
                                    <Route path="/register" element={<Register/>}/>
                                    <Route path="/*" element={<ProtectedRoutes/>}/>
                                </Routes>
                            </main>
                        </div>
                    </ChatProvider>
                </NotificationProvider>
            </AuthProvider>
        </Router>
    );
}

export default App;