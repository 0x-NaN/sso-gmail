"use client";

import { useState } from "react";
import { useRouter } from "next/navigation";
import { GoogleLogin } from "@react-oauth/google";

const API_URL = process.env.NEXT_PUBLIC_API_URL || "http://localhost:8080";

export default function LoginPage() {
  const router = useRouter();
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);

  const handleSuccess = async (credentialResponse) => {
    setError("");
    setLoading(true);

    try {
      const res = await fetch(`${API_URL}/api/auth/google`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ idToken: credentialResponse.credential }),
      });

      const data = await res.json();

      if (!res.ok) {
        setError(data.error || "Sign-in denied.");
        return;
      }

      localStorage.setItem("sso_token", data.token);
      localStorage.setItem(
        "sso_user",
        JSON.stringify({
          email: data.email,
          name: data.name,
          role: data.role,
        })
      );
      router.push("/dashboard");
    } catch (err) {
      setError("Could not reach backend server.");
    } finally {
      setLoading(false);
    }
  };

  return (
    <div
      style={{
        minHeight: "100vh",
        display: "flex",
        alignItems: "center",
        justifyContent: "center",
        padding: "24px",
      }}
    >
      <div
        style={{
          width: "100%",
          maxWidth: "380px",
          backgroundColor: "#ffffff",
          border: "1px solid #d0d7de",
          borderRadius: "4px",
          padding: "28px 24px",
        }}
      >
        <h1 style={{ margin: "0 0 6px", fontSize: "20px", fontWeight: 600 }}>
          sso-gmail
        </h1>
        <p style={{ margin: "0 0 20px", color: "#57606a" }}>
          Sign in with a registered Google account to continue.
        </p>

        {error && (
          <div
            style={{
              marginBottom: "16px",
              padding: "10px 12px",
              backgroundColor: "#ffebe9",
              border: "1px solid #ff818266",
              borderRadius: "4px",
              color: "#cf222e",
              fontSize: "13px",
            }}
          >
            {error}
          </div>
        )}

        <div style={{ display: "flex", justifyContent: "center" }}>
          <GoogleLogin
            onSuccess={handleSuccess}
            onError={() => setError("Google login failed.")}
          />
        </div>

        {loading && (
          <p
            style={{
              margin: "12px 0 0",
              textAlign: "center",
              color: "#57606a",
              fontSize: "13px",
            }}
          >
            Verifying account...
          </p>
        )}
      </div>
    </div>
  );
}