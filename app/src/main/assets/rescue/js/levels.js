'use strict';
/**
 * The rounds of a town. A town is 3 rounds. The curve follows how many towns the player has already calmed (the "tier"),
 * never the order they visit them in: the first town teaches the basics in 3 steps, and each next town teaches 2 new
 * twists (rounds 1 and 2) and mixes them with the older ones (round 3). From the 7th town on, every round is a remix of
 * 2 or 3 known twists, picked with a bias for the region (forests hide things, meadows hop, the coast is windy and
 * full of shards, the snowy north is dark and frozen).
 */
const LV = (() => {
  // Hand-made plans for the first six towns. n: critters; need: circles each critter needs; the twist counts say how
  // many critters get that trait. teach: the twist this round introduces.
  const TIERS = [
    [
      { teach: 'loop', n: 2, need: 2, touch: false, together: false, layout: 'spread' },
      { teach: 'wander', n: 3, need: 2, wander: 1, together: false, layout: 'spread' },
      { teach: 'together', n: 4, need: 3, wander: 0.3, layout: 'clusters' },
    ],
    [
      { teach: 'shy', n: 3, need: 2, shy: 3, wander: 0.6 },
      { teach: 'hiding', n: 3, need: 2, hidden: 2, bushes: 4 },
      { n: 4, need: 3, shy: 1, hidden: 1, bushes: 3, wander: 0.6 },
    ],
    [
      { teach: 'shards', n: 3, need: 2, shards: 4 },
      { teach: 'hopper', n: 3, need: 2, hop: 3 },
      { n: 4, need: 3, shards: 3, hop: 2, shy: 1, wander: 0.5 },
    ],
    [
      { teach: 'pair', n: 4, need: 2, pairs: 2, wander: 0.5 },
      { teach: 'dark', n: 3, need: 2, dark: true, hidden: 1, bushes: 3, wander: 0.4 },
      { n: 4, need: 3, pairs: 1, dark: true, shards: 3, wander: 0.4 },
    ],
    [
      { teach: 'wind', n: 3, need: 2, wind: 1, wander: 0.5 },
      { teach: 'dust', n: 3, need: 2, dust: 2, springs: 1 },
      { n: 4, need: 3, wind: 1, dust: 1, springs: 1, hop: 2 },
    ],
    [
      { teach: 'big', n: 4, family: 3 },
      { teach: 'ice', n: 3, need: 2, ice: true },
      { n: 4, family: 2, ice: true, shy: 1 },
    ],
  ];

  /** Twists a player knows after calming [tier] towns. */
  const known = (tier) => TWIST_ORDER.slice(0, 3 + 2 * Math.min(Math.max(tier, 0), 5));

  const REGION = {
    forest: { hiding: 3, dark: 3, shy: 2, pair: 1.5 },
    meadows: { hopper: 3, pair: 3, shy: 2 },
    coast: { wind: 3, shards: 3, hopper: 2 },
    snow: { ice: 3, dark: 3, wind: 2 },
  };
  // Pairs of twists that crowd each other out.
  const CLASH = [['big', 'pair'], ['big', 'hiding'], ['dust', 'big']];
  const clashes = (a, list) => CLASH.some(([x, y]) => (x === a && list.includes(y)) || (y === a && list.includes(x)));

  /** A remix round: [k] twists from the known ones, biased by region. */
  function remixPlan(tier, region, k, n, rng) {
    const pool = known(tier).filter((t) => t !== 'loop' && t !== 'together');
    const w = REGION[region] || {};
    const picked = [];
    while (picked.length < k && pool.length) {
      const cand = pool.filter((t) => !picked.includes(t) && !clashes(t, picked));
      if (!cand.length) break;
      picked.push(rng.weighted(cand, (t) => w[t] || 1));
    }
    const p = { n, need: 3, twists: picked };
    for (const t of picked) {
      if (t === 'wander') p.wander = 0.8;
      if (t === 'shy') p.shy = rng.int(1, 2);
      if (t === 'hiding') { p.hidden = rng.int(1, 2); p.bushes = p.hidden + rng.int(1, 2); }
      if (t === 'shards') p.shards = rng.int(3, 4);
      if (t === 'hopper') p.hop = rng.int(1, 2);
      if (t === 'pair') p.pairs = 1;
      if (t === 'dark') p.dark = true;
      if (t === 'wind') p.wind = 1;
      if (t === 'dust') { p.dust = 1; p.springs = 1; }
      if (t === 'big') { p.family = 2; p.n = Math.max(n, 3); }
      if (t === 'ice') p.ice = true;
    }
    if (!p.wander && !p.ice) p.wander = 0.4;
    return p;
  }

  /** The species deck: the town's residents, shuffled, used in turn (so every resident shows up). */
  function deck(residents, rng) {
    let pile = [];
    return () => {
      if (!pile.length) pile = rng.shuffle(residents.slice());
      return pile.pop();
    };
  }

  /** A plan becomes a round: the list of critters with their traits. */
  function make(p, next, rng) {
    const cs = [];
    if (p.family) {
      const sp = next();
      cs.push({ sp, need: 5, big: true });
      for (let i = 0; i < p.family; i++) cs.push({ sp, need: 1, baby: true });
    }
    const left = Math.max(0, p.n - cs.length);
    for (let i = 0; i < left; i++) cs.push({ sp: next(), need: p.need || 3 });
    const free = () => cs.filter((c) => !c.big && !c.baby && c.pair === undefined && !c.hidden && !c.dust && !c.shy && !c.hop);
    const take = (k, f) => { const pool = rng.shuffle(free()); for (let i = 0; i < k && i < pool.length; i++) f(pool[i]); };
    let pairId = 0;
    for (let i = 0; i < (p.pairs || 0); i++) {
      const pool = rng.shuffle(free());
      if (pool.length < 2) break;
      pool[0].pair = pairId; pool[1].pair = pairId; pairId++;
    }
    take(p.hidden || 0, (c) => (c.hidden = true));
    take(p.dust || 0, (c) => (c.dust = true));
    take(p.shy || 0, (c) => (c.shy = true));
    take(p.hop || 0, (c) => (c.hop = true));
    const twists = new Set(p.twists || []);
    if (p.teach) twists.add(p.teach);
    if (p.wander) twists.add('wander');
    if (p.shy) twists.add('shy');
    if (p.hidden) twists.add('hiding');
    if (p.shards) twists.add('shards');
    if (p.hop) twists.add('hopper');
    if (p.pairs) twists.add('pair');
    if (p.dark) twists.add('dark');
    if (p.wind) twists.add('wind');
    if (p.dust) twists.add('dust');
    if (p.family) twists.add('big');
    if (p.ice) twists.add('ice');
    return {
      teach: p.teach || null,
      twists: [...twists],
      critters: cs,
      bushes: Math.max(p.bushes || 0, cs.filter((c) => c.hidden).length),
      shards: p.shards || 0,
      springs: p.springs || 0,
      dark: !!p.dark,
      wind: p.wind || 0,
      ice: !!p.ice,
      wander: p.wander || 0,
      touch: p.touch !== false,
      together: p.together !== false,
      layout: p.layout || (p.family ? 'family' : p.pairs ? 'pairs' : 'spread'),
    };
  }

  return {
    known,
    /** The three rounds of this visit. */
    build(cfg) {
      const rng = U.rng(cfg.seed || 1);
      const next = deck(cfg.residents.map((r) => r.id), rng);
      const t = Math.max(0, cfg.tier | 0);
      let plans;
      if (cfg.replay || t >= TIERS.length) {
        const extra = t >= 9 ? 1 : 0;
        plans = [
          remixPlan(t, cfg.region, 2, 3 + extra, rng),
          remixPlan(t, cfg.region, t >= 2 ? 3 : 2, 3 + extra, rng),
          remixPlan(t, cfg.region, 3, 4 + extra, rng),
        ];
      } else plans = TIERS[t];
      return plans.map((p) => make(p, next, rng));
    },
  };
})();
