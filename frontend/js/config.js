/**
 * Apex Banking API Configuration
 * -------------------------------------------------------------
 * Set your live Render API URL here when your backend is deployed.
 * Example: window.API_BASE_URL = "https://your-banking-api.onrender.com/api";
 * If empty or unreachable, the frontend seamlessly uses offline demo state.
 */
window.API_BASE_URL = (window.location.hostname === "localhost" || window.location.hostname === "127.0.0.1")
  ? "http://localhost:8080/api"
  : "";
