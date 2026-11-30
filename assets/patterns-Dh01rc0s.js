import{i as t,a as r,d as c}from"./bootstrap-Btt9Cv-2.js";import{b as d,l as u,s as p}from"./live-specimen-D9K65HgJ.js";const m="Un patrón resuelve un problema recurrente combinando componentes que ya existen. Si algo se puede resolver con un componente suelto, no es un patrón.",h=[{id:"home-filter-menu",name:"Home · menú de filtros y orden",status:"ready",problem:"Filtrar y ordenar la lista de viajes sin ocupar espacio permanente en una pantalla que ya tiene búsqueda.",solution:"Search bar con icono <code>tune</code>; al pulsarlo se abre un Menu con dos grupos (Mostrar y Ordenar). Pulsar una fila aplica el filtro y cierra el menú.",selection:{title:"Qué icono marca la opción activa",paragraphs:["En este menú la marca es <code>check</code>, a la izquierda. Todas las filas reservan la misma caja de 20 dp, también las que no están activas, para que los textos alineen.","<code>chevron_right</code> significaría que la fila abre un submenú. Aquí no hay submenú: pulsar cierra y aplica. Un radio (<code>radio_button_checked</code>) es el control de un formulario que sigue abierto; no es este patrón."],donts:["No poner <code>chevron_right</code> en una fila que no abre otro nivel.","No usar <code>radio_button_checked</code> para marcar la opción activa de este menú."]},components:['<a href="components/search-bar.html">Search bar</a>','<a href="components/menu.html">Menu</a>',"Filter chip (no se usa aquí)"],ref:"docs/design-system/patterns/home-filter-menu.md",demo:{specimen:"search-bar/playground",height:520,label:"Barra de búsqueda y menú de Home reales",hint:"Pulsa el botón de filtros del final de la barra: abre el menú real con sus dos grupos. Al elegir una opción, el menú se cierra."}},{id:"delete-archive",name:"Eliminar y archivar",status:"in-review",problem:"Eliminar se puede hacer desde dos sitios: con un gesto rápido en una fila de la lista, donde es fácil equivocarse, o desde dentro del elemento, con un botón que hay que buscar a propósito. Quien elimina tiene que poder rectificar o, si no se puede, saberlo antes.",solution:"La regla depende de dónde se elimina. <strong>Desde una fila de una lista</strong> (deslizar o menú ⋮): ninguna acción pide confirmación; la fila sale de la lista al momento y un snackbar lo dice («Documento eliminado», ««IB 3254 · Madrid → Barcelona» archivado») con «Deshacer». El borrado definitivo, que se lleva el archivo del dispositivo, espera a que el snackbar se cierre sin pulsar «Deshacer». <strong>Desde dentro del elemento</strong> (Editar viaje, detalle de un documento, recuerdo del Diario): un diálogo pide confirmación y avisa de que no se puede deshacer; al confirmar, la pantalla se cierra.",demo:{specimen:"patterns/delete-archive",height:300,label:"Eliminar y archivar un documento de Wallet, con los componentes reales",hint:"Es una fila real de Wallet. Deslízala hacia la izquierda para eliminar o hacia la derecha para archivar, o usa el menú ⋮. Pulsa «Deshacer» en el snackbar para recuperarla.",reset:!0},selection:{title:"Por qué cambia según el sitio",paragraphs:["En la fila, eliminar es un gesto rápido y el error es fácil: «Deshacer» lo arregla sin interrumpir. Dentro del elemento, eliminar es una decisión buscada y la pantalla se cierra al borrar: el aviso va antes, en el diálogo, y no un «Deshacer» en otra pantalla.","Los viajes de Home siguen la misma regla: «Viaje eliminado» y ««nombre del viaje» archivado», los dos con «Deshacer»; desde Editar viaje, el diálogo «¿Eliminar viaje?»."],donts:["No pedir confirmación con un diálogo al eliminar o archivar desde una fila: se puede deshacer.","No borrar de verdad mientras el snackbar sigue ofreciendo «Deshacer».","No ofrecer «Deshacer» en otra pantalla después de eliminar desde dentro del elemento."]},components:['<a href="components/swipeable-list-row.html">Swipeable list row</a>','<a href="components/list-item.html">List item</a>','<a href="components/snackbar.html">Snackbar</a>','<a href="components/basic-dialog.html">Basic dialog</a>'],screens:"TripDetailScreen y TripListScreen (filas) · EditTripScreen, WalletDetailScreen y JournalDetailScreen (dentro del elemento)"}],b=["Formulario de gasto (campo + validación + guardar)","Estado vacío de lista"],s={lead:m,patterns:h,pending:b};t("patterns");function g(e){const a=e.demo;return a?`
      <h3 class="subsection-title">Ejemplo</h3>
      <p class="section-lead"><span class="live-badge">Compose real</span> ${a.hint}</p>
      <div class="playground__frame">
        <div class="playground__canvas">${u(a.specimen,{theme:"light",run:0},{height:a.height,label:a.label})}</div>
        <div class="playground__controls">
          ${a.reset?`<button type="button" class="playground-reset" data-reset="${e.id}">Volver a empezar</button>`:""}
          <label class="playground-check"><input type="checkbox" data-dark="${e.id}" /><span>Tema oscuro</span></label>
        </div>
      </div>`:""}document.getElementById("page-header").innerHTML=`
  <p class="page-header__eyebrow">Patrones</p>
  <h1>Patrones de producto ${r("draft")}</h1>
  <p class="page-header__lead">${s.lead}</p>
`;document.getElementById("main").innerHTML=`
  ${s.patterns.map(e=>`
    <section class="section" data-pattern="${e.id}">
      <h2 id="${e.id}">${e.name} ${r(e.status)}</h2>
      <h3 class="subsection-title">Problema</h3>
      <p class="section-lead">${e.problem}</p>
      <h3 class="subsection-title">Solución</h3>
      <p class="section-lead">${e.solution}</p>
      ${g(e)}
      ${e.selection?`
      <h3 class="subsection-title">${e.selection.title}</h3>
      ${(e.selection.paragraphs||[]).map(a=>`<p class="section-lead">${a}</p>`).join("")}
      ${(e.selection.donts||[]).length?`<div class="guideline-col guideline-col--dont"><h3 class="subsection-title">Don't</h3><ul class="list-dos list-dos--dont">${e.selection.donts.map(a=>`<li>${a}</li>`).join("")}</ul></div>`:""}`:""}
      <h3 class="subsection-title">Componentes implicados</h3>
      <ul class="list-dos">${e.components.map(a=>`<li>${a}</li>`).join("")}</ul>
      ${e.screens?`<p class="section-lead"><span class="header-meta">En la app: <code>${e.screens}</code></span></p>`:""}
      ${e.ref?`<p class="section-lead"><span class="header-meta">Detalle: <code>${e.ref}</code></span></p>`:""}
    </section>`).join("")}

  <section class="section">
    <h2 id="pendientes">Pendientes de documentar</h2>
    <p class="section-lead">
      Patrones que ya existen en la app pero no están escritos. Mientras no lo estén,
      cada pantalla los resuelve a su manera.
    </p>
    <ul class="list-dos">${s.pending.map(e=>`<li>${e}</li>`).join("")}</ul>
  </section>
`;document.querySelectorAll("[data-pattern]").forEach(e=>{const a=e.querySelector("[data-mot-specimen]");if(!a)return;const o=e.querySelector("[data-dark]"),n=e.querySelector("[data-reset]");let l=0;const i=()=>p(a,{theme:o.checked?"dark":"light",run:l});o.addEventListener("change",i),n==null||n.addEventListener("click",()=>{l+=1,i()})});d();c();
