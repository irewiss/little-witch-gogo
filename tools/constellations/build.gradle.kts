plugins { kotlin("jvm") version "2.1.0"; application }
repositories { maven("https://maven-central.storage-download.googleapis.com/maven2") }
kotlin { jvmToolchain(21) }
sourceSets { main { kotlin.srcDirs("src/main/kotlin", "../../app/src/main/java/com/littlewitch/gogo/stars") } }
application { mainClass.set("gen.MainKt") }
dependencies { implementation("org.json:json:20240303") }
tasks.register("cp") { val c = configurations.runtimeClasspath; doLast { file("cp.txt").writeText(c.get().files.joinToString(":")) } }
