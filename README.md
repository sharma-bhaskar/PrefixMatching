# Prefix Matcher 

Production ready prefix matching using Trie data structure 

## Features 

- **Prefix Matching**: O(L) lookup time using Trie data structure
- **Multiple Data Sources**: File based and in memory based prefix solution 
- **Reloading**: Runtime prefixes update 
- **Thread safety**: Atomic updates for concurrent access 

## System Design 
com.prefix.core.Trie # Immutable Trie data structure
com.prefix.io.PrefixSource # Data source abstractions
com.prefix.service.PrefixMatcherService # Thread-safe service layer
com.prefix.app.PrefixMatcherDriver # Demo application

## Usage 

sbt test 

sbt run 

sbt test:testOnly *.PerformanceSpec
