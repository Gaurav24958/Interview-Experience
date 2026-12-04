# Google: Software Engineering, Site Reliability Engineering Intern (EMEA, Dublin)

How the process worked for the 2027 intern cycle, what the technical interviews test, and how I prepared: topics, a practice list by topic, Java templates for coding without an IDE, CS fundamentals, and starter notebooks.

> **No interview questions here.** Google asks candidates to keep their questions confidential, so this page only covers the format and general preparation. The practice problems below are standard LeetCode problems by topic, not questions from my interviews.

## The process

| Stage | What happens |
|---|---|
| **Application** | Intern applications for the cycle closed in late October. |
| **Recruiter email** | An agency recruiter supporting Google confirms the role and asks for your availability. The interviews are *"general in nature as you are not being considered for a particular team at this stage"*. |
| **Scheduling** | A Google recruiting coordinator books the interviews and sends **two Google Meet links** and **two Interview Documents** (on `interview.google.com`), one per interview. Open both documents with the Google account you gave them **at least a day before** to check access. |
| **Technical interviews** | **Two 45-minute interviews, back to back, with only a 15-minute break.** Each is one coding problem plus follow-ups, written in the shared Interview Document: **no running code, no autocomplete, no syntax highlighting.** Both have the same structure. |
| **Possible extra round** | Google sometimes adds one more technical interview before deciding. It's the same format, so keep practising in a Doc while you wait. |
| **Results** | About **2–3 weeks** after the interviews. |
| **Intern Placement Interview** | If you pass: team matching ("Project Search"). 30–60-minute conversations with host teams about your projects and interests, plus a project questionnaire. Passing the technicals doesn't guarantee a match. |
| **Final steps** | Your recruiter writes a candidate summary with you, which goes to a final review. |

**What they assess** (from the recruiter's email and Google's prep guide): **coding fluency** (real code, not pseudo-code; you may be asked to *"code up, and compare, a variety of solutions"*), **fundamental CS concepts**, **logic, analysis and creative problem solving**, and **the ability to develop complex algorithms**. When I asked the recruiter, they confirmed both interviews focus on **coding, core CS fundamentals, data structures and algorithms**.

**About "SRE" in the title:** Google's SRE prep guide covers two tracks. **SRE–Software Engineering** (this role) is interviewed on programming, data structures and algorithms. Systems design, Linux internals and troubleshooting belong to the **SRE–Systems Engineering** track and to experienced candidates. So for the intern technicals, prepare like a SWE intern, and save the SRE reading for team matching.

## How I prepared

The preparation ran alongside my Stripe prep, so for the first week it was one Google block (60–75 min) a day, then full-time for the last four days.

- **Language: Java.** Google accepts any mainstream language; pick the one whose APIs you can write from memory, because nothing will catch your typos.
- **Practise in a blank Google Doc, not an IDE.** That's the single biggest difference from LeetCode. A 35-minute timer per new problem (20 for one you've seen before).
- **The routine for every problem:** clarify out loud → work an example by hand → state the brute force and its Big-O → the better approach and its Big-O → write real Java in the Doc → **dry-run it line by line**, writing variable values as comments → only then submit on LeetCode. **Every bug LeetCode finds that the dry run missed goes on a mistakes list**, and that list is what you re-read the day before.
- **Weakest topics first.** Graphs and DP got their own starter notebooks (below), then easy problems, then mediums.
- **A full mock at the real times**: two 45-minute rounds with a 15-minute break, camera on, talking the whole time, on problems I hadn't opened.

## What's in this folder

| Notebook | What it teaches |
|---|---|
| [notebooks/Trees_Starter.ipynb](notebooks/Trees_Starter.ipynb) | Traversals, then the **four tree patterns** that cover almost every tree question (ask the children and combine · BFS level by level · return one thing, track another · use the BST order), with exercises and a cheat sheet |
| [notebooks/Trees_Visualizer.html](notebooks/Trees_Visualizer.html) | Open in a browser: watch the traversals and patterns run step by step |
| [notebooks/Graphs_DP_Starter.ipynb](notebooks/Graphs_DP_Starter.ipynb) | **Graphs:** adjacency lists, BFS for fewest steps, DFS on a grid, topological order. **DP:** recursion → memo → table, the 5-step recipe, 1D and 2D examples. Cheat sheets for both |

The notebooks need a Java kernel such as [JJava](https://github.com/dflib/jjava). Every exercise has tests that print `[PASS]` or `[FAIL]`.

## Practice problems by topic

Intern level means **LeetCode Medium**, with an occasional Medium–Hard. These are the standard problems I worked through, grouped by pattern:

| Topic | Problems |
|---|---|
| Hashing and arrays | [128 Longest Consecutive Sequence](https://leetcode.com/problems/longest-consecutive-sequence/) · [49 Group Anagrams](https://leetcode.com/problems/group-anagrams/) · [238 Product of Array Except Self](https://leetcode.com/problems/product-of-array-except-self/) · [560 Subarray Sum Equals K](https://leetcode.com/problems/subarray-sum-equals-k/) |
| Two pointers, sliding window | [15 3Sum](https://leetcode.com/problems/3sum/) · [11 Container With Most Water](https://leetcode.com/problems/container-with-most-water/) · [3 Longest Substring Without Repeating Characters](https://leetcode.com/problems/longest-substring-without-repeating-characters/) · [424 Longest Repeating Character Replacement](https://leetcode.com/problems/longest-repeating-character-replacement/) · [1004 Max Consecutive Ones III](https://leetcode.com/problems/max-consecutive-ones-iii/) |
| Binary search | [33 Search in Rotated Sorted Array](https://leetcode.com/problems/search-in-rotated-sorted-array/) · [875 Koko Eating Bananas](https://leetcode.com/problems/koko-eating-bananas/) · [410 Split Array Largest Sum](https://leetcode.com/problems/split-array-largest-sum/) |
| Stack, monotonic stack and deque | [20 Valid Parentheses](https://leetcode.com/problems/valid-parentheses/) · [739 Daily Temperatures](https://leetcode.com/problems/daily-temperatures/) · [503 Next Greater Element II](https://leetcode.com/problems/next-greater-element-ii/) · [239 Sliding Window Maximum](https://leetcode.com/problems/sliding-window-maximum/) |
| Trees | [102 Level Order Traversal](https://leetcode.com/problems/binary-tree-level-order-traversal/) · [199 Right Side View](https://leetcode.com/problems/binary-tree-right-side-view/) · [543 Diameter](https://leetcode.com/problems/diameter-of-binary-tree/) · [236 Lowest Common Ancestor](https://leetcode.com/problems/lowest-common-ancestor-of-a-binary-tree/) · [98 Validate BST](https://leetcode.com/problems/validate-binary-search-tree/) · [230 Kth Smallest in a BST](https://leetcode.com/problems/kth-smallest-element-in-a-bst/) |
| Graphs | [733 Flood Fill](https://leetcode.com/problems/flood-fill/) · [200 Number of Islands](https://leetcode.com/problems/number-of-islands/) · [994 Rotting Oranges](https://leetcode.com/problems/rotting-oranges/) · [207](https://leetcode.com/problems/course-schedule/) / [210 Course Schedule](https://leetcode.com/problems/course-schedule-ii/) · [547 Number of Provinces](https://leetcode.com/problems/number-of-provinces/) · [743 Network Delay Time](https://leetcode.com/problems/network-delay-time/) · [127 Word Ladder](https://leetcode.com/problems/word-ladder/) |
| Dynamic programming | [70 Climbing Stairs](https://leetcode.com/problems/climbing-stairs/) · [62 Unique Paths](https://leetcode.com/problems/unique-paths/) · [322 Coin Change](https://leetcode.com/problems/coin-change/) · [518 Coin Change II](https://leetcode.com/problems/coin-change-ii/) · [139 Word Break](https://leetcode.com/problems/word-break/) · [300 Longest Increasing Subsequence](https://leetcode.com/problems/longest-increasing-subsequence/) · [1143 Longest Common Subsequence](https://leetcode.com/problems/longest-common-subsequence/) · [416 Partition Equal Subset Sum](https://leetcode.com/problems/partition-equal-subset-sum/) |
| Heaps and intervals | [347 Top K Frequent Elements](https://leetcode.com/problems/top-k-frequent-elements/) · [215 Kth Largest Element](https://leetcode.com/problems/kth-largest-element-in-an-array/) · [295 Find Median from Data Stream](https://leetcode.com/problems/find-median-from-data-stream/) · [56 Merge Intervals](https://leetcode.com/problems/merge-intervals/) · [57 Insert Interval](https://leetcode.com/problems/insert-interval/) · [2406 Divide Intervals Into Minimum Groups](https://leetcode.com/problems/divide-intervals-into-minimum-number-of-groups/) |
| Design and other | [146 LRU Cache](https://leetcode.com/problems/lru-cache/) · [208 Implement Trie](https://leetcode.com/problems/implement-trie-prefix-tree/) · [981 Time Based Key-Value Store](https://leetcode.com/problems/time-based-key-value-store/) · [206 Reverse Linked List](https://leetcode.com/problems/reverse-linked-list/) · [141 Linked List Cycle](https://leetcode.com/problems/linked-list-cycle/) · [136 Single Number](https://leetcode.com/problems/single-number/) · [22 Generate Parentheses](https://leetcode.com/problems/generate-parentheses/) |

## Writing Java in a Doc

- Write `import java.util.*;` once and say "assume standard imports". Write the **method signature first** and confirm it with the interviewer.
- Use `int[]` pairs in queues and heaps so you don't need a class. Compare with **`Integer.compare(a[1], b[1])`, never `a[1] - b[1]`** (subtraction overflows).
- Google Docs may auto-capitalise or add smart quotes. Ignore it; interviewers know.
- **Syntax slips are fine:** Google's own guide says not to stress about things like which substring method to use. Say your assumption and move on.

Templates worth being able to write from memory:

```java
// Heaps
PriorityQueue<Integer> minH = new PriorityQueue<>();
PriorityQueue<Integer> maxH = new PriorityQueue<>(Collections.reverseOrder());
PriorityQueue<int[]> byEnd = new PriorityQueue<>((a, b) -> Integer.compare(a[1], b[1]));

// Grid BFS (shortest steps); the same skeleton works for multi-source BFS
int[][] DIRS = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
Deque<int[]> q = new ArrayDeque<>();
boolean[][] seen = new boolean[R][C];
q.offer(new int[]{sr, sc}); seen[sr][sc] = true;
int steps = 0;
while (!q.isEmpty()) {
    for (int size = q.size(); size > 0; size--) {
        int[] cur = q.poll();
        if (cur[0] == tr && cur[1] == tc) return steps;
        for (int[] d : DIRS) {
            int nr = cur[0] + d[0], nc = cur[1] + d[1];
            if (nr < 0 || nc < 0 || nr >= R || nc >= C || seen[nr][nc] || grid[nr][nc] == '#') continue;
            seen[nr][nc] = true;               // mark when you ADD, not when you poll
            q.offer(new int[]{nr, nc});
        }
    }
    steps++;
}
return -1;

// Topological sort (Kahn); order.size() < n means there's a cycle
int[] indeg = new int[n];
for (int[] e : edges) indeg[e[1]]++;
Deque<Integer> q2 = new ArrayDeque<>();
for (int i = 0; i < n; i++) if (indeg[i] == 0) q2.offer(i);
List<Integer> order = new ArrayList<>();
while (!q2.isEmpty()) {
    int u = q2.poll(); order.add(u);
    for (int v : g.get(u)) if (--indeg[v] == 0) q2.offer(v);
}

// Dijkstra (weights >= 0); wg.get(u) is a list of {v, w}
int[] dist = new int[n]; Arrays.fill(dist, Integer.MAX_VALUE); dist[src] = 0;
PriorityQueue<int[]> pq = new PriorityQueue<>((a, b) -> Integer.compare(a[1], b[1]));
pq.offer(new int[]{src, 0});
while (!pq.isEmpty()) {
    int[] cur = pq.poll();
    if (cur[1] > dist[cur[0]]) continue;       // stale entry
    for (int[] e : wg.get(cur[0])) {
        int nd = cur[1] + e[1];
        if (nd < dist[e[0]]) { dist[e[0]] = nd; pq.offer(new int[]{e[0], nd}); }
    }
}

// Binary search on the answer: smallest x that works
int lo = minPossible, hi = maxPossible;
while (lo < hi) {
    int mid = lo + (hi - lo) / 2;
    if (works(mid)) hi = mid; else lo = mid + 1;
}

// Union-find with path compression
int find(int x) { return parent[x] == x ? x : (parent[x] = find(parent[x])); }
void union(int a, int b) { parent[find(a)] = find(b); }
```

## Playbook for each 45-minute interview

| Minutes | What to do |
|---|---|
| **0–3** | A 30-second intro if they ask. |
| **3–8** | Restate the problem in your own words. Ask clarifying questions. Write your own small example in the Doc, including an edge case. |
| **8–13** | State the brute force and its Big-O. If it's short, code it. Explain the better idea on the example, give its time and space, and **get a nod before coding**. |
| **13–30** | Write real Java while narrating. Signature first, helper methods, about 20–30 lines. |
| **30–36** | **Dry-run** line by line on your example. Then edge cases: empty, one element, duplicates, negatives, max size. Fix bugs out loud. |
| **36–45** | Follow-ups ("can you do better?", "what if it's a stream / doesn't fit in memory?", "BFS instead?"), then your questions. |
| **Stuck > 2 min** | Say what you're stuck on and what you've tried. Shrink the problem. Take hints gracefully: a hint costs less than silence. |

**Clarifying questions:** Input size (n ≤ 10³ allows O(n²); n ≤ 10⁵ needs O(n log n))? Sorted? Duplicates? Negatives? Empty input? Directed or undirected? Connected? Return the value or the path? What if there's no answer? Can I modify the input?

**What loses these interviews:** coding before agreeing on the approach, never stating complexity, a bug a dry run would have caught, going silent, ignoring a hint.

## CS fundamentals (one or two sentences each is enough)

- **Complexity:** quicksort average O(n log n), worst O(n²); merge sort O(n log n) with O(n) space. HashMap average O(1), worst O(n) (Java turns long buckets into trees, so O(log n)). Heap insert/poll O(log n), build O(n). BFS/DFS O(V + E); Dijkstra with a heap O((V + E) log V).
- **When to use what:** BFS for fewest steps with equal weights; Dijkstra for non-negative weights; DFS recursion can overflow the stack on big grids, so convert to BFS. Greedy only when you can argue the local choice is safe; otherwise DP.
- **NP-complete:** easy to check a solution, no known polynomial way to find one (travelling salesman, 0/1 knapsack). Small n: brute force or DP over subsets. Large n: heuristics.
- **Combinatorics:** C(n, k) = n! / (k!(n−k)!); 2ⁿ subsets; grid paths C(m+n−2, m−1). Build C(n, k) incrementally with a `long`.
- **OS:** process vs thread; stack vs heap memory; deadlock's four conditions (fix: take locks in a fixed order); virtual memory and page faults.
- **Networking:** TCP vs UDP; what happens when you type a URL (DNS, TCP and TLS handshakes, HTTP); common status codes (200, 301, 400, 401, 403, 404, 429, 500, 503).
- **Java internals** (expect questions on any language on your CV): JVM, bytecode and JIT; heap, stack and generational GC; `HashMap` internals (buckets, `hashCode` + `equals`, resize at 0.75); immutable `String` and `==` vs `.equals()`; `synchronized` vs `volatile`; thread pools; generics and type erasure.

## Interview-day setup

- Laptop, **headphones with a mic**, webcam, the phone nearby as a back-up, paper and a thick marker (to show a drawing on camera if the doc fails).
- One browser window: the Meet link and the Interview Document. Log out of other Google accounts. **All AI tools closed**: using AI means disqualification.
- Join no more than 5 minutes early. In the 15-minute break: stand up, water, and **forget round 1**, since each interviewer scores independently.

## Team matching: the SRE reading

Host teams are SRE teams, so before placement calls read these chapters of Google's free [*Site Reliability Engineering* book](https://sre.google/sre-book/table-of-contents/): [Introduction](https://sre.google/sre-book/introduction/) (your "why SRE?" answer) · [Embracing Risk](https://sre.google/sre-book/embracing-risk/) (error budgets) · [Service Level Objectives](https://sre.google/sre-book/service-level-objectives/) (SLI vs SLO vs SLA) · [Monitoring Distributed Systems](https://sre.google/sre-book/monitoring-distributed-systems/) (the four golden signals: latency, traffic, errors, saturation) · [Eliminating Toil](https://sre.google/sre-book/eliminating-toil/) · [Effective Troubleshooting](https://sre.google/sre-book/effective-troubleshooting/) · [Postmortem Culture](https://sre.google/sre-book/postmortem-culture/). Then ask hosts about their SLOs, toil and on-call.

**Questions to ask interviewers and hosts:** What does an SRE intern project usually look like? · How does your team balance feature work against reliability work? · What surprised you most when you joined Google? · What separates a great intern from a good one?

## Materials I used

- Google: [EMEA SWE/SRE Intern Interview Prep Guide](https://services.google.com/fh/files/emails/emea_interns_swesre_interview_prep_guide_27.pdf) · [SWE candidate prep](https://www.google.com/about/careers/applications/candidate-prep/swe) · [SRE candidate prep](https://www.google.com/about/careers/applications/candidate-prep/sre) · [Guidelines for virtual interviews](http://services.google.com/fh/files/misc/general_virtual_interviews_candidate_resource.pdf) · [How we decide](https://careers.google.com/how-we-hire/decide/)
- Videos: [Interview tips from Google Software Engineers](https://www.youtube.com/watch?v=XOtrOSatBoY) · [Example Coding/Engineering Interview](https://www.youtube.com/watch?v=XKu_SEDAykw) · [Prepare for Your Google Interview: Coding](https://www.youtube.com/watch?v=6ZZX9iIgFoo)
- [Site Reliability Engineering](https://sre.google/sre-book/table-of-contents/) and [The Site Reliability Workbook](https://sre.google/workbook/table-of-contents/)
- LeetCode, and candidate write-ups on Glassdoor, LeetCode Discuss, FastPrep and Jointaro, for the format and difficulty level
