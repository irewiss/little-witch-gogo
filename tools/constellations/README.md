# Constellation puzzles

Makes `app/src/main/assets/stars/skies.txt`, every star circle of the game: the story circles of the prologue, the main
circle of each place, the side and hard skies of each town and the chest's lock.

The game reads the file with `SkyBook` (`app/.../stars/Sky.kt`), and this tool is built on the same file, so the rules
it checks are the game's own rules.

## Run

```
cd tools/constellations
gradle -q installDist
build/install/gen/bin/gen                      # all puzzles, written to the game's assets
build/install/gen/bin/gen /tmp/test.txt Ori,Leo  # only these constellations, to another file
MAXSTAGE=5 build/install/gen/bin/gen /tmp/t.txt UMi  # only stages 0 to 5
```

All puzzles take 30 to 60 minutes on 4 cores. Each puzzle has a fixed seed (constellation, kind, stage), so a run gives
the same file again.

## How a puzzle is made

The Atelier's circle (the Summer Triangle, `SkyPlan.ATELIER`) and the story's circles are made by hand in `Main.kt`.

1. The stars: the constellation's figure (its faintest stars dropped when the puzzle should be smaller), then field
   stars around it, turned so they fill a wide screen.
   Most puzzles also take one or two more field stars and hide each right behind a star that stands clear of the others
   (`hb=h.f`: same place on the chart, farther away), so the player turns the sky to find it. Turning uses `SkyCam` in
   `Sky.kt`, the camera the game draws with, so hidden stars and alignments are made for exactly what players see.
2. The plan: which stars are sources, twins, crystals and so on, for the rules of that stage (`SkyPlan.TEACH`: since
   2026-12-25 the red crystal, the planet and the alignment come first, on Kamon's cave, Observatory and tea garden;
   the colours and the burst star follow on the first two circles after Kamon), then
   the links that light everything, then the colours and the timings (blinking, planet, Greek order) that make that plan
   work. Hidden stars stay plain stars: no other rule uses them.
3. The checks: the solver proves it can be solved, and that each rule it teaches is needed (without it, the puzzle
   breaks or gets much easier). Each hidden star must show clear of every star after a small turn. Difficulty is the chance that random legal play wins; each stage has a target, and the
   best of up to 18 good candidates is kept.

The file's format is described at the top of `skies.txt` and in `SkyBook`.

## Data

- `data/layout.json`: the star charts, made by `prep/layout.py` from `data/raw.json`.
- `data/raw.json`: stars and figure lines of the 88 constellations, made by `prep/prep.py` and `prep/prep_names.py`.
- Sources (not kept here, put them in `data/dl/` to rebuild the two files): the HYG star database
  (`hyg.csv`, github.com/astronexus/HYG-Database, CC BY-SA 4.0) and Stellarium's modern sky culture
  (`stel_modern_index.json`, the figure lines, GPL).
