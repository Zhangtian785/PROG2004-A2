# A2 - Theme Park Attraction and Visitor Management System

PROG2004 Object Oriented Programming - Assessment 2 (portfolio/programming).

The project is a console simulation of one day in a theme park. There is no user
interface: the classes are the system, and `AssignmentTwo.main` is a scripted
simulation that creates objects, makes them interact and prints every state change
so the behaviour can be followed from the console.

## How to run

Requirements: JDK 17 or newer (developed and tested with JDK 21).

From a terminal, in the project folder:

```
javac -d out src\*.java
java -cp out AssignmentTwo
```

In IntelliJ IDEA: `File > Open` the `A2-z25259683` folder, mark `src` as the
sources root, then run `AssignmentTwo`.

The program writes two files while it runs, `park-backup.csv` (Part 7) and
`damaged-backup.csv` (Part 7 failure test). Both are produced in the working
directory and are ignored by Git.

`docs/sample-run-output.txt` is the complete console output of one run, kept as
evidence that every part works, including the failure cases.

## Class overview

| Class | Role | Concepts |
| --- | --- | --- |
| `Person` | Abstract base of every person in the park: id, name, age, validation | encapsulation, abstraction |
| `Staff` | Park employee; can operate an attraction and inspect anything inspectable | inheritance, constructor overloading |
| `Visitor` | Park guest; ordered by age, equal to another visitor with the same id | `Comparable`, `equals`/`hashCode`, encapsulation |
| `Inspectable` | Contract for anything staff may inspect (ride, toilet, later car parks) | interface, polymorphism |
| `InspectionRecord` | The inspection state and rules, shared by every inspectable class | composition |
| `Attraction` | Abstract core of a ride or a show: waiting line, history, operator, cycles | abstraction, inheritance, template method |
| `Ride` | Attraction that runs only when staffed, with someone waiting and not closed | polymorphism, interface implementation |
| `Show` | Attraction that runs whenever it is staffed, even to an empty house | polymorphism |
| `Toilet` | Facility that can be inspected but is not an attraction | interface, composition |
| `ThemePark` | Holds all attractions, finds them by id, counts visitors, saves and restores | `HashMap`, `HashSet`, I/O, exception handling |
| `AttractionTask` | Runs one attraction for several cycles on a worker thread | `Runnable`, concurrency |
| `ParkLog` | Console formatting helper | static utility class |

## Design decisions

**Encapsulation.** `Person`, `Attraction` and `InspectionRecord` keep all of their
state `private` and expose only getters, so a caller can read an object but cannot
push it into an invalid state. Every constructor validates its arguments (a
positive id, a non-blank name, an age between 0 and 120, a positive capacity), so
an object of this system is always valid once it exists. Where a value may
legitimately change, a named method expresses the intent
(`assignOperator`, `removeOperator`), which is easier to read than a raw setter.

**Abstraction.** `Attraction` is abstract because "a generic attraction that is
neither a ride nor a show" does not exist, and `Person` is abstract because a person
is always either staff or a visitor. `runCycle()` is written once in `Attraction` and
calls the abstract `checkCanRun()`, so the shared machinery lives in one place while
each kind of attraction supplies its own rule.

**Inheritance.** Ride and show share the waiting line, the visit history, the
operator and the cycle counter. Writing that state and behaviour once in
`Attraction` keeps one copy of the rules, so a fix in the queue applies to both.

**Polymorphism.** `Attraction` variables hold rides and shows, and `runCycle()`
behaves differently depending on the object behind the reference, without any
`if (kind == ...)` test. The same applies to `Inspectable`: `Staff.performInspection`
works on a ride and on a toilet, which share no ancestor, because both honour the
same contract.

**Composition.** The inspection rules live in `InspectionRecord`, which `Ride` and
`Toilet` hold instead of duplicating. Copying that logic into both classes would
mean maintaining it twice and would force a false common ancestor.

## Collection choices

| Where | Collection | Why this one |
| --- | --- | --- |
| Waiting line | `Queue<Visitor>` implemented by `LinkedList` | Visitors are served strictly in arrival order (first in, first out); `LinkedList` has no fixed capacity and adds/removes at the ends in constant time |
| Visit history | `List<Visitor>` implemented by `ArrayList` | Order must be preserved, the same visitor may appear several times, and the list grows without a fixed size; iteration and indexed access are cheap |
| Attractions by id | `HashMap<String, Attraction>` | The park is asked for an attraction by identifier constantly, and a map answers that in one step instead of scanning a list |
| Distinct visitors | `HashSet<Visitor>` | One element per equal object, so uniting every history and taking the size counts people rather than visits; it works because `Visitor` overrides `equals`/`hashCode` on the id |
| Order by age | `Comparable<Visitor>` | Age is the natural order of a visitor, so `Collections.sort(list)` needs no extra object |
| Order by name, then id | `Comparator<Visitor>` | A class can only have one natural order, so the second order is supplied separately, which leaves the natural order untouched |
| Visited visitors in the backup | `LinkedHashMap<Integer, Visitor>` | Keeps one entry per person while still writing them in first-seen order |

## Backup file format

One record per line, comma separated, `#` marks a comment line:

```
PARK,<park name>
V,<visitor id>,<name>,<age>,<ticket type>
A,<kind>,<id>,<name>,<capacity per cycle>,<cycles run>,<operator id>,<operator name>,<operator age>,<operator role>
Q,<attraction id>,<visitor id>     waiting line entry
H,<attraction id>,<visitor id>     visit history entry
```

Visitors are stored once in the `V` records and referred to by id afterwards, so a
visitor waiting at one attraction and already served at another is written once.
Loading happens in two passes: every visitor and attraction is created first, then
the `Q` and `H` records are attached, so a file is restored correctly even if a
record appears before the attraction it belongs to. A missing or unreadable file is
reported and the method returns `null`; a damaged line is reported with its line
number and skipped, and the rest of the park is still restored.

## Concurrency (Part 8)

The ride and the show run at the same time on a fixed pool of two worker threads.
Each worker adds the seats it has served to one park-wide total. The total is an
`AtomicInteger` in `ThemePark`: a plain `int` would let two workers read the same
value, both add to it and lose one of the additions. `main` calls
`pool.shutdown()` and then `awaitTermination(...)`, so the final total is only
reported after both attractions have finished. The last lines of the output compare
the atomic total with the total recounted from the visit histories, which shows that
no update was lost.