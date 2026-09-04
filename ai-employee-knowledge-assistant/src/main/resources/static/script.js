const API_BASE = "/api";

// ---------- Tab switching ----------
document.querySelectorAll(".tab-btn").forEach(btn => {
  btn.addEventListener("click", () => {
    document.querySelectorAll(".tab-btn").forEach(b => b.classList.remove("active"));
    document.querySelectorAll(".tab-content").forEach(c => c.classList.remove("active"));
    btn.classList.add("active");
    document.getElementById(btn.dataset.tab).classList.add("active");
  });
});

// ---------- Chat ----------
const chatWindow = document.getElementById("chatWindow");
const chatForm = document.getElementById("chatForm");
const chatInput = document.getElementById("chatInput");
const chatSendBtn = document.getElementById("chatSendBtn");
const chatError = document.getElementById("chatError");
const employeeIdInput = document.getElementById("employeeIdInput");

function addMessage(text, sender, sources, toolUsed) {
  const wrapper = document.createElement("div");
  wrapper.className = "msg " + (sender === "user" ? "msg-user" : "msg-bot");

  const bubble = document.createElement("div");
  bubble.className = "msg-bubble";
  bubble.textContent = text;
  wrapper.appendChild(bubble);

  if (sources && sources.length > 0) {
    const src = document.createElement("div");
    src.className = "msg-sources";
    src.textContent = "Source: " + sources.map(s => s.documentName + (s.pageNumber ? " - Page " + s.pageNumber : "")).join(" | ");
    wrapper.appendChild(src);
  }

  if (toolUsed) {
    const tool = document.createElement("div");
    tool.className = "msg-tool";
    tool.textContent = "tool used: " + toolUsed;
    wrapper.appendChild(tool);
  }

  chatWindow.appendChild(wrapper);
  chatWindow.scrollTop = chatWindow.scrollHeight;
}

chatForm.addEventListener("submit", async (e) => {
  e.preventDefault();
  const question = chatInput.value.trim();
  if (!question) return;

  chatError.classList.add("hidden");
  addMessage(question, "user");
  chatInput.value = "";
  chatSendBtn.disabled = true;
  chatSendBtn.textContent = "Thinking";
  chatSendBtn.classList.add("loading-dots");

  try {
    const employeeId = employeeIdInput.value ? Number(employeeIdInput.value) : null;
    const res = await fetch(`${API_BASE}/chat`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ question, employeeId })
    });

    const data = await res.json();

    if (!res.ok) {
      throw new Error(data.message || "Something went wrong");
    }

    addMessage(data.answer, "bot", data.sources, data.toolUsed);
  } catch (err) {
    chatError.textContent = "Error: " + err.message;
    chatError.classList.remove("hidden");
  } finally {
    chatSendBtn.disabled = false;
    chatSendBtn.textContent = "Send";
    chatSendBtn.classList.remove("loading-dots");
  }
});

// ---------- Employees ----------
const employeeForm = document.getElementById("employeeForm");
const employeeTableBody = document.getElementById("employeeTableBody");
const employeeError = document.getElementById("employeeError");
const empIdField = document.getElementById("employeeId");
const empSubmitBtn = document.getElementById("empSubmitBtn");
const empCancelBtn = document.getElementById("empCancelBtn");

async function loadEmployees() {
  try {
    const res = await fetch(`${API_BASE}/employees`);
    const data = await res.json();
    employeeTableBody.innerHTML = "";
    data.forEach(emp => {
      const row = document.createElement("tr");
      row.innerHTML = `
        <td>${emp.id}</td>
        <td>${emp.name}</td>
        <td>${emp.email}</td>
        <td>${emp.department}</td>
        <td>${emp.designation}</td>
        <td>
          <button class="edit-btn" data-id="${emp.id}">Edit</button>
          <button class="delete-btn" data-id="${emp.id}">Delete</button>
        </td>`;
      employeeTableBody.appendChild(row);
    });

    employeeTableBody.querySelectorAll(".edit-btn").forEach(btn =>
      btn.addEventListener("click", () => startEdit(btn.dataset.id, data)));
    employeeTableBody.querySelectorAll(".delete-btn").forEach(btn =>
      btn.addEventListener("click", () => deleteEmployee(btn.dataset.id)));
  } catch (err) {
    showEmployeeError("Failed to load employees: " + err.message);
  }
}

function startEdit(id, employees) {
  const emp = employees.find(e => String(e.id) === String(id));
  if (!emp) return;
  empIdField.value = emp.id;
  document.getElementById("empName").value = emp.name;
  document.getElementById("empEmail").value = emp.email;
  document.getElementById("empDepartment").value = emp.department;
  document.getElementById("empDesignation").value = emp.designation;
  empSubmitBtn.textContent = "Update Employee";
  empCancelBtn.classList.remove("hidden");
}

function resetForm() {
  employeeForm.reset();
  empIdField.value = "";
  empSubmitBtn.textContent = "Add Employee";
  empCancelBtn.classList.add("hidden");
}

empCancelBtn.addEventListener("click", resetForm);

employeeForm.addEventListener("submit", async (e) => {
  e.preventDefault();
  employeeError.classList.add("hidden");

  const payload = {
    name: document.getElementById("empName").value.trim(),
    email: document.getElementById("empEmail").value.trim(),
    department: document.getElementById("empDepartment").value.trim(),
    designation: document.getElementById("empDesignation").value.trim()
  };

  const id = empIdField.value;
  const url = id ? `${API_BASE}/employees/${id}` : `${API_BASE}/employees`;
  const method = id ? "PUT" : "POST";

  try {
    const res = await fetch(url, {
      method,
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(payload)
    });
    const data = await res.json();
    if (!res.ok) {
      throw new Error(data.message || "Could not save employee");
    }
    resetForm();
    loadEmployees();
  } catch (err) {
    showEmployeeError(err.message);
  }
});

async function deleteEmployee(id) {
  if (!confirm("Delete this employee?")) return;
  try {
    const res = await fetch(`${API_BASE}/employees/${id}`, { method: "DELETE" });
    if (!res.ok && res.status !== 204) {
      const data = await res.json();
      throw new Error(data.message || "Could not delete employee");
    }
    loadEmployees();
  } catch (err) {
    showEmployeeError(err.message);
  }
}

function showEmployeeError(msg) {
  employeeError.textContent = msg;
  employeeError.classList.remove("hidden");
}

// ---------- Documents ----------
const uploadForm = document.getElementById("uploadForm");
const uploadStatus = document.getElementById("uploadStatus");
const uploadBtn = document.getElementById("uploadBtn");

uploadForm.addEventListener("submit", async (e) => {
  e.preventDefault();
  const fileInput = document.getElementById("pdfFile");
  if (!fileInput.files.length) return;

  const formData = new FormData();
  formData.append("file", fileInput.files[0]);

  uploadBtn.disabled = true;
  uploadBtn.textContent = "Processing";
  uploadStatus.classList.add("hidden");

  try {
    const res = await fetch(`${API_BASE}/documents/upload`, { method: "POST", body: formData });
    const data = await res.json();
    if (!res.ok) {
      throw new Error(data.message || "Upload failed");
    }
    uploadStatus.className = "status-banner";
    uploadStatus.textContent = `Uploaded "${data.fileName}" - ${data.chunksStored} chunks stored and embedded.`;
    uploadForm.reset();
  } catch (err) {
    uploadStatus.className = "error-banner";
    uploadStatus.textContent = "Error: " + err.message;
  } finally {
    uploadStatus.classList.remove("hidden");
    uploadBtn.disabled = false;
    uploadBtn.textContent = "Upload & Process";
  }
});

// ---------- Init ----------
loadEmployees();
addMessage("Hi! Ask me about HR policies, your leave balance, or your employee profile.", "bot");
