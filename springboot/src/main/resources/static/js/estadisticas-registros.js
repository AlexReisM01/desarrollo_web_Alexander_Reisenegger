const countElement = document.getElementById('registro-counts');
const chartCanvas = document.getElementById('registro-chart');

if (countElement && chartCanvas && window.Chart) {
  const vigenteCount = Number(countElement.dataset.vigentes);
  const eliminadoCount = Number(countElement.dataset.eliminados);

  new Chart(chartCanvas, {
    type: 'bar',
    data: {
      labels: ['Vigentes', 'Eliminados'],
      datasets: [{
        label: 'Total de registros',
        data: [vigenteCount, eliminadoCount],
        backgroundColor: ['#18785d', '#c34d3d'],
        borderRadius: 3,
        maxBarThickness: 120
      }]
    },
    options: {
      responsive: true,
      maintainAspectRatio: false,
      plugins: { legend: { display: false } },
      scales: { y: { beginAtZero: true, ticks: { precision: 0 } } }
    }
  });
}