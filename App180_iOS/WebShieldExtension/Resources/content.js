(function () {
  "use strict";

  const BLOCKED_DOMAINS = [
    "pornhub", "xvideos", "xnxx", "xhamster", "redtube", "youporn", "tube8",
    "spankbang", "eporner", "txxx", "hqporner", "beeg", "brazzers", "bangbros",
    "naughtyamerica", "realitykings", "chaturbate", "stripchat", "bongacams",
    "cam4", "livejasmin", "myfreecams", "camsoda", "onlyfans", "fansly",
    "manyvids", "erome", "fapello", "coomer", "rule34", "nhentai", "hanime",
    "hentaihaven", "e-hentai", "gelbooru", "danbooru", "e621", "hitomi.la",
    "chochox", "vercomicsporno", "tmohentai", "hentaila", "porntrex",
    "motherless", "youjizz", "tnaflix", "drtuber", "sunporno", "literotica",
    "serviporno", "petardas", "sex.com", "porn.com"
  ];

  // Palabras clave para detectar al TIPEAR, BUSCAR o en títulos/URLs (incluye español, inglés y dibujos/anime/cómics +18)
  const BLOCKED_KEYWORDS = [
    "porno", "pornografia", "pornografía", "porn", "xxx", "xvideos", "xnxx",
    "pornhub", "xhamster", "redtube", "youporn", "onlyfans", "chaturbate",
    "stripchat", "brazzers", "hentai", "ecchi", "rule34", "rule 34", "r34",
    "chochox", "vercomicsporno", "comics porno", "comic porno", "manga porno",
    "anime porno", "dibujos porno", "dibujos xxx", "dibujos eroticos",
    "dibujos eróticos", "nhentai", "tmohentai", "gelbooru", "danbooru",
    "nsfw", "nudes", "pack de", "packs filtrados", "desnuda", "desnudas",
    "sin ropa", "tetas", "culonas", "follando", "cogiendo", "sexo explicito",
    "sexo explícito", "videos xxx", "video xxx", "videos porno", "cams sexo",
    "webcam porno", "milf", "gangbang", "creampie", "blowjob", "handjob",
    "masturbacion", "masturbación", "fap", "erome", "fapello", "fansly"
  ];

  const VERSES = [
    {
      ref: "Job 31:1",
      text: "«Hice pacto con mis ojos; ¿cómo, pues, había yo de mirar a una virgen?»"
    },
    {
      ref: "1 Corintios 10:13",
      text: "«Pero Dios es fiel, y no permitirá que ustedes sean tentados más allá de lo que puedan aguantar. Más bien, cuando llegue la tentación, él les dará también una salida.»"
    },
    {
      ref: "Salmo 119:9-11",
      text: "«¿Cómo puede el joven llevar una vida íntegra? Viviendo conforme a tu palabra. En mi corazón atesoro tus dichos para no pecar contra ti.»"
    },
    {
      ref: "2 Timoteo 2:22",
      text: "«Huye de las malas pasiones de la juventud, y esmérate en seguir la justicia, la fe, el amor y la paz.»"
    }
  ];

  let shieldActive = false;

  function normalizeText(str) {
    if (!str) return "";
    return str
      .toLowerCase()
      .normalize("NFD")
      .replace(/[\u0300-\u036f]/g, "");
  }

  function containsBlockedKeyword(rawText) {
    const text = normalizeText(rawText);
    if (!text) return null;
    for (const kw of BLOCKED_KEYWORDS) {
      const nkw = normalizeText(kw);
      // Coincidencia por palabra completa o frase para evitar falsos positivos
      const escaped = nkw.replace(/[.*+?^${}()|[\]\\]/g, "\\$&");
      const regex = new RegExp("(^|[^a-z0-9])" + escaped + "([^a-z0-9]|$)", "i");
      if (regex.test(text)) {
        return kw;
      }
    }
    return null;
  }

  function checkCurrentUrl() {
    const host = (window.location.hostname || "").toLowerCase();
    for (const d of BLOCKED_DOMAINS) {
      if (host === d || host.endsWith("." + d) || host.includes(d)) {
        return "sitio bloqueado (" + d + ")";
      }
    }

    // Revisar parámetros de búsqueda (Google, Bing, DuckDuckGo, YouTube, Yahoo, Yandex, etc.)
    try {
      const params = new URLSearchParams(window.location.search);
      const queryKeys = ["q", "p", "text", "search_query", "query", "k", "wd"];
      for (const k of queryKeys) {
        const val = params.get(k);
        if (val) {
          const hit = containsBlockedKeyword(val);
          if (hit) return "búsqueda detectada";
        }
      }
      const fullDecoded = decodeURIComponent(window.location.pathname + " " + window.location.hash);
      const pathHit = containsBlockedKeyword(fullDecoded);
      if (pathHit) return "contenido detectado en URL";
    } catch (e) {}

    return null;
  }

  function show180Shield(reason) {
    if (shieldActive) return;
    shieldActive = true;

    try {
      window.stop();
    } catch (e) {}

    const verse = VERSES[Math.floor(Math.random() * VERSES.length)];
    let seconds = 60;

    const render = () => {
      if (!document.documentElement) return;
      document.documentElement.innerHTML = `
        <head>
          <meta charset="utf-8" />
          <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no" />
          <title>Escudo 180 Activado</title>
          <style>
            * { box-sizing: border-box; margin: 0; padding: 0; font-family: -apple-system, BlinkMacSystemFont, "SF Pro Display", sans-serif; }
            html, body {
              width: 100%; min-height: 100vh;
              background: linear-gradient(160deg, #7f1d1d 0%, #450a0a 55%, #0f172a 100%);
              color: #f8fafc;
              display: flex; align-items: center; justify-content: center;
              padding: 20px;
            }
            .card {
              width: 100%; max-width: 420px;
              background: rgba(15, 23, 42, 0.82);
              border: 1px solid rgba(248, 113, 113, 0.35);
              border-radius: 24px;
              padding: 28px 22px;
              text-align: center;
              box-shadow: 0 20px 50px rgba(0,0,0,0.55);
            }
            .badge {
              display: inline-block;
              background: rgba(239, 68, 68, 0.22);
              color: #fca5a5;
              font-size: 12px; font-weight: 800; letter-spacing: 1.4px;
              padding: 6px 14px; border-radius: 999px; margin-bottom: 14px;
            }
            h1 { font-size: 24px; font-weight: 900; margin-bottom: 8px; color: #ffffff; }
            .sub { font-size: 14px; color: #cbd5e1; line-height: 1.45; margin-bottom: 20px; }
            .timer-box {
              background: rgba(239, 68, 68, 0.16);
              border: 1px solid rgba(248, 113, 113, 0.35);
              border-radius: 18px; padding: 16px; margin-bottom: 18px;
            }
            .timer-num { font-size: 42px; font-weight: 900; color: #ffffff; line-height: 1; }
            .timer-label { font-size: 13px; color: #fecaca; margin-top: 6px; font-weight: 600; }
            .verse-box {
              background: rgba(30, 41, 59, 0.85);
              border-radius: 16px; padding: 16px; text-align: left; margin-bottom: 16px;
            }
            .verse-ref { font-size: 12px; font-weight: 800; color: #fbbf24; margin-bottom: 6px; text-transform: uppercase; }
            .verse-text { font-size: 14px; font-style: italic; color: #f1f5f9; line-height: 1.5; }
            .commitment {
              background: rgba(16, 185, 129, 0.14);
              border: 1px solid rgba(52, 211, 153, 0.35);
              border-radius: 14px; padding: 12px 14px; margin-bottom: 20px;
              font-size: 13px; color: #a7f3d0; line-height: 1.4;
            }
            .btn-primary {
              display: block; width: 100%; padding: 16px;
              background: #10b981; color: #ffffff; text-decoration: none;
              font-size: 16px; font-weight: 800; border-radius: 16px;
              margin-bottom: 10px;
              box-shadow: 0 8px 20px rgba(16, 185, 129, 0.35);
            }
            .btn-secondary {
              display: block; width: 100%; padding: 13px;
              background: rgba(148, 163, 184, 0.16); color: #e2e8f0;
              border: none; border-radius: 14px; font-size: 14px; font-weight: 600;
            }
          </style>
        </head>
        <body>
          <div class="card">
            <div class="badge">🛡️ ESCUDO 180 ACTIVADO</div>
            <h1>Detente. Respira.</h1>
            <p class="sub">No cambies tu propósito ni tu paz por un impulso de segundos. Dios está contigo aquí y ahora.</p>

            <div class="timer-box">
              <div class="timer-num" id="app180-timer">60s</div>
              <div class="timer-label" id="app180-breath">Inhala profundo 4 segundos...</div>
            </div>

            <div class="verse-box">
              <div class="verse-ref">${verse.ref}</div>
              <div class="verse-text">${verse.text}</div>
            </div>

            <div class="commitment">
              <strong>Tu Compromiso 180:</strong> Elijo proteger mi mente, mi corazón y mis relaciones. Hoy camino en libertad.
            </div>

            <a class="btn-primary" href="app180://sos">🛡️ Abrir Sala de Rescate 180</a>
            <button class="btn-secondary" id="app180-back">Salir de esta página</button>
          </div>
        </body>
      `;

      const timerEl = document.getElementById("app180-timer");
      const breathEl = document.getElementById("app180-breath");
      const backBtn = document.getElementById("app180-back");

      if (backBtn) {
        backBtn.addEventListener("click", () => {
          window.location.replace("https://www.google.com");
        });
      }

      const phases = [
        "Inhala profundo 4 segundos...",
        "Sostén el aire 4 segundos...",
        "Exhala lento 4 segundos..."
      ];
      let phaseIdx = 0;

      const interval = setInterval(() => {
        seconds--;
        if (seconds <= 0) {
          clearInterval(interval);
          if (timerEl) timerEl.textContent = "✓";
          if (breathEl) breathEl.textContent = "¡Has superado el pico de tentación!";
        } else {
          if (timerEl) timerEl.textContent = seconds + "s";
          if (seconds % 4 === 0) {
            phaseIdx = (phaseIdx + 1) % phases.length;
            if (breathEl) breathEl.textContent = phases[phaseIdx];
          }
        }
      }, 1000);
    };

    render();
    document.addEventListener("DOMContentLoaded", render);
  }

  // 1. Verificación instantánea al cargar la URL o búsqueda
  const urlReason = checkCurrentUrl();
  if (urlReason) {
    show180Shield(urlReason);
    return;
  }

  // 2. Detección EN TIEMPO REAL mientras el usuario TIPEA en cualquier barra de búsqueda o formulario
  function inspectInputElement(el) {
    if (!el) return;
    const tag = (el.tagName || "").toLowerCase();
    const type = (el.type || "").toLowerCase();
    if (type === "password") return; // Nunca leer contraseñas
    const val = (tag === "input" || tag === "textarea") ? el.value : (el.isContentEditable ? el.innerText : "");
    const hit = containsBlockedKeyword(val);
    if (hit) {
      if (tag === "input" || tag === "textarea") el.value = "";
      show180Shield("texto tipeado (" + hit + ")");
    }
  }

  document.addEventListener("input", (e) => inspectInputElement(e.target), true);
  document.addEventListener("change", (e) => inspectInputElement(e.target), true);
  document.addEventListener("submit", (e) => {
    const form = e.target;
    if (form && form.querySelectorAll) {
      form.querySelectorAll("input, textarea").forEach(inspectInputElement);
    }
  }, true);

  // 3. Revisión de título de la página al cargar (para detectar sitios con dominios nuevos)
  document.addEventListener("DOMContentLoaded", () => {
    if (shieldActive) return;
    const titleHit = containsBlockedKeyword(document.title || "");
    if (titleHit) {
      show180Shield("título explícito (" + titleHit + ")");
    }
  });

  // 4. Vigilar cambios de URL en SPAs (Google, YouTube, X, Reddit)
  let lastHref = window.location.href;
  setInterval(() => {
    if (shieldActive) return;
    if (window.location.href !== lastHref) {
      lastHref = window.location.href;
      const r = checkCurrentUrl();
      if (r) show180Shield(r);
    }
  }, 600);
})();
