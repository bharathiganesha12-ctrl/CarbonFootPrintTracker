const LOGIN_URL = "http://localhost:8080/api/auth/login";

// Theme Toggle Function
function toggleTheme() {
    const body = document.body;
    const currentTheme = body.getAttribute('data-theme');
    const newTheme = currentTheme === 'light' ? 'dark' : 'light';
    body.setAttribute('data-theme', newTheme);
    localStorage.setItem('theme', newTheme);
}

// Load saved theme
const savedTheme = localStorage.getItem('theme') || 'light';
document.body.setAttribute('data-theme', savedTheme);

// Add theme toggle to body if not exists
document.addEventListener('DOMContentLoaded', () => {
    if (!document.querySelector('.theme-toggle')) {
        const themeToggle = document.createElement('div');
        themeToggle.className = 'theme-toggle';
        themeToggle.onclick = toggleTheme;
        document.body.appendChild(themeToggle);
    }
});

document.getElementById("loginForm").addEventListener("submit", async (e) => {
    e.preventDefault();

    const email = document.getElementById("email").value.trim();
    const password = document.getElementById("password").value.trim();
    const errorEl = document.getElementById("errorMessage");
    errorEl.textContent = "Checking...";

    try {
        const response = await fetch(LOGIN_URL, {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ email, password })
        });

        // --- ERROR HANDLING ---
        if (!response.ok) {
            const errorData = await response.json();
            errorEl.textContent = errorData.error || "Invalid credentials";
            return;
        }

        // Parse JSON response
        const data = await response.json();
        
        // Save token and user data
        if (data.token) {
            localStorage.setItem("token", data.token);
            localStorage.setItem("userId", data.userId);
        }
        
        errorEl.textContent = "Login successful. Redirecting...";

        // Redirect to dashboard(page.html)
        window.location.href = "index.html";

    } catch (error) {
        // This catches network errors or other unexpected issues
        console.error(error);
        errorEl.textContent = "Unable to connect to server. Please check your network or server status.";
    }
});