// =====================
// API BASE URL
// =====================
const API_BASE_URL = "http://localhost:8080/api";

// =====================
// DOM ELEMENTS
// =====================
const loginPage = document.getElementById("login-page");
const registerPage = document.getElementById("register-page");
const adminDashboard = document.getElementById("admin-dashboard");
const studentDashboard = document.getElementById("student-dashboard");

const loginForm = document.getElementById("login-form");
const registerForm = document.getElementById("register-form");
const studentForm = document.getElementById("student-form");
const profileForm = document.getElementById("profile-form");

const studentTableBody = document.getElementById("student-table-body");

// =====================
// USER STATE
// =====================
let currentUser = {
    email: "",
    role: "",
    token: "",
    studentId: null
};

// =====================
// INITIAL LOAD
// =====================
document.addEventListener("DOMContentLoaded", () => {

    studentForm.addEventListener("submit", handleStudentSubmit);
    profileForm.addEventListener("submit", handleProfileUpdate);

    studentTableBody.addEventListener("click", handleTableActions);

    const storedUser = localStorage.getItem("currentUser");

    if (storedUser) {
        currentUser = JSON.parse(storedUser);
        if (currentUser.token) {
            showDashboard();
            return;
        }
    }

    showLoginPage();
});

// =====================
// REUSABLE API REQUEST WRAPPER
// =====================
async function apiRequest(url, options = {}) {
    // Add default headers
    const defaultHeaders = {
        "Content-Type": "application/json",
        "Authorization": `Bearer ${currentUser.token}`
    };

    // Merge headers
    const headers = {
        ...defaultHeaders,
        ...options.headers
    };

    const response = await fetch(url, {
        ...options,
        headers
    });

    // Handle expired JWT token
    if (response.status === 401) {
        localStorage.removeItem("currentUser");
        currentUser = {
            email: "",
            role: "",
            token: "",
            studentId: null
        };
        alert("Session expired. Please login again.");
        showLoginPage();
        return null;
    }

    return response;
}

// =====================
// PAGE CONTROL
// =====================
function hideAllPages() {
    loginPage.classList.add("hidden");
    registerPage.classList.add("hidden");
    adminDashboard.classList.add("hidden");
    studentDashboard.classList.add("hidden");
}

function showLoginPage() {
    // Clear all forms when showing login page
    loginForm.reset();
    registerForm.reset();
    
    // Clear profile view to prevent stale data
    clearProfileView();
    
    // Clear any error messages
    const loginError = document.getElementById("login-error");
    if (loginError) {
        loginError.textContent = "";
        loginError.style.display = "none";
    }
    
    hideAllPages();
    loginPage.classList.remove("hidden");
}

function showRegisterPage() {
    // Clear register form
    registerForm.reset();
    
    // Clear any error messages
    const registerError = document.getElementById("register-error");
    if (registerError) {
        registerError.textContent = "";
        registerError.style.display = "none";
    }
    
    hideAllPages();
    registerPage.classList.remove("hidden");
}

function showDashboard() {

    hideAllPages();

    if (currentUser.role === "ADMIN") {

        adminDashboard.classList.remove("hidden");
        document.getElementById("admin-username").textContent =
            `Welcome, ${currentUser.email}`;

        loadStudents();

    } else {

        studentDashboard.classList.remove("hidden");
        document.getElementById("student-username").textContent =
            `Welcome, ${currentUser.email}`;

        // Clear profile view before loading new data
        clearProfileView();
        
        loadStudentProfile();
    }
}

// =====================
// LOGIN
// =====================
async function handleLogin(event) {
    if (event) {
        event.preventDefault();
    }
    
    // Clear previous error
    const errorElement = document.getElementById("login-error");
    errorElement.textContent = "";
    errorElement.style.display = "none";
    
    // Show loading state
    const loginBtn = document.getElementById("login-btn");
    const originalText = loginBtn.textContent;
    loginBtn.textContent = "Loading...";
    loginBtn.disabled = true;
    
    const email = document.getElementById("username").value;
    const password = document.getElementById("password").value;

    try {
        const response = await fetch(`${API_BASE_URL}/auth/login`, {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ email, password })
        });

        const data = await response.json();

        if (response.ok) {
            currentUser = {
                email: data.email,
                role: data.role,
                token: data.token,
                studentId: data.studentId
            };

            localStorage.setItem("currentUser", JSON.stringify(currentUser));

            showDashboard();
        } else {
            // Show error message
            errorElement.textContent = data.message || "Invalid email or password";
            errorElement.style.display = "block";
        }
    } catch (error) {
        errorElement.textContent = "An error occurred. Please try again.";
        errorElement.style.display = "block";
    } finally {
        // Restore button state
        loginBtn.textContent = originalText;
        loginBtn.disabled = false;
    }
}

// =====================
// REGISTER
// =====================
async function handleRegister(event) {
    if (event) {
        event.preventDefault();
    }
    
    // Clear previous error
    const errorElement = document.getElementById("register-error");
    errorElement.textContent = "";
    errorElement.style.display = "none";
    
    // Show loading state
    const registerBtn = document.getElementById("register-btn");
    const originalText = registerBtn.textContent;
    registerBtn.textContent = "Loading...";
    registerBtn.disabled = true;
    
    const email = document.getElementById("reg-username").value;
    const password = document.getElementById("reg-password").value;
    const confirmPassword = document.getElementById("reg-confirm-password").value;

    // Validate passwords match
    if (password !== confirmPassword) {
        errorElement.textContent = "Passwords do not match";
        errorElement.style.display = "block";
        registerBtn.textContent = originalText;
        registerBtn.disabled = false;
        return;
    }
    
    // Validate password length
    if (password.length < 6) {
        errorElement.textContent = "Password must be at least 6 characters";
        errorElement.style.display = "block";
        registerBtn.textContent = originalText;
        registerBtn.disabled = false;
        return;
    }

    try {
        const response = await fetch(`${API_BASE_URL}/auth/register`, {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ email, password })
        });

        const data = await response.json();

        if (response.ok) {
            currentUser = data;

            localStorage.setItem("currentUser", JSON.stringify(data));

            showDashboard();
        } else {
            // Show error message
            errorElement.textContent = data.message || "Registration failed";
            errorElement.style.display = "block";
        }
    } catch (error) {
        errorElement.textContent = "An error occurred. Please try again.";
        errorElement.style.display = "block";
    } finally {
        // Restore button state
        registerBtn.textContent = originalText;
        registerBtn.disabled = false;
    }
}

// =====================
// CLEAR PROFILE VIEW
// =====================
function clearProfileView() {
    // Clear all profile display fields
    document.getElementById("profile-student-id").textContent = "";
    document.getElementById("profile-name").textContent = "";
    document.getElementById("profile-email").textContent = "";
    document.getElementById("profile-course").textContent = "";
    document.getElementById("profile-phone").textContent = "";
    
    // Clear all profile input fields
    document.getElementById("profile-name-input").value = "";
    document.getElementById("profile-email-input").value = "";
    document.getElementById("profile-course-input").value = "";
    document.getElementById("profile-phone-input").value = "";
}

// =====================
// LOGOUT
// =====================
function handleLogout() {

    // Clear profile view first
    clearProfileView();

    // Clear local storage
    localStorage.removeItem("currentUser");

    // Reset user state
    currentUser = {
        email: "",
        role: "",
        token: "",
        studentId: null
    };

    // Clear all forms
    loginForm.reset();
    registerForm.reset();
    studentForm.reset();
    profileForm.reset();

    // Clear any error/success messages
    const loginError = document.getElementById("login-error");
    if (loginError) {
        loginError.textContent = "";
        loginError.style.display = "none";
    }
    
    const registerError = document.getElementById("register-error");
    if (registerError) {
        registerError.textContent = "";
        registerError.style.display = "none";
    }

    showLoginPage();
}

// =====================
// AUTH HEADER (for direct fetch calls)
// =====================
function getAuthHeaders() {
    return {
        "Content-Type": "application/json",
        "Authorization": `Bearer ${currentUser.token}`
    };
}

// =====================
// LOAD STUDENTS (ADMIN)
// =====================
async function loadStudents() {

    const response = await apiRequest(`${API_BASE_URL}/admin/students?page=0&size=100`);

    if (!response) return; // Session expired, already handled

    const pageData = await response.json();
    
    // Handle pagination - get content array from Page object
    const students = pageData.content || pageData;

    renderStudentTable(students);
}

// =====================
// RENDER STUDENT TABLE
// =====================
function renderStudentTable(students) {

    studentTableBody.innerHTML = "";

    if (!students || students.length === 0) {
        studentTableBody.innerHTML = "<tr><td colspan='6'>No students found</td></tr>";
        return;
    }

    students.forEach(student => {

        const row = document.createElement("tr");

        row.innerHTML = `
        <td>${student.studentId}</td>
        <td>${student.name}</td>
        <td>${student.email}</td>
        <td>${student.course}</td>
        <td>${student.phoneNumber}</td>
        <td>
            <button class="btn btn-secondary edit-btn" data-id="${student.id}">Edit</button>
            <button class="btn btn-danger delete-btn" data-id="${student.id}">Delete</button>
        </td>
        `;

        studentTableBody.appendChild(row);
    });
}

// =====================
// TABLE ACTION HANDLER
// =====================
function handleTableActions(e) {

    const id = e.target.dataset.id;

    if (!id) return;

    if (e.target.classList.contains("edit-btn")) {
        editStudent(id);
    }

    if (e.target.classList.contains("delete-btn")) {
        deleteStudent(id);
    }
}

// =====================
// EDIT STUDENT
// =====================
async function editStudent(id) {

    const response = await apiRequest(`${API_BASE_URL}/admin/students/${id}`);

    if (!response) return; // Session expired, already handled

    const student = await response.json();

    document.getElementById("student-id").value = student.id;
    document.getElementById("student-id-input").value = student.studentId;
    document.getElementById("student-id-input").disabled = true;

    document.getElementById("name").value = student.name;
    document.getElementById("email").value = student.email;
    document.getElementById("course").value = student.course;
    document.getElementById("phone").value = student.phoneNumber;

    document.getElementById("add-student-btn").textContent = "Update Student";
}

// =====================
// DELETE STUDENT
// =====================
async function deleteStudent(id) {

    if (!confirm("Delete this student?")) return;

    const response = await apiRequest(`${API_BASE_URL}/admin/students/delete/${id}`, {
        method: "DELETE"
    });

    if (!response) return; // Session expired, already handled

    loadStudents();
}

// =====================
// SAVE STUDENT
// =====================
async function handleStudentSubmit(e) {

    e.preventDefault();

    const studentDbId = document.getElementById("student-id").value;

    // Don't send studentId - backend generates it automatically
    const data = {
        name: document.getElementById("name").value,
        email: document.getElementById("email").value,
        course: document.getElementById("course").value,
        phoneNumber: document.getElementById("phone").value
    };

    let response;

    if (studentDbId) {
        // Update existing student using the database ID
        response = await apiRequest(`${API_BASE_URL}/admin/students/update/${studentDbId}`, {
            method: "PUT",
            body: JSON.stringify(data)
        });
    } else {
        // Add new student - backend generates studentId automatically
        response = await apiRequest(`${API_BASE_URL}/admin/students/add`, {
            method: "POST",
            body: JSON.stringify(data)
        });
    }

    if (!response) return; // Session expired, already handled

    if (response.ok) {
        document.getElementById("student-id").value = "";
        studentForm.reset();
        document.getElementById("student-id-input").disabled = false;
        document.getElementById("add-student-btn").textContent = "Add Student";
        loadStudents();
    }
}

// =====================
// LOAD STUDENT PROFILE
// =====================
async function loadStudentProfile() {

    const response = await apiRequest(`${API_BASE_URL}/student/profile`);

    if (!response) return; // Session expired, already handled

    const student = await response.json();

    if (!student) return;

    document.getElementById("profile-student-id").textContent = student.studentId;
    document.getElementById("profile-name").textContent = student.name;
    document.getElementById("profile-email").textContent = student.email;
    document.getElementById("profile-course").textContent = student.course;
    document.getElementById("profile-phone").textContent = student.phoneNumber;

    document.getElementById("profile-name-input").value = student.name;
    document.getElementById("profile-email-input").value = student.email;
    document.getElementById("profile-course-input").value = student.course;
    document.getElementById("profile-phone-input").value = student.phoneNumber;
}

// =====================
// UPDATE STUDENT PROFILE
// =====================
async function handleProfileUpdate(e) {

    e.preventDefault();

    const studentData = {
        name: document.getElementById("profile-name-input").value,
        email: document.getElementById("profile-email-input").value,
        course: document.getElementById("profile-course-input").value,
        phoneNumber: document.getElementById("profile-phone-input").value
    };

    const response = await apiRequest(`${API_BASE_URL}/update`, {
        method: "POST",
        body: JSON.stringify(studentData)
    });

    if (!response) return; // Session expired, already handled

    if (response.ok) {

        const updatedStudent = await response.json();

        document.getElementById("profile-student-id").textContent = updatedStudent.studentId;
        document.getElementById("profile-name").textContent = updatedStudent.name;
        document.getElementById("profile-email").textContent = updatedStudent.email;
        document.getElementById("profile-course").textContent = updatedStudent.course;
        document.getElementById("profile-phone").textContent = updatedStudent.phoneNumber;

        alert("Profile updated successfully");
    }
}
