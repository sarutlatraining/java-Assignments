const MARK_FIELDS = ["stdm1marks", "stdm2marks", "stdm3marks"];
const TOTAL_MARKS = 300;

function validateStudentForm(form) {
  const errors = [];

  const id = form.stdid.value.trim();
  if (!/^[1-9][0-9]*$/.test(id)) {
    errors.push("Student ID must be a positive whole number.");
  }

  const name = form.stdname.value.trim();
  if (!/^[A-Za-z. ]{1,40}$/.test(name)) {
    errors.push("Name may contain only letters, spaces and dots (max 40 characters).");
  }

  const mobile = form.stdmobileno.value.trim();
  if (!/^[1-9][0-9]{9}$/.test(mobile)) {
    errors.push("Mobile number must be exactly 10 digits and not start with 0.");
  }

  const email = form.stdemailid.value.trim();
  if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email) || email.length > 50) {
    errors.push("Please enter a valid email address.");
  }

  MARK_FIELDS.forEach(function (field, index) {
    const value = form[field].value.trim();
    const mark = Number(value);
    if (value === "" || !Number.isInteger(mark) || mark < 0 || mark > 100) {
      errors.push("M" + (index + 1) + " marks must be a whole number between 0 and 100.");
    }
  });

  const box = document.getElementById("form-errors");
  if (errors.length > 0) {
    box.textContent = "";
    const list = document.createElement("ul");
    errors.forEach(function (message) {
      const item = document.createElement("li");
      item.textContent = message;
      list.appendChild(item);
    });
    box.appendChild(list);
    box.hidden = false;
    box.scrollIntoView({ behavior: "smooth", block: "center" });
    return false;
  }

  box.hidden = true;
  return true;
}

function gradeFor(percentage) {
  if (percentage > 75) return "A";
  if (percentage > 65) return "B";
  if (percentage > 55) return "C";
  if (percentage > 45) return "D";
  if (percentage > 35) return "E";
  return "F";
}

function updatePreview(form) {
  let total = 0;
  let complete = true;
  MARK_FIELDS.forEach(function (field) {
    const value = form[field].value.trim();
    const mark = Number(value);
    if (value === "" || !Number.isInteger(mark) || mark < 0 || mark > 100) {
      complete = false;
    } else {
      total += mark;
    }
  });

  const totalEl = document.getElementById("preview-total");
  const percentageEl = document.getElementById("preview-percentage");
  const gradeEl = document.getElementById("preview-grade");

  if (!complete || Number.isNaN(total)) {
    totalEl.textContent = "-";
    percentageEl.textContent = "-";
    gradeEl.textContent = "-";
    return;
  }

  const percentage = Math.round(total * 10000 / TOTAL_MARKS) / 100;
  totalEl.textContent = total + " / " + TOTAL_MARKS;
  percentageEl.textContent = percentage.toFixed(2) + "%";
  gradeEl.textContent = gradeFor(percentage);
}

function confirmDelete(form) {
  return confirm("Delete student " + form.dataset.name + "? This cannot be undone.");
}

function filterTable(text) {
  const table = document.getElementById("students");
  if (!table) return;
  const query = text.trim().toLowerCase();
  let visible = 0;
  table.querySelectorAll("tbody tr").forEach(function (row) {
    const match = row.textContent.toLowerCase().includes(query);
    row.hidden = !match;
    if (match) visible++;
  });
  document.getElementById("no-match").hidden = visible > 0;
}

document.addEventListener("DOMContentLoaded", function () {
  const form = document.querySelector("form.grid");
  if (!form) return;
  MARK_FIELDS.forEach(function (field) {
    form[field].addEventListener("input", function () { updatePreview(form); });
  });
  form.addEventListener("reset", function () {
    setTimeout(function () { updatePreview(form); }, 0);
  });
  updatePreview(form);
});
