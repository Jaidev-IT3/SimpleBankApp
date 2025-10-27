// --- Java backend base URL ---
const BASE_URL = "http://localhost:8080";

async function createAccount() {
  const name = document.getElementById('accountName').value.trim();
  const password = prompt("Set a password:");
  if (name === '' || password === '') {
    alert('⚠️ Please enter both name and password.');
    return;
  }

  const res = await fetch(`${BASE_URL}/register?username=${name}&password=${password}`);
  const text = await res.text();
  alert(text);
}

async function login() {
  const name = document.getElementById('accountName').value.trim();
  const password = prompt("Enter password:");
  if (name === '' || password === '') {
    alert('⚠️ Enter name and password.');
    return;
  }

  const res = await fetch(`${BASE_URL}/login?username=${name}&password=${password}`);
  const text = await res.text();
  
  if (text.includes("✅")) {
    account = { name };
    showBankSection();
  }
  alert(text);
}

async function deposit() {
  const amount = parseFloat(document.getElementById('amount').value);
  if (isNaN(amount) || amount <= 0) {
    alert("⚠️ Invalid amount");
    return;
  }

  const res = await fetch(`${BASE_URL}/deposit?username=${account.name}&amount=${amount}`);
  const text = await res.text();
  alert(text);
  updateBalance();
  animateDeposit();
}

async function withdraw() {
  const amount = parseFloat(document.getElementById('amount').value);
  if (isNaN(amount) || amount <= 0) {
    alert("⚠️ Invalid amount");
    return;
  }

  const res = await fetch(`${BASE_URL}/withdraw?username=${account.name}&amount=${amount}`);
  const text = await res.text();
  alert(text);
  updateBalance();
}

async function updateBalance() {
  const res = await fetch(`${BASE_URL}/balance?username=${account.name}`);
  const text = await res.text();
  document.getElementById('balance').innerText = text.replace(/\D/g, '');
}

function showBankSection() {
  document.getElementById('bankSection').style.display = 'block';
  document.getElementById('welcome').innerText = `Welcome, ${account.name}!`;
  updateBalance();
}

function logout() {
  document.getElementById('bankSection').style.display = 'none';
  account = null;
  alert("👋 Logged out successfully.");
}

// Small animation on deposit
function animateDeposit() {
  const balance = document.getElementById('balance');
  balance.style.transition = 'transform 0.4s ease';
  balance.style.transform = 'scale(1.3)';
  setTimeout(() => {
    balance.style.transform = 'scale(1)';
  }, 400);
}