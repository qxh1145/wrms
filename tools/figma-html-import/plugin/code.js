// Plugin Figma (chạy local, không dùng MCP): dựng lại các màn hình từ JSON do extract.py tạo.
// Sửa FONT_MAP nếu muốn font khác (phải là font có sẵn trong Figma).
const FONT_MAP = {
  roboto: 'Roboto', // mock Mobile dùng Roboto trước
  default: 'Inter'  // mock Web và Mini App ghi -apple-system / SF Pro, Inter là font gần nhất có sẵn
};

figma.showUI(__html__, { width: 420, height: 380 });

const post = (type, text) => figma.ui.postMessage({ type, text });
const tick = () => new Promise(r => setTimeout(r, 0));

// ---------- Font ----------
const WEIGHT_NAMES = {
  100: ['Thin'], 200: ['Extra Light', 'ExtraLight'], 300: ['Light'], 400: ['Regular'], 500: ['Medium'],
  600: ['Semi Bold', 'SemiBold', 'Bold'], 700: ['Bold'], 800: ['Extra Bold', 'ExtraBold', 'Bold'], 900: ['Black', 'Bold']
};
const fontCache = new Map();
const missing = new Set();

function familyOf(ff) {
  const first = String(ff).split(',')[0].replace(/["']/g, '').trim().toLowerCase();
  return FONT_MAP[first] || FONT_MAP.default;
}

async function loadFont(ff, weight, italic) {
  const family = familyOf(ff);
  const w = Math.min(900, Math.max(100, Math.round(weight / 100) * 100));
  const key = family + '|' + w + '|' + (italic ? 'i' : '');
  if (fontCache.has(key)) return fontCache.get(key);
  const bases = WEIGHT_NAMES[w] || ['Regular'];
  const styles = [];
  for (const b of bases) {
    if (italic) styles.push(b === 'Regular' ? 'Italic' : b + ' Italic');
    styles.push(b);
  }
  styles.push('Regular');
  let found = null;
  for (const style of styles) {
    try { await figma.loadFontAsync({ family, style }); found = { family, style }; break; } catch (e) { /* thử kiểu kế */ }
  }
  if (!found) {
    try { await figma.loadFontAsync({ family: 'Inter', style: 'Regular' }); found = { family: 'Inter', style: 'Regular' }; missing.add(family); } catch (e) { found = null; }
  }
  fontCache.set(key, found);
  return found;
}

function collectFonts(node, set) {
  if (node.k === 't') set.set(node.ff + '|' + node.fw + '|' + (node.it ? 1 : 0), [node.ff, node.fw, !!node.it]);
  if (node.ch) node.ch.forEach(c => collectFonts(c, set));
}

// ---------- Dựng nút ----------
const rgb = c => ({ r: c[0], g: c[1], b: c[2] });
const solid = c => ({ type: 'SOLID', color: rgb(c), opacity: c[3] });

function gradientPaint(g) {
  const th = g.angle * Math.PI / 180;
  const dx = Math.sin(th), dy = -Math.cos(th);
  const p0x = 0.5 - dx / 2, p0y = 0.5 - dy / 2;
  const tx = -(dx * p0x + dy * p0y), ty = -(-dy * p0x + dx * p0y);
  return {
    type: 'GRADIENT_LINEAR',
    gradientTransform: [[dx, dy, tx], [-dy, dx, ty]],
    gradientStops: g.stops.map(s => ({ position: Math.min(1, Math.max(0, s.p)), color: { r: s.c[0], g: s.c[1], b: s.c[2], a: s.c[3] } }))
  };
}

function size(node, w, h) { node.resize(Math.max(w, 0.01), Math.max(h, 0.01)); }

const stats = { f: 0, r: 0, t: 0, svg: 0, svgFail: 0 };

async function make(n, parent) {
  if (n.k === 'f') {
    const f = figma.createFrame();
    parent.appendChild(f);
    f.name = n.n || 'frame';
    f.x = n.x; f.y = n.y;
    size(f, n.w, n.h);
    f.clipsContent = !!n.clip;
    const fills = [];
    if (n.bg) fills.push(solid(n.bg));
    if (n.grad) fills.push(gradientPaint(n.grad));
    f.fills = fills;
    if (n.bd) {
      f.strokes = [solid(n.bd.c)];
      f.strokeWeight = n.bd.w;
      f.strokeAlign = 'INSIDE';
      if (n.bd.dash) f.dashPattern = n.bd.dash;
    }
    if (n.rad) {
      const [tl, tr, br, bl] = n.rad;
      if (tl === tr && tr === br && br === bl) f.cornerRadius = tl;
      else { f.topLeftRadius = tl; f.topRightRadius = tr; f.bottomRightRadius = br; f.bottomLeftRadius = bl; }
    }
    if (n.op != null) f.opacity = n.op;
    if (n.sh) {
      f.effects = n.sh.map(s => ({
        type: 'DROP_SHADOW', color: { r: s.c[0], g: s.c[1], b: s.c[2], a: s.c[3] },
        offset: { x: s.x, y: s.y }, radius: s.b, spread: s.s, visible: true, blendMode: 'NORMAL'
      }));
    }
    stats.f++;
    for (const c of n.ch) await make(c, f);
    return f;
  }
  if (n.k === 'r') {
    const r = figma.createRectangle();
    parent.appendChild(r);
    r.name = 'border';
    r.x = n.x; r.y = n.y;
    size(r, n.w, n.h);
    r.fills = [solid(n.c)];
    stats.r++;
    return r;
  }
  if (n.k === 'svg') {
    try {
      const s = figma.createNodeFromSvg(n.svg);
      parent.appendChild(s);
      s.name = 'icon ' + (n.n || '');
      s.x = n.x; s.y = n.y;
      if (n.op != null) s.opacity = n.op;
      stats.svg++;
      return s;
    } catch (e) { stats.svgFail++; return null; }
  }
  if (n.k === 't') {
    const font = await loadFont(n.ff, n.fw, n.it);
    if (!font) return null;
    const t = figma.createText();
    parent.appendChild(t);
    t.fontName = font;
    t.characters = n.s;
    t.fontSize = n.fs || 14;
    t.fills = [solid(n.c)];
    if (n.ls) t.letterSpacing = { unit: 'PIXELS', value: n.ls };
    if (n.ul) t.textDecoration = 'UNDERLINE';
    else if (n.st) t.textDecoration = 'STRIKETHROUGH';
    t.textAutoResize = 'WIDTH_AND_HEIGHT';
    t.name = n.s.length > 40 ? n.s.slice(0, 40) + '…' : n.s;
    let x = n.x;
    if (n.al === 'center') x = n.x + n.w / 2 - t.width / 2;
    else if (n.al === 'right' || n.al === 'end') x = n.x + n.w - t.width;
    t.x = x;
    t.y = n.y + n.h / 2 - t.height / 2;
    stats.t++;
    return t;
  }
  return null;
}

// ---------- Chạy ----------
function bottomOfPage() {
  let b = 0;
  for (const c of figma.currentPage.children) b = Math.max(b, c.y + c.height);
  return b;
}

async function run(data, filter) {
  const screens = data.screens.filter(s => !filter || s.file.includes(filter));
  if (!screens.length) { figma.ui.postMessage({ type: 'done', text: 'Không có màn nào khớp bộ lọc.' }); return; }

  const fonts = new Map();
  screens.forEach(s => collectFonts(s.root, fonts));
  post('log', 'Nạp ' + fonts.size + ' kiểu chữ…');
  for (const [ff, fw, it] of fonts.values()) await loadFont(ff, fw, it);

  const byFile = new Map();
  screens.forEach(s => { if (!byFile.has(s.file)) byFile.set(s.file, []); byFile.get(s.file).push(s); });

  const GAP = 80, PAD = 80, MAXW = 7000;
  let y = figma.currentPage.children.length ? bottomOfPage() + 240 : 0;
  const created = [];
  let done = 0;
  for (const [file, list] of byFile) {
    const section = figma.createSection();
    section.name = file.replace(/\.html$/, '');
    figma.currentPage.appendChild(section);
    let cx = PAD, cy = PAD, rowH = 0, maxX = 0;
    for (const s of list) {
      if (cx > PAD && cx + s.width > MAXW) { cx = PAD; cy += rowH + GAP + 40; rowH = 0; }
      s.root.x = cx; s.root.y = cy + 40; // chừa chỗ cho tên
      s.root.n = s.name;
      const frame = await make(s.root, section);
      if (frame) frame.name = s.name;
      cx += s.width + GAP;
      rowH = Math.max(rowH, s.height);
      maxX = Math.max(maxX, cx);
      done++;
      await tick();
    }
    section.x = 0; section.y = y;
    section.resizeWithoutConstraints(Math.max(maxX - GAP + PAD, 200), cy + 40 + rowH + PAD);
    y += section.height + 160;
    created.push(section);
    post('log', file + ': ' + list.length + ' màn (' + done + '/' + screens.length + ')');
  }
  figma.viewport.scrollAndZoomIntoView(created);
  let msg = 'Xong: ' + screens.length + ' màn, ' + stats.f + ' khung, ' + stats.t + ' dòng chữ, ' + stats.svg + ' icon.';
  if (stats.svgFail) msg += ' ' + stats.svgFail + ' icon lỗi, bỏ qua.';
  if (missing.size) msg += ' Thiếu font: ' + [...missing].join(', ') + ' (đã dùng Inter Regular).';
  figma.ui.postMessage({ type: 'done', text: msg });
  figma.notify(msg);
}

// Đổi tên frame đã dựng, không dựng lại: ghép theo thứ tự trong Section trùng tên file mock.
function renameOnly(data, filter) {
  const screens = data.screens.filter(s => !filter || s.file.includes(filter));
  const byFile = new Map();
  screens.forEach(s => { if (!byFile.has(s.file)) byFile.set(s.file, []); byFile.get(s.file).push(s); });
  const lines = [];
  for (const [file, list] of byFile) {
    const name = file.replace(/\.html$/, '');
    const sections = figma.currentPage.children.filter(n => n.type === 'SECTION' && n.name === name);
    if (!sections.length) { lines.push(name + ': không thấy Section trên trang này.'); continue; }
    const sec = sections[sections.length - 1];
    const frames = sec.children.filter(n => n.type === 'FRAME');
    if (frames.length !== list.length) { lines.push(name + ': lệch số màn (' + frames.length + ' khung, ' + list.length + ' tên). Bỏ qua.'); continue; }
    frames.forEach((f, i) => { f.name = list[i].name; });
    lines.push(name + ': đã đổi tên ' + frames.length + ' khung.');
  }
  return lines.join('\n');
}

figma.ui.onmessage = async (msg) => {
  if (msg.type === 'rename') {
    try { figma.ui.postMessage({ type: 'done', text: renameOnly(msg.data, msg.filter) }); }
    catch (e) { figma.ui.postMessage({ type: 'done', text: 'Lỗi: ' + (e && e.message ? e.message : e) }); }
    return;
  }
  if (msg.type !== 'import') return;
  try { await run(msg.data, msg.filter); }
  catch (e) { figma.ui.postMessage({ type: 'done', text: 'Lỗi: ' + (e && e.message ? e.message : e) }); }
};
