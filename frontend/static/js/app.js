document.addEventListener('DOMContentLoaded', function () {
  const toggleBtn = document.getElementById('sidebarToggle');
  const sidebar = document.getElementById('appSidebar');
  if (toggleBtn && sidebar) {
    const backdrop = document.createElement('div');
    backdrop.className = 'sidebar-backdrop';
    backdrop.setAttribute('aria-hidden', 'true');
    document.body.appendChild(backdrop);
    const closeMenu = function () { sidebar.classList.remove('open'); backdrop.classList.remove('show'); toggleBtn.setAttribute('aria-expanded', 'false'); };
    toggleBtn.setAttribute('aria-expanded', 'false');
    toggleBtn.addEventListener('click', function () {
      const isOpen = sidebar.classList.toggle('open');
      backdrop.classList.toggle('show', isOpen);
      toggleBtn.setAttribute('aria-expanded', String(isOpen));
    });
    backdrop.addEventListener('click', closeMenu);
    document.addEventListener('keydown', function (e) { if (e.key === 'Escape') closeMenu(); });
    window.addEventListener('resize', function () { if (window.innerWidth >= 992) closeMenu(); });
  }

  // One-click complaint reference copying makes support follow-ups easier.
  document.querySelectorAll('[data-copy-text]').forEach(function (button) {
    button.addEventListener('click', async function () {
      const value = button.getAttribute('data-copy-text') || '';
      if (!value) return;
      try {
        if (navigator.clipboard && window.isSecureContext) {
          await navigator.clipboard.writeText(value);
        } else {
          const helper = document.createElement('textarea');
          helper.value = value; helper.setAttribute('readonly', '');
          helper.style.position = 'fixed'; helper.style.opacity = '0';
          document.body.appendChild(helper); helper.select();
          const copied = document.execCommand('copy'); helper.remove();
          if (!copied) throw new Error('Clipboard unavailable');
        }
        showToast('Complaint reference copied: ' + value);
      } catch (err) {
        showToast('Could not copy automatically. Reference: ' + value);
      }
    });
  });

  function showToast(message) {
    let toast = document.querySelector('.cc-toast');
    if (!toast) { toast = document.createElement('div'); toast.className = 'cc-toast'; toast.setAttribute('role', 'status'); toast.setAttribute('aria-live', 'polite'); document.body.appendChild(toast); }
    toast.textContent = message;
    toast.classList.add('show');
    clearTimeout(toast._hideTimer);
    toast._hideTimer = setTimeout(function () { toast.classList.remove('show'); }, 2600);
  }

  document.querySelectorAll('[data-toggle-password]').forEach(function (btn) {
    btn.addEventListener('click', function () {
      const targetId = btn.getAttribute('data-toggle-password');
      const input = document.getElementById(targetId);
      if (input) {
        const isPwd = input.type === 'password';
        input.type = isPwd ? 'text' : 'password';
        if (btn.hasAttribute('data-toggle-icon')) {
          btn.setAttribute('aria-label', isPwd ? 'Hide password' : 'Show password');
          btn.classList.toggle('text-primary', isPwd);
        } else {
          btn.textContent = isPwd ? 'Hide' : 'Show';
        }
      }
    });
  });

  document.querySelectorAll('[data-char-counter]').forEach(function (el) {
    const counterId = el.getAttribute('data-char-counter');
    const counterEl = document.getElementById(counterId);
    if (counterEl) {
      const update = function () {
        counterEl.textContent = el.value.length + ' / ' + (el.maxLength > 0 ? el.maxLength : 5000);
      };
      el.addEventListener('input', update);
      update();
    }
  });

  const fileInput = document.getElementById('complaintImagesInput');
  const previewContainer = document.getElementById('imagePreviewContainer');
  const dropzone = document.getElementById('uploadDropzone');
  if (fileInput && previewContainer) {
    let selectedFiles = [];
    if (dropzone) {
      dropzone.addEventListener('click', function () { fileInput.click(); });
      dropzone.addEventListener('dragover', function (e) { e.preventDefault(); dropzone.classList.add('dragover'); });
      dropzone.addEventListener('dragleave', function () { dropzone.classList.remove('dragover'); });
      dropzone.addEventListener('drop', function (e) {
        e.preventDefault();
        dropzone.classList.remove('dragover');
        if (e.dataTransfer && e.dataTransfer.files) {
          addFiles(Array.from(e.dataTransfer.files));
        }
      });
    }
    fileInput.addEventListener('change', function () {
      addFiles(Array.from(fileInput.files));
    });

    function addFiles(incoming) {
      for (const f of incoming) {
        if (selectedFiles.length >= 5) {
          alert('Maximum 5 images allowed per complaint.');
          break;
        }
        if (f.size > 5 * 1024 * 1024) {
          alert(f.name + ' exceeds the 5 MB limit.');
          continue;
        }
        selectedFiles.push(f);
      }
      syncInputAndRender();
    }

    function syncInputAndRender() {
      const dt = new DataTransfer();
      selectedFiles.forEach(f => dt.items.add(f));
      fileInput.files = dt.files;

      previewContainer.innerHTML = '';
      selectedFiles.forEach((file, idx) => {
        const wrapper = document.createElement('div');
        wrapper.className = 'image-preview-item';
        const img = document.createElement('img');
        img.alt = file.name;
        const reader = new FileReader();
        reader.onload = function (ev) { img.src = ev.target.result; };
        reader.readAsDataURL(file);

        const removeBtn = document.createElement('button');
        removeBtn.type = 'button';
        removeBtn.className = 'image-remove-btn';
        removeBtn.textContent = '×';
        removeBtn.title = 'Remove image';
        removeBtn.addEventListener('click', function () {
          selectedFiles.splice(idx, 1);
          syncInputAndRender();
        });

        wrapper.appendChild(img);
        wrapper.appendChild(removeBtn);
        previewContainer.appendChild(wrapper);
      });
    }
  }

  const imgModal = document.getElementById('imageViewerModal');
  const modalImg = document.getElementById('modalPreviewImage');
  if (imgModal && modalImg) {
    document.querySelectorAll('[data-full-image]').forEach(function (thumb) {
      thumb.addEventListener('click', function () {
        modalImg.src = thumb.getAttribute('data-full-image');
      });
    });
  }

  const deptSelect = document.getElementById('assignDepartmentSelect');
  const empSelect = document.getElementById('assignEmployeeSelect');
  if (deptSelect && empSelect) {
    deptSelect.addEventListener('change', function () {
      const deptId = deptSelect.value;
      if (!deptId) {
        empSelect.innerHTML = '<option value="">Select employee</option>';
        return;
      }
      fetch('/admin/api/departments/' + encodeURIComponent(deptId) + '/employees')
        .then(r => r.json())
        .then(data => {
          empSelect.innerHTML = '<option value="">Select employee</option>';
          if (data.length === 0) {
            const opt = document.createElement('option');
            opt.value = '';
            opt.textContent = 'No active employees in this department';
            empSelect.appendChild(opt);
            return;
          }
          data.forEach(emp => {
            const opt = document.createElement('option');
            opt.value = emp.id;
            opt.textContent = emp.fullName + ' (' + emp.designation + ' - Active: ' + emp.workload + ')';
            empSelect.appendChild(opt);
          });
        })
        .catch(() => {});
    });
  }

  const notifDropdownBtn = document.getElementById('notifDropdownBtn');
  if (notifDropdownBtn) {
    function refreshNotifications() {
      fetch('/notifications/unread-summary')
        .then(r => r.ok ? r.json() : null)
        .then(data => {
          if (!data) return;
          const badge = document.getElementById('notifCountBadge');
          if (badge) {
            badge.textContent = data.unreadCount;
            badge.style.display = data.unreadCount > 0 ? 'grid' : 'none';
          }
          const list = document.getElementById('notifDropdownList');
          if (list && Array.isArray(data.items)) {
            if (data.items.length === 0) {
              list.innerHTML = '<div class="p-3 text-center text-secondary small">No notifications yet.</div>';
              return;
            }
            list.innerHTML = data.items.slice(0, 5).map(n =>
              '<a href="' + escapeHtml(n.targetUrl) + '" class="dropdown-item py-2 border-bottom text-wrap' + (n.read ? '' : ' bg-light fw-semibold') + '">' +
              '<div class="small">' + escapeHtml(n.title) + '</div>' +
              '<div class="text-secondary" style="font-size:11.5px">' + escapeHtml(n.message) + '</div>' +
              '</a>'
            ).join('');
          }
        })
        .catch(() => {});
    }
    refreshNotifications();
    setInterval(refreshNotifications, 30000);
  }

  // Password strength indicator
  document.querySelectorAll('[data-password-strength]').forEach(function (input) {
    const bar = document.getElementById(input.getAttribute('data-password-strength'));
    const label = document.getElementById(input.getAttribute('data-password-strength-label'));
    if (!bar) return;
    input.addEventListener('input', function () {
      const v = input.value;
      let score = 0;
      if (v.length >= 8) score++;
      if (/[A-Z]/.test(v) && /[a-z]/.test(v)) score++;
      if (/[0-9]/.test(v)) score++;
      if (/[^A-Za-z0-9]/.test(v)) score++;
      const colors = ['#E2E8F0', '#DC2626', '#B45309', '#2563EB', '#15803D'];
      const texts = ['', 'Weak', 'Fair', 'Good', 'Strong'];
      bar.style.width = (score * 25) + '%';
      bar.style.backgroundColor = colors[score];
      if (label) label.textContent = texts[score] || '';
    });
  });

  // Confirmation dialogs & loading state on submit
  document.querySelectorAll('form[data-confirm]').forEach(function (form) {
    form.addEventListener('submit', function (e) {
      if (!confirm(form.getAttribute('data-confirm'))) {
        e.preventDefault();
      }
    });
  });

  document.querySelectorAll('form[data-loading]').forEach(function (form) {
    form.addEventListener('submit', function () {
      const btn = form.querySelector('button[type="submit"]');
      if (btn && !btn.disabled) {
        btn.disabled = true;
        btn.dataset.origText = btn.textContent;
        btn.textContent = form.getAttribute('data-loading') || 'Processing...';
      }
    });
  });

  function escapeHtml(str) {
    const div = document.createElement('div');
    div.textContent = str || '';
    return div.innerHTML;
  }
});
