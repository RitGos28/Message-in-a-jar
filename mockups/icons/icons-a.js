// Icons 1–40 (kept from the first round of ideas).
const ICONS_A = [
{ n: 1, name: 'Origami Jar', tag: 'kept', concept: 'A jar folded from one sheet of paper: the note becomes the vessel.', svg: () => {
  const P = [[42,34],[66,34],[72,42],[74,80],[70,84],[38,84],[34,80],[36,42]], M = [54,60];
  const tones = ['#F3EBDD','#D9CBB3','#B8A68A','#F3EBDD','#D9CBB3','#B8A68A','#D9CBB3','#F3EBDD'];
  return bg('#2F3A4A') + P.map((p, i) => { const q = P[(i + 1) % P.length];
    return `<polygon points="${p} ${q} ${M}" fill="${tones[i]}" stroke="#2F3A4A" stroke-width=".6" stroke-linejoin="round"/>`; }).join('') +
    `<polygon points="40,26 70,26 67,33 43,33" fill="#D9CBB3"/>`; } },

{ n: 2, name: 'Gingham Jam Lid', tag: 'kept', concept: 'A jam-jar lid from above, cloth cover tied with twine.', svg: (id) =>
  bg('#F6D9D3') + `<defs><pattern id="${id}p" width="10" height="10" patternUnits="userSpaceOnUse"><rect width="10" height="10" fill="#fff"/><rect width="5" height="10" fill="#C8473D" opacity=".55"/><rect width="10" height="5" fill="#C8473D" opacity=".55"/></pattern></defs>` +
  `<g fill="url(#${id}p)"><circle cx="54" cy="54" r="27"/>${around(16, 27).map(([x, y]) => `<circle cx="${x}" cy="${y}" r="5.5"/>`).join('')}</g>` +
  `<circle cx="54" cy="54" r="21" fill="none" stroke="#A7804F" stroke-width="3"/>` +
  `<ellipse cx="48" cy="33" rx="5" ry="3" fill="none" stroke="#A7804F" stroke-width="2.2"/><ellipse cx="60" cy="33" rx="5" ry="3" fill="none" stroke="#A7804F" stroke-width="2.2"/><circle cx="54" cy="33" r="2.4" fill="#A7804F"/>` },

{ n: 3, name: 'Three Vessels', tag: 'kept', concept: 'Jar, bottle and ring box overlap as one mark for all three jar types.', svg: () =>
  bg('#FDF6E3') + `<g fill="#1F2D3D" stroke="#FDF6E3" stroke-width="2" stroke-linejoin="round">` +
  `<path d="${jarD(39, 44, 24, 38)}"/><path d="${bottleD(55, 32, 18, 50)}"/><rect x="60" y="66" width="18" height="16" rx="2"/><path d="M60 66 Q69 54 78 66Z"/></g>` +
  `<rect x="31" y="39" width="16" height="5" rx="1.5" fill="#F2C14E"/><circle cx="69" cy="57" r="2.6" fill="#F2C14E"/><rect x="51.5" y="28" width="7" height="5" rx="1" fill="#F2C14E"/>` },

{ n: 4, name: 'Mason Thread Macro', tag: 'kept', concept: 'Extreme close-up of a jar neck\'s screw threads: twist to open.', svg: (id) =>
  bg('#14302B') + `<defs><clipPath id="${id}c"><circle cx="54" cy="54" r="33"/></clipPath></defs><g clip-path="url(#${id}c)">` +
  `<rect x="26" y="30" width="56" height="56" rx="10" fill="#9FD3C7" opacity=".9"/>` +
  [34, 44, 54, 64].map((y) => `<rect x="28" y="${y}" width="52" height="6" rx="3" fill="#5BA89A" transform="rotate(-6 54 ${y + 3})"/>`).join('') +
  `<rect x="30" y="34" width="4" height="46" rx="2" fill="#E8F6F2" opacity=".7"/></g>` },

{ n: 5, name: 'Tied Scroll', tag: 'kept', concept: 'One rolled note tied with string: the message without its container.', svg: () =>
  bg('#22223B') + `<g transform="rotate(-35 54 54)"><rect x="26" y="45" width="56" height="18" rx="9" fill="#F7E7C6"/>` +
  `<circle cx="30" cy="54" r="9" fill="#D4B483"/><circle cx="30" cy="54" r="4" fill="none" stroke="#F7E7C6" stroke-width="1.6"/>` +
  `<circle cx="78" cy="54" r="9" fill="#D4B483"/><circle cx="78" cy="54" r="4" fill="none" stroke="#F7E7C6" stroke-width="1.6"/>` +
  `<rect x="51.5" y="43" width="5" height="22" fill="#8C2F39"/><path d="M56 65l6 10M53 65l-4 11" stroke="#8C2F39" stroke-width="2.5" stroke-linecap="round"/></g>` },

{ n: 6, name: 'Cork and Curl', tag: 'kept', concept: 'A cork with a rolled message curling beside it: a bottle without drawing one.', svg: () =>
  bg('#3B5B7A') + `<path d="M58 60C66 50 61 41 69 33" fill="none" stroke="#FFF8EC" stroke-width="7" stroke-linecap="round"/><circle cx="71" cy="31" r="6" fill="#FFF8EC"/><circle cx="71" cy="31" r="2.6" fill="none" stroke="#C9BFAE" stroke-width="1.3"/>` +
  `<polygon points="39,40 69,40 66,64 42,64" fill="#C69C6D"/><ellipse cx="54" cy="40" rx="15" ry="4" fill="#D8B48A"/>` +
  [[47,50],[58,47],[52,56],[61,58],[45,60]].map(([x, y]) => `<circle cx="${x}" cy="${y}" r="1.4" fill="#8A6440"/>`).join('') },

{ n: 7, name: 'Pressed Bloom Jar', tag: 'kept', concept: 'One pressed flower suspended in glass: a day kept at its best.', svg: () =>
  bg('#F5EFE6') + `<path d="${jarD(54, 34, 40, 50)}" fill="#3D405B" fill-opacity=".05" stroke="#3D405B" stroke-width="2.5" stroke-linejoin="round"/><rect x="43" y="27" width="22" height="6" rx="2" fill="#3D405B"/>` +
  `<path d="M54 60Q50 70 52 80" fill="none" stroke="#81B29A" stroke-width="2"/><ellipse cx="49" cy="71" rx="4" ry="2" fill="#81B29A" transform="rotate(-30 49 71)"/>` +
  [0, 1, 2, 3, 4].map((k) => `<ellipse cx="54" cy="50" rx="3.4" ry="6" fill="#E07A5F" transform="rotate(${k * 72} 54 56)"/>`).join('') + `<circle cx="54" cy="56" r="2.6" fill="#F2CC8F"/>` },

{ n: 8, name: 'Snow Globe Note', tag: 'kept', concept: 'A snow globe whose snow is one folded note: winter, the year-end opening.', svg: () =>
  bg('#13294B') + `<circle cx="54" cy="50" r="24" fill="#8FB8DE" fill-opacity=".3" stroke="#8FB8DE" stroke-width="2"/>` +
  note(47, 43, 16, 11, '#FFFFFF', '#13294B') +
  [[40,40],[62,34],[68,54],[44,60],[58,64],[50,32]].map(([x, y]) => `<circle cx="${x}" cy="${y}" r="1.5" fill="#fff"/>`).join('') +
  `<path d="M37 41A19 19 0 0 1 48 30" fill="none" stroke="#fff" stroke-width="2.5" stroke-linecap="round" opacity=".75"/>` +
  `<polygon points="34,72 74,72 70,84 38,84" fill="#B5835A"/>` },

{ n: 9, name: 'Day Dot Grid', tag: 'kept', concept: 'A dot a day in a 5×5 grid; the last one is a star for opening day.', svg: () => {
  let s = bg('#0B1D2A');
  for (let i = 0; i < 24; i++) s += `<circle cx="${34 + (i % 5) * 10}" cy="${34 + Math.floor(i / 5) * 10}" r="3.2" fill="#E8D8B0" opacity="${R(0.4 + 0.6 * i / 23)}"/>`;
  return s + star4(74, 74, 6.5, '#FFC857'); } },

{ n: 10, name: 'Twelve Arc Year', tag: 'kept', concept: 'The year as 12 month arcs; December glows open.', svg: () => {
  let s = bg('#1B1B2F');
  for (let i = 0; i < 12; i++) { const a = -90 + i * 30 + 2;
    if (i === 11) s += `<path d="${arcD(54, 54, 26, a, a + 26)}" stroke="#F4A259" stroke-width="16" opacity=".25" fill="none"/>`;
    s += `<path d="${arcD(54, 54, 26, a, a + 26)}" stroke="${i === 11 ? '#F4A259' : '#4F6D7A'}" stroke-width="9" fill="none"/>`; }
  return s; } },

{ n: 11, name: 'Sediment Jar', tag: 'kept', concept: 'Days settle like layers of sand art: a slow record of a year.', svg: (id) => {
  const cols = ['#FBE7C6', '#F7CBA8', '#F3B391', '#C9786F', '#A3485A', '#6E3B4A', '#3A2E39'];
  let bands = '';
  cols.forEach((c, i) => { const y = 34 + i * 8; bands += `<path d="M28 ${y}Q41 ${y - 3} 54 ${y}T80 ${y}V90H28Z" fill="${c}"/>`; });
  return bg('#FBE7C6') + `<defs><clipPath id="${id}c"><path d="${jarD(54, 30, 44, 54)}"/></clipPath></defs><g clip-path="url(#${id}c)">${bands}</g>` +
    `<path d="${jarD(54, 30, 44, 54)}" fill="none" stroke="#3A2E39" stroke-width="2"/><rect x="40" y="23" width="28" height="6" rx="1.5" fill="#3A2E39"/>`; } },

{ n: 12, name: 'Bauhaus Jar', tag: 'kept', concept: 'A jar from three primitives in primary colours.', svg: () =>
  bg('#F1FAEE') + `<rect x="40" y="26" width="28" height="8" fill="#E63946"/><path d="M32 58A22 22 0 0 1 76 58Z" fill="#F1C453"/><rect x="32" y="60" width="44" height="24" fill="#1D3557"/>` },

{ n: 13, name: 'Nested Arches', tag: 'kept', concept: 'Jar shoulders repeated inward like a tunnel, toward the sealed centre.', svg: () => {
  const arch = (w, h, c) => { const x = 54 - w / 2, t = 84 - h; return `<path d="M${x} 84V${t + w / 2}A${w / 2} ${w / 2} 0 0 1 ${x + w} ${t + w / 2}V84Z" fill="${c}"/>`; };
  return bg('#F7E1D7') + arch(60, 58, '#2B193D') + arch(46, 46, '#5C3C92') + arch(32, 34, '#A77DC2') + arch(18, 22, '#F7E1D7') + `<circle cx="54" cy="74" r="3" fill="#2B193D"/>`; } },

{ n: 14, name: 'Sealed Honeycomb', tag: 'kept', concept: 'One honeycomb cell, half capped in wax: still filling.', svg: (id) => {
  const hex = '82,54 68,78.2 40,78.2 26,54 40,29.8 68,29.8';
  return bg('#5A3A1A') + `<defs><clipPath id="${id}c"><polygon points="${hex}"/></clipPath></defs><polygon points="${hex}" fill="#F2A541"/>` +
    `<path clip-path="url(#${id}c)" d="M20 20H88V54H70Q67 54 67 59Q67 65 63 65Q59 65 59 59V55H49Q46 55 46 62Q46 68 42 68Q38 68 38 62V53H20Z" fill="#FFE9B5"/>` +
    `<ellipse cx="46" cy="38" rx="6" ry="2.4" fill="#fff" opacity=".7"/>`; } },

{ n: 15, name: 'Pixel Jar', tag: 'kept', concept: 'An 8-bit jar holding one glowing pixel.', svg: () => {
  const map = ['...LLLL...', '..GGGGGG..', '.GHiiiiiG.', '.GHiiiiiG.', '.GiiiiiiG.', '.GiiiYiiG.', '.GiiiiiiG.', '.GiiiiiiG.', '.GiiiiiiG.', '..GGGGGG..'];
  const col = { L: '#CBDBFC', G: '#5B6EE1', H: '#CBDBFC', Y: '#FBF236', i: 'rgba(91,110,225,.28)' };
  let s = bg('#222034');
  map.forEach((row, r) => [...row].forEach((c, k) => { if (col[c]) s += `<rect x="${R(26 + k * 5.6)}" y="${R(26 + r * 5.6)}" width="5.7" height="5.7" fill="${col[c]}"/>`; }));
  return s; } },

{ n: 16, name: 'Keyhole Bottle', tag: 'kept', concept: 'A keyhole that also reads as a bottle: sealed until the key turns.', svg: () =>
  bg('#F5F1E3') + `<path fill-rule="evenodd" fill="#0F3D3E" d="M54 22A32 32 0 1 1 53.99 22ZM48.3 51A9 9 0 1 1 59.7 51L64 72H44Z"/><circle cx="54" cy="54" r="32" fill="none" stroke="#E2C044" stroke-width="2"/>` },

{ n: 17, name: 'Drop Cutout', tag: 'kept', concept: 'A water drop with a tiny jar cut out: ocean and personal jar at once.', svg: () =>
  bg('#FFFDF7') + `<path d="M54 22C54 22 30 46 30 62A24 24 0 0 0 78 62C78 46 54 22 54 22Z" fill="#0077B6"/>` +
  `<path d="${jarD(54, 55, 16, 22)}" fill="#FFFDF7"/><rect x="49" y="51" width="10" height="3" rx="1" fill="#FFFDF7"/>` +
  `<path d="M38 60A17 17 0 0 0 44 76" fill="none" stroke="#90E0EF" stroke-width="3" stroke-linecap="round"/>` },

{ n: 18, name: 'Cupped Hands', tag: 'kept', concept: 'Two cupped hands hold a glowing point between them.', svg: () => {
  const hand = 'M24 40Q22 34 27 33Q31 33 32 38L35 56Q38 76 54 82V87Q30 86 25 66Z';
  return bg('#2D1E2F') + `<circle cx="54" cy="62" r="11" fill="#F4D35E" opacity=".18"/><circle cx="54" cy="62" r="3.2" fill="#F4D35E"/>` +
    `<path d="${hand}" fill="#F4D35E"/><path d="${hand}" fill="#EE964B" transform="translate(108 0) scale(-1 1)"/>`; } },

{ n: 19, name: 'Speech Jar', tag: 'kept', concept: 'A speech bubble whose hollow is a jar: words kept, not spoken.', svg: () =>
  bg('#2E2A4F') + `<path d="M40 26H68Q84 26 84 42V60Q84 76 68 76H44L34 86L36 76Q24 74 24 60V42Q24 26 40 26Z" fill="#FF6B6B"/>` +
  `<path d="${jarD(54, 38, 26, 32)}" fill="#2E2A4F"/><rect x="47" y="33" width="14" height="4" rx="1" fill="#2E2A4F"/>` },

{ n: 20, name: 'Folded Corner Reveal', tag: 'kept', concept: 'A note with one corner folded back, showing a jar on the hidden side.', svg: () =>
  bg('#1B2F23') + `<polygon points="26,26 54,26 82,54 82,82 26,82" fill="#FAF3DD" stroke="#FAF3DD" stroke-width="3" stroke-linejoin="round"/>` +
  `<polygon points="54,54 82,54 80,58 56,58" fill="#000" opacity=".2"/><polygon points="54,26 54,54 82,54" fill="#4A7C59"/>` +
  `<path d="${jarD(61, 38, 11, 13)}" fill="#C8D5B9"/><rect x="58" y="35.5" width="6" height="2" fill="#C8D5B9"/>` },

{ n: 21, name: 'Lid Eclipse', tag: 'kept', concept: 'A dark disc almost covers a bright one: light sealed in.', svg: (id) =>
  bg('#0A0A12') + `<defs><radialGradient id="${id}g"><stop offset=".6" stop-color="#FF8C42" stop-opacity=".55"/><stop offset="1" stop-color="#FF8C42" stop-opacity="0"/></radialGradient></defs>` +
  `<circle cx="54" cy="54" r="36" fill="url(#${id}g)"/><circle cx="54" cy="54" r="28" fill="#FFD580"/><circle cx="51" cy="51" r="27" fill="#0A0A12"/>` },

{ n: 22, name: 'The J Hook', tag: 'kept', concept: 'A lowercase j: the dot is a lid, the hook a jar base.', svg: () =>
  bg('#F4F1DE') + `<path d="M58 40V70Q58 82 46 82Q39 82 36 78" fill="none" stroke="#2A9D8F" stroke-width="10" stroke-linecap="round"/><rect x="49" y="25" width="18" height="7" rx="3" fill="#E76F51"/>` },

{ n: 23, name: 'MJ Shoulders', tag: 'kept', concept: 'An M whose humps are jar shoulders; the middle stroke drops into a J.', svg: () =>
  bg('#F1E9DA') + `<path d="M32 80V50A11 11 0 0 1 54 50V76Q54 84 46 84M54 50A11 11 0 0 1 76 50V80" fill="none" stroke="#3D348B" stroke-width="7" stroke-linecap="round" stroke-linejoin="round"/>` +
  `<rect x="35" y="31" width="16" height="4" rx="2" fill="#F7B801"/><rect x="57" y="31" width="16" height="4" rx="2" fill="#F7B801"/>` },

{ n: 24, name: 'Ampersand Jar', tag: 'kept', concept: 'A bold & (you and me), capped like a jar: for shared jars.', svg: () =>
  bg('#FFF8F0') + `<text x="54" y="82" text-anchor="middle" font-family="Georgia, 'Times New Roman', serif" font-weight="700" font-size="64" fill="#D1495B">&amp;</text><rect x="38" y="27" width="22" height="5" rx="2" fill="#EDAE49"/>` },

{ n: 25, name: 'Sealed Quote', tag: 'kept', concept: 'A heavy closing quote stamped with wax: someone\'s words, sealed.', svg: () => {
  const q = (x) => `<circle cx="${x}" cy="44" r="10" fill="#1F1F1F"/><path d="M${x + 10} 44Q${x + 11} 62 ${x - 5} 70Q${x + 2} 60 ${x} 54Z" fill="#1F1F1F"/>`;
  return bg('#F2E8CF') + q(40) + q(64) + `<g fill="#9B2226"><circle cx="70" cy="70" r="8"/>${around(12, 7.6, 70, 70).map(([x, y]) => `<circle cx="${x}" cy="${y}" r="2.4"/>`).join('')}</g><circle cx="70" cy="70" r="4.5" fill="none" stroke="#6E1519" stroke-width="1.4"/>`; } },

{ n: 26, name: 'Solstice Horizon', tag: 'kept', concept: 'The jar opens on the solstice: a low sun sits inside it.', svg: (id) =>
  bg('#0E1628') + `<defs><clipPath id="${id}c"><path d="${jarD(54, 30, 44, 54)}"/></clipPath><linearGradient id="${id}s" x2="0" y2="1"><stop offset="0" stop-color="#1D2D50"/><stop offset="1" stop-color="#F9A26C"/></linearGradient></defs>` +
  `<g clip-path="url(#${id}c)"><rect x="20" y="20" width="70" height="46" fill="url(#${id}s)"/><circle cx="54" cy="66" r="12" fill="#FFE3B3"/><rect x="20" y="66" width="70" height="30" fill="#0E1628"/></g>` +
  `<path d="${jarD(54, 30, 44, 54)}" fill="none" stroke="#FFE3B3" stroke-opacity=".45" stroke-width="1.5"/><rect x="40" y="23" width="28" height="6" rx="2" fill="#F9A26C"/>` },

{ n: 27, name: 'Last Page Curl', tag: 'kept', concept: 'A tear-off calendar curls up to reveal a star: reveal day.', svg: () =>
  bg('#1D3557') + `<rect x="28" y="32" width="52" height="52" rx="6" fill="#fff"/><path d="M52 84Q62 70 80 58V78Q80 84 74 84Z" fill="#E9EEF5"/>` +
  `<polygon points="${starPts(70, 74, 5, 6.5, 2.8)}" fill="#FFD166"/><path d="M52 84Q60 72 80 58Q66 74 52 84Z" fill="#CBD5E1"/><rect x="28" y="27" width="52" height="7" rx="3" fill="#E63946"/>` },

{ n: 28, name: 'Sun Wax Seal', tag: 'kept', concept: 'A wax seal pressed with a sun: sealed until the solstice.', svg: () =>
  bg('#F2D0A4') + `<g fill="#A4243B"><circle cx="54" cy="54" r="26"/>${around(14, 25).map(([x, y], i) => `<circle cx="${x}" cy="${y}" r="${[4.5, 5.2, 4, 5][i % 4]}"/>`).join('')}</g><circle cx="54" cy="54" r="19" fill="#7B1E2B"/><circle cx="54" cy="54" r="6" fill="#F2D0A4"/>` +
  around(8, 1, 54, 54).map((_, i) => { const a = (i * 45 * Math.PI) / 180; return `<line x1="${R(54 + 9 * Math.cos(a))}" y1="${R(54 + 9 * Math.sin(a))}" x2="${R(54 + 15 * Math.cos(a))}" y2="${R(54 + 15 * Math.sin(a))}" stroke="#F2D0A4" stroke-width="2.5" stroke-linecap="round"/>`; }).join('') },

{ n: 29, name: 'Kintsugi Lid', tag: 'kept', concept: 'A lid mended with a gold seam; the crack is where it will open.', svg: (id) =>
  bg('#141414') + `<defs><linearGradient id="${id}g"><stop offset="0" stop-color="#D4AF37"/><stop offset=".5" stop-color="#F5E6A8"/><stop offset="1" stop-color="#D4AF37"/></linearGradient><clipPath id="${id}c"><circle cx="54" cy="54" r="30"/></clipPath></defs>` +
  `<circle cx="54" cy="54" r="30" fill="#3A3A3A"/><circle cx="54" cy="54" r="24" fill="none" stroke="#4C4C4C" stroke-width="2"/>` +
  `<polyline clip-path="url(#${id}c)" points="22,38 32,44 40,41 49,52 58,49 66,60 76,62 88,70" fill="none" stroke="url(#${id}g)" stroke-width="2.6" stroke-linejoin="round" stroke-linecap="round"/>` },

{ n: 30, name: 'Compass Cork', tag: 'kept', concept: 'A compass star whose hub is a cork: the destination is unknown.', svg: () => {
  let s = bg('#0B132B') + `<circle cx="54" cy="54" r="33" fill="none" stroke="#F0EAD6" stroke-opacity=".3"/>`;
  for (let k = 0; k < 4; k++) s += `<g transform="rotate(${k * 90} 54 54)"><polygon points="54,24 54,54 47,47" fill="#5BC0BE"/><polygon points="54,24 54,54 61,47" fill="#3A8F8D"/></g>`;
  return s + `<circle cx="54" cy="54" r="9" fill="#C69C6D"/><circle cx="51" cy="52" r="1.2" fill="#8A6440"/><circle cx="57" cy="55" r="1.2" fill="#8A6440"/><circle cx="53" cy="58" r="1.2" fill="#8A6440"/>`; } },

{ n: 31, name: 'Gyre', tag: 'kept', concept: 'An ocean-gyre spiral with a tiny bottle riding the outer arm.', svg: (id) => {
  const pts = []; for (let t = 0; t <= 1; t += 0.01) { const a = t * 3 * 2 * Math.PI, r = 4 + 26 * t; pts.push(`${R(54 + r * Math.cos(a))},${R(54 + r * Math.sin(a))}`); }
  return bg('#03045E') + `<defs><linearGradient id="${id}g"><stop offset="0" stop-color="#CAF0F8"/><stop offset="1" stop-color="#00B4D8"/></linearGradient></defs>` +
    `<polyline points="${pts.join(' ')}" fill="none" stroke="url(#${id}g)" stroke-width="4.5" stroke-linecap="round" stroke-linejoin="round"/>` +
    `<path d="${bottleD(80, 44, 8, 16)}" fill="#FFB4A2" transform="rotate(90 80 52)"/>`; } },

{ n: 32, name: 'Firefly Jar', tag: 'kept', concept: 'A dark jar holding one firefly of light: a memory kept glowing.', svg: (id) =>
  bg('#0D1B2A') + `<defs><radialGradient id="${id}g"><stop offset="0" stop-color="#FFF3B0" stop-opacity=".9"/><stop offset="1" stop-color="#E9C46A" stop-opacity="0"/></radialGradient></defs>` +
  `<path d="${jarD(54, 32, 44, 52)}" fill="none" stroke="#415A77" stroke-width="2"/><rect x="41" y="26" width="26" height="6" rx="2" fill="#415A77"/>` +
  `<circle cx="56" cy="60" r="18" fill="url(#${id}g)"/><circle cx="56" cy="60" r="3.5" fill="#FFF3B0"/>` },

{ n: 33, name: 'Jar Moon', tag: 'kept', concept: 'A crescent moon capped like a jar: night, quiet, kept.', svg: (id) =>
  bg('#1A1A40') + `<defs><mask id="${id}m"><rect width="108" height="108" fill="#fff"/><circle cx="64" cy="53" r="21" fill="#000"/></mask></defs>` +
  `<circle cx="54" cy="58" r="24" fill="#F6E7B4" mask="url(#${id}m)"/><rect x="35" y="30" width="20" height="6" rx="2" fill="#F6E7B4" transform="rotate(-20 45 33)"/>` +
  [[74, 36], [80, 48], [70, 46]].map(([x, y]) => `<circle cx="${x}" cy="${y}" r="1.6" fill="#9D8DF1"/>`).join('') },

{ n: 34, name: 'Sleepy Jar', tag: 'kept', concept: 'A jar that dozes in a nightcap all year and wakes on Dec 21.', svg: () =>
  bg('#CDB4DB') + `<rect x="32" y="42" width="44" height="44" rx="14" fill="#FFF1E6"/>` +
  `<path d="M32 48Q48 14 80 30Q87 40 85 52Q78 38 70 42Q52 42 32 48Z" fill="#3C096C"/><circle cx="85" cy="54" r="4" fill="#F9C74F"/>` +
  `<path d="M41 64q4 3.5 8 0M59 64q4 3.5 8 0" fill="none" stroke="#3C096C" stroke-width="2.5" stroke-linecap="round"/><circle cx="54" cy="74" r="2.2" fill="#3C096C"/>` },

{ n: 35, name: 'Hermit Crab', tag: 'kept', concept: 'A hermit crab wearing a tiny jar as its shell, washing up somewhere new.', svg: () =>
  bg('#A8DADC') + `<rect x="0" y="78" width="108" height="30" fill="#FDF0D5"/>` +
  `<g transform="rotate(15 60 54)"><path d="${jarD(60, 38, 30, 36)}" fill="#F4A261"/><rect x="52" y="33" width="16" height="5" rx="1.5" fill="#E76F51"/></g>` +
  `<ellipse cx="42" cy="74" rx="10" ry="6" fill="#E76F51"/><path d="M38 69L35 60M45 69L47 60" stroke="#E76F51" stroke-width="2"/><circle cx="35" cy="59" r="2.5" fill="#3B2A2A"/><circle cx="47" cy="59" r="2.5" fill="#3B2A2A"/>` +
  `<circle cx="31" cy="76" r="6" fill="#E76F51"/><polygon points="26,73 31,76 26,79" fill="#A8DADC"/>` },

{ n: 36, name: 'Monoline Gold', tag: 'kept', concept: 'One gold line draws the jar and loops once inside as a note.', svg: (id) =>
  bg('#111111') + `<defs><radialGradient id="${id}v"><stop offset=".5" stop-color="#1C1C1C"/><stop offset="1" stop-color="#0A0A0A"/></radialGradient></defs><rect width="108" height="108" fill="url(#${id}v)"/>` +
  `<path d="M44 28H64M48 31V35C34 39 34 48 34 56V78Q34 84 40 84H68Q74 84 74 78V56C74 48 74 39 60 35V31M54 84V72C46 70 46 58 54 58C62 58 62 70 54 72" fill="none" stroke="#C9A227" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round"/>` },

{ n: 37, name: 'Glass Pebble', tag: 'kept', concept: 'The jar reduced to one frosted glass form holding a gold point.', svg: (id) =>
  bg('#DDE5ED') + `<defs><linearGradient id="${id}g" x2="0" y2="1"><stop offset="0" stop-color="#fff" stop-opacity=".9"/><stop offset="1" stop-color="#fff" stop-opacity=".55"/></linearGradient><filter id="${id}f" x="-30%" y="-30%" width="160%" height="160%"><feDropShadow dx="0" dy="3" stdDeviation="3" flood-color="#5C6B7A" flood-opacity=".3"/></filter></defs>` +
  `<rect x="26" y="24" width="56" height="60" rx="22" fill="url(#${id}g)" stroke="#fff" filter="url(#${id}f)"/><path d="M34 40Q36 30 46 28" fill="none" stroke="#fff" stroke-width="2.5" stroke-linecap="round"/><circle cx="54" cy="60" r="3.5" fill="#B8892E"/>` },

{ n: 38, name: 'Lid Rings', tag: 'kept', concept: 'Only a lid from above: sealed, with one small exit.', svg: () =>
  bg('#F4F1EA') + `<circle cx="54" cy="54" r="28" fill="none" stroke="#2F2F2F" stroke-width="6"/><path d="${arcD(54, 54, 18, -35, 305)}" fill="none" stroke="#2F2F2F" stroke-width="3" stroke-linecap="round"/><circle cx="70.3" cy="37.7" r="2.6" fill="#C1666B"/>` },

{ n: 39, name: 'Riso Overprint', tag: 'kept', concept: 'Two offset jars in riso pink and blue overprint into purple: two people, one jar.', svg: () =>
  bg('#F5F0E6') + `<g style="mix-blend-mode:multiply"><path d="${jarD(49, 30, 38, 50)}" fill="#FF48B0"/><rect x="40" y="25" width="18" height="5" rx="1.5" fill="#FF48B0"/></g>` +
  `<g style="mix-blend-mode:multiply"><path d="${jarD(58, 36, 38, 50)}" fill="#0078BF"/><rect x="49" y="31" width="18" height="5" rx="1.5" fill="#0078BF"/></g>` },

{ n: 40, name: 'Aurora Jar', tag: 'kept', concept: 'A jar holding the northern lights: the winter sky kept inside.', svg: (id) =>
  bg('#0B0C2A') + `<defs><clipPath id="${id}c"><path d="${jarD(54, 32, 44, 52)}"/></clipPath><linearGradient id="${id}g" x2="0" y2="1"><stop offset="0" stop-color="#3DFFB0"/><stop offset=".55" stop-color="#7B5CFF"/><stop offset="1" stop-color="#7B5CFF" stop-opacity="0"/></linearGradient><filter id="${id}b"><feGaussianBlur stdDeviation="1.2"/></filter></defs>` +
  `<g clip-path="url(#${id}c)" filter="url(#${id}b)">` + [40, 54, 66].map((x, i) => `<path d="M${x} 30C${x + 8} 44 ${x - 8} 58 ${x + 2} 84" fill="none" stroke="url(#${id}g)" stroke-width="${7 - i}" opacity=".85"/>`).join('') + `</g>` +
  `<path d="${jarD(54, 32, 44, 52)}" fill="none" stroke="#E6E8FF" stroke-opacity=".35" stroke-width="1.5"/><rect x="41" y="26" width="26" height="6" rx="2" fill="#1A1B40" stroke="#E6E8FF" stroke-opacity=".5"/>` +
  [[26, 26], [84, 32], [80, 80], [24, 70]].map(([x, y]) => `<circle cx="${x}" cy="${y}" r="1" fill="#E6E8FF"/>`).join('') },
];
