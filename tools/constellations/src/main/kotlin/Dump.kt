package gen
import com.littlewitch.gogo.SkyBook
import java.io.File
object Dump { @JvmStatic fun main(a: Array<String>) {
    val book = SkyBook.parse(File(a[0]).readText())
    for (id in a[1].split(",")) { val s = book.byId(id) ?: continue
        println("$id n=${s.n}: " + s.stars.joinToString(" ") { "(%.2f,%.2f,%.2f)".format(it.x, it.y, it.z) }) }
} }
