// Redirect to login page if token is missing
(function () {
    const token = localStorage.getItem("token");

    if (!token) {
        window.location.href = "login.html";
    }
})();
