// Ensure the script runs only after the page loads
document.addEventListener("DOMContentLoaded", () => {

    const logoutBtn = document.getElementById("logoutBtn");

    if (logoutBtn) {
        logoutBtn.addEventListener("click", () => {
            // Clear authentication data
            localStorage.removeItem("token");
            localStorage.removeItem("userId");

            // Redirect user to login page
            window.location.href = "login.html";
        });
    }
});
