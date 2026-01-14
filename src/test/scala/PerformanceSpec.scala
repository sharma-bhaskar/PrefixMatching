import com.prefix.core.Trie
import org.scalatest.flatspec.AnyFlatSpec

import scala.util.Random

class PerformanceSpec extends AnyFlatSpec {

  "Trie" should "handle large dataset" in {
    val prefixes = generateTest(10000)
    val trie = Trie.build(prefixes)

    val startTime = System.nanoTime()

    (0 until 1000).foreach { i =>
      Trie.longestPrefix(trie, s"testInput$i")
    }
    val duration = (System.nanoTime() - startTime) / 1e6
    println(s"lookups on 10K prefixes time: $duration ms")

    assert(duration < 1000, "Should complete in under 1 sec")
  }

  private def generateTest(count: Int): List[String] = {
    val random = new Random(42)
    val chars = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789"

    (0 until count).map { _ =>
      val length = random.nextInt(10) + 1
      (0 until length).map(_ => chars(random.nextInt(chars.length))).mkString
    }.toList
  }

}
