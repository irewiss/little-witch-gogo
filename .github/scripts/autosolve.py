# Test build only: every constellation plays its own solution (DEV "Watch it solve itself").
p = "app/src/main/java/com/littlewitch/gogo/CirclePuzzle.kt"
s = open(p).read()
n = s.count("demo: Boolean = false")
assert n == 2, n
open(p, "w").write(s.replace("demo: Boolean = false", "demo: Boolean = true"))
