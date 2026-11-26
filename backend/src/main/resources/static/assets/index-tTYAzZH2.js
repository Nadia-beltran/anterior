(function(){const e=document.createElement("link").relList;if(e&&e.supports&&e.supports("modulepreload"))return;for(const t of document.querySelectorAll('link[rel="modulepreload"]'))s(t);new MutationObserver(t=>{for(const r of t)if(r.type==="childList")for(const i of r.addedNodes)i.tagName==="LINK"&&i.rel==="modulepreload"&&s(i)}).observe(document,{childList:!0,subtree:!0});function n(t){const r={};return t.integrity&&(r.integrity=t.integrity),t.referrerPolicy&&(r.referrerPolicy=t.referrerPolicy),t.crossOrigin==="use-credentials"?r.credentials="include":t.crossOrigin==="anonymous"?r.credentials="omit":r.credentials="same-origin",r}function s(t){if(t.ep)return;t.ep=!0;const r=n(t);fetch(t.href,r)}})();function c(o){return o.innerHTML=`
    <div class="shell">
      <header class="topbar"><span data-brand-name>Estudio Sonrisa</span></header>
      <aside class="sidebar">
        <nav>
          <a href="/">Inicio</a>
        </nav>
      </aside>
      <main class="content"></main>
    </div>
  `,o.querySelector("main.content")}class d{constructor(e){this.routes=[],this.container=e}add(e){this.routes.push(e)}navigate(e){window.history.pushState({},"",e),this.resolve()}async resolve(){const e=window.location.pathname,n=this.routes.find(s=>s.path===e)??this.routes.find(s=>s.path==="*");n&&(this.container.innerHTML="",await n.handler(this.container))}start(){window.addEventListener("popstate",()=>void this.resolve()),this.resolve()}}const a=document.getElementById("app");if(a){const o=c(a),e=new d(o);e.add({path:"/",handler:n=>{n.textContent="Inicio"},protected:!0}),e.add({path:"/login",handler:n=>{n.textContent="Login"}}),e.start()}
