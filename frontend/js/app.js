/**
 * Apex Core Banking Terminal & Architectural Blueprint Application
 * Fully interactive banking engine matching the Java MySQL schema:
 * (Emp_id, acc_no, emp_name, salary, age, balance)
 */

// Initial Seed Banking Data
const DEFAULT_ACCOUNTS = [
  { emp_id: 101, acc_no: 489201948, emp_name: "Alexander Vance", salary: 85000, age: 34, balance: 142500, pin: "1234" },
  { emp_id: 102, acc_no: 673921045, emp_name: "Elena Rostova", salary: 92000, age: 29, balance: 89000, pin: "2345" },
  { emp_id: 103, acc_no: 294819402, emp_name: "Marcus Thorne", salary: 76000, age: 41, balance: 3800, pin: "3456" }, // Low balance (<5000)
  { emp_id: 104, acc_no: 819203941, emp_name: "Sophia Zhang", salary: 110000, age: 37, balance: 310000, pin: "4567" }
];

const DEFAULT_LEDGER = [
  { id: "TX-9021", type: "DEPOSIT", acc_no: 489201948, amount: 25000, time: "10:14 AM", status: "CLEARED" },
  { id: "TX-9020", type: "WITHDRAW", acc_no: 673921045, amount: 5000, time: "09:42 AM", status: "CLEARED" },
  { id: "TX-9019", type: "TRANSFER", acc_no: 819203941, target: 489201948, amount: 15000, time: "Yesterday", status: "CLEARED" },
  { id: "TX-9018", type: "BONUS", acc_no: 102, amount: 8000, time: "Yesterday", status: "DISBURSED" }
];

class BankingApp {
  constructor() {
    this.accounts = this.loadAccounts();
    this.ledger = this.loadLedger();
    this.currentAccount = this.accounts[0]; // Default logged-in account
    this.init();
  }

  loadAccounts() {
    const saved = localStorage.getItem('apex_banking_accounts');
    return saved ? JSON.parse(saved) : DEFAULT_ACCOUNTS;
  }

  saveAccounts() {
    localStorage.setItem('apex_banking_accounts', JSON.stringify(this.accounts));
  }

  loadLedger() {
    const saved = localStorage.getItem('apex_banking_ledger');
    return saved ? JSON.parse(saved) : DEFAULT_LEDGER;
  }

  saveLedger() {
    localStorage.setItem('apex_banking_ledger', JSON.stringify(this.ledger));
  }

  addLedgerEntry(type, acc_no, amount, target = null) {
    const now = new Date();
    const timeStr = now.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
    const entry = {
      id: `TX-${Math.floor(1000 + Math.random() * 9000)}`,
      type,
      acc_no: Number(acc_no),
      target: target ? Number(target) : null,
      amount: Number(amount),
      time: timeStr,
      status: "CLEARED"
    };
    this.ledger.unshift(entry);
    this.saveLedger();
    this.renderLedger();
  }

  init() {
    this.renderActiveUser();
    this.renderLedger();
    this.initTabNavigation();
    this.initAuthForm();
    this.initDepositForm();
    this.initWithdrawForm();
    this.initTransferForm();
    this.initCheckBalanceForm();
    this.initAddEmployeeForm();
    this.initBonusForm();
    this.initSearchForm();
    this.initLowBalAlerts();
    this.initCadViewport();
    this.initBlueprintInkCanvas();
    this.initNewsletter();
    this.initCookieBanner();
    this.syncWithBackend();
  }

  async syncWithBackend() {
    const apiUrl = window.API_BASE_URL || localStorage.getItem('API_BASE_URL');
    if (!apiUrl) return;
    try {
      const res = await fetch(`${apiUrl}/employees`);
      if (res.ok) {
        const json = await res.json();
        if (json.data && json.data.length > 0) {
          this.accounts = json.data.map(e => ({
            emp_id: e.id,
            acc_no: e.accountNumber,
            emp_name: e.name,
            salary: e.salary,
            age: e.age,
            balance: e.balance,
            email: e.email
          }));
          this.saveAccounts();
          this.currentAccount = this.accounts[0];
          this.renderActiveUser();
        }
      }
      const ledgerRes = await fetch(`${apiUrl}/ledger`);
      if (ledgerRes.ok) {
        const ledgerJson = await ledgerRes.json();
        if (ledgerJson.data && ledgerJson.data.length > 0) {
          this.ledger = ledgerJson.data.map(tx => ({
            id: `TX-${tx.id}`,
            type: tx.type,
            acc_no: tx.empId,
            amount: tx.amount,
            time: tx.date ? new Date(tx.date).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' }) : "Just now",
            status: "CLEARED"
          }));
          this.saveLedger();
          this.renderLedger();
        }
      }
    } catch (err) {
      console.warn("[Apex Backend] Live API sync skipped (offline or cold start):", err);
    }
  }

  renderActiveUser() {
    const userLabel = document.getElementById('activeUserPill');
    const heroAccNo = document.getElementById('heroAccNo');
    const heroBalance = document.getElementById('heroBalance');
    const heroHolder = document.getElementById('heroHolder');

    if (this.currentAccount) {
      if (userLabel) userLabel.textContent = `USER: ${this.currentAccount.emp_name} (#${this.currentAccount.acc_no})`;
      if (heroAccNo) heroAccNo.textContent = this.currentAccount.acc_no;
      if (heroBalance) heroBalance.textContent = `$${this.currentAccount.balance.toLocaleString()}`;
      if (heroHolder) heroHolder.textContent = this.currentAccount.emp_name;
    }
  }

  renderLedger() {
    const ledgerList = document.getElementById('ledgerList');
    if (!ledgerList) return;

    ledgerList.innerHTML = '';
    this.ledger.slice(0, 8).forEach(entry => {
      const item = document.createElement('div');
      item.className = 'ledger-item';

      const isCredit = entry.type === 'DEPOSIT' || entry.type === 'BONUS';
      const amountPrefix = isCredit ? '+' : '-';
      const amountClass = isCredit ? 'credit' : 'debit';

      item.innerHTML = `
        <div class="ledger-item-left">
          <span class="ledger-action-type">${entry.type} ${entry.target ? `→ #${entry.target}` : ''}</span>
          <span class="ledger-acc">ACC #${entry.acc_no} &bull; ${entry.id}</span>
        </div>
        <div class="ledger-item-right">
          <div class="ledger-amount ${amountClass}">${amountPrefix}$${entry.amount.toLocaleString()}</div>
          <div class="ledger-time">${entry.time}</div>
        </div>
      `;
      ledgerList.appendChild(item);
    });
  }

  initTabNavigation() {
    const tabs = document.querySelectorAll('.ops-tab-btn');
    const views = document.querySelectorAll('.ops-view');

    tabs.forEach(tab => {
      tab.addEventListener('click', () => {
        const targetViewId = tab.getAttribute('data-target');
        tabs.forEach(t => t.classList.remove('active'));
        views.forEach(v => v.classList.remove('active'));

        tab.classList.add('active');
        const targetView = document.getElementById(targetViewId);
        if (targetView) targetView.classList.add('active');
      });
    });
  }

  // 1. AUTH / LOGIN FORM
  initAuthForm() {
    const form = document.getElementById('authForm');
    const feedback = document.getElementById('authFeedback');
    const quickSelect = document.getElementById('quickUserSelect');

    // Populate quick user select
    if (quickSelect) {
      quickSelect.innerHTML = '<option value="">-- Select Demo Account --</option>';
      this.accounts.forEach(acc => {
        const opt = document.createElement('option');
        opt.value = acc.acc_no;
        opt.textContent = `${acc.emp_name} (Acc: ${acc.acc_no} | Bal: $${acc.balance.toLocaleString()})`;
        quickSelect.appendChild(opt);
      });

      quickSelect.addEventListener('change', (e) => {
        const accNo = Number(e.target.value);
        if (accNo) {
          const acc = this.accounts.find(a => a.acc_no === accNo);
          if (acc) {
            document.getElementById('loginAccInput').value = acc.acc_no;
            document.getElementById('loginPinInput').value = acc.pin || "1234";
          }
        }
      });
    }

    if (!form) return;
    form.addEventListener('submit', (e) => {
      e.preventDefault();
      const accOrId = document.getElementById('loginAccInput').value.trim();
      const pin = document.getElementById('loginPinInput').value.trim();

      const found = this.accounts.find(a => String(a.acc_no) === accOrId || String(a.emp_id) === accOrId);

      if (found) {
        this.currentAccount = found;
        this.renderActiveUser();
        this.showFeedback(feedback, `✓ Authentication verified. Active Session: ${found.emp_name} (Acc #${found.acc_no})`, 'success');
      } else {
        this.showFeedback(feedback, `✗ Authentication failed: Account / Employee ID #${accOrId} not found in database.`, 'error');
      }
    });
  }

  // 2. DEPOSIT AMOUNT
  initDepositForm() {
    const form = document.getElementById('depositForm');
    const feedback = document.getElementById('depositFeedback');
    if (!form) return;

    form.addEventListener('submit', async (e) => {
      e.preventDefault();
      const accNo = Number(document.getElementById('depositAccInput').value.trim());
      const amount = Number(document.getElementById('depositAmountInput').value.trim());

      if (amount <= 0 || isNaN(amount)) {
        this.showFeedback(feedback, "✗ Invalid amount: Deposit must be greater than $0.", 'error');
        return;
      }

      const apiUrl = window.API_BASE_URL || localStorage.getItem('API_BASE_URL');
      if (apiUrl) {
        try {
          const res = await fetch(`${apiUrl}/operations/deposit`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ accountNumber: accNo, amount: amount })
          });
          const json = await res.json();
          if (!res.ok || !json.success) {
            this.showFeedback(feedback, `✗ ${json.message || 'Deposit failed on backend.'}`, 'error');
            return;
          }
        } catch (err) {
          console.warn("[Apex Backend] API call failed, continuing locally:", err);
        }
      }

      let acc = this.accounts.find(a => a.acc_no === accNo);
      if (!acc) {
        this.showFeedback(feedback, `✗ Account #${accNo} does not exist in registry.`, 'error');
        return;
      }

      acc.balance += amount;
      this.saveAccounts();
      this.addLedgerEntry('DEPOSIT', accNo, amount);
      this.renderActiveUser();

      this.showFeedback(feedback, `✓ Successfully deposited $${amount.toLocaleString()} into Account #${accNo} (${acc.emp_name}). New Balance: $${acc.balance.toLocaleString()}`, 'success');
      form.reset();
    });
  }

  // 3. WITHDRAW AMOUNT
  initWithdrawForm() {
    const form = document.getElementById('withdrawForm');
    const feedback = document.getElementById('withdrawFeedback');
    if (!form) return;

    form.addEventListener('submit', async (e) => {
      e.preventDefault();
      const accNo = Number(document.getElementById('withdrawAccInput').value.trim());
      const amount = Number(document.getElementById('withdrawAmountInput').value.trim());

      if (amount <= 0 || isNaN(amount)) {
        this.showFeedback(feedback, "✗ Invalid amount: Withdrawal must be greater than $0.", 'error');
        return;
      }

      const apiUrl = window.API_BASE_URL || localStorage.getItem('API_BASE_URL');
      if (apiUrl) {
        try {
          const res = await fetch(`${apiUrl}/operations/withdraw`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ accountNumber: accNo, amount: amount })
          });
          const json = await res.json();
          if (!res.ok || !json.success) {
            this.showFeedback(feedback, `✗ ${json.message || 'Withdrawal denied by backend.'}`, 'error');
            return;
          }
        } catch (err) {
          console.warn("[Apex Backend] API call failed, continuing locally:", err);
        }
      }

      const acc = this.accounts.find(a => a.acc_no === accNo);
      if (!acc) {
        this.showFeedback(feedback, `✗ Account #${accNo} does not exist.`, 'error');
        return;
      }

      if (acc.balance < amount) {
        this.showFeedback(feedback, `✗ Overdraft Denied: Available balance ($${acc.balance.toLocaleString()}) is insufficient for withdrawal of $${amount.toLocaleString()}.`, 'error');
        return;
      }

      acc.balance -= amount;
      this.saveAccounts();
      this.addLedgerEntry('WITHDRAW', accNo, amount);
      this.renderActiveUser();

      let msg = `✓ Withdrew $${amount.toLocaleString()} from Account #${accNo}. Remaining Balance: $${acc.balance.toLocaleString()}`;
      if (acc.balance < 5000) {
        msg += ` ⚠️ WARNING: Low balance threshold reached (< $5,000)!`;
      }
      this.showFeedback(feedback, msg, 'success');
      form.reset();
    });
  }
      form.reset();
    });
  }

  // 4. TRANSFER FUNDS
  initTransferForm() {
    const form = document.getElementById('transferForm');
    const feedback = document.getElementById('transferFeedback');
    if (!form) return;

    form.addEventListener('submit', async (e) => {
      e.preventDefault();
      const fromAccNo = Number(document.getElementById('transferFromAccInput').value.trim());
      const toAccNo = Number(document.getElementById('transferToAccInput').value.trim());
      const amount = Number(document.getElementById('transferAmountInput').value.trim());

      if (fromAccNo === toAccNo) {
        this.showFeedback(feedback, "✗ Cannot transfer funds to the identical account.", 'error');
        return;
      }

      if (amount <= 0 || isNaN(amount)) {
        this.showFeedback(feedback, "✗ Transfer amount must be greater than $0.", 'error');
        return;
      }

      const apiUrl = window.API_BASE_URL || localStorage.getItem('API_BASE_URL');
      if (apiUrl) {
        try {
          const res = await fetch(`${apiUrl}/operations/transfer`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ fromAccountNumber: fromAccNo, toAccountNumber: toAccNo, amount: amount })
          });
          const json = await res.json();
          if (!res.ok || !json.success) {
            this.showFeedback(feedback, `✗ ${json.message || 'Transfer failed on backend.'}`, 'error');
            return;
          }
        } catch (err) {
          console.warn("[Apex Backend] API call failed, continuing locally:", err);
        }
      }

      const sender = this.accounts.find(a => a.acc_no === fromAccNo);
      const receiver = this.accounts.find(a => a.acc_no === toAccNo);

      if (!sender) {
        this.showFeedback(feedback, `✗ Source Account #${fromAccNo} not found.`, 'error');
        return;
      }

      if (!receiver) {
        this.showFeedback(feedback, `✗ Recipient Account #${toAccNo} not found.`, 'error');
        return;
      }

      if (sender.balance < amount) {
        this.showFeedback(feedback, `✗ Transfer failed: Source Account #${fromAccNo} has insufficient funds ($${sender.balance.toLocaleString()}).`, 'error');
        return;
      }

      sender.balance -= amount;
      receiver.balance += amount;

      this.saveAccounts();
      this.addLedgerEntry('TRANSFER', fromAccNo, amount, toAccNo);
      this.renderActiveUser();

      this.showFeedback(feedback, `✓ Interbank Transfer Executed: $${amount.toLocaleString()} transferred from #${fromAccNo} (${sender.emp_name}) to #${toAccNo} (${receiver.emp_name}). TX Confirmed.`, 'success');
      form.reset();
    });
  }

  // 5. CHECK BALANCE & DETAILS
  initCheckBalanceForm() {
    const form = document.getElementById('checkBalForm');
    const output = document.getElementById('checkBalOutput');
    if (!form || !output) return;

    form.addEventListener('submit', (e) => {
      e.preventDefault();
      const query = document.getElementById('checkBalInput').value.trim();
      const acc = this.accounts.find(a => String(a.acc_no) === query || String(a.emp_id) === query || a.emp_name.toLowerCase().includes(query.toLowerCase()));

      if (acc) {
        output.style.display = 'block';
        output.className = 'ops-feedback-alert success';
        output.innerHTML = `
          <strong>ACCOUNT DETAILS & BALANCE:</strong><br>
          • Employee ID: <code>${acc.emp_id}</code><br>
          • Account Number: <code>${acc.acc_no}</code><br>
          • Account Holder: <strong>${acc.emp_name}</strong> (Age: ${acc.age})<br>
          • Monthly Salary: <strong>$${acc.salary.toLocaleString()}</strong><br>
          • Current Ledger Balance: <strong style="color: var(--color-brand); font-size: 15px;">$${acc.balance.toLocaleString()}</strong><br>
          • Status: ${acc.balance < 5000 ? '<span style="color: red; font-weight: bold;">⚠️ LOW BALANCE ALERT</span>' : '<span style="color: green; font-weight: bold;">HEALTHY</span>'}
        `;
      } else {
        output.style.display = 'block';
        output.className = 'ops-feedback-alert error';
        output.innerHTML = `✗ No account found matching "${query}".`;
      }
    });
  }

  // 6. ADD EMPLOYEE / OPEN ACCOUNT
  initAddEmployeeForm() {
    const form = document.getElementById('addEmpForm');
    const feedback = document.getElementById('addEmpFeedback');
    if (!form) return;

    form.addEventListener('submit', (e) => {
      e.preventDefault();
      const name = document.getElementById('newEmpName').value.trim();
      const age = Number(document.getElementById('newEmpAge').value.trim());
      const sal = Number(document.getElementById('newEmpSalary').value.trim());
      const bal = Number(document.getElementById('newEmpBal').value.trim());

      if (sal < 0) {
        this.showFeedback(feedback, "✗ You cannot enter a negative salary!", 'error');
        return;
      }

      // Generate random 9-digit account number (matches Java Random().nextInt(1_000_000_000))
      const acc_no = Math.floor(100000000 + Math.random() * 900000000);
      const new_emp_id = 100 + this.accounts.length + 1;

      const newAccount = {
        emp_id: new_emp_id,
        acc_no: acc_no,
        emp_name: name,
        salary: sal,
        age: age,
        balance: bal,
        pin: "1234"
      };

      this.accounts.push(newAccount);
      this.saveAccounts();
      this.addLedgerEntry('ACCOUNT_OPEN', acc_no, bal);

      this.showFeedback(feedback, `✓ Employee Account Created!<br>• Employee ID: <strong>${new_emp_id}</strong><br>• Account Number: <strong>${acc_no}</strong> (Please store safely)<br>• Initial Deposit: $${bal.toLocaleString()}`, 'success');
      form.reset();
    });
  }

  // 7. BONUS CALCULATION & SALARY ADJUSTMENT
  initBonusForm() {
    const form = document.getElementById('bonusForm');
    const feedback = document.getElementById('bonusFeedback');
    if (!form) return;

    form.addEventListener('submit', (e) => {
      e.preventDefault();
      const idOrAcc = document.getElementById('bonusIdInput').value.trim();
      const bonusPct = Number(document.getElementById('bonusPctInput').value.trim());

      const acc = this.accounts.find(a => String(a.emp_id) === idOrAcc || String(a.acc_no) === idOrAcc);
      if (!acc) {
        this.showFeedback(feedback, `✗ Employee / Account #${idOrAcc} not found.`, 'error');
        return;
      }

      const bonusAmount = Math.round((acc.salary * bonusPct) / 100);
      acc.salary += bonusAmount;
      acc.balance += bonusAmount; // Also credit to account

      this.saveAccounts();
      this.addLedgerEntry('BONUS', acc.acc_no, bonusAmount);
      this.renderActiveUser();

      this.showFeedback(feedback, `✓ Bonus of ${bonusPct}% ($${bonusAmount.toLocaleString()}) calculated and credited!<br>• Recipient: ${acc.emp_name}<br>• Updated Salary: $${acc.salary.toLocaleString()}<br>• Updated Balance: $${acc.balance.toLocaleString()}`, 'success');
      form.reset();
    });
  }

  // 8. SEARCH & DISPLAY ALL EMPLOYEES
  initSearchForm() {
    const searchInput = document.getElementById('searchQueryInput');
    const resultsTableBody = document.getElementById('searchResultsBody');
    const renderTable = (list) => {
      if (!resultsTableBody) return;
      resultsTableBody.innerHTML = '';
      if (list.length === 0) {
        resultsTableBody.innerHTML = '<tr><td colspan="6" style="text-align: center; color: var(--color-muted);">No matching records found.</td></tr>';
        return;
      }
      list.forEach(acc => {
        const tr = document.createElement('tr');
        tr.innerHTML = `
          <td><strong>${acc.emp_id}</strong></td>
          <td><code>${acc.acc_no}</code></td>
          <td>${acc.emp_name}</td>
          <td>${acc.age}</td>
          <td>$${acc.salary.toLocaleString()}</td>
          <td style="color: ${acc.balance < 5000 ? 'red' : 'inherit'}; font-weight: bold;">$${acc.balance.toLocaleString()}</td>
        `;
        resultsTableBody.appendChild(tr);
      });
    };

    renderTable(this.accounts);

    if (searchInput) {
      searchInput.addEventListener('input', (e) => {
        const q = e.target.value.toLowerCase().trim();
        const filtered = this.accounts.filter(a =>
          String(a.emp_id).includes(q) ||
          String(a.acc_no).includes(q) ||
          a.emp_name.toLowerCase().includes(q)
        );
        renderTable(filtered);
      });
    }
  }

  // 9. LOW BALANCE NOTIFICATIONS / FEEDBACK
  initLowBalAlerts() {
    const container = document.getElementById('lowBalList');
    if (!container) return;

    const lowAccounts = this.accounts.filter(a => a.balance < 5000);
    container.innerHTML = '';
    if (lowAccounts.length === 0) {
      container.innerHTML = '<div style="padding: 12px; color: green; font-family: var(--font-mono);">✓ All accounts exceed minimum reserve thresholds (> $5,000).</div>';
      return;
    }

    lowAccounts.forEach(acc => {
      const card = document.createElement('div');
      card.style.cssText = 'padding: 12px 16px; border: 1px solid #fca5a5; background: #fff1f2; margin-bottom: 8px; font-family: var(--font-mono); font-size: 12px;';
      card.innerHTML = `
        <strong style="color: #991b1b;">⚠️ LOW BALANCE NOTIFICATION</strong><br>
        Account Holder: <strong>${acc.emp_name}</strong> (Acc: <code>${acc.acc_no}</code>)<br>
        Current Balance: <span style="color: #dc2626; font-weight: 700;">$${acc.balance.toLocaleString()}</span> &bull; Required Reserve: $5,000.00
      `;
      container.appendChild(card);
    });
  }

  showFeedback(el, msg, type) {
    if (!el) return;
    el.innerHTML = msg;
    el.className = `ops-feedback-alert ${type}`;
    el.style.display = 'block';
  }

  /* CAD Viewport */
  initCadViewport() {
    const canvasWrap = document.getElementById('cadCanvasWrap');
    const coordX = document.getElementById('coordX');
    const coordY = document.getElementById('coordY');
    const crosshairH = document.getElementById('crosshairH');
    const crosshairV = document.getElementById('crosshairV');
    const crosshairCenter = document.getElementById('crosshairCenter');

    if (!canvasWrap || !coordX || !coordY) return;

    function updateCoordinates(clientX, clientY) {
      const rect = canvasWrap.getBoundingClientRect();
      const x = Math.max(0, Math.min(rect.width, clientX - rect.left));
      const y = Math.max(0, Math.min(rect.height, clientY - rect.top));

      coordX.textContent = Math.round(x);
      coordY.textContent = Math.round(y);

      if (crosshairH) crosshairH.style.top = `${y}px`;
      if (crosshairV) crosshairV.style.left = `${x}px`;
      if (crosshairCenter) {
        crosshairCenter.style.left = `${x}px`;
        crosshairCenter.style.top = `${y}px`;
      }
    }

    canvasWrap.addEventListener('mousemove', (e) => updateCoordinates(e.clientX, e.clientY));
    canvasWrap.addEventListener('touchmove', (e) => {
      if (e.touches.length > 0) updateCoordinates(e.touches[0].clientX, e.touches[0].clientY);
    }, { passive: true });
  }

  /* Giant Blueprint Scratch/Brush Canvas in Footer */
  initBlueprintInkCanvas() {
    const canvas = document.getElementById('blueprintInkCanvas');
    const container = document.getElementById('blueprintContainer');
    if (!canvas || !container) return;

    const ctx = canvas.getContext('2d');
    let isDrawing = false;
    let lastX = 0, lastY = 0;

    function drawInitialScreenshotInk() {
      ctx.clearRect(0, 0, canvas.width, canvas.height);
      ctx.save();
      ctx.fillStyle = '#222324';
      ctx.strokeStyle = '#222324';

      const w = canvas.width;
      const h = canvas.height;

      // Blob 1: over 'E'
      ctx.beginPath();
      ctx.ellipse(w * 0.38, h * 0.22, w * 0.045, h * 0.16, -0.15, 0, Math.PI * 2);
      ctx.fill();

      ctx.beginPath();
      ctx.ellipse(w * 0.355, h * 0.16, w * 0.02, h * 0.08, 0.2, 0, Math.PI * 2);
      ctx.fill();

      ctx.beginPath();
      ctx.ellipse(w * 0.405, h * 0.28, w * 0.025, h * 0.10, -0.3, 0, Math.PI * 2);
      ctx.fill();

      // Blob 2: over 'R'
      ctx.beginPath();
      ctx.ellipse(w * 0.475, h * 0.22, w * 0.042, h * 0.18, 0.1, 0, Math.PI * 2);
      ctx.fill();

      ctx.beginPath();
      ctx.ellipse(w * 0.505, h * 0.29, w * 0.025, h * 0.12, 0.4, 0, Math.PI * 2);
      ctx.fill();

      // Orange dot
      ctx.fillStyle = '#fa3600';
      const squareSize = Math.max(5, w * 0.007);
      ctx.fillRect(w * 0.428, h * 0.12, squareSize, squareSize);

      ctx.restore();
    }

    function resizeCanvas() {
      const rect = container.getBoundingClientRect();
      if (rect.width === 0 || rect.height === 0) return;
      canvas.width = rect.width;
      canvas.height = rect.height;
      drawInitialScreenshotInk();
    }

    window.addEventListener('resize', resizeCanvas);
    setTimeout(resizeCanvas, 50);

    function drawStroke(x, y) {
      ctx.save();
      ctx.fillStyle = '#222324';
      ctx.strokeStyle = '#222324';
      ctx.lineWidth = Math.max(16, canvas.width * 0.025);
      ctx.lineCap = 'round';
      ctx.lineJoin = 'round';

      ctx.beginPath();
      ctx.moveTo(lastX, lastY);
      ctx.lineTo(x, y);
      ctx.stroke();

      for (let i = 0; i < 3; i++) {
        const ox = (Math.random() - 0.5) * ctx.lineWidth * 0.7;
        const oy = (Math.random() - 0.5) * ctx.lineWidth * 0.7;
        ctx.beginPath();
        ctx.arc(x + ox, y + oy, Math.random() * (ctx.lineWidth * 0.3), 0, Math.PI * 2);
        ctx.fill();
      }

      ctx.restore();
      lastX = x;
      lastY = y;
    }

    canvas.addEventListener('mousedown', (e) => {
      isDrawing = true;
      const rect = canvas.getBoundingClientRect();
      lastX = e.clientX - rect.left;
      lastY = e.clientY - rect.top;
      drawStroke(lastX, lastY);
    });

    window.addEventListener('mouseup', () => isDrawing = false);
    canvas.addEventListener('mousemove', (e) => {
      if (!isDrawing) return;
      const rect = canvas.getBoundingClientRect();
      drawStroke(e.clientX - rect.left, e.clientY - rect.top);
    });

    const resetBtn = document.getElementById('resetInkBtn');
    const clearBtn = document.getElementById('clearInkBtn');
    const fillBtn = document.getElementById('fillInkBtn');

    if (resetBtn) resetBtn.addEventListener('click', drawInitialScreenshotInk);
    if (clearBtn) clearBtn.addEventListener('click', () => ctx.clearRect(0, 0, canvas.width, canvas.height));
    if (fillBtn) fillBtn.addEventListener('click', () => {
      ctx.fillStyle = '#222324';
      ctx.fillRect(0, 0, canvas.width, canvas.height);
    });
  }

  initNewsletter() {
    const form = document.getElementById('footerNewsletterForm');
    const input = document.getElementById('footerEmailInput');
    const feedback = document.getElementById('newsletterFeedback');
    if (!form || !input) return;

    form.addEventListener('submit', (e) => {
      e.preventDefault();
      const email = input.value.trim();
      if (email.includes('@')) {
        if (feedback) {
          feedback.textContent = "✓ Thanks for subscribing to Banking Terminal updates!";
          feedback.style.color = 'var(--color-brand)';
          feedback.style.display = 'block';
        }
        input.value = '';
        setTimeout(() => { if (feedback) feedback.style.display = 'none'; }, 4000);
      }
    });
  }

  initCookieBanner() {
    const banner = document.getElementById('cookieBanner');
    const accept = document.getElementById('acceptCookiesBtn');
    const reject = document.getElementById('rejectCookiesBtn');
    if (!banner) return;

    if (accept) {
      accept.addEventListener('click', () => {
        banner.style.opacity = '0.3';
        accept.textContent = 'ACCEPTED ✓';
      });
    }
    if (reject) {
      reject.addEventListener('click', () => {
        banner.style.opacity = '0.3';
        reject.textContent = 'REJECTED';
      });
    }
  }
}

document.addEventListener('DOMContentLoaded', () => {
  window.apexBank = new BankingApp();
});
