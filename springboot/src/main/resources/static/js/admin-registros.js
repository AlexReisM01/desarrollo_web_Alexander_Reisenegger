const dialog = document.getElementById('eliminar-dialog');
const idInput = document.getElementById('registro-id');
const selectedRecord = document.getElementById('registro-seleccionado');
const reasonInput = document.getElementById('motivo');
const form = dialog.querySelector('form');

document.querySelectorAll('.delete-button[type="button"]').forEach((button) => {
  button.addEventListener('click', () => {
    idInput.value = button.dataset.id;
    selectedRecord.textContent = button.dataset.filename;
    reasonInput.value = '';
    dialog.showModal();
    reasonInput.focus();
  });
});

document.getElementById('cancelar-eliminacion').addEventListener('click', () => dialog.close());

if (form.dataset.invalid === 'true') {
  dialog.showModal();
  reasonInput.focus();
}