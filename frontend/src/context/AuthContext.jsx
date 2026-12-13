import { createContext, useContext, useEffect, useState } from "react";
import { api } from "../api/api";

const AuthContext = createContext();

export function AuthProvider({ children }) {
  const [currentUser, setCurrentUser] = useState(null);
  const [userRole, setUserRole] = useState(null);
  const [loading, setLoading] = useState(true);

  // Initialize user from token on reload
  useEffect(() => {
    async function loadUser() {
      const token = localStorage.getItem("pawsfind_token");
      const savedUserStr = localStorage.getItem("pawsfind_user");
      if (token && savedUserStr) {
        try {
          const parsed = JSON.parse(savedUserStr);
          const formatted = formatUser(parsed);
          setCurrentUser(formatted);
          setUserRole(formatted.role);

          // Refresh profile from backend
          const fresh = await api.auth.getProfile();
          if (fresh && fresh.id) {
            const updated = formatUser(fresh);
            setCurrentUser(updated);
            setUserRole(updated.role);
            localStorage.setItem("pawsfind_user", JSON.stringify(updated));
          }
        } catch (err) {
          console.warn("Failed to load user profile:", err);
          logout();
        }
      }
      setLoading(false);
    }
    loadUser();
  }, []);

  function formatUser(user) {
    if (!user) return null;
    return {
      ...user,
      uid: String(user.id || user.uid),
      id: user.id || user.uid,
      displayName: user.name || user.displayName || user.email,
    };
  }

  async function register(email, password, role, extraData = {}) {
    const payload = {
      email,
      password,
      role,
      ...extraData,
    };

    const res = await api.auth.register(payload);
    const user = formatUser(res.user);
    if (res.token) {
      localStorage.setItem("pawsfind_token", res.token);
      localStorage.setItem("pawsfind_user", JSON.stringify(user));
    }
    setCurrentUser(user);
    setUserRole(user.role);
    return res;
  }

  async function login(email, password) {
    const res = await api.auth.login(email, password);
    const user = formatUser(res.user);
    if (res.token) {
      localStorage.setItem("pawsfind_token", res.token);
      localStorage.setItem("pawsfind_user", JSON.stringify(user));
    }
    setCurrentUser(user);
    setUserRole(user.role);
    return res;
  }

  async function loginWithGoogle(role, extraData = {}) {
    // In Spring Boot environment, can use guest/demo oauth or mock Google sign-in
    // If backend provides /auth/google endpoint or fallback demo account:
    const demoEmail = role === "shelter" ? "shelter_demo@pawsfind.com" : "adopter_demo@pawsfind.com";
    try {
      return await login(demoEmail, "demo123");
    } catch {
      return await register(demoEmail, "demo123", role || "adopter", {
        name: extraData.name || (role === "shelter" ? "Demo Shelter" : "Demo Adopter"),
        ...extraData,
      });
    }
  }

  function logout() {
    localStorage.removeItem("pawsfind_token");
    localStorage.removeItem("pawsfind_user");
    setCurrentUser(null);
    setUserRole(null);
  }

  return (
    <AuthContext.Provider
      value={{
        currentUser,
        userRole,
        register,
        login,
        loginWithGoogle,
        logout,
        setCurrentUser,
      }}
    >
      {!loading && children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  return useContext(AuthContext);
}
