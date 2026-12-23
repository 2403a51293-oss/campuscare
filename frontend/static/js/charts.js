/**
 * Native HTML5 Canvas Charts (No external charting libraries)
 */
window.CampusCharts = (function () {
  const PALETTE = ['#2455E6', '#0EA5E9', '#16A34A', '#D97706', '#DC2626', '#7C3AED', '#667085', '#0D9488'];

  function drawBarChart(canvasId, labels, values, barColor) {
    const canvas = document.getElementById(canvasId);
    if (!canvas) return;
    const ctx = canvas.getContext('2d');
    const width = canvas.width = canvas.parentElement.clientWidth || 400;
    const height = canvas.height = 240;
    ctx.clearRect(0, 0, width, height);

    if (!labels || labels.length === 0) {
      drawEmpty(ctx, width, height, 'No data available');
      return;
    }

    const padL = 42, padR = 16, padT = 20, padB = 46;
    const chartW = width - padL - padR;
    const chartH = height - padT - padB;
    const maxVal = Math.max(...values, 1);

    ctx.strokeStyle = '#E2E8F0';
    ctx.lineWidth = 1;
    for (let i = 0; i <= 4; i++) {
      const y = padT + (chartH / 4) * i;
      ctx.beginPath();
      ctx.moveTo(padL, y);
      ctx.lineTo(width - padR, y);
      ctx.stroke();

      const tickVal = Math.round(maxVal - (maxVal / 4) * i);
      ctx.fillStyle = '#64748B';
      ctx.font = '11px Inter, sans-serif';
      ctx.textAlign = 'right';
      ctx.fillText(tickVal, padL - 6, y + 4);
    }

    const slotW = chartW / labels.length;
    const barW = Math.min(36, slotW * 0.55);

    labels.forEach((lbl, idx) => {
      const val = values[idx] || 0;
      const barH = (val / maxVal) * chartH;
      const x = padL + idx * slotW + (slotW - barW) / 2;
      const y = padT + chartH - barH;

      ctx.fillStyle = barColor || PALETTE[idx % PALETTE.length];
      ctx.fillRect(x, y, barW, barH);

      ctx.fillStyle = '#0F172A';
      ctx.font = '600 11px Inter, sans-serif';
      ctx.textAlign = 'center';
      ctx.fillText(val, x + barW / 2, y - 5);

      ctx.fillStyle = '#64748B';
      ctx.font = '10.5px Inter, sans-serif';
      const shortLbl = lbl.length > 10 ? lbl.slice(0, 9) + '…' : lbl;
      ctx.fillText(shortLbl, x + barW / 2, height - 18);
    });
  }

  function drawLineChart(canvasId, labels, values) {
    const canvas = document.getElementById(canvasId);
    if (!canvas) return;
    const ctx = canvas.getContext('2d');
    const width = canvas.width = canvas.parentElement.clientWidth || 400;
    const height = canvas.height = 240;
    ctx.clearRect(0, 0, width, height);

    if (!labels || labels.length === 0) {
      drawEmpty(ctx, width, height, 'No trend data available');
      return;
    }

    const padL = 42, padR = 36, padT = 20, padB = 40;
    const chartW = width - padL - padR;
    const chartH = height - padT - padB;
    const maxVal = Math.max(...values, 1);

    ctx.strokeStyle = '#E2E8F0';
    for (let i = 0; i <= 4; i++) {
      const y = padT + (chartH / 4) * i;
      ctx.beginPath();
      ctx.moveTo(padL, y);
      ctx.lineTo(width - padR, y);
      ctx.stroke();
    }

    const stepX = labels.length > 1 ? chartW / (labels.length - 1) : chartW;
    ctx.strokeStyle = '#1D4ED8';
    ctx.lineWidth = 2.5;
    ctx.beginPath();
    values.forEach((v, i) => {
      const x = padL + i * stepX;
      const y = padT + chartH - (v / maxVal) * chartH;
      if (i === 0) ctx.moveTo(x, y);
      else ctx.lineTo(x, y);
    });
    ctx.stroke();

    values.forEach((v, i) => {
      const x = padL + i * stepX;
      const y = padT + chartH - (v / maxVal) * chartH;
      ctx.fillStyle = '#1D4ED8';
      ctx.beginPath();
      ctx.arc(x, y, 4, 0, Math.PI * 2);
      ctx.fill();

      ctx.fillStyle = '#0F172A';
      ctx.font = '600 11px Inter, sans-serif';
      ctx.textAlign = 'center';
      ctx.fillText(v, x, y - 9);

      ctx.fillStyle = '#64748B';
      ctx.font = '10.5px Inter, sans-serif';
      ctx.fillText(labels[i], x, height - 14);
    });
  }

  function drawDonutChart(canvasId, labels, values) {
    const canvas = document.getElementById(canvasId);
    if (!canvas) return;
    const ctx = canvas.getContext('2d');
    const width = canvas.width = canvas.parentElement.clientWidth || 320;
    const height = canvas.height = 240;
    ctx.clearRect(0, 0, width, height);

    const total = values.reduce((a, b) => a + b, 0);
    if (total === 0) {
      drawEmpty(ctx, width, height, 'No records yet');
      return;
    }

    const cx = Math.min(width * 0.35, 110);
    const cy = height / 2;
    const radius = 74;
    let startAngle = -Math.PI / 2;

    values.forEach((v, i) => {
      const sliceAngle = (v / total) * Math.PI * 2;
      ctx.beginPath();
      ctx.moveTo(cx, cy);
      ctx.arc(cx, cy, radius, startAngle, startAngle + sliceAngle);
      ctx.closePath();
      ctx.fillStyle = PALETTE[i % PALETTE.length];
      ctx.fill();
      startAngle += sliceAngle;
    });

    ctx.beginPath();
    ctx.arc(cx, cy, radius * 0.55, 0, Math.PI * 2);
    ctx.fillStyle = '#FFFFFF';
    ctx.fill();

    ctx.fillStyle = '#0F172A';
    ctx.font = '700 16px Inter, sans-serif';
    ctx.textAlign = 'center';
    ctx.fillText(total, cx, cy + 5);

    const legendX = cx + radius + 24;
    labels.slice(0, 7).forEach((lbl, i) => {
      const ly = 36 + i * 26;
      ctx.fillStyle = PALETTE[i % PALETTE.length];
      ctx.fillRect(legendX, ly - 9, 10, 10);
      ctx.fillStyle = '#334155';
      ctx.font = '12px Inter, sans-serif';
      ctx.textAlign = 'left';
      ctx.fillText(lbl + ' (' + values[i] + ')', legendX + 16, ly);
    });
  }

  function drawEmpty(ctx, w, h, text) {
    ctx.fillStyle = '#94A3B8';
    ctx.font = '13px Inter, sans-serif';
    ctx.textAlign = 'center';
    ctx.fillText(text, w / 2, h / 2);
  }

  return { drawBarChart, drawLineChart, drawDonutChart };
})();
