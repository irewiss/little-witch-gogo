'use strict';
// What the rescue knows about each critter's painting, and every word on screen.

/**
 * Each critter's painting (idle_01, trimmed to its opaque box): where its eyes are (fractions of the box, used to make
 * them shine in the dark) and which way it faces (1 = right). Measured by hand on the paintings, 2026-12-24.
 */
const SPECIES = {
  acorn_imp: { eyes: [[0.58, 0.5], [0.81, 0.49]] },
  avocado: { eyes: [[0.53, 0.58], [0.73, 0.58]] },
  bell_beetle: { eyes: [[0.7, 0.65], [0.83, 0.64]] },
  black_bunny: { eyes: [[0.56, 0.49], [0.8, 0.48]] },
  button_owl: { eyes: [[0.22, 0.31], [0.8, 0.31]] },
  candle_moth: { eyes: [[0.62, 0.48], [0.75, 0.48]] },
  cloud_lamb: { eyes: [[0.8, 0.41]] },
  cookie_hog: { eyes: [[0.75, 0.47]] },
  dust_bunny: { eyes: [[0.63, 0.61], [0.87, 0.6]] },
  foam_pup: { eyes: [[0.77, 0.46]] },
  ink_blob: { eyes: [[0.52, 0.68], [0.71, 0.68]] },
  kite_ray: { eyes: [[0.82, 0.35]] },
  lantern_newt: { eyes: [[0.7, 0.22], [0.91, 0.21]] },
  lime_blob: { eyes: [[0.55, 0.5], [0.81, 0.47]] },
  mint_hopper: { eyes: [[0.78, 0.58]] },
  moss_puff: { eyes: [[0.53, 0.55], [0.84, 0.54]] },
  pebble_crab: { eyes: [[0.53, 0.51], [0.77, 0.51]] },
  pink_bunny: { eyes: [[0.59, 0.49], [0.86, 0.48]] },
  puddle_frog: { eyes: [[0.54, 0.45]], face: -1 },
  shell_snail: { eyes: [[0.75, 0.45], [0.9, 0.44]] },
  shiba_pup: { eyes: [[0.65, 0.32], [0.875, 0.31]] },
  star_mouse: { eyes: [[0.85, 0.4]] },
  sun_chick: { eyes: [[0.71, 0.42]] },
  teacup_mole: { eyes: [[0.43, 0.22], [0.61, 0.21]] },
  twig_sprite: { eyes: [[0.57, 0.4], [0.87, 0.39]] },
};
const SPECIES_DEFAULT = { eyes: [[0.55, 0.45], [0.75, 0.45]] };
const species = (id) => SPECIES[id] || SPECIES_DEFAULT;

/** Gogo's anime portraits (assets/prologue). */
const FACE = {
  sad: 'gogo_01', think: 'gogo_04', calm: 'gogo_11', gentle: 'gogo_12', shy: 'gogo_13', cheeky: 'gogo_23',
  surprised: 'gogo_25', grin: 'gogo_26', proud: 'gogo_27', annoyed: 'gogo_29', worried: 'gogo_30',
};

/**
 * The twists, in the order they are taught (one new town = two new twists). Each has the lines Gogo says the first
 * time it shows up, the guide line under the game while it is new, and the hint she gives when the player is stuck.
 * Writing rules (Raphael): plain, natural sentences; one idea per box; no idioms; the call to action starts with an arrow.
 */
const TWISTS = {
  loop: {
    intro: [],
    prompt: '→ **Draw a circle** around a critter',
    hint: 'Draw a circle around that one.',
  },
  wander: {
    intro: [
      ['worried', 'These ones keep moving around. Careful, if the light touches a critter, it jumps and the line breaks.'],
    ],
    prompt: '→ Circle them **without touching** them',
    hint: 'Around it, without touching it.',
  },
  together: {
    intro: [['proud', 'A whole family! If you circle two of them at once, they calm down twice as fast.']],
    prompt: '→ Circle **two critters** at once',
    hint: 'Try two of them in one circle.',
  },
  shy: {
    intro: [['shy', 'That one is very shy. If the line comes at it fast, it runs away. Go slowly when you get close.']],
    prompt: '→ Move **slowly** near the shy ones',
    hint: 'Slowly, near the shy one.',
  },
  hiding: {
    intro: [
      ['think', "I can hear them, but I can't see them. They're hiding."],
      ['grin', 'Tap the flowers, the logs and the mushrooms to look behind them. Watch for little eyes.'],
    ],
    prompt: '→ **Tap** a hiding spot',
    hint: 'I saw eyes in there!',
  },
  shards: {
    intro: [
      ['annoyed', "Red crystal, right in the middle of everything. My ley light can't pass through it."],
      ['gentle', "Don't let the line touch the crystal, or the line breaks."],
    ],
    prompt: '→ Keep the line **away from the red crystal**',
    hint: 'Around the crystal, not through it.',
  },
  hopper: {
    intro: [
      ['proud', 'Hoppers! When they jump, the light misses them. Circle them while they sit on the ground.'],
      ['cheeky', 'And if one lands on the line, the line breaks.'],
    ],
    prompt: '→ Circle them **between two jumps**',
    hint: 'Wait until it lands.',
  },
  pair: {
    intro: [['shy', "These two won't let go of each other. They only calm down together."]],
    prompt: '→ Circle **both** in one circle',
    hint: 'Both of them in one circle.',
  },
  dark: {
    intro: [
      ['worried', "It's so dark here. I can only see their eyes."],
      ['gentle', 'The line gives light. Draw near them to see them better.'],
    ],
    prompt: '→ Look for **shining eyes**',
    hint: 'Look for their eyes.',
  },
  wind: {
    intro: [['cheeky', 'This wind keeps pushing my light around! Draw small, quick circles.']],
    prompt: '→ Draw **small, quick** circles',
    hint: 'Small circles, quick!',
  },
  dust: {
    intro: [
      ['worried', "That critter is covered in red crystal dust. My light can't reach it through the dust."],
      ['grin', 'Pass the line through the green spring first. Then my light is strong enough.'],
    ],
    prompt: '→ Through the **green spring**, then around the dusty one',
    hint: 'Through the spring first!',
  },
  big: {
    intro: [
      ['surprised', "That's a mother with her babies. The little ones won't calm down while she's scared."],
      ['gentle', 'Calm her first. She needs a lot of circles.'],
    ],
    prompt: '→ Calm the **mother** first',
    hint: 'Their mother first.',
  },
  ice: {
    intro: [
      ['annoyed', "That's ice. Frozen water. I'm not taking one step on it."],
      ['cheeky', 'They keep sliding around. Draw the circle a little ahead of them.'],
    ],
    prompt: '→ Draw the circle **a little ahead** of them',
    hint: 'A little ahead of it!',
  },
};
/** Twist order (the curve): 2 a town, after the first town's three. */
const TWIST_ORDER = ['loop', 'wander', 'together', 'shy', 'hiding', 'shards', 'hopper', 'pair', 'dark', 'wind', 'dust', 'big', 'ice'];

const TEXT = {
  // The very first rescue in the game.
  firstEver: [
    ['surprised', 'Wait. Something is shaking over there.'],
    ['worried', "Critters! They're so scared they can't stop shaking."],
    ['gentle', "My ley light calms critters down. Draw a circle around one of them, and I'll send my magic through it."],
    ['grin', 'Then they can live in my chest. Nothing can hurt them in there.'],
  ],
  // A new town, after the first one (one box, picked by the town's number).
  arrive: [
    ['surprised', 'Oh no. There are scared critters here too.'],
    ['worried', 'Shh. Look over there. More scared critters.'],
    ['gentle', "I can see critters shaking over there. Let's help them."],
    ['grin', "More critters! Okay, let's calm them down."],
  ],
  // Coming back to a town that is already calm.
  replay: [['calm', 'The critters here are calmer now. Some new ones came out to see us.']],
  // Later rounds of a town (round 2 and 3), when no new twist is taught.
  more: ['More of them are coming!', 'Here come some more.', "Wait, they're not all safe yet."],
  bark: {
    pip: ['That\'s it.', 'Easy now.', "Shh, it's okay.", 'Good, keep going.'],
    firstPip: "It's working!",
    together: ['Two at once!', 'Together!', 'Look at them calm down!'],
    calm: ['Got you!', 'No more shaking!', 'There you go.', 'Welcome!'],
    firstCalm: 'Look, it stopped shaking!',
    newOne: 'A new friend!',
    chest: ['In you go!', 'Safe!', 'Welcome home.'],
    touch: ['Oops, too close!', 'Sorry, sorry!', 'Eek! It jumped!'],
    shard: ['Not through the crystal!', 'Careful, red crystal!'],
    landed: 'It landed on the line!',
    flee: ['Too fast!', 'Slowly...', 'It got scared!'],
    bushEmpty: ['Nothing here.', 'Just leaves.', 'Not this one.'],
    bushFind: 'Ooh, something for us!',
    found: ['Found you!', 'There you are!'],
    pairOne: ['Both of them!', 'They want to stay together.'],
    baby: ['Their mother first.', "She's still scared."],
    dust: ['The dust blocks my light.', 'Through the spring first!'],
    charged: "That's the spring's light!",
    empty: ['Missed!', 'Nobody in there.'],
    roundDone: ["That's everyone!", 'All safe!'],
    stuck: 'Need help? Tap the hint.',
  },
  hud: { hint: 'Hint', round: (i, n) => `${i} / ${n}` },
  leave: {
    title: 'Leave the critters for now?',
    body: 'The rounds you finished are saved.',
    stay: 'Stay',
    go: 'Leave',
  },
  round: {
    title: (i, n) => (i < n ? `Round ${i} of ${n} done` : 'Last round done'),
    newCritter: (name) => `**${name}** joined the chest!`,
    heart: (name, h, need) => `**${name}** likes you more (${h}/${need} ♥)`,
    safe: (name) => `**${name}** is safe.`,
    tap: '→ Tap to go on',
  },
  results: {
    title: (town) => `Every critter in **${town}** is safe!`,
    replayTitle: (town) => `The critters of **${town}** are safe and happy.`,
    xp: (n) => `+${n} Witchcraft XP`,
    daily: 'Today\'s gift from the critters:',
    dailyDone: 'Come back tomorrow for another gift.',
    back: 'Back to the game',
    again: 'Play again',
  },
};
