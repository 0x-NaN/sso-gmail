"use client";

import { GoogleOAuthProvider } from "@react-oauth/google";

export default function RootLayout({ children })
{
  const clientId = process.env.NEXT_PUBLIC_GOOGLE_CLIENT_ID || "";

  return (
    <html lang="en">
      <body
        style={{
          margin: 0,
          backgroundColor: "#f4f5f7",
          color: "#1f2328",
          fontFamily:
            '-apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, sans-serif',
          fontSize: "14px",
        }}
      >
        <GoogleOAuthProvider clientId={clientId}>
          {children}
        </GoogleOAuthProvider>
      </body>
    </html>
  );
}