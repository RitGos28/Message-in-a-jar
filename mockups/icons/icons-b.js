// Icons 41–75 (new in the Opus round).
const ICONS_B = [
{ n: 41, name: 'Shadow Knows', tag: 'new', concept: 'A plain note stands upright; its shadow is a jar.', svg: () =>
  bg('#F2E6D0') + `<path d="${jarD(52, 42, 22, 34)}" fill="#2B2B3A" opacity=".33" transform="translate(52 76) scale(1 .5) rotate(90) translate(-52 -76)"/>` +
  `<line x1="20" y1="76" x2="88" y2="76" stroke="#2B2B3A" stroke-opacity=".25" stroke-width="1.2"/>` +
  `<rect x="30" y="46" width="22" height="30" rx="1.5" fill="#FFFDF8" stroke="#2B2B3A" stroke-opacity=".5"/><line x1="30" y1="56" x2="52" y2="56" stroke="#2B2B3A" stroke-opacity=".35"/><circle cx="26" cy="34" r="4" fill="#E9784F"/>` },

{ n: 42, name: 'Cork Moon', tag: 'new', concept: 'A cork end-on becomes a full moon: night, sealing, a long wait.', svg: (id) =>
  bg('#1C1A3A') + `<defs><radialGradient id="${id}g" cx=".42" cy=".4"><stop offset="0" stop-color="#F6E7C8"/><stop offset=".7" stop-color="#D9B98A"/><stop offset="1" stop-color="#B08654"/></radialGradient></defs>` +
  `<circle cx="54" cy="54" r="29" fill="none" stroke="#F6E7C8" stroke-opacity=".2" stroke-width="1.5"/><circle cx="54" cy="54" r="26" fill="url(#${id}g)"/>` +
  [[44, 44, 3.5], [62, 40, 2], [66, 58, 4], [48, 64, 2.6], [56, 52, 1.5], [40, 56, 1.8], [60, 70, 2.2]].map(([x, y, r]) => `<circle cx="${x}" cy="${y}" r="${r}" fill="#8A6440" opacity=".4"/>`).join('') },

{ n: 43, name: 'Porthole', tag: 'new', concept: 'Through a ship\'s porthole, a bottle drifts past.', svg: (id) =>
  bg('#2B3A42') + `<defs><clipPath id="${id}c"><circle cx="54" cy="54" r="23"/></clipPath></defs><circle cx="54" cy="54" r="31" fill="#B8873B"/>` +
  `<g clip-path="url(#${id}c)"><rect x="20" y="20" width="70" height="38" fill="#E8F1F2"/><rect x="20" y="58" width="70" height="40" fill="#1E4E6B"/>` +
  `<path d="${bottleD(58, 46, 12, 24)}" fill="#F3D9A4" transform="rotate(25 58 58)"/><path d="M20 60Q28 57 36 60T52 60T68 60T84 60" fill="none" stroke="#E8F1F2" stroke-width="1.2" opacity=".6"/></g>` +
  `<circle cx="54" cy="54" r="23" fill="none" stroke="#8F6627" stroke-width="2"/>` + around(8, 27).map(([x, y]) => `<circle cx="${x}" cy="${y}" r="2" fill="#F3D9A4"/>`).join('') },

{ n: 44, name: 'Paper Boat Bottle', tag: 'new', concept: 'A ship in a bottle, but the ship is a paper boat folded from the note.', svg: () =>
  bg('#2D3047') + `<rect x="22" y="40" width="50" height="28" rx="12" fill="#FFF4E6" fill-opacity=".15" stroke="#FFF4E6" stroke-width="2"/><rect x="71" y="48" width="12" height="12" rx="2" fill="#FFF4E6" fill-opacity=".15" stroke="#FFF4E6" stroke-width="2"/><rect x="82" y="49" width="5" height="10" rx="1.5" fill="#C9A27A"/>` +
  `<path d="M25 61Q35 58 47 61T69 61" fill="none" stroke="#F27059" stroke-width="1.5" opacity=".7"/>` +
  `<polygon points="34,57 60,57 56,63 38,63" fill="#F27059"/><polygon points="46,43 46,56 57,56" fill="#FFF4E6"/><polygon points="46,46 46,56 39,56" fill="#E6D8C6"/>` },

{ n: 45, name: 'Constellation Jar', tag: 'new', concept: 'Seven stars join into a jar: a year of nights that makes sense from afar.', svg: () =>
  bg('#0E1330') + `<polyline points="68,28 40,28 36,42 34,78 74,78 72,42 68,28" fill="none" stroke="#8C9EFF" stroke-opacity=".55" stroke-width="1.5" stroke-linejoin="round"/>` +
  [[40, 28, 3.6], [68, 28, 3.6], [36, 42, 4], [72, 42, 4], [34, 78, 4], [74, 78, 4]].map(([x, y, r]) => star4(x, y, r, '#F7F3E3')).join('') + star4(54, 60, 6, '#FFFFFF') },

{ n: 46, name: 'Ring Box Note', tag: 'new', concept: 'A ring box snaps open; it holds a folded note instead of a ring.', svg: () =>
  bg('#F7E7D7') + `<polygon points="34,58 74,58 70,36 38,36" fill="#8E2C4E"/><polygon points="38,56 70,56 67,39 41,39" fill="#F3D9C8"/>` +
  `<rect x="32" y="58" width="44" height="22" rx="4" fill="#5B1A33"/><ellipse cx="54" cy="61" rx="15" ry="3" fill="#3E1023"/>` +
  `<polygon points="47,61 61,61 61,49 47,49" fill="#fff"/><polyline points="47,49 54,55 61,49" fill="none" stroke="#E8C27A" stroke-width="1.4"/>` },

{ n: 47, name: 'Ice Cube Note', tag: 'new', concept: 'A folded note frozen in an ice cube: it thaws on its day.', svg: () =>
  bg('#F05D5E') + `<polygon points="54,20 83.4,37 54,54 24.6,37" fill="#E3F4FB"/><polygon points="24.6,37 54,54 54,88 24.6,71" fill="#B4DDEE"/><polygon points="54,54 83.4,37 83.4,71 54,88" fill="#7FB8D3"/>` +
  `<polygon points="33,52 48,60 48,72 33,64" fill="#fff" opacity=".8"/><polyline points="33,52 40.5,61 48,60" fill="none" stroke="#7FB8D3" stroke-width="1.2"/>` +
  `<circle cx="70" cy="58" r="1.8" fill="#fff"/><circle cx="66" cy="66" r="1.2" fill="#fff"/><polyline points="24.6,37 54,20 83.4,37" fill="none" stroke="#fff" stroke-width="1.4"/>` },

{ n: 48, name: 'Planted Note', tag: 'new', concept: 'A note buried like a bulb; one shoot breaks the surface.', svg: () =>
  bg('#F5EBDC') + `<rect x="0" y="58" width="108" height="50" fill="#3E2C23"/>` + note(45, 66, 18, 13, '#E9C46A', '#3E2C23') +
  `<path d="M54 66Q50 50 56 34" fill="none" stroke="#6BA368" stroke-width="3" stroke-linecap="round"/><ellipse cx="49" cy="44" rx="6" ry="2.6" fill="#6BA368" transform="rotate(35 49 44)"/><ellipse cx="61" cy="40" rx="6" ry="2.6" fill="#6BA368" transform="rotate(-35 61 40)"/>` },

{ n: 49, name: 'Hatching Day', tag: 'new', concept: 'An egg with one zigzag crack and light leaking out.', svg: (id) =>
  bg('#26283B') + `<defs><radialGradient id="${id}g"><stop offset="0" stop-color="#FFB627" stop-opacity=".9"/><stop offset="1" stop-color="#FFB627" stop-opacity="0"/></radialGradient></defs>` +
  `<path d="M54 26C70 26 77 50 77 62C77 77 66 85 54 85C42 85 31 77 31 62C31 50 38 26 54 26Z" fill="#FDF6EC"/><path d="M62 30C72 38 77 52 77 62C77 77 66 85 54 85C64 78 68 66 66 52C65 42 64 35 62 30Z" fill="#E9DCC9"/>` +
  `<circle cx="54" cy="50" r="14" fill="url(#${id}g)"/><polyline points="33,52 41,46 47,53 54,46 61,53 68,47 75,52" fill="none" stroke="#26283B" stroke-width="2.4" stroke-linejoin="round"/>` },

{ n: 50, name: 'Pearl Scroll', tag: 'new', concept: 'An open clam whose pearl is a rolled note.', svg: () =>
  bg('#12355B') + `<path d="M28 50Q30 26 54 24Q78 26 80 50Z" fill="#D98C7A"/>` + [36, 45, 54, 63, 72].map((x) => `<line x1="54" y1="50" x2="${x}" y2="28" stroke="#C4705E" stroke-width="1.2"/>`).join('') +
  `<path d="M26 62Q26 88 54 88Q82 88 82 62Z" fill="#F4C7B8"/>` + [34, 44, 54, 64, 74].map((x) => `<line x1="54" y1="86" x2="${x}" y2="64" stroke="#D98C7A" stroke-width="1.2"/>`).join('') +
  `<rect x="43" y="55" width="22" height="10" rx="5" fill="#FFFDF5"/><circle cx="45" cy="60" r="2.6" fill="none" stroke="#D98C7A" stroke-width="1.2"/><circle cx="63" cy="60" r="2.6" fill="none" stroke="#D98C7A" stroke-width="1.2"/>` },

{ n: 51, name: 'Slot Lid', tag: 'new', concept: 'A savings-jar lid with a slot; you deposit days, not money.', svg: (id) =>
  bg('#2F4858') + `<path d="M26 50V60A28 11 0 0 0 82 60V50Z" fill="#5F9DBF"/><ellipse cx="54" cy="50" rx="28" ry="11" fill="#86BBD8"/>` +
  `<defs><clipPath id="${id}c"><rect x="0" y="0" width="108" height="49.5"/></clipPath></defs><g clip-path="url(#${id}c)"><rect x="45" y="26" width="18" height="26" rx="1.5" fill="#FFF8EE"/><line x1="45" y1="34" x2="63" y2="34" stroke="#C9BFAE"/><rect x="49" y="38" width="10" height="2.4" rx="1.2" fill="#F6AE2D"/></g>` +
  `<rect x="44" y="48" width="20" height="3" rx="1.5" fill="#2F4858"/>` },

{ n: 52, name: 'Twenty-One Teeth', tag: 'new', concept: 'A crown cap with exactly 21 crimps: a nod to 21 December.', svg: () =>
  bg('#FDF0D5') + `<polygon points="${starPts(54, 54, 21, 30, 26.5)}" fill="#C1121F" stroke="#C1121F" stroke-width="1.5" stroke-linejoin="round"/><circle cx="54" cy="54" r="22" fill="#A30F1A"/>` +
  `<path d="${arcD(54, 54, 18, 190, 250)}" fill="none" stroke="#FDF0D5" stroke-opacity=".55" stroke-width="2.2" stroke-linecap="round"/>` },

{ n: 53, name: 'Taped Shut', tag: 'new', concept: 'A note held shut by two crossed strips of washi tape.', svg: () =>
  bg('#2E2E3A') + `<rect x="30" y="34" width="48" height="40" rx="3" fill="#FFFAF0" transform="rotate(-6 54 54)"/>` +
  `<rect x="34" y="49" width="40" height="10" fill="#F28482" opacity=".85" transform="rotate(35 54 54)"/><rect x="34" y="49" width="40" height="10" fill="#84A59D" opacity=".85" transform="rotate(-35 54 54)"/>` },

{ n: 54, name: 'Caught Plane', tag: 'new', concept: 'A paper plane caught in a jar like a firefly.', svg: () =>
  bg('#264653') + `<rect x="32" y="32" width="44" height="52" rx="12" fill="#fff" fill-opacity=".18" stroke="#fff" stroke-width="2.5"/><rect x="39" y="26" width="30" height="6" rx="2" fill="#E9C46A"/>` +
  `<polygon points="42,66 66,52 50,62" fill="#fff"/><polygon points="50,62 66,52 53,70" fill="#F4A261"/>` },

{ n: 55, name: 'Level Bottle', tag: 'new', concept: 'A tilted bottle whose waterline stays level: adrift, but calm inside.', svg: (id) =>
  bg('#F1E9DB') + `<defs><clipPath id="${id}c"><path d="${bottleD(54, 25, 30, 58)}" transform="rotate(30 54 54)"/></clipPath></defs>` +
  `<g clip-path="url(#${id}c)"><rect width="108" height="108" fill="#A8C5DA" opacity=".45"/><rect x="0" y="60" width="108" height="48" fill="#0F4C81"/></g>` +
  `<path d="${bottleD(54, 25, 30, 58)}" transform="rotate(30 54 54)" fill="none" stroke="#0F4C81" stroke-width="2"/><rect x="49" y="21" width="10" height="6" rx="1.5" fill="#D7263D" transform="rotate(30 54 54)"/>` },

{ n: 56, name: 'Longest Shadow', tag: 'new', concept: 'On the solstice one small jar throws the longest shadow of the year.', svg: () =>
  bg('#F7C59F') + `<rect x="0" y="64" width="108" height="44" fill="#FFF1E0"/><circle cx="24" cy="62" r="6" fill="#E07A5F"/>` +
  `<polygon points="24,64 37,64 88,71 88,76" fill="#2A324B" opacity=".45"/><path d="${jarD(31, 46, 14, 18)}" fill="#2A324B"/><rect x="27" y="42" width="8" height="4" rx="1" fill="#2A324B"/>` },

{ n: 57, name: 'Wax-Dipped Neck', tag: 'new', concept: 'Just a bottle neck sealed in dripping red wax.', svg: () =>
  bg('#1F3A2E') + `<path d="M44 22H64V52C64 60 80 64 84 76V108H24V76C28 64 44 60 44 52Z" fill="#2F5D4A"/>` +
  `<path d="M42 20H66V44C66 48 63 48 63 52C63 56 59 56 59 52V46C57 46 56 48 56 58C56 62 51 62 51 58V47C49 47 48 48 48 50C48 54 44 54 44 50V46C42 46 42 44 42 44Z" fill="#B3001B"/>` +
  `<path d="M60 25V40" stroke="#FFE8D6" stroke-opacity=".75" stroke-width="2" stroke-linecap="round"/>` },

{ n: 58, name: 'Fortune Cookie', tag: 'new', concept: 'A cracked fortune cookie with a slip peeking out.', svg: () =>
  bg('#3A1F5D') + `<path d="M54 60C40 74 22 66 26 48C30 36 46 38 54 60Z" fill="#E8A951"/><path d="M54 60C68 74 86 66 82 48C78 36 62 38 54 60Z" fill="#C47F2B"/>` +
  `<rect x="54" y="53" width="30" height="7" rx="1" fill="#fff" transform="rotate(-15 54 57)"/>` },

{ n: 59, name: 'Rising Bubble', tag: 'new', concept: 'One air bubble rising through deep water, carrying a note.', svg: (id) =>
  `<defs><linearGradient id="${id}g" x2="0" y2="1"><stop offset="0" stop-color="#0A6E8A"/><stop offset="1" stop-color="#011F3F"/></linearGradient></defs><rect width="108" height="108" fill="url(#${id}g)"/>` +
  `<circle cx="54" cy="50" r="20" fill="#DFF6FF" fill-opacity=".14" stroke="#DFF6FF" stroke-width="2"/><path d="M41 42A15 15 0 0 1 50 33" fill="none" stroke="#DFF6FF" stroke-width="2.5" stroke-linecap="round"/>` +
  note(47, 45, 14, 10, '#FFD6A5', '#011F3F') + `<circle cx="46" cy="78" r="4" fill="none" stroke="#DFF6FF" stroke-width="1.5"/><circle cx="58" cy="86" r="2.5" fill="none" stroke="#DFF6FF" stroke-width="1.3"/>` },

{ n: 60, name: 'Ajar', tag: 'new', concept: 'A door left ajar, warm light spilling out: a quiet pun.', svg: (id) =>
  bg('#1E1B2E') + `<defs><clipPath id="${id}c"><path d="M34 86V44A20 20 0 0 1 74 44V86Z"/></clipPath></defs>` +
  `<path d="M34 86V44A20 20 0 0 1 74 44V86Z" fill="#FFC971"/><g clip-path="url(#${id}c)"><polygon points="34,20 65,26 65,86 34,86" fill="#3B3355"/></g>` +
  `<circle cx="60" cy="58" r="1.8" fill="#FFC971"/><polygon points="65,86 74,86 90,91 62,91" fill="#FFF2D1" opacity=".55"/>` },

{ n: 61, name: 'Rubin Jar', tag: 'new', concept: 'Two facing profiles; the space between them is a jar.', svg: () => {
  const face = 'M22 22H40Q42 28 40 32L47 38L41 41Q43 44 41 47Q44 50 40 54Q32 58 30 64V86H22Z';
  return bg('#FFF1E6') + `<path d="${face}" fill="#EF476F"/><path d="${face}" fill="#073B4C" transform="translate(108 0) scale(-1 1)"/>`; } },

{ n: 62, name: 'Matchbox Drawer', tag: 'new', concept: 'A matchbox slid open, holding one note instead of matches.', svg: () =>
  bg('#FEFEE3') + `<rect x="34" y="48" width="52" height="20" rx="2" fill="#D68C45"/><rect x="62" y="50" width="22" height="16" fill="#E8A868"/>` +
  note(66, 52, 14, 10, '#FEFEE3', '#D68C45') + `<rect x="20" y="46" width="42" height="24" rx="2" fill="#2C6E49"/><rect x="20" y="46" width="42" height="4" fill="#4C956C"/>` },

{ n: 63, name: 'Peel-Back Tin', tag: 'new', concept: 'A sardine tin peeled halfway back by its key, a note inside.', svg: () =>
  bg('#E85D3F') + `<rect x="26" y="35" width="56" height="38" rx="12" fill="#5C6B7A"/><rect x="30" y="39" width="48" height="30" rx="9" fill="#FFF7E8"/>` +
  note(61, 47, 15, 12, '#fff', '#E85D3F') + `<path d="M38 35H58V73H38Q26 73 26 61V47Q26 35 38 35Z" fill="#A9B4C2"/>` +
  `<rect x="54" y="33" width="9" height="42" rx="4.5" fill="#C9D1DC"/><path d="M56 38V70M59 38V70" stroke="#A9B4C2" stroke-width="1"/><circle cx="58.5" cy="28" r="4" fill="none" stroke="#5C6B7A" stroke-width="2"/>` },

{ n: 64, name: 'Sealed (the Seal)', tag: 'new', concept: 'A seal balancing a corked bottle on its nose.', svg: () =>
  bg('#BFD7EA') + `<path d="M30 86C28 64 44 50 58 44C62 42 66 42 66 46C66 50 60 52 58 54C52 60 48 70 52 86Z" fill="#4A5D6E"/><polygon points="44,72 33,81 47,80" fill="#3A4B5A"/>` +
  `<g transform="rotate(8 64 40)"><path d="${bottleD(64, 16, 9, 26)}" fill="#F6C453"/></g><circle cx="58" cy="48" r="2" fill="#fff"/>` },

{ n: 65, name: 'Blind Emboss', tag: 'new', concept: 'A jar pressed into heavy paper, no ink: only light and shadow.', svg: () =>
  bg('#ECE6DA') + `<g fill="none" stroke-width="2"><path d="${jarD(54, 32, 40, 52)}" stroke="#fff" transform="translate(-1 -1)"/><path d="${jarD(54, 32, 40, 52)}" stroke="#C9BFAE" transform="translate(1 1)"/>` +
  `<rect x="42" y="25" width="24" height="5" rx="1.5" stroke="#fff" transform="translate(-1 -1)"/><rect x="42" y="25" width="24" height="5" rx="1.5" stroke="#C9BFAE" transform="translate(1 1)"/></g>` },

{ n: 66, name: 'Neon Jar', tag: 'new', concept: 'A jar bent from neon tube, one segment flickered off.', svg: (id) =>
  bg('#140B24') + `<defs><filter id="${id}b" x="-50%" y="-50%" width="200%" height="200%"><feGaussianBlur stdDeviation="2.4"/></filter></defs>` +
  `<path d="${jarD(54, 34, 40, 50)}" fill="none" stroke="#FF4FA3" stroke-width="5" filter="url(#${id}b)" opacity=".9"/><path d="${jarD(54, 34, 40, 50)}" fill="none" stroke="#FF4FA3" stroke-width="3.2" stroke-linejoin="round"/>` +
  `<rect x="71" y="60" width="6" height="9" fill="#140B24" opacity=".78"/><path d="M42 27H66" stroke="#4FF0FF" stroke-width="5" filter="url(#${id}b)"/><path d="M42 27H66" stroke="#4FF0FF" stroke-width="3.2" stroke-linecap="round"/>` },

{ n: 67, name: 'Cyanotype Bottle', tag: 'new', concept: 'A bottle as a sun-printed cyanotype: white ghost on Prussian blue.', svg: (id) =>
  bg('#0B3D91') + `<defs><filter id="${id}b"><feGaussianBlur stdDeviation=".7"/></filter></defs>` +
  `<circle cx="34" cy="78" r="12" fill="#6C8FD1" opacity=".2"/><circle cx="76" cy="34" r="9" fill="#6C8FD1" opacity=".15"/>` +
  `<path d="${bottleD(54, 26, 28, 56)}" fill="#fff" opacity=".92" filter="url(#${id}b)" transform="rotate(-20 54 54)"/>` },

{ n: 68, name: 'Locket Note', tag: 'new', concept: 'An open oval locket with a tiny folded note in one half.', svg: () =>
  bg('#3A2E2A') + `<path d="M54 34L43 42M54 34L65 42" stroke="#D4A84B" stroke-width="1.5"/><circle cx="54" cy="32" r="3" fill="none" stroke="#D4A84B" stroke-width="1.6"/>` +
  `<g transform="rotate(18 40 60)"><ellipse cx="40" cy="60" rx="14" ry="18" fill="#D4A84B"/><ellipse cx="40" cy="60" rx="10" ry="14" fill="none" stroke="#F4E3B5" stroke-width="1"/></g>` +
  `<g transform="rotate(-18 68 60)"><ellipse cx="68" cy="60" rx="14" ry="18" fill="#D4A84B"/><ellipse cx="68" cy="60" rx="11" ry="15" fill="#FBF7F0"/>` + note(62, 55, 12, 9, '#F4E3B5', '#D4A84B') + `</g>` },

{ n: 69, name: 'Jar Stamp', tag: 'new', concept: 'A postage stamp framing a jar: postal and collectible.', svg: () => {
  let s = bg('#1C2541') + `<rect x="29" y="24" width="50" height="60" fill="#FFFDF6"/>`;
  for (let i = 0; i <= 8; i++) { const x = R(29 + i * 6.25); s += `<circle cx="${x}" cy="24" r="2.4" fill="#1C2541"/><circle cx="${x}" cy="84" r="2.4" fill="#1C2541"/>`; }
  for (let i = 1; i < 10; i++) { const y = 24 + i * 6; s += `<circle cx="29" cy="${y}" r="2.4" fill="#1C2541"/><circle cx="79" cy="${y}" r="2.4" fill="#1C2541"/>`; }
  return s + `<rect x="35" y="30" width="38" height="48" fill="#3E7CB1"/><path d="${jarD(54, 44, 20, 28)}" fill="#F2A541"/><rect x="48" y="40" width="12" height="4" rx="1" fill="#F2A541"/>`; } },

{ n: 70, name: 'Closed Bud', tag: 'new', concept: 'A tulip bud, petals closed: everything is inside, it isn\'t time yet.', svg: () => {
  const petal = 'M54 28C68 38 66 60 54 66C42 60 40 38 54 28Z';
  return bg('#F9E3E3') + `<path d="M54 64V92" stroke="#4F7942" stroke-width="4"/><path d="M54 86Q40 76 34 62Q48 68 54 80Z" fill="#4F7942"/>` +
    `<path d="${petal}" fill="#8C1C3A" transform="rotate(-14 54 64)"/><path d="${petal}" fill="#8C1C3A" transform="rotate(14 54 64)"/><path d="${petal}" fill="#D1495B"/>`; } },

{ n: 71, name: 'Sky Lantern', tag: 'new', concept: 'A paper sky lantern drifting off to someone you\'ll never meet.', svg: (id) =>
  bg('#1B1F3B') + `<defs><radialGradient id="${id}g" cy=".75"><stop offset="0" stop-color="#FFE3B8"/><stop offset="1" stop-color="#FF9F43"/></radialGradient></defs>` +
  [[28, 30], [80, 24], [78, 46]].map(([x, y]) => `<polygon points="${x - 3},${y} ${x + 3},${y} ${x + 2},${y + 8} ${x - 2},${y + 8}" fill="#FF9F43" opacity=".4"/>`).join('') +
  `<path d="M37 32Q54 22 71 32L66 70H42Z" fill="url(#${id}g)"/><path d="M48 28L47 70M60 28L61 70" stroke="#FF9F43" stroke-width="1" opacity=".6"/>` +
  `<path d="M54 68C57 72 57 75 54 76C51 75 51 72 54 68Z" fill="#FFF1D0"/>` },

{ n: 72, name: 'Two Straws', tag: 'new', concept: 'One mason-jar glass with two bendy straws: plans, together.', svg: (id) =>
  bg('#3D2C8D') + `<path d="M49 64V36L35 26" fill="none" stroke="#FFD23F" stroke-width="4" stroke-linecap="round" stroke-linejoin="round"/>` +
  `<path d="M59 64V36L75 24" fill="none" stroke="#FFE5EC" stroke-width="4" stroke-linecap="round" stroke-linejoin="round"/><path d="M59 64V36L75 24" fill="none" stroke="#FF7AA2" stroke-width="4" stroke-dasharray="3 3"/>` +
  `<defs><clipPath id="${id}c"><rect x="34" y="42" width="40" height="42" rx="10"/></clipPath></defs><rect x="34" y="56" width="40" height="30" fill="#FF7AA2" opacity=".85" clip-path="url(#${id}c)"/>` +
  `<rect x="34" y="42" width="40" height="42" rx="10" fill="#FFE5EC" fill-opacity=".18" stroke="#FFE5EC" stroke-width="2"/><rect x="34" y="42" width="40" height="3.5" fill="#FFE5EC"/>` },

{ n: 73, name: 'Capsule Toy', tag: 'new', concept: 'A gacha capsule twisted open: a random prize for a random stranger.', svg: () =>
  bg('#22162B') + `<path d="M26 56A28 28 0 0 0 82 56Z" fill="#00A6A6"/>` + note(47, 44, 14, 10, '#F49D37', '#22162B') +
  `<g transform="rotate(12 54 54) translate(0 -6)"><path d="M26 54A28 28 0 0 1 82 54Z" fill="#fff" fill-opacity=".18" stroke="#fff" stroke-width="2"/></g>` },

{ n: 74, name: 'Notched Candle', tag: 'new', concept: 'A candle burned down to its last notch: a year counted in slow light.', svg: () =>
  bg('#2A1B3D') + `<circle cx="54" cy="30" r="15" fill="#FFB627" opacity=".14"/><rect x="46" y="40" width="16" height="44" rx="1" fill="#F8F1E5"/><ellipse cx="54" cy="40" rx="8" ry="2.4" fill="#E8DCC6"/>` +
  [46, 52, 58, 64, 70, 76].map((y) => `<line x1="46" y1="${y}" x2="50" y2="${y}" stroke="#2A1B3D" stroke-opacity=".45" stroke-width="1.4"/>`).join('') +
  `<line x1="54" y1="38" x2="54" y2="34" stroke="#2A1B3D" stroke-width="1.2"/><path d="M54 18C60 26 60 32 54 35C48 32 48 26 54 18Z" fill="#FFB627"/><path d="M54 26C56.5 29 56.5 31.5 54 33C51.5 31.5 51.5 29 54 26Z" fill="#FF6B35"/>` },

{ n: 75, name: 'Pocket Note', tag: 'new', concept: 'A note tucked into a stitched denim pocket: carried close.', svg: () =>
  bg('#2E4A7D') + `<g transform="rotate(10 62 36)"><rect x="52" y="22" width="20" height="26" rx="1.5" fill="#FFF9EE"/><path d="M55 29H69M55 34H66" stroke="#F7C873" stroke-width="1.4"/></g>` +
  `<path d="M30 40H78V72L54 86L30 72Z" fill="#4A6FA5"/><path d="M34 44H74V70L54 82L34 70Z" fill="none" stroke="#F7C873" stroke-width="1.5" stroke-dasharray="3 2"/>` },
];
