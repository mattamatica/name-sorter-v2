# Name Sorter

Sorts a list of names by last name, then by given names. It prints the sorted list and writes it to
`sorted-names-list.txt` in the working directory.

Each name has one to three given names followed by a last name, for example
`Hunter Uriah Mathew Clarke`. A last name of more than one word is written first, with a comma:
`van Beethoven, Ludwig` (see [Last names of more than one word](#last-names-of-more-than-one-word)).

## Requirements

- Java 17 or later

Maven is not needed: the Maven Wrapper (`mvnw`, `mvnw.cmd`) downloads the right version the
first time it runs.

## Build and run

From the repository root:

```
./mvnw package
./name-sorter common/unsorted-names-list.txt
```

On Windows, build with `mvnw package` and run `name-sorter.cmd common\unsorted-names-list.txt`.

`./mvnw package` runs the tests and builds `target/name-sorter.jar`. The
`name-sorter` and `name-sorter.cmd` scripts run that jar; without them, use
`java -jar target/name-sorter.jar <input-file>`.

The sorted names are printed to standard output and written to `sorted-names-list.txt`,
replacing the file if it exists. To write a different file, give its name as a second argument.

To read the names from standard input, give `-` as the input file:

```
cat common/unsorted-names-list.txt | ./name-sorter -
./name-sorter - < common/unsorted-names-list.txt
```

On Windows: `type common\unsorted-names-list.txt | name-sorter.cmd -`. To sort a file that is
named `-`, write it as `./-`.

To sort with the alphabet of a language, give `--locale` and a language tag (see
[Language-aware order](#language-aware-order)):

```
./name-sorter --locale sv common/unsorted-names-list.txt
```

## Input and output

- One name per line, in UTF-8, from a file or from standard input. A byte order mark is ignored,
  and Windows and Unix line endings are both accepted. Input in another encoding is refused with
  a clear message.
- Blank lines are skipped.
- A line that is not a valid name (one word only, more than three given names, or more than
  one comma) is reported
  with its line number, as soon as it is read, and left out. The other names are still sorted.
- Standard output holds only the sorted names. The invalid lines, a short summary and any errors
  go to standard error.
- Names are written as they were read, without spaces at the start or end of the line. The
  program does not correct spelling.

| Exit code | Meaning                                                          |
|-----------|------------------------------------------------------------------|
| 0         | The names were sorted                                            |
| 1         | Wrong arguments, or the output file is the input file            |
| 2         | The input could not be read, or the output could not be written  |

## Large lists

The input does not have to fit in memory. A short list is sorted in memory. A longer list is
sorted in chunks: each sorted chunk is written to a temporary file in the system's temporary
directory, and the files are merged as the output is written. The temporary files need about as
much disk space as the input, and they are deleted at the end, also when the program fails.

The chunk size follows the Java heap: 1 KB of heap for each name, up to 100,000 names. With Java's
default heap (a quarter of the computer's memory), chunks are 100,000 names. Larger chunks would
not sort faster. With a heap smaller than about 100 MB, chunks are smaller, so the sort still
fits.

The number of files merged at once also follows the heap: 128 KB of heap for each open file, up
to 128 files. From a 16 MB heap, a merge opens up to 128 files, so up to 12.8 million names (8.4
million with a 64 MB heap) need only one merge. Measured with a 5-million-name file (98 MB):

| Heap (`java -Xmx...`) | Chunk size | Files merged at once | Time  | Process memory |
|-----------------------|------------|----------------------|-------|----------------|
| Default (4 GB here)   | 100,000    | 128                  | 20 s  | 854 MB         |
| 64 MB                 | 65,536     | 128                  | 20 s  | 134 MB         |
| 16 MB                 | 16,384     | 128                  | 26 s  | 93 MB          |
| 8 MB                  | 8,192      | 64                   | 32 s  | 87 MB          |

Most of the process memory is the JVM itself, so heaps below 16 MB save little. Without chunks,
the same file needed about 3.7 GB.

The brief's example input has `Vaugh Lewis` but its expected output has `Vaughn Lewis`. This looks
like a typo in the brief, so `common/unsorted-names-list.txt` uses `Vaughn Lewis` to keep the input
and the expected list consistent.

## Last names of more than one word

Without a comma, the last word of a line is the last name. The program cannot tell from the text
alone that `Ludwig van Beethoven` has the last name `van Beethoven`, because `van` could also be a
given name. To show where the last name starts, write it first, followed by a comma:

| Line                       | Last name       | Given names       | Sorts under |
|----------------------------|-----------------|-------------------|-------------|
| `Ludwig van Beethoven`     | `Beethoven`     | `Ludwig`, `van`   | B           |
| `Beethoven, Ludwig van`    | `Beethoven`     | `Ludwig`, `van`   | B           |
| `van Beethoven, Ludwig`    | `van Beethoven` | `Ludwig`          | V           |
| `de la Cruz, Maria Elena`  | `de la Cruz`    | `Maria`, `Elena`  | D           |

- A line can have at most one comma, with a last name before it and one to three given names
  after it.
- The two forms can be mixed in one list. `John Smith` and `Smith, John` sort next to each other.
- Names are written out as they were read, with the comma, so the output can be sorted again.
- A last name of several words is compared word by word: `De Vries` sorts before `Devries`.

## Sort order

1. By last name.
2. Then by the first given name, then the second, then the third.
3. If one person's given names are the start of another's, the shorter name comes first:
   `Adam Carter` before `Adam James Carter`.

Case and accents are ignored (`José` sorts as `jose`), but hyphens and apostrophes count, so
`El-Sayed` sorts before `Elliott`. Names that are still equal are compared by their full text,
first ignoring case, then with case (`James Anderson` before `james anderson`), so the result does
not depend on the input order.

### Language-aware order

By default, accents are removed, so every name sorts as if it were written in plain English
letters. Some languages have their own alphabet: in Swedish, `Å` and `Ö` are separate letters after
`Z`, and in Turkish, `ü` is not `u`. To sort with those rules, give `--locale` and a language tag,
such as `sv`, `de`, `tr` or `de-CH`. `--locale=sv` works too, and the option can come anywhere on
the command line. A file whose name starts with `--` is given as `./--name`.

| Names                           | Default order                  | `--locale sv`                  |
|---------------------------------|--------------------------------|--------------------------------|
| `Sven Åberg`, `Anna Berg`, `Lars Zetterberg` | Åberg, Berg, Zetterberg | Berg, Zetterberg, Åberg |
| `Omar El-Sayed`, `Mark Elliott` | El-Sayed, Elliott              | El-Sayed, Elliott              |

- The structure of the order does not change: last name, then each given name, then the full text.
  Only the comparison of each word changes.
- Hyphens and apostrophes separate words, as spaces do: `El-Sayed` is compared as `El`, `Sayed`,
  so it sorts before `Elliott`, as in the default order. (The `Collator` alone would ignore them
  and sort `El-Sayed` after `Elliott`.) With `en`, `de`, `fr` or `es`, the sample lists sort into
  exactly the expected order.
- A language that Java has no sort rules for, such as `xx`, is refused with exit code 1.
- The order uses Java's `Collator`, which makes a sort about 40% slower than with the default
  order.

## How the code is organized

The source is in `src/main/java/com/namesorter`. The program runs in four
steps, and each step is behind an interface or in its own class, so a step can change without
touching the others:

| Step     | Package   | Classes                                                                |
|----------|-----------|------------------------------------------------------------------------|
| Read     | `reader`  | `NameReader` (interface) opens a `LineSource`, which gives one line at a time; `FileNameReader`, `StandardInputNameReader`. Both apply the same UTF-8 rules (`Utf8LineSource`) |
| Validate | `service` | `NameParser` returns `ParsedNames`, which gives one valid name at a time and reports invalid lines |
| Sort     | `service` | `ExternalNameSorter` (a `StreamSorter`) sorts chunks with `NameSorter`, and merges them from temporary files (`SortedRuns`) if there is more than one. The order is `NameOrder`, or `LocaleNameOrder` with `--locale` (each a `KeyedOrder`, which is a `Comparator`) |
| Write    | `writer`  | `NameWriter` (interface) opens an output that takes one name at a time; `ConsoleNameWriter`, `FileNameWriter`, and `CompositeNameWriter`, which reads the names once and gives each name to both |

No step holds the whole list: each one takes names from the step before as it needs them.

`model.PersonName` is the name itself: it splits the text into given names and a last name, and
rejects names with the wrong number of parts. It does not know how names are sorted, so a new
order needs only a new `Comparator`. `model.InvalidName` records a rejected line, and `PersonName` throws `InvalidNameException` for one.
`NameOrder` turns each name into a `SortKey`: the last name and given names in lower case without
accents. Building a key costs more than comparing two, so `NameSorter` builds one key per name
before it sorts, instead of two for every comparison. This makes a sort of a million names about
five times faster. `NameOrder` keeps no state, so one instance can be shared between threads.
`LocaleNameOrder` builds the same kind of key with a `Collator`, one word at a time, and stores
each word's key as the collator's bytes. It splits words at hyphens and apostrophes first, so that
they sort as they do in the default order.

`ExternalNameSorter` is an external merge sort. When a merge would open more files than the heap
allows (at most 128), groups of files are first merged into longer ones. This also keeps the
program below the operating system's limit on open files: 256 by default in a macOS Terminal. When two names are equal in the order, the one from the earlier chunk comes
first, so the result is the same as an in-memory sort of the whole list.

`app.NameSorterApp` connects the steps. It depends on the interfaces `NameReader`, `StreamSorter`
and `NameWriter`, not on their classes. `main` only calls `run(args, in, out, messages)`, which
returns the exit code, so tests can run the whole program without ending the JVM.

## Tests

From the repository root:

```
./mvnw test                          # all tests
./mvnw test -Dtest=PersonNameTest    # one test class
```

| Test class                                 | What it covers                                      |
|--------------------------------------------|-----------------------------------------------------|
| `PersonNameTest`                           | Parsing names, with and without a comma, and name equality |
| `NameOrderTest`                            | The sort order between two names                    |
| `LocaleNameOrderTest`                      | The order with `--locale`: Swedish, German, Turkish and English rules, hyphens and apostrophes |
| `NameParserTest`                           | Blank lines, invalid lines and their line numbers   |
| `NameSorterTest`                           | Sorting lists in memory                             |
| `ExternalNameSorterTest`                   | Sorting in chunks with temporary files: the same result as in memory, a stable merge, and deleting the files |
| `SampleListsTest`                          | Sorts the lists in `common/` and compares them, line by line, with the expected lists (including a 1,164-name list), also with `--locale` `en`, `de`, `fr` and `es` |
| `FileNameReaderTest`                       | Reading files, missing files, directories           |
| `StandardInputNameReaderTest`              | Reading standard input, and not closing it          |
| `ConsoleNameWriterTest`, `FileNameWriterTest`, `CompositeNameWriterTest` | The writers: one read of the names, a failed writer does not stop the others, and a file is replaced only on commit |
| `NameSorterAppTest`                        | The whole run, also through `run(args, ...)`: exit codes, reported errors, a list sorted in chunks, `-` for standard input, the command-line options, and an output file that is the input under another name |

## Continuous integration

GitHub Actions (`.github/workflows/main.yml`) runs on every push and pull request to `main`, on
both Ubuntu and Windows. It builds and tests with the Maven Wrapper, then runs the launcher for that system on
the 1,164-name list, once from the file and once piped to standard input, and compares each output file
with the expected list. It also sorts a short list with `--locale sv` (`--locale=sv` on Windows) and
compares it with the Swedish order in `src/test/resources/locale`.
