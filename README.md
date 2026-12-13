# The Assessment
This coding assessment will look at your approach to design, and testing. The problem domain is
deliberately simple, and you could very easily write an extremely terse solution that satisfies the
requirement. But our goal is not to see you implement a trivial sorting algorithm. Most importantly, it is
to understand how your code communicates its purpose clearly and with empathy to your potential
team members. What do we mean by empathy? Empathy here is caring about how easy your code is to
understand and navigate for the next engineer who touches it. Secondly, it is to understand your ability
to compose quality code that adheres to SOLID principles. Thirdly, to see how you write tests.
So, give us your best effort, a solution that you are proud of.

# The Goal: Name Sorter
Build a name sorter. Given a set of names, order that set first by last name, then by any given names the
person may have. A name must have at least 1 given name and may have up to 3 given names.

## Example Usage
Given a file unsorted-names-list.txt containing the following list of names:
```Janet Parsons
Vaugh Lewis
Adonis Julius Archer
Shelby Nathan Yoder
Marin Alvarez
London Lindsey
Beau Tristan Bentley
Leo Gardner
Hunter Uriah Mathew Clarke
Mikayla Lopez
Frankie Conner Ritter
```

Executing the program in the following way:

`name-sorter ./unsorted-names-list.txt`

Should result the sorted names to screen:
```Marin Alvarez
Adonis Julius Archer
Beau Tristan Bentley
Hunter Uriah Mathew Clarke
Leo Gardner
Vaughn Lewis
London Lindsey
Mikayla Lopez
Janet Parsons
Frankie Conner Ritter
Shelby Nathan Yoder
```
and a file in the working directory called sorted-names-list.txt containing the sorted names.

# Assessment Criteria
We will execute your submission against a list with a thousand names.
Your submission must meet the following criteria.
- The solution should be available for review on GitHub.
- The names should be sorted correctly.
- It should print the sorted list of names to screen.
- It should write/overwrite the sorted list of names to a file called sorted-names-list.txt.
- Unit tests should exist.
- Minimal, practical documentation should exist.

Awesome, but not essential criteria
- Create a build pipeline like Travis or AppVeyor that execute build and test steps.

# Running
Build the program once, from the repository root:

```
cd NameSorterProject && mvn package && cd ..
```

Then run it as the brief shows:

```
./name-sorter common/unsorted-names-list.txt
```

The sorted names are printed to standard output and written to `sorted-names-list.txt` in the
working directory. To write a different file, give its name as a second argument. Without the
script, run `java -jar NameSorterProject/target/name-sorter.jar <input-file>`.

Standard output holds only the sorted names. Invalid lines, a summary and errors go to standard
error. Blank lines are skipped, and a line that is not a valid name is reported with its line
number and left out.

| Exit code | Meaning                                            |
|-----------|----------------------------------------------------|
| 0         | The names were sorted                              |
| 1         | Wrong arguments, or the output file is the input file |
| 2         | The input could not be read, or the output could not be written |

## Sort order
Names sort by last name, then by each given name in turn. If one person's given names are the
start of another's, the shorter name comes first. Case and accents are ignored, but hyphens and
apostrophes count, so `El-Sayed` sorts before `Elliott`.

## Testing
From `NameSorterProject`:

```
mvn clean test
```

To run one test class:

```
mvn -Dtest=<test class> test
```

where `<test class>` is one of:

- `PersonNameTest`
- `NameParserTest`
- `NameSorterTest`
- `SampleListsTest`: sorts the lists in `common/` and compares them with the expected lists
- `FileNameReaderTest`
- `ConsoleNameWriterTest`
- `FileNameWriterTest`
- `CompositeNameWriterTest`
- `NameSorterAppTest`
