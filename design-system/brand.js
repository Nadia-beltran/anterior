/*
 * brand.js — nombre de marca y binding para previews locales.
 * Cambiar BRAND_NAME en un solo lugar: todo elemento con [data-brand-name] se actualiza.
 * Sin dependencias, sin módulos, sin red.
 */
(function () {
  var BRAND_NAME = 'Estudio Sonrisa';

  window.TURNOS_BRAND = { name: BRAND_NAME };

  function applyBrandName() {
    var nodes = document.querySelectorAll('[data-brand-name]');
    for (var i = 0; i < nodes.length; i += 1) {
      nodes[i].textContent = BRAND_NAME;
    }
    document.title = document.title.replace(/\{brand\}/g, BRAND_NAME);
  }

  if (document.readyState === 'loading') {
    document.addEventListener('DOMContentLoaded', applyBrandName);
  } else {
    applyBrandName();
  }
})();
