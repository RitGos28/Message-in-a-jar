// Geometry helpers for the icon sheet. All icons are drawn on a 108×108 canvas.
const R = (n) => Math.round(n * 100) / 100;
const bg = (c) => `<rect width="108" height="108" fill="${c}"/>`;

// Jar body with neck and rounded shoulders: centre x, top y, width, height.
function jarD(cx, top, w, h) {
  const nw = w * 0.32, n = h * 0.08, s = h * 0.3, r = w * 0.2;
  const L = cx - w / 2, Rt = cx + w / 2, B = top + h;
  return `M${R(cx - nw)} ${R(top)}H${R(cx + nw)}V${R(top + n)}C${R(Rt)} ${R(top + n + (s - n) * 0.15)} ${R(Rt)} ${R(top + s * 0.75)} ${R(Rt)} ${R(top + s)}V${R(B - r)}Q${R(Rt)} ${R(B)} ${R(Rt - r)} ${R(B)}H${R(L + r)}Q${R(L)} ${R(B)} ${R(L)} ${R(B - r)}V${R(top + s)}C${R(L)} ${R(top + s * 0.75)} ${R(L)} ${R(top + n + (s - n) * 0.15)} ${R(cx - nw)} ${R(top + n)}Z`;
}

// Bottle with long neck: centre x, top y (top of neck), width, height.
function bottleD(cx, top, w, h) {
  const nw = w * 0.18, nh = h * 0.3, sh = h * 0.16, r = w * 0.22;
  const L = cx - w / 2, Rt = cx + w / 2, B = top + h;
  return `M${R(cx - nw)} ${R(top)}H${R(cx + nw)}V${R(top + nh)}C${R(Rt)} ${R(top + nh + sh * 0.2)} ${R(Rt)} ${R(top + nh + sh * 0.6)} ${R(Rt)} ${R(top + nh + sh)}V${R(B - r)}Q${R(Rt)} ${R(B)} ${R(Rt - r)} ${R(B)}H${R(L + r)}Q${R(L)} ${R(B)} ${R(L)} ${R(B - r)}V${R(top + nh + sh)}C${R(L)} ${R(top + nh + sh * 0.6)} ${R(L)} ${R(top + nh + sh * 0.2)} ${R(cx - nw)} ${R(top + nh)}Z`;
}

// Star / crimp polygon points: n tips, outer and inner radius, rotation in degrees.
function starPts(cx, cy, n, ro, ri, rot = -90) {
  const p = [];
  for (let i = 0; i < n * 2; i++) {
    const a = ((rot + (i * 180) / n) * Math.PI) / 180, r = i % 2 ? ri : ro;
    p.push(`${R(cx + r * Math.cos(a))},${R(cy + r * Math.sin(a))}`);
  }
  return p.join(' ');
}
const star4 = (cx, cy, r, fill, extra = '') => `<polygon points="${starPts(cx, cy, 4, r, r * 0.32)}" fill="${fill}" ${extra}/>`;

// n points evenly spaced on a circle.
function around(n, r, cx = 54, cy = 54, rot = -90) {
  return Array.from({ length: n }, (_, i) => {
    const a = ((rot + (i * 360) / n) * Math.PI) / 180;
    return [R(cx + r * Math.cos(a)), R(cy + r * Math.sin(a))];
  });
}

// Arc path between two angles (degrees, 0 = 3 o'clock, clockwise).
function arcD(cx, cy, r, a0, a1) {
  const p = (a) => [R(cx + r * Math.cos((a * Math.PI) / 180)), R(cy + r * Math.sin((a * Math.PI) / 180))];
  const [x0, y0] = p(a0), [x1, y1] = p(a1);
  return `M${x0} ${y0}A${r} ${r} 0 ${a1 - a0 > 180 ? 1 : 0} 1 ${x1} ${y1}`;
}

// Small folded note: rectangle with an envelope-style flap line.
const note = (x, y, w, h, fill, line) =>
  `<rect x="${x}" y="${y}" width="${w}" height="${h}" rx="1.5" fill="${fill}"/><polyline points="${x},${y} ${R(x + w / 2)},${R(y + h * 0.5)} ${x + w},${y}" fill="none" stroke="${line}" stroke-width="1.2" stroke-linejoin="round"/>`;
