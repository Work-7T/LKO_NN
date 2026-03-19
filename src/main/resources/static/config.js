window.BASE_URL_All = "http://103.15.81.74";

const API_BASE_URL = 'http://103.15.81.74:8060/api/auth';

const GEOSERVER_URL_All  =  "http://103.15.81.74:8080/geoserver";

//-------------- Global Authentication Guard (runs on every page)
  document.addEventListener("DOMContentLoaded", async () => {
      try {
          const response = await fetch(`${API_BASE_URL}/profile`, {
              method: "GET",
              credentials: "include"
          });
          if (!response.ok) {
              window.location.href = "/login/Login2.html";
              return;
          }
          const data = await response.json();
          if (!data.success) {
              window.location.href = "/login/Login2.html";
              return;
          }
          // Optional: Save user info globally
          sessionStorage.setItem("userRole", data.user.role);
          sessionStorage.setItem("selectedCity", data.user.city);
      } catch (err) {
          window.location.href = "/login/Login2.html";
      }
  });
// ------------------ AUTO LOGOUT ON INACTIVITY ------------------
 (function () {
    let timer;
    const logoutAfter = 10 * 60 * 1000; // 2 minutes
    function resetTimer() {
      clearTimeout(timer);
      timer = setTimeout(logoutUser, logoutAfter);
    }
    function logoutUser() {
      // call Spring Boot /logout to clear cookie on server/browser
       fetch(`${API_BASE_URL}/logout`, {
        method: 'POST',
        credentials: 'include' // IMPORTANT: send cookies
      }).finally(() => {
        // clean client-side storage too
        sessionStorage.clear();
        // redirect to login page
        window.location.href = '/login/Login2.html';
      });
    }
    // reset timer on user activity
    window.onload = resetTimer;
    document.onmousemove = resetTimer;
    document.onkeypress = resetTimer;
    document.onclick = resetTimer;
    document.onscroll = resetTimer;
  })();