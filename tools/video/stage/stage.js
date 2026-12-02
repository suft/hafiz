// The stage: every visual is a pure function of the time t, so any frame can be rendered on its own.
// API: window.__load(manifest) builds the DOM; window.__renderSeek(t) draws the frame at t seconds.
(() => {
  const ease = (x) => 1 - Math.pow(1 - Math.min(1, Math.max(0, x)), 3);
  const clamp = (x, lo, hi) => Math.min(hi, Math.max(lo, x));
  const pad5 = (n) => String(n).padStart(5, "0");
  const FRAME = 1 / 30;
  // Capture pixels: the recordings are 1080 px wide.
  const CAPTURE_W = 1080;

  let M, L, stage, phone, screenEl, imgBottom, imgTop, holeEl, captionEl;
  const layers = []; // per scene: {scene, heading?, card?, chips?, taps: []}
  const icons = [];

  function el(tag, cls, parent, text) {
    const e = document.createElement(tag);
    if (cls) e.className = cls;
    if (text !== undefined) e.textContent = text;
    if (parent) parent.appendChild(e);
    return e;
  }

  function layout(m) {
    const landscape = m.format === "landscape";
    if (landscape) {
      return {
        landscape,
        screen: { w: 423, h: 940, x: 1290, y: 70 }, bezel: 10, radius: 23,
        heading: { x: 140, y: 300, w: 1040, size: 60, align: "left" },
        caption: { x: 140, y: 480, w: 1040, size: 44, align: "left" },
        cardCaption: { x: 260, y: 820, w: 1400, size: 44, align: "center" },
        card: { x: 0, y: 60, w: 1920, h: 740, icon: 260, name: 96, title: 44, url: 34, disclosure: 24, big: 84, chip: 36 },
      };
    }
    return {
      landscape,
      screen: { w: 572, h: 1270, x: 254, y: 330 }, bezel: 14, radius: 31,
      heading: { x: 60, y: 120, w: 960, h: 180, size: 56, align: "center" },
      caption: { x: 60, y: 1650, w: 960, h: 210, size: 46, align: "center" },
      cardCaption: { x: 60, y: 1650, w: 960, h: 210, size: 46, align: "center" },
      card: { x: 0, y: 260, w: 1080, h: 1300, icon: 260, name: 96, title: 44, url: 34, disclosure: 24, big: 72, chip: 38 },
    };
  }

  function place(e, box) {
    e.style.left = box.x + "px";
    e.style.top = box.y + "px";
    e.style.width = box.w + "px";
    if (box.h) e.style.height = box.h + "px";
    e.style.fontSize = box.size + "px";
    e.style.textAlign = box.align;
  }

  function buildPhone() {
    const s = L.screen, b = L.bezel, scale = s.w / CAPTURE_W;
    phone = el("div", "phone", stage);
    phone.style.left = s.x - b + "px";
    phone.style.top = s.y - b + "px";
    phone.style.width = s.w + 2 * b + "px";
    phone.style.height = s.h + 2 * b + "px";
    phone.style.borderRadius = L.radius + b + "px";
    const body = el("div", "body", phone);
    body.style.inset = "2px";
    body.style.borderRadius = L.radius + b - 2 + "px";
    const screen = el("div", "screen", phone);
    screen.style.left = b + "px";
    screen.style.top = b + "px";
    screen.style.width = s.w + "px";
    screen.style.height = s.h + "px";
    screen.style.borderRadius = L.radius + "px";
    imgBottom = el("img", "", screen);
    imgTop = el("img", "", screen);
    holeEl = el("div", "hole", phone);
    const r = 28 * scale;
    holeEl.style.width = holeEl.style.height = 2 * r + "px";
    holeEl.style.left = b + s.w / 2 - r + "px";
    holeEl.style.top = b + 60 * scale - r + "px";
    screenEl = screen;
  }

  function buildCard(entry) {
    const c = L.card;
    const card = el("div", "card", stage);
    card.style.left = c.x + "px";
    card.style.top = c.y + "px";
    card.style.width = c.w + "px";
    card.style.height = c.h + "px";
    const chips = [];
    if (entry.id === "hood") {
      const big = el("div", "big", card, entry.heading);
      big.style.fontSize = c.big + "px";
      const row = el("div", L.landscape ? "chips" : "chips column", card);
      for (const text of entry.chips) {
        const chip = el("div", "chip", row, text);
        chip.style.fontSize = c.chip + "px";
        chips.push(chip);
      }
    } else {
      const img = el("img", "icon", card);
      img.src = M.icon;
      img.style.width = img.style.height = c.icon + "px";
      el("div", "name", card, M.appName).style.fontSize = c.name + "px";
      el("div", "title", card, M.title).style.fontSize = c.title + "px";
      if (entry.id === "outro") {
        el("div", "url", card, M.url).style.fontSize = c.url + "px";
        el("div", "disclosure", card, M.disclosure).style.fontSize = c.disclosure + "px";
      }
      icons.push(img);
    }
    return { card, chips };
  }

  function buildHeading(entry) {
    const h = el("div", "heading", stage);
    place(h, L.heading);
    if (L.landscape) {
      h.style.transformOrigin = "0 0";
    } else {
      h.style.display = "flex";
      h.style.flexDirection = "column";
      h.style.justifyContent = "center";
    }
    el("div", "", h, entry.heading);
    if (entry.label) el("div", "label", h, entry.label);
    return h;
  }

  window.__load = async (manifest) => {
    M = manifest;
    document.body.style.width = M.width + "px";
    document.body.style.height = M.height + "px";
    L = layout(M);
    icons.length = 0;
    stage = document.getElementById("stage");
    stage.innerHTML = "";
    stage.style.width = M.width + "px";
    stage.style.height = M.height + "px";
    layers.length = 0;

    buildPhone();
    for (const scene of M.scenes) {
      const layer = { scene, taps: [] };
      if (scene.kind === "card") {
        Object.assign(layer, buildCard(scene));
      } else {
        layer.heading = buildHeading(scene);
        for (const tap of scene.taps) {
          const t = el("div", "tap", screenEl);
          const r = 34 * L.screen.w / CAPTURE_W;
          t.style.width = t.style.height = 2 * r + "px";
          layer.taps.push({ el: t, r, ...tap });
        }
      }
      layers.push(layer);
    }
    captionEl = el("div", "caption", stage);
    await Promise.all(["400", "500", "700"].map((w) => document.fonts.load(`${w} 20px Inter`)));
    await document.fonts.ready;
    await Promise.all(icons.map((i) => i.decode()));
  };

  function sceneIndex(t) {
    let i = 0;
    for (let k = 0; k < M.scenes.length; k++) if (M.scenes[k].start <= t) i = k;
    return i;
  }

  function frameUrl(scene, local) {
    const c = scene.clip;
    let src = c.from + Math.max(0, local);
    if (c.to !== null && c.to !== undefined) src = Math.min(src, c.to - FRAME);
    const index = clamp(Math.floor(src * M.fps), 0, c.count - 1) + 1;
    return c.frames + pad5(index) + ".jpg";
  }

  function setSrc(img, url, pending) {
    if (img.dataset.src === url) return;
    img.dataset.src = url;
    img.src = url;
    pending.push(img.decode().catch(() => {}));
  }

  function showLayer(e, v) {
    e.style.opacity = v;
  }

  window.__renderSeek = async (t) => {
    const i = sceneIndex(t);
    const cur = M.scenes[i];
    const prev = i > 0 ? M.scenes[i - 1] : null;
    const a = t - cur.start;
    const pending = [];

    // Scene layers: the current one fades in over 0.35 s while the previous one fades out.
    const fade = ease(a / 0.35);
    layers.forEach((layer, k) => {
      const v = k === i ? fade : k === i - 1 ? 1 - fade : 0;
      if (layer.card) {
        showLayer(layer.card, v);
        layer.card.style.transform = `translateY(${(k === i ? (1 - fade) * 20 : 0)}px)`;
        layer.chips.forEach((chip, n) => {
          const p = k === i ? ease((a - (0.3 + 0.25 * n)) / 0.3) : k < i ? 1 : 0;
          chip.style.opacity = p;
          chip.style.transform = `scale(${0.8 + 0.2 * p})`;
        });
      } else {
        const rise = ease(a / 0.4);
        const hv = k === i ? rise : k === i - 1 ? 1 - rise : 0;
        showLayer(layer.heading, hv);
        layer.heading.style.transform = `translateY(${k === i ? (1 - rise) * 24 : 0}px)`;
      }
    });

    // The phone stays put between clip scenes and fades with the cards.
    let phoneOpacity = 0;
    if (cur.kind === "clip") phoneOpacity = prev && prev.kind === "clip" ? 1 : fade;
    else phoneOpacity = prev && prev.kind === "clip" ? 1 - fade : 0;
    phone.style.opacity = phoneOpacity;

    if (cur.kind === "clip") {
      const topUrl = frameUrl(cur, a);
      if (prev && prev.kind === "clip") {
        const crossfade = ease(a / 0.2);
        setSrc(imgBottom, frameUrl(prev, prev.end - prev.start), pending);
        setSrc(imgTop, topUrl, pending);
        imgTop.style.opacity = crossfade;
      } else {
        setSrc(imgTop, topUrl, pending);
        imgTop.style.opacity = 1;
        imgBottom.style.opacity = 0;
      }
    } else if (prev && prev.kind === "clip") {
      setSrc(imgTop, frameUrl(prev, prev.end - prev.start), pending);
      imgTop.style.opacity = 1;
    }

    // Taps of the current clip scene: a ripple from 0.05 s before the touch to 0.45 s after it.
    layers.forEach((layer, k) => {
      for (const tap of layer.taps) {
        const dt = k === i ? a - tap.t : -1;
        const visible = dt >= -0.05 && dt <= 0.45;
        const e = tap.el;
        if (!visible) { e.style.opacity = 0; continue; }
        const p = (dt + 0.05) / 0.5;
        const scale = 0.6 + 0.4 * ease(p);
        e.style.left = tap.x * L.screen.w - tap.r + "px";
        e.style.top = tap.y * L.screen.h - tap.r + "px";
        e.style.opacity = 1 - ease(p);
        e.style.transform = `scale(${scale})`;
      }
    });

    // Captions: one chunk at a time, no caption outside its span.
    const chunk = M.captions.find((c) => t >= c.start && t < c.end);
    if (chunk) {
      if (captionEl.textContent !== chunk.text) captionEl.textContent = chunk.text;
      place(captionEl, cur.kind === "card" ? L.cardCaption : L.caption);
      captionEl.style.opacity = ease((t - chunk.start) / 0.15);
    } else {
      captionEl.style.opacity = 0;
    }

    await Promise.all(pending);
    await new Promise((resolve) => requestAnimationFrame(() => resolve()));
  };
})();
