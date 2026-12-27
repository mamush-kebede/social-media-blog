import { useState, useEffect } from "react";
import "./App.css";

const API_URL = "http://localhost:8080";

function App() {
  const [user, setUser] = useState(() => {
    try {
      const saved = localStorage.getItem("pulseblog_user");
      return saved ? JSON.parse(saved) : null;
    } catch {
      return null;
    }
  });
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
 const [feedTab, setFeedTab] = useState("global"); // "global" | "following" | "mine" | "profile"
  const [selectedProfile, setSelectedProfile] = useState(null);
  const [userMenuOpen, setUserMenuOpen] = useState(false);
  const [openPostMenuId, setOpenPostMenuId] = useState(null);
    // Search & Trending Hashtags state
  const [searchQuery, setSearchQuery] = useState("");
  const [trendingTags, setTrendingTags] = useState([]);

  // Likes & Comments state
  const [likedIds, setLikedIds] = useState([]);
  const [bookmarkedIds, setBookmarkedIds] = useState([]);
  const [openComments, setOpenComments] = useState({});
  const [commentsByMsg, setCommentsByMsg] = useState({});
  const [commentInputs, setCommentInputs] = useState({});

  const [mousePos, setMousePos] = useState({ x: 50, y: 30 });

  const authHeaders = () => ({
    "Content-Type": "application/json",
    ...(user?.token ? { Authorization: `Bearer ${user.token}` } : {}),
  });

  const handleLogout = (bannerMsg = "") => {
    setUserMenuOpen(false);
    localStorage.removeItem("pulseblog_user");
    setUser(null);
    setMessages([]);
    setLikedIds([]);
    setOpenComments({});
    setCommentsByMsg({});
    setFeedTab("global");
    setSelectedProfile(null);
    setAuthMode("login");
    if (bannerMsg) setAuthSuccess(bannerMsg);
  };

  const handleMouseMove = (e) => {
    const x = (e.clientX / window.innerWidth) * 100;
    const y = (e.clientY / window.innerHeight) * 100;
    setMousePos({ x, y });
  };

  const fetchMessages = async () => {
    if (!user) return;
    try {
      let endpoint = `${API_URL}/messages`;
      if (feedTab === "following") {
        endpoint = `${API_URL}/messages/following?accountId=${user.account_id}`;
      } else if (feedTab === "mine") {
        } else if (feedTab === "saved") {
  endpoint = `${API_URL}/accounts/${user.account_id}/bookmarks`;
        endpoint = `${API_URL}/accounts/${user.account_id}/messages`;
      } else if (feedTab === "profile" && selectedProfile) {
        endpoint = `${API_URL}/accounts/${selectedProfile.account_id}/messages`;
      }

      const res = await fetch(endpoint);
      if (res.ok) {
        const data = await res.json();
        setMessages(data);
      }
    } catch (err) {
      console.error("Failed to fetch messages:", err);
    }
  };

  const openUserProfile = async (accountId) => {
    if (!user || !accountId) return;
    try {
      const res = await fetch(
        `${API_URL}/accounts/${accountId}/profile?viewerId=${user.account_id}`
      );
      if (res.ok) {
        const profileData = await res.json();
        setSelectedProfile(profileData);
        setFeedTab("profile");
      }
    } catch (err) {
      console.error("Failed to load profile:", err);
    }
  };

  const handleToggleFollow = async (targetAccountId) => {
    try {
      const res = await fetch(`${API_URL}/accounts/${targetAccountId}/follow`, {
        method: "POST",
        headers: authHeaders(),
      });
      if (res.status === 401) {
        handleLogout("Session expired. Please sign in again.");
        return;
      }
      if (res.ok) {
        const data = await res.json();
        setSelectedProfile((prev) =>
          prev && prev.account_id === targetAccountId
            ? {
                ...prev,
                isFollowing: data.following,
                followerCount: data.followerCount,
              }
            : prev
        );
      }
    } catch (err) {
      console.error("Failed to toggle follow:", err);
    }
  };

  const fetchUserLikes = async () => {
    if (!user) return;
    try {
      const res = await fetch(`${API_URL}/accounts/${user.account_id}/likes`);
      if (res.ok) {
        const data = await res.json();
        setLikedIds(data);
      }
    } catch (err) {
      console.error("Failed to fetch user likes:", err);
    }
  };
  const fetchUserBookmarks = async () => {
    if (!user) return;
    try {
      const res = await fetch(`${API_URL}/accounts/${user.account_id}/bookmarks/ids`);
      if (res.ok) {
        const data = await res.json();
        setBookmarkedIds(data);
      }
    } catch (err) {
      console.error("Failed to fetch user bookmarks:", err);
    }
  };

  const handleToggleBookmark = async (messageId) => {
    try {
      const res = await fetch(`${API_URL}/messages/${messageId}/bookmark`, {
        method: "POST",
        headers: authHeaders(),
      });

      if (res.status === 401) {
        handleLogout("Session expired. Please sign in again.");
        return;
      }

      if (res.ok) {
        const data = await res.json();
        setBookmarkedIds((prev) =>
          data.bookmarked
            ? [...new Set([...prev, messageId])]
            : prev.filter((id) => id !== messageId)
        );
        // If currently viewing the Saved tab and unsaving a post, remove it from view immediately
        if (!data.bookmarked && feedTab === "saved") {
          setMessages((prev) => prev.filter((m) => m.message_id !== messageId));
        }
      }
    } catch (err) {
      console.error("Failed to toggle bookmark:", err);
    }
  };
  const fetchTrending = async () => {
    try {
      const res = await fetch(`${API_URL}/messages/trending`);
      if (res.ok) {
        const data = await res.json();
        setTrendingTags(data);
      }
    } catch (err) {
      console.error("Failed to fetch trending tags:", err);
    }
  };

  const handleSearch = async (queryText) => {
    setSearchQuery(queryText);
    if (!queryText.trim()) {
      fetchMessages();
      return;
    }
    try {
      const res = await fetch(
        `${API_URL}/messages/search?q=${encodeURIComponent(queryText.trim())}`
      );
      if (res.ok) {
        const data = await res.json();
        setMessages(data);
      }
    } catch (err) {
      console.error("Failed to search messages:", err);
    }
  };

  const renderMessageWithHashtags = (text) => {
    const parts = text.split(/(#[a-zA-Z0-9_]+)/g);
    return parts.map((part, idx) =>
      part.startsWith("#") ? (
        <span
          key={idx}
          className="hashtag-link"
          onClick={() => handleSearch(part)}
        >
          {part}
        </span>
      ) : (
        part
      )
    );
  };

  useEffect(() => {
    if (user) {
      fetchMessages();
      fetchUserLikes();
      fetchUserBookmarks();
       fetchTrending();
    }
  }, [user, feedTab, selectedProfile?.account_id]);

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
      localStorage.setItem("pulseblog_user", JSON.stringify(data));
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
      headers: authHeaders(),
      body: JSON.stringify({
        message_text: newText,
        time_posted_epoch: Date.now(),
      }),
    });

    if (res.status === 401) {
      handleLogout("Session expired. Please sign in again.");
      return;
    }

    if (res.ok) {
      setNewText("");
      fetchMessages();
      fetchTrending();
    }
  };

  const handleUpdatePost = async (id) => {
    if (!editText.trim()) return;

    const res = await fetch(`${API_URL}/messages/${id}`, {
      method: "PATCH",
      headers: authHeaders(),
      body: JSON.stringify({ message_text: editText }),
    });

    if (res.status === 401) {
      handleLogout("Session expired. Please sign in again.");
      return;
    }

    if (res.ok) {
      setEditingId(null);
      setEditText("");
      fetchMessages();
      fetchTrending();
    }
  };

  const handleDeletePost = async (id) => {
    const res = await fetch(`${API_URL}/messages/${id}`, {
      method: "DELETE",
      headers: authHeaders(),
    });

    if (res.status === 401) {
      handleLogout("Session expired. Please sign in again.");
      return;
    }

    if (res.ok) {
      fetchMessages();
      fetchTrending();
    }
  };

  const handleToggleLike = async (messageId) => {
    try {
      const res = await fetch(`${API_URL}/messages/${messageId}/like`, {
        method: "POST",
        headers: authHeaders(),
      });

      if (res.status === 401) {
        handleLogout("Session expired. Please sign in again.");
        return;
      }

      if (res.ok) {
        const data = await res.json();
        setLikedIds((prev) =>
          data.liked
            ? [...new Set([...prev, messageId])]
            : prev.filter((id) => id !== messageId)
        );
        setMessages((prev) =>
          prev.map((m) =>
            m.message_id === messageId ? { ...m, likeCount: data.likeCount } : m
          )
        );
      }
    } catch (err) {
      console.error("Failed to toggle like:", err);
    }
  };

  const handleToggleComments = async (messageId) => {
    const willOpen = !openComments[messageId];
    setOpenComments((prev) => ({ ...prev, [messageId]: willOpen }));

    if (willOpen) {
      try {
        const res = await fetch(`${API_URL}/messages/${messageId}/comments`);
        if (res.ok) {
          const data = await res.json();
          setCommentsByMsg((prev) => ({ ...prev, [messageId]: data }));
        }
      } catch (err) {
        console.error("Failed to load comments:", err);
      }
    }
  };

  const handleAddComment = async (e, messageId) => {
    e.preventDefault();
    const text = (commentInputs[messageId] || "").trim();
    if (!text) return;

    try {
      const res = await fetch(`${API_URL}/messages/${messageId}/comments`, {
        method: "POST",
        headers: authHeaders(),
        body: JSON.stringify({
          comment_text: text,
          time_posted_epoch: Date.now(),
        }),
      });

      if (res.status === 401) {
        handleLogout("Session expired. Please sign in again.");
        return;
      }

      if (res.ok) {
        const createdComment = await res.json();
        setCommentsByMsg((prev) => ({
          ...prev,
          [messageId]: [...(prev[messageId] || []), createdComment],
        }));
        setCommentInputs((prev) => ({ ...prev, [messageId]: "" }));
        setMessages((prev) =>
          prev.map((m) =>
            m.message_id === messageId
              ? { ...m, commentCount: (m.commentCount || 0) + 1 }
              : m
          )
        );
      }
    } catch (err) {
      console.error("Failed to add comment:", err);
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
        headers: authHeaders(),
      });
      if (res.status === 401) {
        handleLogout("Session expired. Please sign in again.");
        return;
      }
      if (res.ok) {
        handleLogout("Your account has been permanently deleted.");
      }
    } catch {
      alert("Could not connect to server to delete account.");
    }
  };

  const formatTime = (epoch) => {
    if (!epoch) return "Just now";
    const ms = epoch < 1000000000000 ? epoch * 1000 : epoch;
    return new Date(ms).toLocaleString([], {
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
                className={`nav-pill ${feedTab === "global" ? "active" : ""}`}
                onClick={() => setFeedTab("global")}
              >
                Global Feed
              </button>
              <button
                type="button"
                className={`nav-pill ${feedTab === "following" ? "active" : ""}`}
                onClick={() => setFeedTab("following")}
              >
                Following
              </button>
              <button
                type="button"
                className={`nav-pill ${feedTab === "mine" ? "active" : ""}`}
                onClick={() => setFeedTab("mine")}
              >
                My Posts
              </button>
               <button
                type="button"
                className={`nav-pill ${feedTab === "saved" ? "active" : ""}`}
                onClick={() => setFeedTab("saved")}
              >
                Saved
              </button>
              <button
                type="button"
                className={`nav-pill ${
                  feedTab === "profile" &&
                  selectedProfile?.account_id === user.account_id
                    ? "active"
                    : ""
                }`}
                onClick={() => openUserProfile(user.account_id)}
              >
                My Profile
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
                className="hamburger-menu-btn"
                aria-label="Account menu"
                onClick={() => setUserMenuOpen((prev) => !prev)}
              >
                <span className="hamburger-lines" />
              </button>

              {userMenuOpen && (
                <div className="user-dropdown">
                  <button
                    type="button"
                    className="dropdown-item"
                    onClick={() => {
                      setUserMenuOpen(false);
                      openUserProfile(user.account_id);
                    }}
                  >
                    View My Profile
                  </button>
                  <button
                    type="button"
                    className="dropdown-item"
                    onClick={() => handleLogout()}
                  >
                    Sign Out
                  </button>
                  <div className="dropdown-divider" />
                  <button
                    type="button"
                    className="dropdown-item danger"
                    onClick={() => {
                      setUserMenuOpen(false);
                      handleDeleteAccount();
                    }}
                  >
                    Delete Account
                  </button>
                </div>
              )}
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
              {feedTab === "profile" && selectedProfile && (
              <section className="profile-card">
                <div className="profile-top">
                  
                    <span className="avatar-circle large">
                      {selectedProfile.username.charAt(0).toUpperCase()}
                    </span>
                    <div>
                      <h2 className="profile-username">
                        @{selectedProfile.username}
                      </h2>
                      <div className="profile-stats">
                        <span>
                          <strong>{selectedProfile.postCount}</strong> Posts
                        </span>
                        <span>
                          <strong>{selectedProfile.followerCount}</strong>{" "}
                          Followers
                        </span>
                        <span>
                          <strong>{selectedProfile.followingCount}</strong>{" "}
                          Following
                        </span>
                      </div>
                    </div>
                  </div>

                  {selectedProfile.account_id !== user.account_id && (
                    <button
                      type="button"
                      className={
                        selectedProfile.isFollowing
                          ? "secondary-btn"
                          : "primary-btn"
                      }
                      onClick={() =>
                        handleToggleFollow(selectedProfile.account_id)
                      }
                    >
                      {selectedProfile.isFollowing ? "Following ✓" : "+ Follow"}
                    </button>
                  )}

                
              </section>
            )}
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
            <section className="discover-bar">
              <div className="search-input-wrap">
                <span className="search-icon">🔍</span>
                <input
                  type="text"
                  placeholder="Search posts, @users, or #hashtags..."
                  value={searchQuery}
                  onChange={(e) => handleSearch(e.target.value)}
                />
                {searchQuery && (
                  <button
                    type="button"
                    className="clear-search-btn"
                    onClick={() => handleSearch("")}
                  >
                    ✕
                  </button>
                )}
              </div>

              {trendingTags.length > 0 && (
                <div className="trending-row">
                  <span className="trending-label">Trending:</span>
                  {trendingTags.map((item) => (
                    <button
                      key={item.tag}
                      type="button"
                      className={`trend-pill ${
                        searchQuery.toLowerCase() === item.tag ? "active" : ""
                      }`}
                      onClick={() =>
                        handleSearch(
                          searchQuery.toLowerCase() === item.tag ? "" : item.tag
                        )
                      }
                    >
                      {item.tag} <span className="trend-count">{item.count}</span>
                    </button>
                  ))}
                </div>
              )}
            </section>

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
                  const isLiked = likedIds.includes(msg.message_id);
                  const isBookmarked = bookmarkedIds.includes(msg.message_id);
                  const isCommentsOpen = !!openComments[msg.message_id];
                  const msgComments = commentsByMsg[msg.message_id] || [];

                  return (
                    <article key={msg.message_id} className="post-card">
                      <div className="post-header">
                        <div className="post-author">
                          <span className="avatar-circle small">
                            {displayHandle.charAt(0).toUpperCase()}
                          </span>
                          <div>
                           <button
type="button"
  className="handle-link-btn"
  onClick={() => openUserProfile(msg.posted_by)}
>
  @{displayHandle}
</button>
                            <span className="post-time">
                              {formatTime(msg.time_posted_epoch)}
                            </span>
                          </div>
                        </div>

                        {isOwner && editingId !== msg.message_id && (
                          <div className="post-actions">
                            <button
                              type="button"
                              className="post-dots-btn"
                              aria-label="Post options"
                              onClick={() =>
                                setOpenPostMenuId((prev) =>
                                  prev === msg.message_id ? null : msg.message_id
                                )
                              }
                            >
                              •••
                            </button>

                            {openPostMenuId === msg.message_id && (
                              <div className="post-dropdown">
                                <button
                                  type="button"
                                  className="dropdown-item"
                                  onClick={() => {
                                    setOpenPostMenuId(null);
                                    setEditingId(msg.message_id);
                                    setEditText(msg.message_text);
                                  }}
                                >
                                  Edit
                                </button>
                                <button
                                  type="button"
                                  className="dropdown-item danger"
                                  onClick={() => {
                                    setOpenPostMenuId(null);
                                    handleDeletePost(msg.message_id);
                                  }}
                                >
                                  Delete
                                </button>
                              </div>
                                                       )}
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
                       <p className="post-body">{renderMessageWithHashtags(msg.message_text)}</p>
                      )}

                      <div className="post-engagement">
                        <button
                          type="button"
                          className={`engage-btn ${isLiked ? "liked" : ""}`}
                          onClick={() => handleToggleLike(msg.message_id)}
                        >
                          <span>{isLiked ? "♥" : "♡"}</span>
                          <span>{msg.likeCount || 0}</span>
                        </button>

                        <button
                          type="button"
                          className={`engage-btn ${isCommentsOpen ? "active" : ""}`}
                          onClick={() => handleToggleComments(msg.message_id)}
                        >
                          <span>💬</span>
                          <span>{msg.commentCount || 0}</span>
                        </button>
                        <button
                          type="button"
                          className={`engage-btn ${isBookmarked ? "bookmarked" : ""}`}
                          onClick={() => handleToggleBookmark(msg.message_id)}
                        >
                          <span>🔖</span>
                          <span>{isBookmarked ? "Saved" : "Save"}</span>
                        </button>
                      </div>

                      {isCommentsOpen && (
                        <div className="comments-drawer">
                          <form
                            className="comment-form"
                            onSubmit={(e) => handleAddComment(e, msg.message_id)}
                          >
                            <input
                              type="text"
                              maxLength={255}
                              placeholder="Write a reply..."
                              value={commentInputs[msg.message_id] || ""}
                              onChange={(e) =>
                                setCommentInputs((prev) => ({
                                  ...prev,
                                  [msg.message_id]: e.target.value,
                                }))
                              }
                            />
                            <button type="submit" className="primary-btn small">
                              Reply
                            </button>
                          </form>

                          {msgComments.length === 0 ? (
                            <p className="no-comments">No replies yet.</p>
                          ) : (
                            <div className="comment-list">
                              {msgComments.map((c) => (
                                <div key={c.comment_id} className="comment-item">
                                  <div className="comment-meta">
                                    <span className="comment-author">
                                      @{c.username}
                                    </span>
                                    <span className="comment-time">
                                      {formatTime(c.time_posted_epoch)}
                                    </span>
                                  </div>
                                  <p className="comment-text">{c.comment_text}</p>
                                </div>
                              ))}
                            </div>
                          )}
                        </div>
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