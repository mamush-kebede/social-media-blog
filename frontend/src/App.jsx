import { useState, useEffect } from "react";
import "./App.css";

const API_URL = "http://localhost:8080";

function App() {
  const [user, setUser] = useState(null);
  const [authMode, setAuthMode] = useState("login"); // "login" | "register" | "forgot" | "reset"
  const [username, setUsername] = useState("");
  const [password, setPassword] = useState("");
  const [resetToken, setResetToken] = useState("");
  const [newPassword, setNewPassword] = useState("");
  const [authError, setAuthError] = useState("");
  const [authSuccess, setAuthSuccess] = useState("");

  const [messages, setMessages] = useState([]);
  const [newText, setNewText] = useState("");
  const [editingId, setEditingId] = useState(null);
  const [editText, setEditText] = useState("");
  const [filterMine, setFilterMine] = useState(false);

  const [mousePos, setMousePos] = useState({ x: 50, y: 30 });

  const handleMouseMove = (e) => {
    const x = (e.clientX / window.innerWidth) * 100;
    const y = (e.clientY / window.innerHeight) * 100;
    setMousePos({ x, y });
  };

  const fetchMessages = async () => {
    try {
      const endpoint =
        filterMine && user
          ? `${API_URL}/accounts/${user.account_id}/messages`
          : `${API_URL}/messages`;
      const res = await fetch(endpoint);
      if (res.ok) {
        const data = await res.json();
        setMessages(data);
      }
    } catch (err) {
      console.error("Failed to fetch messages:", err);
    }
  };

  useEffect(() => {
    if (user) {
      fetchMessages();
    }
  }, [user, filterMine]);

  const handleAuth = async (e) => {
    e.preventDefault();
    setAuthError("");
    setAuthSuccess("");
    const endpoint = authMode === "register" ? "/register" : "/login";

    try {
      const res = await fetch(`${API_URL}${endpoint}`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ username, password }),
      });

      if (!res.ok) {
        setAuthError(
          authMode === "register"
            ? "Registration failed (username taken or password under 4 chars)."
            : "Invalid username or password."
        );
        return;
      }

      const data = await res.json();
      setUser(data);
      setUsername("");
      setPassword("");
    } catch {
      setAuthError("Could not connect to server.");
    }
  };

  const handleForgotPassword = async (e) => {
    e.preventDefault();
    setAuthError("");
    setAuthSuccess("");

    try {
      const res = await fetch(`${API_URL}/forgot-password`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ username }),
      });
      const data = await res.json();

      if (!res.ok) {
        setAuthError(data.message || "Could not generate reset token.");
        return;
      }

      setResetToken(data.resetToken || "");
      setAuthSuccess(data.message);
      setAuthMode("reset");
    } catch {
      setAuthError("Could not connect to server.");
    }
  };

  const handleResetPassword = async (e) => {
    e.preventDefault();
    setAuthError("");
    setAuthSuccess("");

    try {
      const res = await fetch(`${API_URL}/reset-password`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ token: resetToken, newPassword }),
      });
      const data = await res.json();

      if (!res.ok) {
        setAuthError(data.message || "Password reset failed.");
        return;
      }

      setAuthSuccess(data.message);
      setResetToken("");
      setNewPassword("");
      setPassword("");
      setAuthMode("login");
    } catch {
      setAuthError("Could not connect to server.");
    }
  };

  const handleCreatePost = async (e) => {
    e.preventDefault();
    if (!newText.trim()) return;

    const res = await fetch(`${API_URL}/messages`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({
        posted_by: user.account_id,
        message_text: newText,
        time_posted_epoch: Date.now(),
      }),
    });

    if (res.ok) {
      setNewText("");
      fetchMessages();
    }
  };

  const handleUpdatePost = async (id) => {
    if (!editText.trim()) return;

    const res = await fetch(`${API_URL}/messages/${id}`, {
      method: "PATCH",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ message_text: editText }),
    });

    if (res.ok) {
      setEditingId(null);
      setEditText("");
      fetchMessages();
    }
  };

  const handleDeletePost = async (id) => {
    const res = await fetch(`${API_URL}/messages/${id}`, {
      method: "DELETE",
    });

    if (res.ok) {
      fetchMessages();
    }
  };
    const handleDeleteAccount = async () => {
    const confirmed = window.confirm(
      `Are you sure you want to permanently delete @${user.username} and all of your posts? This cannot be undone.`
    );
    if (!confirmed) return;

    try {
      const res = await fetch(`${API_URL}/accounts/${user.account_id}`, {
        method: "DELETE",
      });
      if (res.ok) {
        setUser(null);
        setMessages([]);
        setFilterMine(false);
        setAuthMode("login");
        setAuthSuccess("Your account has been permanently deleted.");
      }
    } catch {
      alert("Could not connect to server to delete account.");
    }
  };

  const formatTime = (epoch) => {
    if (!epoch) return "Just now";
    return new Date(epoch).toLocaleString([], {
      month: "short",
      day: "numeric",
      hour: "2-digit",
      minute: "2-digit",
    });
  };

  return (
    <div
      className="app-shell"
      onMouseMove={handleMouseMove}
      style={{
        "--mouse-x": `${mousePos.x}%`,
        "--mouse-y": `${mousePos.y}%`,
      }}
    >
      <div className="interactive-bg">
        <div className="cursor-spotlight" />
        <div className="orb orb-1" />
        <div className="orb orb-2" />
        <div className="grid-overlay" />
      </div>

      <header className="top-header">
        <div className="header-inner">
          <div className="brand">
            <span className="brand-logo">✦</span>
            <div>
              <h1 className="brand-title">PulseBlog</h1>
              <span className="brand-tag">Micro-Social Feed</span>
            </div>
          </div>

          {user && (
            <nav className="header-nav">
              <button
                type="button"
                className={`nav-pill ${!filterMine ? "active" : ""}`}
                onClick={() => setFilterMine(false)}
              >
                Global Feed
              </button>
              <button
                type="button"
                className={`nav-pill ${filterMine ? "active" : ""}`}
                onClick={() => setFilterMine(true)}
              >
                My Posts
              </button>
            </nav>
          )}

          {user && (
            <div className="header-user">
              <div className="user-chip">
                <span className="avatar-circle">
                  {user.username.charAt(0).toUpperCase()}
                </span>
                <span className="user-handle">@{user.username}</span>
              </div>
              <button
                type="button"
                className="logout-btn"
                onClick={() => {
                  setUser(null);
                  setFilterMine(false);
                }}
              >
                Sign Out
              </button>
              <button
                type="button"
                className="delete-account-btn"
                onClick={handleDeleteAccount}
              >
                Delete Account
              </button>
            </div>
          )}
        </div>
      </header>

      <main className="main-container">
        {!user ? (
          <section className="auth-card">
            <div className="auth-header">
              <h2>
                {authMode === "register" && "Create your handle"}
                {authMode === "login" && "Welcome back"}
                {authMode === "forgot" && "Recover your account"}
                {authMode === "reset" && "Set a new password"}
              </h2>
              <p>
                {authMode === "register" &&
                  "Join the conversation and share quick updates."}
                {authMode === "login" &&
                  "Sign in with your username and password to view your feed."}
                {authMode === "forgot" &&
                  "Enter your username to generate a 15-minute reset token."}
                {authMode === "reset" &&
                  "Paste your reset token and choose a new password."}
              </p>
            </div>

            {authSuccess && <p className="success-banner">{authSuccess}</p>}
            {authError && <p className="error-banner">{authError}</p>}

            {(authMode === "login" || authMode === "register") && (
              <form onSubmit={handleAuth} className="auth-form">
                <label>
                  Username
                  <input
                    type="text"
                    placeholder="e.g. alex_dev"
                    value={username}
                    onChange={(e) => setUsername(e.target.value)}
                    required
                  />
                </label>

                <label>
                  Password
                  <input
                    type="password"
                    placeholder="••••••••"
                    value={password}
                    onChange={(e) => setPassword(e.target.value)}
                    required
                  />
                </label>

                {authMode === "login" && (
                  <button
                    type="button"
                    className="forgot-link-btn"
                    onClick={() => {
                      setAuthError("");
                      setAuthSuccess("");
                      setAuthMode("forgot");
                    }}
                  >
                    Forgot password?
                  </button>
                )}

                <button type="submit" className="primary-btn">
                  {authMode === "register" ? "Create Account" : "Sign In"}
                </button>
              </form>
            )}

            {authMode === "forgot" && (
              <form onSubmit={handleForgotPassword} className="auth-form">
                <label>
                  Username
                  <input
                    type="text"
                    placeholder="Enter your username"
                    value={username}
                    onChange={(e) => setUsername(e.target.value)}
                     required
                  />
                </label>
                <button type="submit" className="primary-btn">
                  Generate Reset Token
                </button>
              </form>
            )}

            {authMode === "reset" && (
              <form onSubmit={handleResetPassword} className="auth-form">
                <label>
                  Reset Token (valid 15 mins)
                  <input
                    type="text"
                    placeholder="Paste your UUID token"
                    value={resetToken}
                    onChange={(e) => setResetToken(e.target.value)}
                    required
                  />
                </label>
                <label>
                  New Password
                  <input
                    type="password"
                    placeholder="••••••••"
                    value={newPassword}
                    onChange={(e) => setNewPassword(e.target.value)}
                    required
                  />
                </label>
                <button type="submit" className="primary-btn">
                  Update Password
                </button>
              </form>
            )}

            <button
              type="button"
              className="toggle-auth-btn"
              onClick={() => {
                setAuthError("");
                setAuthSuccess("");
                setAuthMode(authMode === "login" ? "register" : "login");
              }}
            >
              {authMode === "login"
                ? "New here? Create an account"
                : "Back to Sign In"}
            </button>
          </section>
        ) : (
          <div className="feed-layout">
            <form onSubmit={handleCreatePost} className="composer-card">
              <div className="composer-top">
                <span className="avatar-circle">
                  {user.username.charAt(0).toUpperCase()}
                </span>
                <textarea
                  rows="3"
                  maxLength={255}
                  placeholder={`What's on your mind, @${user.username}?`}
                  value={newText}
                  onChange={(e) => setNewText(e.target.value)}
                />
              </div>
              <div className="composer-footer">
                <span className="char-count">{newText.length}/255</span>
                <button type="submit" className="primary-btn">
                  Publish Post
                </button>
              </div>
            </form>

            <section className="feed-list">
              {messages.length === 0 ? (
                <div className="empty-state">
                  No posts yet. Be the first to share something!
                </div>
              ) : (
                messages.map((msg) => {
                  const displayHandle =
                    msg.username ||
                    (msg.posted_by === user.account_id
                      ? user.username
                      : `user_${msg.posted_by}`);
                  const isOwner = msg.posted_by === user.account_id;

                  return (
                    <article key={msg.message_id} className="post-card">
                      <div className="post-header">
                        <div className="post-author">
                          <span className="avatar-circle small">
                            {displayHandle.charAt(0).toUpperCase()}
                          </span>
                          <div>
                            <span className="post-handle">@{displayHandle}</span>
                            <span className="post-time">
                              {formatTime(msg.time_posted_epoch)}
                            </span>
                          </div>
                        </div>

                        {isOwner && editingId !== msg.message_id && (
                          <div className="post-actions">
                            <button
                              type="button"
                              className="icon-btn"
                              onClick={() => {
                                setEditingId(msg.message_id);
                                setEditText(msg.message_text);
                              }}
                            >
                              Edit
                            </button>
                            <button
                              type="button"
                              className="icon-btn danger"
                              onClick={() => handleDeletePost(msg.message_id)}
                            >
                              Delete
                            </button>
                          </div>
                        )}
                      </div>

                      {editingId === msg.message_id ? (
                        <div className="edit-box">
                          <textarea
                            rows="2"
                            maxLength={255}
                            value={editText}
                            onChange={(e) => setEditText(e.target.value)}
                          />
                          <div className="edit-actions">
                            <button
                              type="button"
                              className="primary-btn small"
                              onClick={() => handleUpdatePost(msg.message_id)}
                            >
                              Save
                            </button>
                            <button
                              type="button"
                              className="secondary-btn small"
                              onClick={() => setEditingId(null)}
                            >
                              Cancel
                            </button>
                          </div>
                        </div>
                      ) : (
                        <p className="post-body">{msg.message_text}</p>
                      )}
                    </article>
                  );
                })
              )}
            </section>
          </div>
        )}
      </main>
    </div>
  );
}

export default App;