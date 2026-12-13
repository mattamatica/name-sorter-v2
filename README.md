# Name Sorter

Sorts a list of names by last name, then by given names. It prints the sorted list and writes it to
`sorted-names-list.txt` in the working directory.

Each name has one to three given names followed by a last name, for example
`Hunter Uriah Mathew Clarke`.

## Requirements

- Java 17 or later
- Maven 3.9 or later (to build)

## Build and run

From the repository root:

```
cd NameSorterProject && mvn package && cd ..
./name-sorter common/unsorted-names-list.txt
```

`mvn package` runs the tests and builds `NameSorterProject/target/name-sorter.jar`. The
`name-sorter` script runs that jar; without the script, use
`java -jar NameSorterProject/target/name-sorter.jar <input-file>`.

The sorted names are printed to standard output and written to `sorted-names-list.txt`,
replacing the file if it exists. To write a different file, give its name as a second argument.

## Input and output

- One name per line, UTF-8. Blank lines are skipped.
- A line that is not a valid name (one word only, or more than three given names) is reported
  with its line number and left out. The other names are still sorted.
- Standard output holds only the sorted names. The invalid lines, a short summary and any errors
  go to standard error.

| Exit code | Meaning                                                          |
|-----------|------------------------------------------------------------------|
| 0         | The names were sorted                                            |
| 1         | Wrong arguments, or the output file is the input file            |
| 2         | The input could not be read, or the output could not be written  |

## Sort order

1. By last name.
2. Then by the first given name, then the second, then the third.
3. If one person's given names are the start of another's, the shorter name comes first:
   `Adam Carter` before `Adam James Carter`.

Case and accents are ignored (`José` sorts as `jose`), but hyphens and apostrophes count, so
`El-Sayed` sorts before `Elliott`.

## How the code is organized

The source is in `NameSorterProject/src/main/java/com/namesorter`. The program runs in four
steps, and each step is behind an interface or in its own class, so a step can change without
touching the others:

| Step     | Package   | Classes                                                                |
|----------|-----------|------------------------------------------------------------------------|
| Read     | `reader`  | `NameReader` (interface), `FileNameReader`                             |
| Validate | `service` | `NameParser` turns lines into names and collects the invalid lines (`ParsedNames`) |
| Sort     | `service` | `NameSorter`, using the order defined by `PersonName.compareTo`        |
| Write    | `writer`  | `NameWriter` (interface), `ConsoleNameWriter`, `FileNameWriter`, and `CompositeNameWriter` to send to both |

`model.PersonName` is the name itself: it splits the text into given names and a last name, and
rejects names with the wrong number of parts. `model.InvalidName` records a rejected line.
`app.NameSorterApp` connects the steps and holds `main`.

## Tests

From `NameSorterProject`:

```
mvn test                          # all tests
mvn test -Dtest=PersonNameTest    # one test class
```

| Test class                                 | What it covers                                      |
|--------------------------------------------|-----------------------------------------------------|
| `PersonNameTest`                           | Parsing names, and the sort order between two names |
| `NameParserTest`                           | Blank lines, invalid lines and their line numbers   |
| `NameSorterTest`                           | Sorting lists                                       |
| `SampleListsTest`                          | Sorts the lists in `common/` and compares them, line by line, with the expected lists (including a 1,164-name list) |
| `FileNameReaderTest`                       | Reading files, missing files, directories           |
| `ConsoleNameWriterTest`, `FileNameWriterTest`, `CompositeNameWriterTest` | The writers               |
| `NameSorterAppTest`                        | The whole run: exit codes and reported errors       |

## Continuous integration

GitHub Actions (`.github/workflows/main.yml`) runs on every push and pull request to `main`. It
builds and tests with Maven, then runs `./name-sorter` on the 1,164-name list and compares the
output file with the expected list.

## Python version

`python/` holds a shorter version of the same design in Python (3.8 or later), written as a
comparison. The Java program is the main solution. The Python version ignores case but not
accents when it sorts, and it stops at the first invalid line instead of skipping it.

```
cd python
python3 name_sorter.py ../common/unsorted-names-list.txt
python3 -m unittest test_name_sorter
```

CI runs the Python tests too.
