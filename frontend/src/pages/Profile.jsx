import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { useAuth } from "../context/AuthContext";
import { api } from "../api/api";
import "../styles/dashboard.css";

const SHELTER_FIELDS = [
  { key: "name", label: "Shelter Name", editable: true },
  { key: "ownerName", label: "Owner Name", editable: true },
  { key: "phone", label: "Phone", editable: true },
  { key: "email", label: "Email", editable: false },
  { key: "address", label: "Address", editable: true },
  { key: "city", label: "City", editable: true },
  { key: "state", label: "State", editable: true },
  { key: "cityPIN", label: "PIN Code", editable: true },
];

const ADOPTER_FIELDS = [
  { key: "name", label: "Full Name", editable: true },
  { key: "phone", label: "Phone", editable: true },
  { key: "email", label: "Email", editable: false },
  { key: "address", label: "Address", editable: true },
  { key: "city", label: "City", editable: true },
  { key: "state", label: "State", editable: true },
  { key: "cityPIN", label: "PIN Code", editable: true },
];

export default function Profile() {
  const { currentUser, userRole, setCurrentUser } = useAuth();
  const [profile, setProfile] = useState({});
  const [loading, setLoading] = useState(true);
  const [editing, setEditing] = useState(false);
  const [saving, setSaving] = useState(false);
  const [statusMsg, setStatusMsg] = useState(null);

  const isShelter = userRole === "shelter";
  const fields = isShelter ? SHELTER_FIELDS : ADOPTER_FIELDS;
  const dashboardPath = isShelter ? "/shelter-dashboard" : "/adopter-dashboard";

  useEffect(() => {
    let cancelled = false;
    async function loadProfile() {
      if (!currentUser) return;
      try {
        const data = await api.auth.getProfile();
        if (!cancelled && data) setProfile(data);
      } catch (err) {
        if (!cancelled) setStatusMsg({ type: "error", text: "Failed to load profile: " + err.message });
      } finally {
        if (!cancelled) setLoading(false);
      }
    }
    loadProfile();
    return () => {
      cancelled = true;
    };
  }, [currentUser]);

  async function handleSave(e) {
    e.preventDefault();
    setSaving(true);
    setStatusMsg(null);
    try {
      const payload = isShelter ? { ...profile, shelterName: profile.name } : profile;
      const updated = await api.auth.updateProfile(payload);
      setProfile(updated);
      if (setCurrentUser) {
        setCurrentUser((prev) => {
          const next = { ...prev, ...updated, displayName: updated.name };
          localStorage.setItem("pawsfind_user", JSON.stringify(next));
          return next;
        });
      }
      setEditing(false);
      setStatusMsg({ type: "success", text: "Profile updated successfully." });
    } catch (err) {
      setStatusMsg({ type: "error", text: "Error saving profile: " + err.message });
    } finally {
      setSaving(false);
    }
  }

  return (
    <div className="dashboard">
      <div className="container">
        <div className="dashboard-header">
          <div className="dashboard-header-left">
            <div className="dashboard-eyebrow">{isShelter ? "Shelter Account" : "Adopter Account"}</div>
            <h1 className="dashboard-title">Profile</h1>
            <p className="dashboard-subtitle">{profile.name || profile.shelterName || currentUser?.email}</p>
          </div>
          <div className="dashboard-actions">
            <Link to={dashboardPath}>
              <button className="btn-outline">← Back to Dashboard</button>
            </Link>
          </div>
        </div>

        {statusMsg && (
          <div
            style={{
              marginBottom: "18px",
              padding: "12px 16px",
              borderRadius: "var(--r-sm)",
              border: `1px solid ${statusMsg.type === "error" ? "rgba(240,112,112,0.35)" : "rgba(45,212,192,0.35)"}`,
              background: statusMsg.type === "error" ? "rgba(240,112,112,0.1)" : "rgba(45,212,192,0.1)",
              color: statusMsg.type === "error" ? "var(--danger)" : "var(--teal)",
              fontSize: "0.9rem",
            }}
          >
            {statusMsg.text}
          </div>
        )}

        <div className="profile-section">
          <div className="profile-header">
            <h2 className="profile-title">{isShelter ? "Shelter Profile" : "My Profile"}</h2>
            {!loading && (
              <button
                className="btn-outline"
                onClick={() => {
                  setEditing(!editing);
                  setStatusMsg(null);
                }}
              >
                {editing ? "Cancel" : "Edit Profile"}
              </button>
            )}
          </div>

          {loading ? (
            <div className="table-empty">Loading profile...</div>
          ) : editing ? (
            <form onSubmit={handleSave}>
              <div className="profile-grid">
                {fields
                  .filter((f) => f.editable)
                  .map(({ key, label }) => (
                    <div className="form-group" key={key}>
                      <label>{label}</label>
                      <input
                        value={profile[key] || ""}
                        onChange={(e) => setProfile({ ...profile, [key]: e.target.value })}
                      />
                    </div>
                  ))}
              </div>
              <button className="btn-primary" type="submit" disabled={saving} style={{ marginTop: "20px" }}>
                {saving ? "Saving..." : "Save Changes"}
              </button>
            </form>
          ) : (
            <div className="profile-grid">
              {fields.map(({ key, label }) => (
                <div className="profile-field" key={key}>
                  <div className="field-label">{label}</div>
                  <div className="field-value">{profile[key] || "—"}</div>
                </div>
              ))}
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
