package com.prefix.io

import scala.io.Source
import scala.util.Using


/**
 * factory style interface to build the prefix source and easy to maintain extensibility
 * */
sealed trait PrefixSource {
  def load(): Iterable[String]
}


/**
 * Load prefixes from text file
 * */
final case class FilePrefixSource(path: String, charSet: String = "UTF-8") extends PrefixSource {
  override def load(): Iterable[String] = {
    Using(Source.fromFile(path, charSet)) { source =>             //Performs an operation using a resource, and then releases the resource and open file
      source.getLines().map(_.trim).filter(_.nonEmpty).toList  //read lines
    }.getOrElse {
      throw new RuntimeException(s"Failed to load prefixes from file: $path")
    }
  }
}

/**
 * in memory source
 * */
final case class InMemoryPrefixSource(lines: Iterable[String]) extends PrefixSource {
  override def load(): Iterable[String] = lines
}
