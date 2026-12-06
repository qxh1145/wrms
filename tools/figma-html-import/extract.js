// Chạy trong trang (Playwright page.evaluate). Nhận {selector}, trả về danh sách màn hình dạng cây JSON.
// Mỗi nút: k = f (khung) | r (hình chữ nhật) | t (một dòng chữ) | svg
(opts) => {
  const NS_HTML = 'http://www.w3.org/1999/xhtml';
  const cv = document.createElement('canvas').getContext('2d');
  const colorCache = new Map();

  function parseColor(str) {
    if (!str) return null;
    if (colorCache.has(str)) return colorCache.get(str);
    let out = null;
    if (str === 'transparent') out = [0, 0, 0, 0];
    else {
      cv.fillStyle = '#000';
      cv.fillStyle = str;
      const v = cv.fillStyle;
      let m = /^#([0-9a-f]{6})$/i.exec(v);
      if (m) out = [parseInt(m[1].slice(0, 2), 16) / 255, parseInt(m[1].slice(2, 4), 16) / 255, parseInt(m[1].slice(4, 6), 16) / 255, 1];
      else {
        m = /^rgba?\(([^)]+)\)$/.exec(v);
        if (m) {
          const p = m[1].split(',').map(s => parseFloat(s));
          out = [p[0] / 255, p[1] / 255, p[2] / 255, p.length > 3 ? p[3] : 1];
        }
      }
    }
    colorCache.set(str, out);
    return out;
  }

  // ---- 1. Đổi ::before / ::after thành phần tử thật để đo được vị trí ----
  const PSEUDO_PROPS = ['display', 'position', 'top', 'left', 'right', 'bottom', 'width', 'height',
    'margin-top', 'margin-right', 'margin-bottom', 'margin-left', 'padding-top', 'padding-right', 'padding-bottom', 'padding-left',
    'box-sizing', 'background-color', 'background-image', 'border-top-width', 'border-right-width', 'border-bottom-width', 'border-left-width',
    'border-top-style', 'border-right-style', 'border-bottom-style', 'border-left-style', 'border-top-color', 'border-right-color',
    'border-bottom-color', 'border-left-color', 'border-top-left-radius', 'border-top-right-radius', 'border-bottom-right-radius',
    'border-bottom-left-radius', 'color', 'font-family', 'font-size', 'font-weight', 'font-style', 'line-height', 'letter-spacing',
    'text-transform', 'text-decoration-line', 'text-align', 'white-space', 'opacity', 'flex', 'align-self', 'vertical-align', 'box-shadow'];
  const NO_PSEUDO = new Set(['INPUT', 'IMG', 'BR', 'TEXTAREA', 'SELECT', 'HR']);
  const pseudoJobs = [];
  for (const el of document.body.querySelectorAll('*')) {
    if (el.namespaceURI !== NS_HTML || NO_PSEUDO.has(el.tagName) || el.closest('svg')) continue;
    for (const which of ['::before', '::after']) {
      const cs = getComputedStyle(el, which);
      const c = cs.content;
      if (!c || c === 'none' || c === 'normal' || cs.display === 'none') continue;
      let text = '';
      const sm = /^"([\s\S]*)"$/.exec(c);
      if (sm) text = sm[1].replace(/\\"/g, '"').replace(/\\\\/g, '\\');
      pseudoJobs.push({ el, which, text, css: PSEUDO_PROPS.map(p => p + ':' + cs.getPropertyValue(p)).join(';') });
    }
  }
  const kill = document.createElement('style');
  kill.textContent = '*::before,*::after{content:none!important}';
  document.head.appendChild(kill);
  for (const j of pseudoJobs) {
    const s = document.createElement('span');
    s.setAttribute('data-pseudo', j.which);
    s.style.cssText = j.css;
    if (j.text) s.textContent = j.text;
    if (j.which === '::before') j.el.insertBefore(s, j.el.firstChild);
    else j.el.appendChild(s);
  }

  // ---- 2. Tiện ích ----
  const px = v => parseFloat(v) || 0;
  const r2 = v => Math.round(v * 100) / 100;

  function splitTop(str) {
    const out = []; let depth = 0, cur = '';
    for (const ch of str) {
      if (ch === '(') depth++;
      if (ch === ')') depth--;
      if (ch === ',' && depth === 0) { out.push(cur.trim()); cur = ''; } else cur += ch;
    }
    if (cur.trim()) out.push(cur.trim());
    return out;
  }

  function parseGradient(bi) {
    const m = /^linear-gradient\((.*)\)$/s.exec(bi.trim());
    if (!m) return null;
    const parts = splitTop(m[1]);
    let angle = 180;
    if (/^(to |[-\d.]+deg)/.test(parts[0])) {
      const a = parts.shift();
      if (a.endsWith('deg')) angle = parseFloat(a);
      else {
        const map = { 'to top': 0, 'to right': 90, 'to bottom': 180, 'to left': 270, 'to top right': 45, 'to right top': 45, 'to bottom right': 135, 'to right bottom': 135, 'to bottom left': 225, 'to left bottom': 225, 'to top left': 315, 'to left top': 315 };
        angle = map[a] != null ? map[a] : 180;
      }
    }
    const stops = [];
    parts.forEach((p, i) => {
      const m2 = /^(.*?)(?:\s+(-?[\d.]+)(%|px))?$/s.exec(p);
      const c = parseColor(m2[1].trim());
      if (!c) return;
      stops.push({ c, p: m2[2] != null && m2[3] === '%' ? parseFloat(m2[2]) / 100 : null });
    });
    if (stops.length < 2) return null;
    stops.forEach((s, i) => { if (s.p == null) s.p = i / (stops.length - 1); });
    return { angle, stops };
  }

  function parseShadows(bs) {
    if (!bs || bs === 'none') return [];
    const out = [];
    for (const part of splitTop(bs)) {
      if (/\binset\b/.test(part)) continue;
      const cm = /(rgba?\([^)]*\)|#[0-9a-f]{3,8})/i.exec(part);
      const c = cm ? parseColor(cm[1]) : [0, 0, 0, 0.25];
      const nums = part.replace(cm ? cm[1] : '', '').match(/-?[\d.]+px|\b0\b/g) || [];
      const n = nums.map(parseFloat);
      if (n.length >= 2 && c && c[3] > 0) out.push({ c, x: n[0], y: n[1], b: n[2] || 0, s: n[3] || 0 });
    }
    return out;
  }

  function radiusOf(cs, w, h) {
    const f = (v, d) => { const t = (v || '0').split(' ')[0]; return t.endsWith('%') ? parseFloat(t) / 100 * d : px(t); };
    const tl = f(cs.borderTopLeftRadius, w), tr = f(cs.borderTopRightRadius, w), br = f(cs.borderBottomRightRadius, w), bl = f(cs.borderBottomLeftRadius, w);
    if (!tl && !tr && !br && !bl) return null;
    return [r2(tl), r2(tr), r2(br), r2(bl)];
  }

  function svgString(svg, r) {
    const clone = svg.cloneNode(true);
    const ns = 'http://www.w3.org/2000/svg';
    let symVB = null;
    clone.querySelectorAll('use').forEach(u => {
      const id = (u.getAttribute('href') || u.getAttribute('xlink:href') || '').replace(/^#/, '');
      const sym = id && document.getElementById(id);
      if (!sym) { u.remove(); return; }
      if (sym.getAttribute('viewBox')) symVB = sym.getAttribute('viewBox');
      const g = document.createElementNS(ns, 'g');
      [...sym.childNodes].forEach(c => g.appendChild(c.cloneNode(true)));
      ['transform', 'x', 'y'].forEach(a => { if (u.getAttribute(a) && a === 'transform') g.setAttribute(a, u.getAttribute(a)); });
      u.replaceWith(g);
    });
    const cs = getComputedStyle(svg);
    clone.setAttribute('xmlns', ns);
    if (!clone.getAttribute('viewBox') && symVB) clone.setAttribute('viewBox', symVB);
    clone.setAttribute('width', r2(r.width));
    clone.setAttribute('height', r2(r.height));
    if (cs.color) clone.setAttribute('color', cs.color);
    const set = (a, v, skip) => { if (v && v !== skip) clone.setAttribute(a, v); };
    set('fill', cs.fill);
    set('stroke', cs.stroke);
    set('stroke-width', cs.strokeWidth, '1px');
    set('stroke-linecap', cs.strokeLinecap, 'butt');
    set('stroke-linejoin', cs.strokeLinejoin, 'miter');
    clone.removeAttribute('class'); clone.removeAttribute('style');
    return new XMLSerializer().serializeToString(clone);
  }

  const SKIP_TAGS = new Set(['SCRIPT', 'STYLE', 'HEAD', 'TITLE', 'META', 'LINK', 'NOSCRIPT', 'TEMPLATE', 'DEFS', 'SYMBOL']);

  function nameOf(el) {
    const id = el.id ? '#' + el.id : '';
    const cls = el.classList && el.classList.length ? '.' + [...el.classList].slice(0, 2).join('.') : '';
    const role = el.getAttribute && el.getAttribute('role');
    return el.tagName.toLowerCase() + id + cls + (role ? '[' + role + ']' : '');
  }

  const FONT_STATS = {};

  // ---- 3. Chữ: tách từng dòng bằng Range ----
  function textNodes(tn, cs, ox, oy) {
    let txt = tn.textContent;
    if (!/\S/.test(txt)) return [];
    const tt = cs.textTransform;
    const range = document.createRange();
    const lines = [];
    for (const m of txt.matchAll(/\S+/g)) {
      range.setStart(tn, m.index);
      range.setEnd(tn, m.index + m[0].length);
      const rr = range.getBoundingClientRect();
      if (!rr.width && !rr.height) continue;
      let w = m[0];
      if (tt === 'uppercase') w = w.toUpperCase();
      else if (tt === 'lowercase') w = w.toLowerCase();
      else if (tt === 'capitalize') w = w.charAt(0).toUpperCase() + w.slice(1);
      const last = lines[lines.length - 1];
      if (last && Math.abs((rr.top + rr.bottom) / 2 - (last.top + last.bottom) / 2) < rr.height * 0.5) {
        last.text += ' ' + w; last.right = rr.right;
      } else lines.push({ text: w, left: rr.left, right: rr.right, top: rr.top, bottom: rr.bottom });
    }
    const color = parseColor(cs.color) || [0, 0, 0, 1];
    const ff = cs.fontFamily;
    FONT_STATS[ff + '|' + cs.fontWeight] = (FONT_STATS[ff + '|' + cs.fontWeight] || 0) + 1;
    return lines.map(l => ({
      k: 't', s: l.text, x: r2(l.left - ox), y: r2(l.top - oy), w: r2(l.right - l.left), h: r2(l.bottom - l.top),
      ff, fs: px(cs.fontSize), fw: parseInt(cs.fontWeight) || 400, it: cs.fontStyle === 'italic' || undefined,
      c: color, ls: cs.letterSpacing === 'normal' ? 0 : px(cs.letterSpacing),
      ul: /underline/.test(cs.textDecorationLine) || undefined, st: /line-through/.test(cs.textDecorationLine) || undefined,
      al: cs.textAlign
    }));
  }

  // ---- 4. Cây nút ----
  let rootRect = null;
  let count = { f: 0, r: 0, t: 0, svg: 0 };

  function inputNodes(el, cs, r, ox, oy) {
    const out = [];
    const type = (el.getAttribute('type') || 'text').toLowerCase();
    if (type === 'checkbox' || type === 'radio' || type === 'hidden') return out;
    let s = el.tagName === 'SELECT' ? (el.selectedOptions[0] ? el.selectedOptions[0].textContent : '') : el.value;
    let color = parseColor(cs.color);
    if (!s) {
      s = el.getAttribute('placeholder') || '';
      const pc = getComputedStyle(el, '::placeholder').color;
      color = parseColor(pc) || [0.46, 0.46, 0.46, 1];
    } else if (type === 'password') s = '•'.repeat(s.length);
    if (!s) return out;
    const bl = px(cs.borderLeftWidth), bt = px(cs.borderTopWidth), bb = px(cs.borderBottomWidth), br = px(cs.borderRightWidth);
    const pl = px(cs.paddingLeft), pr = px(cs.paddingRight), pt = px(cs.paddingTop), pb = px(cs.paddingBottom);
    const cl = r.left + bl + pl, cw = r.width - bl - br - pl - pr;
    const lh = cs.lineHeight === 'normal' ? px(cs.fontSize) * 1.2 : px(cs.lineHeight);
    const ctop = r.top + bt + pt, ch = r.height - bt - bb - pt - pb;
    const top = ctop + (ch - Math.min(lh, ch)) / 2;
    out.push({
      k: 't', s, x: r2(cl - ox), y: r2(top - oy), w: r2(cw), h: r2(Math.min(lh, ch)),
      ff: cs.fontFamily, fs: px(cs.fontSize), fw: parseInt(cs.fontWeight) || 400, c: color || [0, 0, 0, 1],
      ls: cs.letterSpacing === 'normal' ? 0 : px(cs.letterSpacing), al: cs.textAlign
    });
    return out;
  }

  function build(el, parentRect, isRoot) {
    if (el.nodeType !== 1 || SKIP_TAGS.has(el.tagName)) return [];
    const cs = getComputedStyle(el);
    if (cs.display === 'none') return [];
    const ox = parentRect ? parentRect.left : 0, oy = parentRect ? parentRect.top : 0;

    if (el.namespaceURI !== NS_HTML) {
      if (el.tagName.toLowerCase() !== 'svg') return [];
      const r = el.getBoundingClientRect();
      if (r.width < 1 || r.height < 1 || cs.visibility === 'hidden') return [];
      if (el.closest('defs')) return [];
      count.svg++;
      return [{ k: 'svg', n: nameOf(el.parentElement || el), x: r2(r.left - ox), y: r2(r.top - oy), w: r2(r.width), h: r2(r.height), svg: svgString(el, r), op: cs.opacity !== '1' ? parseFloat(cs.opacity) : undefined }];
    }

    const r = el.getBoundingClientRect();
    const contents = cs.display === 'contents';
    if (!isRoot && !contents) {
      if (cs.visibility === 'hidden') return [];
      if (cs.position === 'absolute' && r.width <= 1 && r.height <= 1) return [];
      if (r.width && r.height && (r.right <= rootRect.left || r.left >= rootRect.right || r.bottom <= rootRect.top || r.top >= rootRect.bottom)) return [];
    }

    const bg = parseColor(cs.backgroundColor);
    const bgi = cs.backgroundImage;
    const grad = bgi && bgi !== 'none' ? parseGradient(bgi) : null;
    const hasBg = (bg && bg[3] > 0) || grad;
    const bw = [px(cs.borderTopWidth), px(cs.borderRightWidth), px(cs.borderBottomWidth), px(cs.borderLeftWidth)];
    const bs = [cs.borderTopStyle, cs.borderRightStyle, cs.borderBottomStyle, cs.borderLeftStyle];
    const bcol = [cs.borderTopColor, cs.borderRightColor, cs.borderBottomColor, cs.borderLeftColor].map(parseColor);
    const sides = bw.map((w, i) => w > 0 && bs[i] !== 'none' && bs[i] !== 'hidden' && bcol[i] && bcol[i][3] > 0);
    const anySide = sides.some(Boolean);
    const uniform = sides.every(Boolean) && bw.every(w => w === bw[0]) && bs.every(s => s === bs[0]) &&
      cs.borderTopColor === cs.borderRightColor && cs.borderTopColor === cs.borderBottomColor && cs.borderTopColor === cs.borderLeftColor;
    const shadows = parseShadows(cs.boxShadow);
    const clip = cs.overflowX !== 'visible' || cs.overflowY !== 'visible';
    const opacity = parseFloat(cs.opacity);
    const isField = ['INPUT', 'TEXTAREA', 'SELECT'].includes(el.tagName);
    const needsFrame = isRoot || (!contents && (hasBg || anySide || shadows.length || clip || opacity < 1));

    let node = null, container, myRect = parentRect;
    if (needsFrame) {
      myRect = r;
      count.f++;
      node = {
        k: 'f', n: isRoot ? 'screen' : nameOf(el), x: r2(r.left - ox), y: r2(r.top - oy), w: r2(r.width), h: r2(r.height), ch: []
      };
      if (clip || isRoot) node.clip = true;
      if (bg && bg[3] > 0) node.bg = bg;
      if (grad) node.grad = grad;
      const rad = radiusOf(cs, r.width, r.height);
      if (rad) node.rad = rad;
      if (opacity < 1) node.op = opacity;
      if (shadows.length) node.sh = shadows;
      if (uniform) {
        node.bd = { w: bw[0], c: bcol[0] };
        if (bs[0] === 'dashed') node.bd.dash = [bw[0] * 3, bw[0] * 2];
        if (bs[0] === 'dotted') node.bd.dash = [bw[0], bw[0]];
      } else if (anySide) {
        const add = (x, y, w, h, c) => { count.r++; node.ch.push({ k: 'r', x: r2(x), y: r2(y), w: r2(w), h: r2(h), c }); };
        if (sides[0]) add(0, 0, r.width, bw[0], bcol[0]);
        if (sides[2]) add(0, r.height - bw[2], r.width, bw[2], bcol[2]);
        if (sides[3]) add(0, bw[0], bw[3], r.height - bw[0] - bw[2], bcol[3]);
        if (sides[1]) add(r.width - bw[1], bw[0], bw[1], r.height - bw[0] - bw[2], bcol[1]);
      }
      container = node.ch;
    } else container = [];

    const base = needsFrame ? r : parentRect;
    if (isField) {
      for (const t of inputNodes(el, cs, r, base.left, base.top)) { count.t++; container.push(t); }
    } else {
      for (const ch of el.childNodes) {
        if (ch.nodeType === 3) {
          for (const t of textNodes(ch, cs, base.left, base.top)) { count.t++; container.push(t); }
        } else if (ch.nodeType === 1) {
          for (const c of build(ch, base, false)) container.push(c);
        }
      }
    }
    if (node) return [node];
    return container;
  }

  // ---- 5. Duyệt các màn hình ----
  const roots = [...document.querySelectorAll(opts.selector)].filter(e => !e.parentElement.closest(opts.selector));
  function captionOf(el, i) {
    const col = el.closest('.col, figure, section, .cell, .item, .wrap');
    let t = '';
    const pick = n => n && n.textContent && n.textContent.trim().replace(/\s+/g, ' ');
    const fig = el.closest('figure');
    const fc = fig && fig.querySelector('figcaption');
    if (fc) {
      const first = [...fc.childNodes].find(n => n.nodeType === 3 && n.textContent.trim());
      if (first) return pick(first).slice(0, 90);
    }
    let p = el.previousElementSibling;
    for (let k = 0; k < 3 && p && !t; k++, p = p.previousElementSibling) {
      if (/^H[1-4]$/.test(p.tagName) || /cap|label|title|lbl/.test(p.className)) t = pick(p.firstChild && p.firstChild.nodeType === 3 ? p.firstChild : p);
    }
    if (!t && col) t = pick(col.querySelector('.cap, h2, h3'));
    return (t || ('frame ' + (i + 1))).slice(0, 90);
  }
  const screens = roots.map((root, i) => {
    const rr = root.getBoundingClientRect();
    rootRect = rr;
    const nodes = build(root, null, true);
    return { name: captionOf(root, i), width: r2(rr.width), height: r2(rr.height), root: nodes[0] };
  });
  return { screens, count, fonts: FONT_STATS };
}
