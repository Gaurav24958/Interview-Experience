# Stripe: New Grad Software Engineer (Dublin), Team Screen

How the process worked, what the team screen tests, how I prepared over about two weeks, and every practice problem I solved, with runnable Java solutions.

## The process

| Stage | What happens |
|---|---|
| **Recruiter email** | "Next steps with Stripe". You fill in a **Greenhouse candidate questionnaire** (due within 3 business days) and pick a slot. |
| **Team screen** (this folder) | **60 min on Zoom + HackerRank** with one engineer: about **45 min of coding** and 15 min of buffer and Q&A. You can use your own IDE with screen sharing, or HackerRank's editor. **You run your code.** AI tools are strictly prohibited (turn off Copilot, IDE AI completion, even AI answers in search). The session may be recorded with BrightHire; you can opt out without any effect on the decision. |
| **Virtual onsite** | A **programming exercise** (the same style, longer and more stateful), an **Integration** round (make HTTP calls and parse JSON inside an existing project), and, for new grads, **Bug Squash** (fix failing tests in an unfamiliar repo). |
| **Manager chat** | "Why Stripe?" and behavioural stories mapped to Stripe's operating principles. |

Expect about 6–8 weeks end to end.

## What the team screen tests

The official guidance says it's *"a regular coding problem, like one you might find on leetcode"*, but in practice it's a **practical, Stripe-flavoured problem with 3–4 parts that build on each other** (parse some CSV-like input, keep some state, apply rules, format output). The recruiter's own words: *"Focus on correctness, readability, and testing over performance, and pick whatever approach you think you can get working the quickest."*

| What they score | What it means in practice |
|---|---|
| **Correctness** | The code runs and gives the right output for every part you reach |
| **Progress** | Parts 1→3 with clean code beats Parts 1→4 rushed. Candidates who finished 3+ parts cleanly usually advanced |
| **Readable code** | Good names, one small function per rule, no 200-line `main` |
| **Testing** | You add tests **without being asked**: the given example plus 2–3 edge cases, after every part |
| **Debugging** | Read the error, add a print, say a hypothesis, fix it |
| **Communication** | Clarify first, say the plan, narrate while coding, ask when stuck |
| **Less important** | The optimal Big-O, LeetCode-Hard tricks, system design |

## How I prepared

I had about **16 days**. The plan was built from candidate-reported problems on [FastPrep](https://www.fastprep.io/problems?company=Stripe) (130 Stripe problems, ranked by how often and how recently each was reported) plus the 13 LeetCode problems tagged "Stripe".

- **Week 1: Java fundamentals + the most reported problems.** Each day had one Java topic (strings and CSV parsing → collections → money and rounding → dates) and 1–2 Stripe-style problems. The Java course in [java-course/](java-course/) is that material.
- **Week 2: as many Stripe problems as possible**, LeetCode optional. Rules engines, command processors, trees from CSV rows, billing and payouts, record linkage, split tender.
- **Two full mocks** at the real interview time, on problems I hadn't seen, with a 45-minute timer.
- **Every problem:** read the whole prompt, 45-minute timer, solve it **out loud** with my own tests, then 10–20 minutes on what slowed me down. A running list of "Java things I had to look up" and "mistakes I made" was the most useful revision sheet at the end.

## What's in this folder

| Path | What it is |
|---|---|
| [java-course/](java-course/) | **Jupyter notebooks** (Java kernel, e.g. [JJava](https://github.com/dflib/jjava)) teaching the Java you need for these problems, with built-in tests: **day-02** strings, `split` traps, CSV parsing, reading input · **day-03** `HashMap`, `TreeMap`, `LinkedHashMap`, sets, records, comparators, deques, streams · **day-04** money in cents, overflow, division, rounding and `BigDecimal` · **day-11** `LocalDate`, counting days, proration, business days. Each day also has runnable `examples/` and `practice/` drills (`java FileName.java`, fill the TODOs until every test says `[PASS]`). **day-10** has a step-by-step recursion visualiser for the Task Tree problem. |
| [solutions/](solutions/) | **47 runnable Java solutions** (Java 17+), one file per problem with its own tests: `cd solutions/day-07 && java FinancialLedger.java` |
| [Stripe_Solutions_Day_by_Day.pdf](Stripe_Solutions_Day_by_Day.pdf) | The same 47 solutions explained: the question, the approach as a script you can say to the interviewer, the code, a worked example, and the traps |
| [Stripe_Code_Walkthroughs.html](Stripe_Code_Walkthroughs.html) | Open in a browser: step through several solutions line by line |

## The practice problems

All are reported Stripe problems from FastPrep (links need a FastPrep account for the full text). The solution folder has a runnable file for each one.

| Problem family | What it's really about | Problems | Solutions |
|---|---|---|---|
| CSV validation | `split(",", -1)`, trimming, rules in order, exact output format | Six-Column Business CSV · Typed CSV Records · Timestamped Message Records · Project and Filter Records | [day-02](solutions/day-02/), [day-03](solutions/day-03/) |
| Fees and pricing tiers | `long` cents, rounding rules, inclusive vs exclusive boundaries | Transaction Fee Calculator (Parts 1–3, volume discounts, channel tiers) · Shipping Cost Calculator (Parts 1–3) | [day-04](solutions/day-04/), [day-05](solutions/day-05/) |
| Reconciliation | Matching records across two inputs, tie-breaks, ordering | Invoice / Payment Reconciliation · Monthly Latest-Balance Reconciliation | [day-06](solutions/day-06/) |
| Ledgers and balances | State per account, validate before you change anything | Financial Account Ledger · Account Balance Manager (Parts 1–2) | [day-07](solutions/day-07/) |
| Rule engines | Tokenising, comparisons, AND/OR, brackets, first match vs best match | Ordered Action Rules · Transaction Rule Expression Evaluator · Parse Boolean Rule Expressions | [day-08](solutions/day-08/) |
| Command / event processors | One handler per command, dedupe by id, state in a map | Request Routing System · Asynchronous Event Processing · Payment Approval and Partial Capture | [day-09](solutions/day-09/) |
| Hierarchies | Parent → children map, recursive printing with depth, cycles | Render a Task Tree from CSV · Task and Subtask Hierarchy · CSV Reference and Dependency Validator | [day-10](solutions/day-10/) |
| Dates, billing, payouts | `LocalDate`, half-open windows, proration, business days | Subscription and Usage-Based Billing · Merchant Payout Scheduler (Parts 1–3) · Monthly Calendar · Deployment Window Scheduler | [day-11](solutions/day-11/), [day-13](solutions/day-13/), [day-14](solutions/day-14/) |
| Graphs hidden in records | Build edges from shared fields, BFS with hop limits, connected components | Record Linkage (Parts 1 and 3) · Linked Merchants Within Two Hops · Rank Linked Merchants · Group Linked Merchants · Merchant Matching · Incident Monitor | [day-12](solutions/day-12/), [day-15](solutions/day-15/) |
| Multi-part payments | Extend Part 1 without rewriting it | Split Tender (Parts 1–4) · Latest Bank Balance · KYC Verification (Parts 1–5) | [day-13](solutions/day-13/), [day-14](solutions/day-14/) |

**LeetCode problems tagged "Stripe"** (good warm-ups, but the real screen looks more like the table above): [2483 Minimum Penalty for a Shop](https://leetcode.com/problems/minimum-penalty-for-a-shop/) · [2303 Calculate Amount Paid in Taxes](https://leetcode.com/problems/calculate-amount-paid-in-taxes/) · [1169 Invalid Transactions](https://leetcode.com/problems/invalid-transactions/) · [787 Cheapest Flights Within K Stops](https://leetcode.com/problems/cheapest-flights-within-k-stops/) · [1087 Brace Expansion](https://leetcode.com/problems/brace-expansion/) 🔒 · [56 Merge Intervals](https://leetcode.com/problems/merge-intervals/) · [399 Evaluate Division](https://leetcode.com/problems/evaluate-division/) · [2050 Parallel Courses III](https://leetcode.com/problems/parallel-courses-iii/) · [161 One Edit Distance](https://leetcode.com/problems/one-edit-distance/) 🔒 · [2768 Number of Black Blocks](https://leetcode.com/problems/number-of-black-blocks/) · [1604 Alert Using Same Key-Card](https://leetcode.com/problems/alert-using-same-key-card-three-or-more-times-in-a-one-hour-period/) · [2043 Simple Bank System](https://leetcode.com/problems/simple-bank-system/) · [31 Next Permutation](https://leetcode.com/problems/next-permutation/)

## Playbook for the 45 minutes

| Minutes | What to do |
|---|---|
| **0–5** | Read the **whole** prompt. Restate it. Ask clarifying questions. Walk through the given example by hand. |
| **5–8** | Say the plan out loud ("I'll parse each line into a record, keep state in a map, one method per rule, then format the output") and get a nod. |
| **8–20** | Code Part 1. **Run it early.** Add tests for the example and 2–3 edge cases. |
| **20–45** | Parts 2, 3, 4: **extend, don't rewrite**. Re-run all earlier tests after each part. Keep narrating. |
| **Stuck > 2 min** | Say what you're thinking, propose a simpler version, ask. A hint costs far less than silence. |
| **Last 10–15** | Your questions. If asked "how could this be better?": naming, splitting functions, error handling, complexity, more tests. |

**Clarifying questions:** Input format? Header row? Can fields be empty? Skip, report or fail on malformed rows? Inclusive boundaries? First match or best match? How are ties broken? Cents, and which rounding rule? Output format and order?

**Edge cases every time:** empty input, one row, duplicates, ties, a value exactly on a boundary, zero or negative amounts, missing fields, unknown categories, large values.

**What candidates were marked down for:** coding in silence, no clarifying questions, one giant `main`, `double` for money, `==` on Strings, running the code only at the end, and a design that couldn't extend to Part 2.

## Java traps that cost time

| Trap | What happens | Fix |
|---|---|---|
| `"a,b,,".split(",")` | Trailing empty fields are silently dropped: `[a, b]` | `split(",", -1)` |
| `split("\|")`, `split(".")` | `split` takes a regex | `split("\\|")`, `split("\\.")` |
| `"".split(",")` | Returns `[""]`, length 1 | Check `isBlank()` first |
| `==` on Strings or boxed `Integer` | Compares references; works by accident for small values | `.equals()`, `Objects.equals(a, b)` |
| `int` sums of cents | Overflows past ~2.1 billion | `long` |
| `double` for money | `0.1 + 0.2` errors | `long` cents; `BigDecimal` + `RoundingMode.HALF_UP` for percentages. **Ask which rounding rule.** |
| `HashMap` iteration order | Effectively random | `LinkedHashMap` (insertion order) or `TreeMap` (sorted) |
| Removing inside a for-each | `ConcurrentModificationException` | `removeIf` or an `Iterator` |
| `List.of(...)` | Immutable, `.add()` throws | `new ArrayList<>(List.of(...))` |
| `Integer.parseInt(" 42")` | `NumberFormatException` | `.trim()` first; catch the exception for bad rows |

Use **Java 17+** (records, `var`, `List.of`, `isBlank`, enhanced `switch`) and pick it in HackerRank's dropdown. `java Main.java` runs a single file without a project. Keep a starter file ready with a `record` per row, a `parse` method and a tiny `check(name, got, want)` test helper that prints `[PASS]`/`[FAIL]`, like the solution files in this folder.

## Preparing for the onsite

- **Programming exercise:** same style as the screen, longer and more stateful.
- **Integration:** read input, make HTTP requests, parse JSON, inside an existing project with its own libraries. Practise with Java's `HttpClient` and a JSON library such as Gson.
- **Bug Squash:** clone an unfamiliar repo and fix failing tests. In Java: `mvn test -Dtest=ClassName#method` / `gradle test --tests ClassName`, reading JUnit output, the IntelliJ debugger, `git grep`.
- **Manager chat:** a 60-second "Why Stripe?" and 5–6 STAR stories mapped to Stripe's operating principles.

**Questions to ask your interviewer:** What does your team own, and what did you ship recently that you're proud of? · How do new grads get onboarded? · How does Stripe keep the craft bar high while moving with urgency? · What do you wish you'd known before joining?

## Materials I used

- [FastPrep: Stripe problem bank](https://www.fastprep.io/problems?company=Stripe) and its [Stripe New Grad 2026 coding patterns](https://www.fastprep.io/experience/stripe-new-grad-2026-interview-coding-patterns-what-phone-screens-and-onsites-te-m1n8u3eq0x) and [2025–26 screens and onsites](https://www.fastprep.io/experience/2025-2026-stripe-engineering-screens-and-onsites-22-experiences-part-1-4q4q2bkk7e) write-ups
- LeetCode Stripe tags via [liquidslr/leetcode-company-wise-problems](https://github.com/liquidslr/leetcode-company-wise-problems/tree/main/Stripe) and [snehasishroy/leetcode-companywise-interview-questions](https://github.com/snehasishroy/leetcode-companywise-interview-questions/tree/master/stripe)
- [Glassdoor: Stripe SWE New Grad (IE)](https://www.glassdoor.ie/Interview/Stripe-Software-Engineer-New-Grad-Interview-Questions-EI_IE671932.0,6_KO7,33.htm) · [Glassdoor: Stripe Dublin](https://www.glassdoor.com/Interview/Stripe-Dublin-Interview-Questions-EI_IE671932.0,6_IL.7,13_IM1052_IP2.htm)
- [Ram Patra: Stripe interview for SWE in Dublin](https://blog.rampatra.com/stripe-interview-for-software-engineer) · [LeetCode Discuss: Stripe technical team screen, new grad](https://leetcode.com/discuss/post/7499635/stripe-technical-team-screen-software-en-yd4x/)
- [Java 17 API docs](https://docs.oracle.com/en/java/javase/17/docs/api/) (String, Map, Comparator, java.time): the only tab I kept open during practice
