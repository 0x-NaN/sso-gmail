"use client";

import { useEffect, useState } from "react";
import { useRouter } from "next/navigation";

const API_URL = process.env.NEXT_PUBLIC_API_URL || "http://localhost:8080";

const ROLE_TABS = [
  { key: "PM", label: "PM", path: "/api/roles/pm" },
  { key: "ARCHITECT", label: "Architect", path: "/api/roles/architect" },
  { key: "DEV", label: "Dev", path: "/api/roles/dev" },
  { key: "TESTER", label: "Tester", path: "/api/roles/tester" },
  {
    key: "RELEASE_MANAGER",
    label: "Release Manager",
    path: "/api/roles/release-manager",
  },
];

export default function DashboardPage() {
  const router = useRouter();
  const [user, setUser] = useState(null);
  const [activeTab, setActiveTab] = useState(ROLE_TABS[0]);
  const [result, setResult] = useState(null);
  const [checking, setChecking] = useState(false);

  const checkEndpoint = async (tab, token) => {
    setActiveTab(tab);
    setChecking(true);
    setResult(null);

    try {
      const res = await fetch(`${API_URL}${tab.path}`, {
        headers: { Authorization: `Bearer ${token}` },
      });

      let body = null;
      try {
        body = await res.json();
      } catch {
        body = { message: res.statusText || "Access denied" };
      }

      setResult({
        status: res.status,
        ok: res.ok,
        path: tab.path,
        body,
      });
    } catch {
      setResult({
        status: 0,
        ok: false,
        path: tab.path,
        body: { error: "Backend unreachable" },
      });
    } finally {
      setChecking(false);
    }
  };

  useEffect(() => {
    const token = localStorage.getItem("sso_token");
    const savedUser = localStorage.getItem("sso_user");

    if (!token || !savedUser) {
      router.replace("/login");
      return;
    }

    const parsed = JSON.parse(savedUser);
    setUser(parsed);

    const ownTab = ROLE_TABS.find((t) => t.key === parsed.role) || ROLE_TABS[0];
    checkEndpoint(ownTab, token);
  }, [router]);

  const handleLogout = () => {
    localStorage.removeItem("sso_token");
    localStorage.removeItem("sso_user");
    router.push("/login");
  };

  if (!user) return null;

  return (
    <div style={{ minHeight: "100vh", display: "flex", flexDirection: "column" }}>
      {/* Top Navbar */}
      <header
        style={{
          height: "52px",
          backgroundColor: "#ffffff",
          borderBottom: "1px solid #d0d7de",
          padding: "0 20px",
          display: "flex",
          alignItems: "center",
          justifyContent: "space-between",
        }}
      >
        <span style={{ fontWeight: 600, fontSize: "15px" }}>sso-gmail</span>

        <div style={{ display: "flex", alignItems: "center", gap: "14px" }}>
          <span style={{ color: "#57606a", fontSize: "13px" }}>
            {user.email}
          </span>
          <button
            onClick={handleLogout}
            style={{
              padding: "5px 12px",
              backgroundColor: "#ffffff",
              border: "1px solid #d0d7de",
              borderRadius: "4px",
              cursor: "pointer",
              fontSize: "13px",
            }}
          >
            Sign out
          </button>
        </div>
      </header>

      {/* Body: Sidebar + Main */}
      <div style={{ display: "flex", flex: 1 }}>
        {/* Left Sidebar */}
        <aside
          style={{
            width: "210px",
            backgroundColor: "#ffffff",
            borderRight: "1px solid #d0d7de",
            padding: "16px 0",
          }}
        >
          <div
            style={{
              padding: "0 16px 8px",
              fontSize: "11px",
              fontWeight: 600,
              color: "#57606a",
              textTransform: "uppercase",
              letterSpacing: "0.04em",
            }}
          >
            Role Endpoints
          </div>

          {ROLE_TABS.map((tab) => {
            const isActive = activeTab.key === tab.key;
            return (
              <button
                key={tab.key}
                onClick={() =>
                  checkEndpoint(tab, localStorage.getItem("sso_token"))
                }
                style={{
                  width: "100%",
                  textAlign: "left",
                  padding: "8px 16px",
                  border: "none",
                  borderLeft: isActive
                    ? "3px solid #0969da"
                    : "3px solid transparent",
                  backgroundColor: isActive ? "#f4f5f7" : "transparent",
                  fontWeight: isActive ? 600 : 400,
                  color: "#1f2328",
                  cursor: "pointer",
                  fontSize: "14px",
                }}
              >
                {tab.label}
              </button>
            );
          })}
        </aside>

        {/* Main Content */}
        <main style={{ flex: 1, padding: "24px", maxWidth: "820px" }}>
          {/* Welcome Banner */}
          <div
            style={{
              backgroundColor: "#ffffff",
              border: "1px solid #d0d7de",
              borderRadius: "4px",
              padding: "18px 20px",
              marginBottom: "20px",
            }}
          >
            <h1 style={{ margin: "0 0 6px", fontSize: "20px", fontWeight: 600 }}>
              Welcome, {user.name || user.email}
            </h1>
            <p style={{ margin: 0, color: "#57606a" }}>
              Assigned role:{" "}
              <span
                style={{
                  display: "inline-block",
                  padding: "2px 8px",
                  backgroundColor: "#ddf4ff",
                  border: "1px solid #54aeff66",
                  borderRadius: "4px",
                  color: "#0969da",
                  fontWeight: 600,
                  fontSize: "12px",
                }}
              >
                {user.role}
              </span>
            </p>
          </div>

          {/* Endpoint Verification Panel */}
          <div
            style={{
              backgroundColor: "#ffffff",
              border: "1px solid #d0d7de",
              borderRadius: "4px",
              padding: "18px 20px",
            }}
          >
            <div
              style={{
                display: "flex",
                justifyContent: "space-between",
                alignItems: "center",
                marginBottom: "14px",
              }}
            >
              <h2 style={{ margin: 0, fontSize: "15px", fontWeight: 600 }}>
                {activeTab.label} Endpoint Check
              </h2>
              {result && (
                <span
                  style={{
                    padding: "2px 8px",
                    borderRadius: "4px",
                    fontSize: "12px",
                    fontWeight: 600,
                    backgroundColor: result.ok ? "#dafbe1" : "#ffebe9",
                    color: result.ok ? "#1a7f37" : "#cf222e",
                    border: result.ok
                      ? "1px solid #4ac26b66"
                      : "1px solid #ff818266",
                  }}
                >
                  {result.status} {result.ok ? "OK" : "Forbidden"}
                </span>
              )}
            </div>

            {checking ? (
              <p style={{ margin: 0, color: "#57606a" }}>Checking access...</p>
            ) : (
              result && (
                <table
                  style={{
                    width: "100%",
                    borderCollapse: "collapse",
                    fontSize: "13px",
                  }}
                >
                  <tbody>
                    <tr>
                      <td
                        style={{
                          padding: "8px 10px",
                          border: "1px solid #d0d7de",
                          backgroundColor: "#f6f8fa",
                          width: "140px",
                          fontWeight: 600,
                        }}
                      >
                        Endpoint
                      </td>
                      <td
                        style={{
                          padding: "8px 10px",
                          border: "1px solid #d0d7de",
                          fontFamily: "monospace",
                        }}
                      >
                        GET {result.path}
                      </td>
                    </tr>
                    <tr>
                      <td
                        style={{
                          padding: "8px 10px",
                          border: "1px solid #d0d7de",
                          backgroundColor: "#f6f8fa",
                          fontWeight: 600,
                        }}
                      >
                        Response
                      </td>
                      <td
                        style={{
                          padding: "8px 10px",
                          border: "1px solid #d0d7de",
                          fontFamily: "monospace",
                        }}
                      >
                        {JSON.stringify(result.body)}
                      </td>
                    </tr>
                  </tbody>
                </table>
              )
            )}
          </div>
        </main>
      </div>
    </div>
  );
}