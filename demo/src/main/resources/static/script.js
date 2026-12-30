const API_URL_CALCULATE = 'http://localhost:8080/api/activity/calculate';
const API_URL_REPORT = 'http://localhost:8080/api/report/summary';

let chartInstance = null; // global chart reference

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

document.addEventListener('DOMContentLoaded', () => {
    // Add theme toggle to body if not exists
    if (!document.querySelector('.theme-toggle')) {
        const themeToggle = document.createElement('div');
        themeToggle.className = 'theme-toggle';
        themeToggle.onclick = toggleTheme;
        document.body.appendChild(themeToggle);
    }

    // Token check disabled for testing
    // const token = localStorage.getItem("token");
    // if (!token) {
    //     alert("Please login first.");
    //     window.location.href = "login.html";
    //     return;
    // }

    document.getElementById('activityForm').addEventListener('submit', handleFormSubmit);

    fetchReportData(); // load on start
});

// -------------------------- FORM SUBMIT --------------------------
async function handleFormSubmit(event) {
    event.preventDefault();

    const form = event.target;
    const messageEl = document.getElementById('message');
    messageEl.textContent = 'Calculating...';

    const data = {
        category: form.category.value,
        subCategory: form.subCategory.value,
        activityValue: parseFloat(form.activityValue.value)
    };

    if (isNaN(data.activityValue)) {
        messageEl.textContent = 'Error: Activity value must be a valid number.';
        return;
    }

    try {
        const response = await fetch(API_URL_CALCULATE, {
            method: 'POST',
            headers: { 
                'Content-Type': 'application/json'
            },
            body: JSON.stringify(data)
        });

        if (response.status === 401 || response.status === 403) {
            alert("Session expired. Please login again.");
            localStorage.removeItem("token");
            window.location.href = "login.html";
            return;
        }

        if (response.ok) {
            const result = await response.json();
            messageEl.textContent = `Success! CO₂ emission: ${result.carbonEmission} kg`;
            form.reset();
            fetchReportData();
        } else {
            const errorData = await response.json();
            messageEl.textContent = `Error: ${errorData.error || 'Failed to calculate emissions'}`;
        }

    } catch (error) {
        messageEl.textContent = 'Network Error: Could not reach backend.';
        console.error(error);
    }
}

// -------------------------- FETCH REPORT DATA --------------------------
async function fetchReportData() {
    try {
        const response = await fetch(API_URL_REPORT, {
            headers: {
                'Content-Type': 'application/json'
            }
        });

        if (response.status === 401 || response.status === 403) {
            alert("Session expired. Please login again.");
            localStorage.removeItem("token");
            window.location.href = "login.html";
            return;
        }

        if (!response.ok) {
            throw new Error(`HTTP Error: ${response.status}`);
        }

        const report = await response.json();

        updateGrandTotal(report.grandTotal ?? 0);
        updateCategoryList(report.breakdown ?? []);
        updatePieChart(report.breakdown ?? []);

    } catch (error) {
        console.error("Failed to fetch report:", error);
        document.getElementById('grandTotal').textContent = "Error loading data.";
        document.getElementById('categoryList').innerHTML = "<li>Could not fetch report.</li>";
    }
}

// -------------------------- UPDATE GRAND TOTAL --------------------------
function updateGrandTotal(total) {
    const grandTotalEl = document.getElementById('grandTotal');
    grandTotalEl.textContent = `${total.toFixed(2)} kg CO2e`;
}

// -------------------------- UPDATE CATEGORY LIST --------------------------
function updateCategoryList(breakdown) {
    const categoryList = document.getElementById('categoryList');
    categoryList.innerHTML = '';

    if (!breakdown.length) {
        categoryList.innerHTML = "<li>No activity tracked yet.</li>";
        return;
    }

    breakdown.forEach(item => {
        const li = document.createElement('li');
        li.textContent = `${item.category}: ${item.total.toFixed(2)} kg CO2e`;
        categoryList.appendChild(li);
    });
}

// -------------------------- PIE CHART --------------------------
function updatePieChart(breakdown) {
    const ctx = document.getElementById('emissionsChart').getContext('2d');

    if (chartInstance !== null) {
        chartInstance.destroy();
    }

    if (!breakdown.length) {
        return;
    }

    chartInstance = new Chart(ctx, {
        type: 'pie',
        data: {
            labels: breakdown.map(x => x.category),
            datasets: [{
                data: breakdown.map(x => x.total),
                backgroundColor: [
                    '#3498db',
                    '#e74c3c',
                    '#2ecc71',
                    '#9b59b6',
                    '#f1c40f'
                ],
                borderWidth: 1
            }]
        },
        options: {
            animation: {
                animateScale: true,
                duration: 900
            },
            plugins: {
                legend: { position: 'bottom' }
            }
        }
    });
}
