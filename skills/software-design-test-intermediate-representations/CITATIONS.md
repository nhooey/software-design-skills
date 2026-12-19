# Citations and provenance

Primary sources behind the intermediate-representation testing rules in [`SKILL.md`](SKILL.md).
This file uses an uppercase filename so skill packagers that ship only lowercase top-level Markdown files omit it from installed agent bundles while keeping full provenance and verified verbatim excerpts readable in source repositories.

## 1. Test Desiderata

- **Source:** Kent Beck, [*Test Desiderata*](https://testdesiderata.com/) (2019), indexing the 12 properties of valuable automated tests and their trade-offs.
- **Key ideas:** Good tests are simultaneously **behavioral** (sensitive to real behavior changes), **structure-insensitive** (unaffected by internal refactoring or presentation reorganization), **specific** (making the failure cause obvious), and **composable** (testing independent dimensions of variability separately and combining the results so tests become both faster and more predictive).
- **Verified verbatim excerpts:**
  - "Composable — I should be able to test different dimensions of variability separately and combine the results."
  - "Behavioral — tests should be sensitive to changes in the behavior of the code under test."
    "If the behavior changes, the test result should change."
  - "Structure-insensitive — tests should not change their result if the structure of the code changes."
  - "Specific — if a test fails, the cause of the failure should be obvious."
  - "You can use composability to make tests faster and more predictive."
- **Applied here:** Anchors separating semantic variability from presentation variability, keeping core behavioral tests structure-insensitive, and diagnosing failures specifically in [`SKILL.md`](SKILL.md).

## 2. xUnit Test Patterns Fragile Test and Humble Object

- **Source:** Gerard Meszaros, *xUnit Test Patterns: Refactoring Test Code* (Addison-Wesley, 2007), [*Fragile Test*](http://xunitpatterns.com/Fragile%20Test.html) (citing Arie van Deursen, Leon Moonen, Alex van den Bergh, and Gerard Kok, *Refactoring Test Code*, XP 2001, on *Sensitive Equality*) and [*Humble Object*](http://xunitpatterns.com/Humble%20Object.html).
- **Key ideas:** **Sensitive Equality** converts domain objects into strings and compares them against expected strings, coupling tests to formatting behavior they are not in the business of verifying.
  **Overspecified Software** and **Interface Sensitivity** cause fragile tests that break on benign layout or API changes.
  **Humble Object** extracts all non-trivial logic into a decoupled, synchronously testable component and leaves the presentation or framework adapter as a thin layer containing minimal code.
- **Verified verbatim excerpts:**
  - *Fragile Test:* "A test fails to compile or run when the system under test (SUT) is changed in ways that do not affect the part the test is exercising."
  - *Fragile Test* (*Sensitive Equality*): "Objects to be verified are converted to strings and compared with an expected string."
    "This is an example of Behavior Sensitivity in that the test is sensitive to behavior that it is not in the business of verifying."
  - *Fragile Test* (*Sensitive Equality*): "Either way, the problem is with the way the test was coded; using the string representation of objects for verifying them against expected values is just plain wrong."
  - *Fragile Test* (*Overspecified Software*): "A test says too much about how the software should be structured or behave."
  - *Humble Object:* "We extract the logic into a separate easy-to-test component that is decoupled from its environment."
  - *Humble Object:* "As a result, the Humble Object component becomes a very thin adapter layer that contains very little code."
- **Applied here:** Anchors rejecting string-equality assertions over rendered domain data (*Sensitive Equality*) and extracting decision logic into a pure IR builder behind a thin humble renderer in [`SKILL.md`](SKILL.md).

## 3. Presentation Model Passive View and Humble Object

- **Source:** Martin Fowler, [*Presentation Model*](https://martinfowler.com/eaaDev/PresentationModel.html) (July 19, 2004), [*Passive View*](https://martinfowler.com/eaaDev/PassiveScreen.html) (July 18, 2006), and [*Humble Object*](https://martinfowler.com/bliki/HumbleObject.html) (April 29, 2020).
- **Key ideas:** A **Presentation Model** holds all display-ready data and presentation decisions independently of any concrete widgets or output surface, leaving the view to project that model onto the output medium.
  Reducing the renderer to a passive, humble projection shifts testing onto the presentation model; feeling compelled to test the view itself is a signal that decision logic leaked into rendering.
- **Verified verbatim excerpts:**
  - *Presentation Model:* "The essence of a Presentation Model is of a fully self-contained class that represents all the data and behavior of the UI window, but without any of the controls used to render that UI on the screen."
    "A view then simply projects the state of the presentation model onto the glass."
  - *Presentation Model:* "If you are compelled to write tests for the view this should be a clue that the view contains code that should belong in the Presentation Model."
  - *Presentation Model:* "Compared to Passive View and Supervising Controller, Presentation Model allows you to write logic that is completely independent of the views used for display."
  - *Passive View:* "A Passive View handles this by reducing the behavior of the UI components to the absolute minimum by using a controller that not just handles responses to user events, but also does all the updating of the view."
  - *Humble Object:* "But we can often test effectively by ensuring these controls have the absolute minimum of behavior, using patterns like Presentation Model (MVVM) and Passive View."
- **Applied here:** Anchors the view-IR / presentation-model boundary, multi-surface projection, and the diagnostic smell of heavy view/renderer test suites in [`SKILL.md`](SKILL.md).

## 4. Software Engineering at Google and Testing on the Toilet

- **Source:** Erik Kuefler (ed. Tom Manshreck), [*Unit Testing*](https://abseil.io/resources/swe-book/html/ch12.html) (Ch. 12), and Andrew Trenk and Dillon Bly (ed. Tom Manshreck), [*Test Doubles*](https://abseil.io/resources/swe-book/html/ch13.html) (Ch. 13), in Titus Winters, Tom Manshreck, and Hyrum Wright (eds.), *Software Engineering at Google* (O'Reilly, 2020); Alex Eagle, [*Testing on the Toilet: Change-Detector Tests Considered Harmful*](https://testing.googleblog.com/2015/01/testing-on-toilet-change-detector-tests.html) (Google Testing Blog, January 27, 2015); and Andrew Trenk, [*Testing on the Toilet: Test Behavior, Not Implementation*](https://testing.googleblog.com/2013/08/testing-on-toilet-test-behavior-not.html) (Google Testing Blog, August 5, 2013).
- **Key ideas:** Ideal tests remain unchanging across pure refactorings, feature additions, and bug fixes, breaking only when explicit user-facing contracts change.
  **Change-detector tests** mirror incidental implementation or formatting details and yield negative value by slowing development without catching defects.
  Each test should validate a single behavior with minimal overspecification and stay clear and free of complex test-side parsing logic.
- **Verified verbatim excerpts:**
  - Erik Kuefler (*Unit Testing*): "Therefore, the ideal test is unchanging: after it’s written, it never needs to change unless the requirements of the system under test change."
  - Erik Kuefler (*Unit Testing*): "By far the most important way to ensure this is to write tests that invoke the system being tested in the same way its users would; that is, make calls against its public API rather than its implementation details."
  - Erik Kuefler (*Unit Testing*): "A clear test is one whose purpose for existing and reason for failing is immediately clear to the engineer diagnosing a failure."
  - Erik Kuefler (*Unit Testing*): "Clear tests are trivially correct upon inspection; that is, it is obvious that a test is doing the correct thing just from glancing at it."
  - Andrew Trenk and Dillon Bly (*Test Doubles*): "Some people at Google jokingly refer to tests that overuse interaction testing as change-detector tests because they fail in response to any change to the production code, even if the behavior of the system under test remains unchanged."
  - Andrew Trenk and Dillon Bly (*Test Doubles*): "The behaviors being tested are split into separate tests, and each test validates the minimum amount necessary for ensuring the behavior it is testing is correct."
  - Alex Eagle (*Change-Detector Tests Considered Harmful*): "This is a change-detector test—it is a transformation of the same information in the code under test—and it breaks in response to any change to the production code, without verifying correct behavior of either the original or modified production code."
  - Alex Eagle (*Change-Detector Tests Considered Harmful*): "Change detectors provide negative value, since the tests do not catch any defects, and the added maintenance cost slows down development."
  - Andrew Trenk (*Test Behavior, Not Implementation*): "Tests that are independent of implementation details are easier to maintain since they don't need to be changed each time you make a change to the implementation."
- **Applied here:** Anchors unchanging behavioral tests, avoiding change-detector and overspecified assertions, keeping test code free of ad-hoc output parsers, and distinguishing explicit wire contracts from incidental layout in [`SKILL.md`](SKILL.md).

## 5. Boundaries and data-driven layered testing

- **Source:** Gary Bernhardt, [*Boundaries*](https://www.destroyallsoftware.com/talks/boundaries) (SCNA 2012, Destroy All Software); and Aleksey Kladov (`matklad`), [*How to Test*](https://matklad.github.io/2021/05/31/how-to-test.html) (May 31, 2021) and [*Underusing Snapshot Testing*](https://matklad.github.io/2025/04/15/underusing-snapshot-testing.html) (April 15, 2025).
- **Key ideas:** Treating simple immutable values as boundaries between components (*Functional Core, Imperative Shell* / *sans-IO*) turns core logic into pure data-in, data-out transformations.
  Formulating pipeline stages in terms of data unlocks property-based testing, exhaustive enumeration, structured fuzzing, and direct per-layer testing (`L1 <- Tests`, `L1 <- L2 <- Tests`) instead of inverting a layered architecture by funneling all tests through the outermost layer.
- **Verified verbatim excerpts:**
  - Gary Bernhardt (*Boundaries*): "This talk is about using simple values (as opposed to complex objects) not just for holding data, but also as the boundaries between components and subsystems."
  - Aleksey Kladov (*How to Test*): "The bulk of the software is a pure function, where the state is passed in explicitly."
    "Removing IO from the picture necessitates that the interface of software is specified in terms of data."
    "Value in, value out."
  - Aleksey Kladov (*How to Test*): "The key for unlocking many of the above techniques is thinking in terms of data, rather than interfaces or objects."
  - Aleksey Kladov (*How to Test*): "Another common problem I see in complex projects is a beautifully layered architecture, which is “inverted” in tests."
  - Aleksey Kladov (*How to Test*): "The right setup here is to write integrated tests for each layer:"
- **Applied here:** Anchors the pure value-in/value-out IR boundary, avoiding inverted test architectures in multi-stage pipelines, and unlocking property and exhaustive tests over structured IR in [`SKILL.md`](SKILL.md).

## 6. Snapshot and expectation testing trade-offs

- **Source:** Kent C. Dodds, [*Effective Snapshot Testing*](https://kentcdodds.com/blog/effective-snapshot-testing) (October 30, 2017, quoting Justin Searls); Jest Documentation, [*Snapshot Testing*](https://jestjs.io/docs/snapshot-testing) ("Best Practices"); and Armin Ronacher, [*Insta Snapshots — Serializers*](https://insta.rs/docs/serializers/) and [*Snapshot Types*](https://insta.rs/docs/snapshot-types/).
- **Key ideas:** Large rendered snapshots fail to express author intent, generate high false-negative rates, and condition engineers to blindly overwrite failing snapshots instead of diagnosing regressions.
  Snapshots are effective when kept small, deterministic, focused, descriptively named, and reviewed like source code — preferring structured serializations (such as line-based YAML/JSON/RON with redactions) and explicit assertions or diff snapshots over giant formatted dumps.
- **Verified verbatim excerpts:**
  - Justin Searls (quoted by Kent C. Dodds): "Good tests encode the developer's intention, they don't only lock in the test's behavior without editorialization of what's important and why."
  - Justin Searls (quoted by Kent C. Dodds): "Most developers, upon seeing a snapshot test fail, will sooner just nuke the snapshot and record a fresh passing one instead of agonizing over what broke it."
  - Kent C. Dodds: "When your snapshot is more than a few dozen lines it's going to suffer major maintenance issues and slow you and your team down."
  - Kent C. Dodds: "So, avoid huge snapshots and take smaller, more focused ones."
  - Jest Documentation: "Ensure that your snapshots are readable by keeping them focused, short, and by using tools that enforce these stylistic conventions."
  - Jest Documentation: "The goal is to make it easy to review snapshots in pull requests, and fight against the habit of regenerating snapshots when test suites fail instead of examining the root causes of their failure."
  - Jest Documentation: "Snapshots help to figure out whether the output of the modules covered by tests is changed, rather than giving guidance to design the code in the first place."
  - Insta Documentation: "The best supported snapshot experience is based on serde because it enables functionality such as redactions."
  - Insta Documentation: "This serializer is recommended because YAML is human readable and excellent at diffing because it is line based."
- **Applied here:** Anchors the snapshot audit smell checklist, the refactoring recipe toward structured serializers and explicit assertions, and size/determinism hygiene rules in [`SKILL.md`](SKILL.md).

## 7. Compiler and pipeline IR testing

- **Source:** LLVM Project, [*Machine IR (MIR) Format Reference Manual*](https://llvm.org/docs/MIRLangRef.html) and [*LLVM Testing Infrastructure Guide*](https://llvm.org/docs/TestingGuide.html); and Rust Compiler Development Guide, [*Compiletest*](https://rustc-dev-guide.rust-lang.org/tests/compiletest.html).
- **Key ideas:** Production compilers isolate semantic pass tests from human-readable diagnostic and pretty-printer tests.
  LLVM defines a structured YAML-wrapped intermediate serialization (**MIR**) specifically to test individual backend passes on minimal inputs, and explicitly rejects asserting on unstable human-readable debug text when structured output can be verified instead.
  `rustc`'s `compiletest` separates semantic IR suites (`mir-opt`, `codegen-*`), structured in-memory value assertions (`-repr` over printed strings), idempotence convergence checks for pretty-printing (`tests/pretty`), and targeted terminal diagnostic suites (`tests/ui`), while warning that substring checks against error wording are fragile.
- **Verified verbatim excerpts:**
  - LLVM MIR Manual: "The MIR serialization format is designed to be used for testing the code generation passes in LLVM."
  - LLVM Testing Guide: "A MIR test runs a single pass on exactly the input you write, so it is the best way to stress edge cases that are hard to produce from IR."
  - LLVM Testing Guide: "Avoid checking -debug-only output when the effect can be checked in the generated code instead."
    "Debug output is not a stable interface and may be reworded at any time."
  - LLVM Testing Guide: "Minimize tests by removing unnecessary instructions, metadata, attributes, etc."
  - `rustc` Compiletest: "Additionally, there is a special command, //@ $DEBUGGER-repr:$VAR_NAME intended to verify variables (and their visualizers) with more granularity than can be achieved with simple string comparison."
  - `rustc` Compiletest: "This can be useful to ensure certain errors do not appear, but this can be fragile as error messages change over time, and a test may no longer be checking the right thing but will still pass."
  - `rustc` Compiletest: "Otherwise, if pp-exact is not specified, then the pretty-printed output will be pretty-printed one more time, and the output of the two pretty-printing rounds will be compared to ensure that the pretty-printed output converges to a steady state."
- **Applied here:** Anchors separating pass/IR assertions from diagnostic and pretty-printer projection tests, rejecting assertions on unstable wording or debug text, and using convergence/round-trip properties for formatters in [`SKILL.md`](SKILL.md).

## 8. Characterization testing for legacy code

- **Source:** Michael Feathers, [*Characterization Testing*](https://michaelfeathers.silvrback.com/characterization-testing) (August 8, 2016), expanding on *Working Effectively with Legacy Code* (Prentice Hall, 2004).
- **Key ideas:** When approaching undocumented legacy code that couples computation directly to rendered output, characterization tests capture actual observed output as a temporary behavioral pin so engineers can safely introduce seams and extract a structured IR before retiring coarse output captures.
- **Verified verbatim excerpts:**
  - "The purpose of characterization testing is to document your system’s actual behavior, not check for the behavior you wish your system had."
  - "When we write characterization tests we build up our knowledge of what the code actually does."
    "This is particularly useful when we want to refactor or rewrite."
    "We can run our tests and find out immediately whether we’ve changed behavior."
  - "When a system goes into production, in a way, it becomes its own specification."
    "We need to know when we are changing existing behavior regardless of whether we think it’s right or not."
- **Applied here:** Anchors temporary legacy characterization captures as an explicit, honest exception to avoiding coarse rendered-output snapshots in [`SKILL.md`](SKILL.md).
