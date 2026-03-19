const API_BASE_URL = 'http://103.15.81.74:8060/api/auth';

document.addEventListener("DOMContentLoaded", () => {

    // Buttons for showing forms
    const btnLogin = document.getElementById('btnLogin');
    const loginForm = document.getElementById('loginForm');
    const initialButtons = document.querySelector('.initial-buttons');

    // Check if user is already logged in when page loads
    // checkAuthStatus();
    if (sessionStorage.getItem("userRole")) {
    checkAuthStatus();
}

    // Button click to show login form
    if (btnLogin && loginForm && initialButtons) {
        btnLogin.addEventListener('click', () => {
            // Hide initial buttons
            initialButtons.style.display = 'none';
            // Show login form
            loginForm.style.display = 'block';
        });
    }

    if (!loginForm) {
        console.error("Login form with id='loginForm' not found in HTML");
        return;
    }

    // Login Form Submission
    loginForm.addEventListener("submit", async (e) => {
        e.preventDefault();
        
        const submitButton = loginForm.querySelector(".form__button");
        const originalText = submitButton.textContent;
        
        // Show loading state
        submitButton.textContent = "Logging in...";
        submitButton.disabled = true;
        
        const username = loginForm.querySelector("#loginUsername").value.trim();
        const password = loginForm.querySelector("#loginPassword").value;
        
        try {
            await authenticateUser(username, password, loginForm);
        } catch (error) {
            console.error("Login error:", error);
            setFormMessage(loginForm, "error", "An error occurred during login");
        } finally {
            // Restore button state
            submitButton.textContent = originalText;
            submitButton.disabled = false;
        }
    });

    //----------------------------------- Authentication function (FIXED to properly store data)
 /*   async function authenticateUser(username, password, form) {
        // Validate input fields first
        if (!username.trim()) {
            setFormMessage(form, "error", "Please enter your username");
            return;
        }
        
        if (!password) {
            setFormMessage(form, "error", "Please enter your password");
            return;
        }

        try {
            const response = await fetch(`${API_BASE_URL}/login`, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                },
                credentials: "include",   
                body: JSON.stringify({ username, password })
            });

            const data = await response.json();

            if (response.ok && data.success) {
         	 
		//	 document.cookie = `token=${data.token}; path=/; HttpOnly; Secure`;
                
                // Store user role and city information properly
                sessionStorage.setItem('userRole', data.user.role);
                sessionStorage.setItem('username', data.user.username);
                
                // For city users (role === "USER"), store the city
                if (data.user.role === "USER" && data.user.city) {
                    sessionStorage.setItem('selectedCity', data.user.city);
         
                }
                
                // For admin users
                if (data.user.role === "ADMIN") {
                    console.log("Admin user logged in");
                }
                
                setFormMessage(form, "success", "Login successful! Redirecting...");

                // Clear form fields
                document.getElementById('loginUsername').value = '';
                document.getElementById('loginPassword').value = '';
                
                // Show user info
                console.log("Login successful");
                console.log("Stored role:", data.user.role);
                console.log("Stored city:", data.user.city);
                
                // Redirect after a short delay
                setTimeout(() => {
                    redirectBasedOnUser(data.user);
                }, 500);
                
            } else {
                // Handle API validation errors or authentication failures
                let errorMessage = "Login failed";
                
                if (data.message) {
                    if (data.message.includes("Invalid credentials")) {
                        errorMessage = "Incorrect username or password";
                    } else if (data.message.includes("Validation failed")) {
                        errorMessage = "Please check your username and password format";
                    } else {
                        errorMessage = data.message;
                    }
                } else if (response.status === 401) {
                    errorMessage = "Incorrect username or password";
                } else if (response.status === 400) {
                    errorMessage = "Please check your username and password format";
                }
                
                setFormMessage(form, "error", errorMessage);
            }
        } catch (error) {
            console.error('API Login error:', error);
            setFormMessage(form, "error", "Network error. Please check if the server is running.");
        }
    }
*/

function sha256Hex(text) {
	  return CryptoJS.SHA256(text).toString(CryptoJS.enc.Hex);
	}

	async function authenticateUser(username, password, form) {

	  if (!username.trim()) {
	    setFormMessage(form, "error", "Please enter your username");
	    return;
	  }

	  if (!password) {
	    setFormMessage(form, "error", "Please enter your password");
	    return;
	  }

	  try {
	    // 1) GET NONCE
	    const nonceUrl = `${API_BASE_URL}/nonce?username=${encodeURIComponent(username)}`;
	  //  console.log("NONCE URL:", nonceUrl);
		console.log("CALLING NONCE NOW");
	    const nonceRes = await fetch(nonceUrl);
	    const nonceText = await nonceRes.text();

	    console.log("NONCE STATUS:", nonceRes.status);
	  //  console.log("NONCE RAW:", nonceText);

	    if (!nonceRes.ok) {
	      // backend returned error (like "User not found")
	      let msg = "Unable to generate secure session";
	      try {
	        const err = JSON.parse(nonceText);
	        msg = err.message || msg;
	      } catch (_) {}
	      setFormMessage(form, "error", msg);
	      return;
	    }

	    let nonceData;
	    try {
	      nonceData = JSON.parse(nonceText);
	    } catch (e) {
	      setFormMessage(form, "error", "Nonce API not returning JSON");
	      return;
	    }

	    if (!nonceData.nonce) {
	      setFormMessage(form, "error", "Unable to generate secure session");
	      return;
	    }

	    const nonce = nonceData.nonce;

	    // 2) passHash + proof
	   // const passHash = await sha256Hex(password);
	   // const proof = await sha256Hex(passHash + nonce);

	   const passHash = sha256Hex(password);
	   const proof = sha256Hex(passHash + nonce);

	    // 3) LOGIN-PROOF
	    const loginUrl = `${API_BASE_URL}/login-proof`;
	 //   console.log("LOGIN URL:", loginUrl);
		console.log("CALLING LOGIN-PROOF NOW");
	    const response = await fetch(loginUrl, {
	      method: 'POST',
	      headers: { 'Content-Type': 'application/json' },
	      credentials: "include",
	      body: JSON.stringify({
	        username,
	        nonce,
	        passHash,   // :white_check_mark: REQUIRED
	        proof
	      })
	    });

	    const data = await response.json();

	    if (response.ok && data.success) {

	      sessionStorage.setItem('userRole', data.user.role);
	      sessionStorage.setItem('username', data.user.username);

	      if (data.user.role === "USER" && data.user.city) {
	        sessionStorage.setItem('selectedCity', data.user.city);
	      }

	      setFormMessage(form, "success", "Login successful! Redirecting...");

	      document.getElementById('loginUsername').value = '';
	      document.getElementById('loginPassword').value = '';

	      setTimeout(() => redirectBasedOnUser(data.user), 200);

	    } else {
	      setFormMessage(form, "error", data.message || "Login failed");
	    }

	  } catch (error) {
	    console.error('Login error:', error);
	    setFormMessage(form, "error", "Network error");
	  }
	}
	
    //--------------------------------------- Check if user is already authenticated (FIXED)



function checkAuthStatus() {



    fetch(`${API_BASE_URL}/profile`, {
        method: "GET",
        credentials: "include"
    })
    .then(response => {
        if (!response.ok) throw new Error("Not authenticated");
        return response.json();
    })
    .then(data => {
        if (data.success) {
            sessionStorage.setItem("userRole", data.user.role);
            sessionStorage.setItem("username", data.user.username);

            if (data.user.role === "USER" && data.user.city) {
                sessionStorage.setItem("selectedCity", data.user.city);
              //  sessionStorage.setItem("userCity", data.user.city);
            }

            redirectBasedOnUser(data.user);
        }
    })
    .catch(() => {
        console.log("User not authenticated yet.");
    });
}


    // Utility functions
    function setFormMessage(formElement, type, message) {
        const messageElement = formElement.querySelector(".form__message");
        if (messageElement) {
            messageElement.textContent = message;
            messageElement.classList.remove("form__message--success", "form__message--error");
            messageElement.classList.add(`form__message--${type}`);
            
            // Auto-clear success messages after 5 seconds
            if (type === "success") {
                setTimeout(() => {
                    messageElement.textContent = "";
                    messageElement.classList.remove("form__message--success");
                }, 500);
            }
        }
    }

    function clearAuthData() {
          document.getElementById('loginUsername').value = '';
          document.getElementById('loginPassword').value = '';
     
        // Clear session data too
        sessionStorage.removeItem('userRole');
        sessionStorage.removeItem('username');
        sessionStorage.removeItem('selectedCity');

    }

});

//---------------------------------- FIXED redirect function based on your API response structure

  /*function redirectBasedOnUser(user) {
        if (user.role === "ADMIN") {
            window.location.href = "/home/home.html";
        } else if (user.role === "USER") {
            window.location.href = "/home/home.html";
        }  else if (user.role === "KNN") {
     // Get dynamic values for project_id, user_id, title, and ward_no
     const projectId = 11926;  // Dynamically set this if needed (e.g., from user input or session)
     const userId = 12;        // Similarly, set dynamically (e.g., from user data)
     const zone = "2";   // Set dynamically if required (e.g., from project or input)
     const wardNo = 12;
	 const lat = 26.3915;
	 const long = 80.4346;    // Set dynamically if necessary

     // Build the dynamic URL
     const url = `../templates/knn_chainage.html?project_id=${projectId}&user_id=${userId}&zone=${zone}&ward_no=${wardNo}&latitude=${lat}&longitude=${long}`;

     // Redirect to the constructed URL
     window.location.href = url;
  } else {
     window.location.href = "/home/home.html";
  }
} */


async function redirectBasedOnUser(user) {

  if (user.role === "ADMIN" || user.role === "USER") {
    window.location.href = "/home/home.html";
    return;
  }

  if (user.role === "KNN") {

    const params = new URLSearchParams(window.location.search);
    const projectId = params.get("project_id");
	const userId = params.get("user_id");
	const zoneNumber = params.get("zone");
	const wardNo = params.get("ward");
	const title = params.get("title");
    if (!projectId) {
      console.error("Project ID missing in login URL");
      return;
    }

	const lat = params.get("latitude");
	const long = params.get("longitude");

	console.log("Lat:", lat);
	console.log("Lon:", long);
	console.log("Zone:", zoneNumber);
	console.log("Ward:", wardNo);

 
		const url = `../templates/knn_chainage.html?project_id=${projectId}&user_id=${userId}&zone=${zoneNumber}&ward=${wardNo}&latitude=${lat}&longitude=${long}&title=${title}`;


      window.location.href = url;

    } 
	
/*	if (user.role === "KNN") {

	  const params = new URLSearchParams(window.location.search);

	  const projectId = params.get("project_id");
	  const userId = params.get("user_id");
	  const zoneNumber = params.get("zone");
	  const wardNo = params.get("ward");
	  const title = params.get("title");
	  const lat = params.get("latitude");
	  const long = params.get("longitude");

	  console.log("Lat:", lat);
	  console.log("Lon:", long);
	  console.log("Zone:", zoneNumber);
	  console.log("Ward:", wardNo);

	  // ✅ NEW CONDITION
	  if (projectId && userId) {

	    const redirectUrl = `../templates/knn_patch_view.html?project_id=${projectId}&user_id=${userId}`;

	    window.location.href = redirectUrl;
	    return;
	  }

	  // fallback (old behavior)
	  if (!projectId) {
	    console.error("Project ID missing in login URL");
	    return;
	  }

	  const url = `../templates/knn_chainage.html?project_id=${projectId}&user_id=${userId}&zone=${zoneNumber}&ward=${wardNo}&latitude=${lat}&longitude=${long}&title=${title}`;

	  window.location.href = url;
	}*/
 
 else {
    window.location.href = "/home/home.html";
  }
}


//----------------------------------------Logout function (can be called from other pages)

function logout() {

    fetch(`${API_BASE_URL}/logout`, {
        method: "POST",
        credentials: "include"   // send cookie so backend can clear it
    })
    .then(response => response.json())
    .then(data => {
       // console.log("Logout response:", data);
    })
    .catch(error => {
        console.error("Logout error:", error);
    })
    .finally(() => {
        // Remove only non-sensitive UI data
        clearAllAuthData();
		document.cookie = "token=; expires=Thu, 01 Jan 1970 00:00:00 UTC; path=/;";  

        // Redirect to login page
        const loginUrl = window.location.origin + '/Login2.html';
        window.location.href = loginUrl;
    });
}

// Clear all authentication data
function clearAllAuthData() { 
    sessionStorage.clear();
}

// Helper function to check if user is authenticated
async function isAuthenticated() {
    try {
        const response = await fetch(`${API_BASE_URL}/profile`, {
            method: "GET",
            credentials: "include"   // send cookie
        });

        if (!response.ok) {
            return false;
        }

        const data = await response.json();
        return data?.success === true;

    } catch (error) {
        return false;
    }
}

// Helper function to make authenticated API requests
async function authenticatedFetch(url, options = {}) {
    const defaultOptions = {
        credentials: "include",   // send secure cookie
        headers: {
            "Content-Type": "application/json"
        }
    };

    const mergedOptions = {
        ...defaultOptions,
        ...options,
        headers: {
            ...defaultOptions.headers,
            ...(options.headers || {})
        }
    };

    const response = await fetch(url, mergedOptions);

    if (response.status === 401) {
        // User not authenticated
        clearAllAuthData();
        window.location.href = "/Login2.html";
        throw new Error("Authentication expired");
    }

    return response;
}

async function getUserProfile() {
    try {
        const response = await fetch(`${API_BASE_URL}/profile`, {
            method: "GET",
            credentials: "include",   // send the HttpOnly cookie
            headers: {
                "Content-Type": "application/json"
            }
        });

        if (!response.ok) {
            throw new Error("Not authenticated");
        }

        const data = await response.json();

        if (data.success) {
            return data.user;
        } else {
            throw new Error(data.message || "Failed to load profile");
        }

    } catch (error) {
        console.error("Error fetching user profile:", error);
        return null;
    }
}



// Global reference to clear auth data
function clearAuthData() {
    sessionStorage.removeItem('userRole');
    sessionStorage.removeItem('username');
    sessionStorage.removeItem('selectedCity');

}

// Export functions for use in other scripts
window.UridaAuth = {
    logout,
    isAuthenticated,
    authenticatedFetch,
    getUserProfile,
    clearAuthData
};
