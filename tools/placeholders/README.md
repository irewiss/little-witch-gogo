# Placeholder town paintings

`paint.py` paints the 20 far towns (`app/src/main/assets/places/town_<id>.webp`) until Raphael's art replaces them.
Each one is 1672x941, in one of four regions (forest, blossom, coast, snow), with a stone plaza and a faint rune ring
where the game puts the magic circle (centre 836,690, radii 400 x 100; Gogo's feet at y 745, see `Places.town` in
`Place.kt`).

Each town also has one or two small magic circles (`SmallCircle.kt`), on their own stone slabs behind the plaza (centres
268,580 and 1404,580, radii 105 x 26). The slabs are painted without a ring: the game draws the small circles itself, so
real art only needs a bit of clear ground there, or other positions in `SmallCircles.AT`.

Run it with Python 3, numpy and Pillow:

```
python3 paint.py '[[1,"FOREST"],[2,"FOREST"],[3,"FOREST"],[4,"BLOSSOM"],[5,"BLOSSOM"],[6,"BLOSSOM"],[7,"COAST"],[10,"FOREST"],[12,"SNOW"],[13,"SNOW"],[15,"SNOW"],[16,"SNOW"],[17,"SNOW"],[18,"SNOW"],[19,"FOREST"],[20,"FOREST"],[21,"FOREST"],[22,"COAST"],[23,"COAST"],[24,"COAST"]]' ../../app/src/main/assets/places
```

The regions must match `SkyPlan.TOWNS` (they also choose the cleaning: vines, sand, snow).

To swap in real art for a town: save it as `town_<id>.webp` at 1672x941 with the plaza where the circle sits, or give
the town its own `Place` in `Place.kt` with the right circle and feet positions.
