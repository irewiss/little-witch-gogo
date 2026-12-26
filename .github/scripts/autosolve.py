# Test build only: every constellation plays its own solution (DEV "Watch it solve itself").
p = "app/src/main/java/com/littlewitch/gogo/CirclePuzzle.kt"
s = open(p).read()
n = s.count("demo: Boolean = false")
assert n == 2, n
open(p, "w").write(s.replace("demo: Boolean = false", "demo: Boolean = true"))
# The overgrown circle's crystals in a known order: rank i at angle i.
p = "app/src/main/java/com/littlewitch/gogo/SmallCircle.kt"
s = open(p).read()
o = "(0 until SHARDS).shuffled(Random(c.id.hashCode()))"
assert s.count(o) == 1
open(p, "w").write(s.replace(o, "(0 until SHARDS).toList()"))
