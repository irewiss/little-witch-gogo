// Everything the pen remembers, in one place. Saved in this browser (localStorage); inside the app a bridge
// (window.GogoApp.penLoad / penSave) can take over, and the app can say which critters the player owns.
export const S = {
  v: 1,
  crit: {},        // id -> { lvl, xp, w, l, hearts, fed }
  champ: null,     // id of the critter wearing the belt
  matches: 0,
  hints: {},       // first-time lessons already shown
  mute: false,
  wishes: 0,       // wishes granted since the last present (0 to 3)
  present: 0,      // 1 = a present is waiting in the pen
  hats: {},        // critter id -> hat id
  bed: {},         // critter id -> 1 while it is in bed
  owned: null,     // null = every critter (web demo); else a list of ids from the app
};
const KEY = 'gogo_pen3d_v1';
export function loadState() {
  let raw = null;
  try { raw = window.GogoApp && GogoApp.penLoad ? GogoApp.penLoad() : localStorage.getItem(KEY); } catch (e) { }
  try { if (raw) Object.assign(S, JSON.parse(raw)); } catch (e) { }
  try { if (window.GogoApp && GogoApp.penOwned) S.owned = JSON.parse(GogoApp.penOwned()); } catch (e) { }
  const q = new URLSearchParams(location.search).get('have'); if (q) S.owned = q.split(',');
}
let saveT = 0;
export function saveSoon() { clearTimeout(saveT); saveT = setTimeout(saveNow, 400); }
export function saveNow() {
  const out = JSON.stringify({ v: S.v, crit: S.crit, champ: S.champ, matches: S.matches, hints: S.hints, mute: S.mute, wishes: S.wishes, present: S.present, hats: S.hats, bed: S.bed });
  try { if (window.GogoApp && GogoApp.penSave) GogoApp.penSave(out); else localStorage.setItem(KEY, out); } catch (e) { }
}
export function rec(id) { return S.crit[id] || (S.crit[id] = { lvl: 1, xp: 0, w: 0, l: 0, hearts: 0 }); }
export const xpNeed = lvl => 30 + lvl * 30;
export function resetState() { S.crit = {}; S.champ = null; S.matches = 0; S.hints = {}; S.wishes = 0; S.present = 0; S.hats = {}; S.bed = {}; saveNow(); }
