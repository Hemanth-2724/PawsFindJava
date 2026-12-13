export function normalizeVaccinations(list) {
  if (!Array.isArray(list)) return [];
  return list.map((v) => ({
    vaccinType: v.vaccinType || v.vaccineName || "",
    date: v.date ? String(v.date).slice(0, 10) : "",
  }));
}

export function sanitizeVaccinations(list) {
  if (!Array.isArray(list)) return [];
  return list
    .filter((v) => v.vaccinType && v.vaccinType.trim() !== "")
    .map((v) => ({
      vaccinType: v.vaccinType.trim(),
      date: v.date ? v.date : null,
    }));
}

export default function VaccinationFormSection({ vaccinations, onChange }) {
  function handleAdd() {
    onChange([...vaccinations, { vaccinType: "", date: "" }]);
  }

  function handleChange(index, field, value) {
    const updated = vaccinations.map((item, i) =>
      i === index ? { ...item, [field]: value } : item
    );
    onChange(updated);
  }

  function handleRemove(index) {
    onChange(vaccinations.filter((_, i) => i !== index));
  }

  return (
    <div className="form-group" style={{ marginBottom: "22px" }}>
      <div
        style={{
          display: "flex",
          justifyContent: "space-between",
          alignItems: "center",
          marginBottom: "8px",
        }}
      >
        <label style={{ margin: 0 }}>💉 Vaccinations (optional)</label>
        <button
          type="button"
          className="btn-outline"
          onClick={handleAdd}
          style={{ padding: "5px 12px", fontSize: "0.8rem" }}
        >
          + Add Vaccine
        </button>
      </div>

      {vaccinations.length === 0 ? (
        <div
          style={{
            padding: "12px 14px",
            borderRadius: "8px",
            border: "1px dashed var(--border)",
            color: "var(--text-3)",
            fontSize: "0.84rem",
          }}
        >
          No vaccinations added yet. Click &ldquo;+ Add Vaccine&rdquo; to add records.
        </div>
      ) : (
        <div style={{ display: "grid", gap: "10px" }}>
          {vaccinations.map((v, index) => (
            <div
              key={index}
              style={{
                display: "grid",
                gridTemplateColumns: "1fr 160px auto",
                gap: "8px",
                alignItems: "center",
              }}
            >
              <input
                type="text"
                placeholder="Vaccine name (e.g. Rabies, DHPP)"
                value={v.vaccinType}
                onChange={(e) => handleChange(index, "vaccinType", e.target.value)}
                required
              />
              <input
                type="date"
                value={v.date || ""}
                onChange={(e) => handleChange(index, "date", e.target.value)}
                title="Vaccination date"
              />
              <button
                type="button"
                className="btn-danger"
                onClick={() => handleRemove(index)}
                title="Remove vaccination"
                style={{ padding: "8px 12px", fontSize: "0.85rem" }}
              >
                ✕
              </button>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
