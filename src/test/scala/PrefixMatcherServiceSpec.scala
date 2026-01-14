import com.prefix.io.InMemoryPrefixSource
import com.prefix.service.PrefixMatcherService
import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers


class PrefixMatcherServiceSpec extends AnyFlatSpec with Matchers {

  "PrefixMatcherService" should "find longest matching prefix" in {
    val service = PrefixMatcherService(
      InMemoryPrefixSource(List("foo", "true", "bar")),
      identity
    )
    service.find("truecaller") shouldBe Some("true")
    service.find("foobar") shouldBe Some("foo")
    service.find("nomatch") shouldBe None
  }

  it should "support case normalization" in {
    val service = PrefixMatcherService(
      InMemoryPrefixSource(List("FOO", "TRUE")),
      _.toLowerCase
    )

    service.find("TrueCaller") shouldBe Some("true")
    service.find("Foobar") shouldBe Some("foo")
  }

  it should "reload prefixes at runtime" in {
    val service = PrefixMatcherService(
      InMemoryPrefixSource(List("old1", "old2")),
      identity
    )

    service.find("old1test") shouldBe Some("old1")

    service.reload(InMemoryPrefixSource(List("new1", "new2")))

    service.find("old1test") shouldBe None
    service.find("new1test") shouldBe Some("new1")
  }


}
