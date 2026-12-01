import { initShowcasePage, setupToc } from "../lib/bootstrap.js";
import { statusChip } from "../lib/bootstrap.js";
import { bootLiveSpecimens, liveHostHtml, setLiveProps } from "../lib/live-specimen.js";
import patterns from "../data/patterns.json";

initShowcasePage("patterns");

/** Ejemplo con los componentes reales de Compose: el flujo entero del patrón. */
function demoHtml(p) {
  const d = p.demo;
  if (!d) return "";
  const c = d.choice;
  const props = { theme: "light", run: 0, ...(c ? { [c.prop]: c.options[0].value } : {}) };
  return `
      <h3 class="subsection-title">Ejemplo</h3>
      <p class="section-lead"><span class="live-badge">Compose real</span> ${d.hint}</p>
      <div class="playground__frame">
        <div class="playground__canvas">${liveHostHtml(d.specimen, props, { height: d.height, label: d.label })}</div>
        <div class="playground__controls">
          ${
            c
              ? `<label class="control"><span>${c.label}</span>
            <select data-choice="${c.prop}">${c.options.map((o) => `<option value="${o.value}">${o.label}</option>`).join("")}</select>
          </label>`
              : ""
          }
          ${d.reset ? `<button type="button" class="playground-reset" data-reset="${p.id}">Volver a empezar</button>` : ""}
          <label class="playground-check"><input type="checkbox" data-dark="${p.id}" /><span>Tema oscuro</span></label>
        </div>
      </div>`;
}

document.getElementById("page-header").innerHTML = `
  <p class="page-header__eyebrow">Patrones</p>
  <h1>Patrones de producto ${statusChip("draft")}</h1>
  <p class="page-header__lead">${patterns.lead}</p>
`;

document.getElementById("main").innerHTML = `
  ${patterns.patterns
    .map(
      (p) => `
    <section class="section" data-pattern="${p.id}">
      <h2 id="${p.id}">${p.name} ${statusChip(p.status)}</h2>
      <h3 class="subsection-title">Problema</h3>
      <p class="section-lead">${p.problem}</p>
      <h3 class="subsection-title">Solución</h3>
      <p class="section-lead">${p.solution}</p>
      ${demoHtml(p)}
      ${
        p.selection
          ? `
      <h3 class="subsection-title">${p.selection.title}</h3>
      ${(p.selection.paragraphs || []).map((para) => `<p class="section-lead">${para}</p>`).join("")}
      ${
        (p.selection.donts || []).length
          ? `<div class="guideline-col guideline-col--dont"><h3 class="subsection-title">Don't</h3><ul class="list-dos list-dos--dont">${p.selection.donts.map((d) => `<li>${d}</li>`).join("")}</ul></div>`
          : ""
      }`
          : ""
      }
      <h3 class="subsection-title">Componentes implicados</h3>
      <ul class="list-dos">${p.components.map((c) => `<li>${c}</li>`).join("")}</ul>
      ${p.screens ? `<p class="section-lead"><span class="header-meta">En la app: <code>${p.screens}</code></span></p>` : ""}
      ${p.ref ? `<p class="section-lead"><span class="header-meta">Detalle: <code>${p.ref}</code></span></p>` : ""}
    </section>`
    )
    .join("")}

  <section class="section">
    <h2 id="pendientes">Pendientes de documentar</h2>
    <p class="section-lead">
      Patrones que ya existen en la app pero no están escritos. Mientras no lo estén,
      cada pantalla los resuelve a su manera.
    </p>
    <ul class="list-dos">${patterns.pending.map((p) => `<li>${p}</li>`).join("")}</ul>
  </section>
`;

document.querySelectorAll("[data-pattern]").forEach((section) => {
  const host = section.querySelector("[data-mot-specimen]");
  if (!host) return;
  const dark = section.querySelector("[data-dark]");
  const reset = section.querySelector("[data-reset]");
  const choice = section.querySelector("[data-choice]");
  let run = 0;
  const sync = () =>
    setLiveProps(host, { theme: dark.checked ? "dark" : "light", run, ...(choice ? { [choice.dataset.choice]: choice.value } : {}) });
  dark.addEventListener("change", sync);
  choice?.addEventListener("change", sync);
  reset?.addEventListener("click", () => {
    run += 1;
    sync();
  });
});

bootLiveSpecimens();
setupToc();
