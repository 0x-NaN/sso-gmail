"use client";

import { useEffect, useState } from "react";
import { useRouter } from "next/navigation";

const API_URL = process.env.NEXT_PUBLIC_API_URL || "http://localhost:8088";

export default function DashboardPage()//marks this function as the main thing to share across all files that ask for it
{
  const router = useRouter();
  const [user, setUser] = useState(null);
  const [token, setToken] = useState("");
  const [tickets, setTickets] = useState([]);
  const [users, setUsers] = useState([]);
  const [error, setError] = useState("");

  const [description, setDescription] = useState("");
  const [startDate, setStartDate] = useState("");
  const [endDate, setEndDate] = useState("");
  const [eta, setEta] = useState("");
  const [assignee, setAssignee] = useState("");
  const [submitting, setSubmitting] = useState(false);

  async function loadTickets(authToken)
  {
    try
    {
      const res = await fetch(`${API_URL}/api/tickets`,
      {
        headers: { Authorization: `Bearer ${authToken}`,},
      });

      if (!res.ok)
      {
        setError("Failed to load tickets.");
        return;
      }

      const data = await res.json();
      setTickets(data);
    }
    catch (err)
    {
      setError("Could not reach the server.");
    }
  }

  async function loadUsers(authToken)
  {
    try
    {
      const res = await fetch(`${API_URL}/api/tickets/users`, {
        headers: {
          Authorization: `Bearer ${authToken}`,
        },
      });

      if (!res.ok)
      {
        return;
      }

      const data = await res.json();
      setUsers(data);
    }
    catch (err)
    {
      setUsers([]);
    }
  }

  useEffect(() =>
  {
    const savedToken = localStorage.getItem("sso_token");
    const savedUser = localStorage.getItem("sso_user");

    if (!savedToken || !savedUser)
    {
      router.replace("/login");
      return;
    }

    setToken(savedToken);
    setUser(JSON.parse(savedUser));
    loadTickets(savedToken);
    loadUsers(savedToken);
  }, [router]);

  function handleLogout()
  {
    localStorage.removeItem("sso_token");
    localStorage.removeItem("sso_user");
    router.push("/login");
  }

  async function handleCreateTicket(event)
  {
    event.preventDefault();
    setError("");
    setSubmitting(true);

    try
    {
      const res = await fetch(`${API_URL}/api/tickets`, {
        method: "POST",
        headers: {
          Authorization: `Bearer ${token}`,
          "Content-Type": "application/json",
        },
        body: JSON.stringify({
          description: description,
          startDate: startDate,
          endDate: endDate,
          eta: eta,
          assignee: assignee,
        }),
      });

      if (!res.ok)
      {
        const body = await res.json().catch(() => null);
        setError((body && body.error) || "Failed to create ticket.");
        return;
      }

      setDescription("");
      setStartDate("");
      setEndDate("");
      setEta("");
      setAssignee("");
      await loadTickets(token);
    }
    catch (err)
    {
      setError("Could not reach the server.");
    }
    finally
    {
      setSubmitting(false);
    }
  }

  async function handleAdvance(storyId)
  {
    setError("");

    try
    {
      const res = await fetch(`${API_URL}/api/tickets/${storyId}/advance`, {
        method: "PATCH",
        headers: {
          Authorization: `Bearer ${token}`,
        },
      });

      if (!res.ok)
      {
        const body = await res.json().catch(() => null);
        setError((body && body.error) || "Failed to advance ticket.");
        return;
      }

      await loadTickets(token);
    }
    catch (err)
    {
      setError("Could not reach the server.");
    }
  }

  if (!user)
  {
    return null;
  }

  return (
    <div style={{ minHeight: "100vh", display: "flex", flexDirection: "column" }}>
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

      <main style={{ flex: 1, padding: "24px", maxWidth: "960px", width: "100%", margin: "0 auto" }}>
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

        {error && (
          <div
            style={{
              backgroundColor: "#ffebe9",
              border: "1px solid #ff818266",
              borderRadius: "4px",
              color: "#cf222e",
              padding: "10px 14px",
              marginBottom: "20px",
              fontSize: "13px",
            }}
          >
            {error}
          </div>
        )}

        {user.role === "PM" && (
          <div
            style={{
              backgroundColor: "#ffffff",
              border: "1px solid #d0d7de",
              borderRadius: "4px",
              padding: "18px 20px",
              marginBottom: "20px",
            }}
          >
            <h2 style={{ margin: "0 0 12px", fontSize: "15px", fontWeight: 600 }}>
              Create New Task / Story
            </h2>
            <form onSubmit={handleCreateTicket} style={{ display: "grid", gap: "12px" }}>
              <div>
                <label style={{ display: "block", fontSize: "13px", marginBottom: "4px" }}>
                  Description
                </label>
                <input
                  type="text"
                  required
                  value={description}
                  onChange={(e) => setDescription(e.target.value)}
                  style={{
                    width: "100%",
                    padding: "6px 10px",
                    border: "1px solid #d0d7de",
                    borderRadius: "4px",
                    fontSize: "13px",
                    boxSizing: "border-box",
                  }}
                />
              </div>

              <div style={{ display: "grid", gridTemplateColumns: "1fr 1fr", gap: "12px" }}>
                <div>
                  <label style={{ display: "block", fontSize: "13px", marginBottom: "4px" }}>
                    Start Date
                  </label>
                  <input
                    type="date"
                    required
                    value={startDate}
                    onChange={(e) => setStartDate(e.target.value)}
                    style={{
                      width: "100%",
                      padding: "6px 10px",
                      border: "1px solid #d0d7de",
                      borderRadius: "4px",
                      fontSize: "13px",
                      boxSizing: "border-box",
                    }}
                  />
                </div>

                <div>
                  <label style={{ display: "block", fontSize: "13px", marginBottom: "4px" }}>
                    End Date
                  </label>
                  <input
                    type="date"
                    required
                    value={endDate}
                    onChange={(e) => setEndDate(e.target.value)}
                    style={{
                      width: "100%",
                      padding: "6px 10px",
                      border: "1px solid #d0d7de",
                      borderRadius: "4px",
                      fontSize: "13px",
                      boxSizing: "border-box",
                    }}
                  />
                </div>

                <div>
                  <label style={{ display: "block", fontSize: "13px", marginBottom: "4px" }}>
                    ETA
                  </label>
                  <input
                    type="date"
                    required
                    value={eta}
                    onChange={(e) => setEta(e.target.value)}
                    style={{
                      width: "100%",
                      padding: "6px 10px",
                      border: "1px solid #d0d7de",
                      borderRadius: "4px",
                      fontSize: "13px",
                      boxSizing: "border-box",
                    }}
                  />
                </div>

                <div>
                  <label style={{ display: "block", fontSize: "13px", marginBottom: "4px" }}>
                    Assignee
                  </label>
                  <select
                    required
                    value={assignee}
                    onChange={(e) => setAssignee(e.target.value)}
                    style={{
                      width: "100%",
                      padding: "6px 10px",
                      border: "1px solid #d0d7de",
                      borderRadius: "4px",
                      fontSize: "13px",
                      boxSizing: "border-box",
                      backgroundColor: "#ffffff",
                    }}
                  >
                    <option value="">Select assignee</option>
                    {users.map(function renderOption(u)
                    {
                      return (
                        <option key={u.email} value={u.email}>
                          {u.name} ({u.role})
                        </option>
                      );
                    })}
                  </select>
                </div>
              </div>

              <div>
                <button
                  type="submit"
                  disabled={submitting}
                  style={{
                    padding: "6px 14px",
                    backgroundColor: "#0969da",
                    color: "#ffffff",
                    border: "1px solid #0969da",
                    borderRadius: "4px",
                    cursor: "pointer",
                    fontSize: "13px",
                  }}
                >
                  {submitting ? "Creating..." : "Create Ticket"}
                </button>
              </div>
            </form>
          </div>
        )}

        <div
          style={{
            backgroundColor: "#ffffff",
            border: "1px solid #d0d7de",
            borderRadius: "4px",
            padding: "18px 20px",
          }}
        >
          <h2 style={{ margin: "0 0 12px", fontSize: "15px", fontWeight: 600 }}>
            Tickets
          </h2>

          {tickets.length === 0 ? (
            <p style={{ margin: 0, color: "#57606a", fontSize: "13px" }}>
              No tickets yet.
            </p>
          ) : (
            <div style={{ overflowX: "auto" }}>
              <table style={{ width: "100%", borderCollapse: "collapse", fontSize: "13px" }}>
                <thead>
                  <tr style={{ borderBottom: "1px solid #d0d7de", textAlign: "left" }}>
                    <th style={{ padding: "8px 10px" }}>Story ID</th>
                    <th style={{ padding: "8px 10px" }}>Description</th>
                    <th style={{ padding: "8px 10px" }}>Start</th>
                    <th style={{ padding: "8px 10px" }}>End</th>
                    <th style={{ padding: "8px 10px" }}>ETA</th>
                    <th style={{ padding: "8px 10px" }}>Assignee</th>
                    <th style={{ padding: "8px 10px" }}>Stage</th>
                    <th style={{ padding: "8px 10px" }}>Action</th>
                  </tr>
                </thead>
                <tbody>
                  {tickets.map(function renderRow(ticket)
                  {
                    let actionCell = null;
                    if (ticket.currentStage === "RELEASE_MANAGER")
                    {
                      actionCell = <span style={{ color: "#1a7f37", fontWeight: 600 }}>Done</span>;
                    }
                    else if (ticket.currentStage === user.role)
                    {
                      actionCell = (
                        <button
                          onClick={() => handleAdvance(ticket.storyId)}
                          style={{
                            padding: "4px 10px",
                            backgroundColor: "#ffffff",
                            border: "1px solid #d0d7de",
                            borderRadius: "4px",
                            cursor: "pointer",
                            fontSize: "12px",
                          }}
                        >
                          Advance Stage
                        </button>
                      );
                    }

                    return (
                      <tr key={ticket.storyId} style={{ borderBottom: "1px solid #eaeef2" }}>
                        <td style={{ padding: "8px 10px", fontWeight: 600 }}>{ticket.storyId}</td>
                        <td style={{ padding: "8px 10px" }}>{ticket.description}</td>
                        <td style={{ padding: "8px 10px" }}>{ticket.startDate}</td>
                        <td style={{ padding: "8px 10px" }}>{ticket.endDate}</td>
                        <td style={{ padding: "8px 10px" }}>{ticket.eta}</td>
                        <td style={{ padding: "8px 10px" }}>{ticket.assignee}</td>
                        <td style={{ padding: "8px 10px" }}>{ticket.currentStage}</td>
                        <td style={{ padding: "8px 10px" }}>{actionCell}</td>
                      </tr>
                    );
                  })}
                </tbody>
              </table>
            </div>
          )}
        </div>
      </main>
    </div>
  );
}
