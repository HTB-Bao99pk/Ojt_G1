import { createRoot } from "react-dom/client";
import App from "./App.jsx";
import { AuthProvider } from "./context/AuthContext.jsx";
import { Toaster } from "sonner";
import "./styles/index.css";

function rewriteLegacyApiPath(pathname) {
  // Normalize accidental duplicated prefix.
  if (pathname.startsWith("/api/api/")) {
    pathname = pathname.replace("/api/api/", "/api/");
  }

  if (pathname.startsWith("/api/shifts")) {
    return pathname.replace("/api/shifts", "/api/shift-service/shifts");
  }
  if (pathname.startsWith("/api/staffs")) {
    return pathname.replace("/api/staffs", "/api/shift-service/staffs");
  }
  if (pathname.startsWith("/api/staff/")) {
    return pathname.replace("/api/staff/", "/api/shift-service/staff/");
  }
  if (pathname.startsWith("/api/attendance-reports")) {
    return pathname.replace("/api/attendance-reports", "/api/shift-service/attendance-reports");
  }
  if (pathname.startsWith("/api/opening-hour")) {
    return pathname.replace("/api/opening-hour", "/api/franchise-service/opening-hour");
  }

  return pathname;
}

function installAuthAndApiCompatFetch() {
  if (typeof window === "undefined") return;
  if (window.__authApiCompatFetchInstalled) return;

  const nativeFetch = window.fetch.bind(window);

  window.fetch = (input, init = {}) => {
    const rawUrl = typeof input === "string" || input instanceof URL ? input.toString() : input.url;
    const url = new URL(rawUrl, window.location.origin);
    url.pathname = rewriteLegacyApiPath(url.pathname);

    const headers = new Headers(init.headers || (input instanceof Request ? input.headers : undefined));
    const token = localStorage.getItem("auth_token");
    if (token && !headers.has("Authorization") && url.pathname.startsWith("/api/")) {
      headers.set("Authorization", `Bearer ${token}`);
    }
      // add ngrok skip header to bypass ngrok browser warning for API calls
      if (url.pathname.startsWith('/api/')) {
        if (!headers.has('ngrok-skip-browser-warning')) headers.set('ngrok-skip-browser-warning', '1');
      }

    return nativeFetch(url.toString(), {
      cache: url.pathname.startsWith('/api/') ? 'no-store' : init.cache,
      ...init,
      headers,
    });
  };

  window.__authApiCompatFetchInstalled = true;
}

installAuthAndApiCompatFetch();

createRoot(document.getElementById("root")).render(
  <AuthProvider>
    <App />
    <Toaster richColors position="top-right" />
  </AuthProvider>
);
