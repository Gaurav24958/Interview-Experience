# Amazon: SDE Intern (Dublin)

How the process worked, what the two interviews look like, and how I prepared: the Leadership Principles, the behavioural questions candidates reported, a ranked coding list, and the GenAI topics that came up.

## The process

| Stage | What happens |
|---|---|
| **Scheduling email** | The recruiter asks for **at least 5 dates** in a two-week window, with 5 free hours on each (Mon–Fri, 9:00–17:00), and a reply **within 2 business days**. Mention any offer deadlines you have: Amazon can speed things up. |
| **Confirmation** | Zoom and **Amazon LiveCode** links, an invitation to a weekly **Candidate Preparation Call** (with a recording if no session fits), Amazon's STAR video, and the Leadership Principles. **No GenAI tools during the interviews.** |
| **Interviews** | **Two 60-minute interviews on the same day**, back to back (I had a 30-minute gap), on Zoom + LiveCode. **Both are split between Leadership Principles and coding.** A shadow interviewer may join; that's normal. |
| **Result** | Usually within about **5 business days**. |

**What the recruiter said when I asked how to prepare:**
- Both interviews are split between coding and Leadership Principles.
- Draw STAR examples from **university, extra-curricular activities and project work**, not only from jobs.
- Interviewers **dive deep** on your **impact**, your **ability to reflect**, and **how you deal with ambiguity**.
- **Brush up on DSA.** No design round was mentioned for interns.

Recruiters can't share questions, but they do answer questions about **structure and focus areas**, so it's worth emailing one short list of questions after you're scheduled.

## What the 60 minutes look like

Recent Dublin intern reports describe roughly: **~5 min intro → ~20–25 min LP (usually 2 questions, with deep follow-ups) → ~25–30 min coding (one problem, sometimes a short second one) → ~5 min your questions.** The order is sometimes reversed.

- One round is often with an **SDE**: LP questions with several layers of follow-ups, then a LeetCode Easy–Medium problem with a follow-up that changes the problem (for example "now return the top 2", "now it's a stream").
- The other is often with the **hiring manager**: a **deep dive on a project you're proud of** (your decisions and why), LPs woven into the conversation, a **GenAI discussion**, and sometimes an easy coding problem where what's scored is how clearly you explain brute force → optimal → Big-O.
- **LiveCode:** assume you **can't run your code** and there's no autocomplete. Write full code, then dry-run it out loud.
- **LPs weigh as much as coding, or more.** A strong coder with weak LP answers often gets rejected.

## Leadership Principles: what each one asks

| LP | In plain words | They listen for | Typical questions |
|---|---|---|---|
| **Customer Obsession** | Start from what the user needs | You knew who the customer was and changed something because of their pain | A time you went beyond what a customer asked for |
| **Ownership** | Act like an owner, beyond your job description | You took on something nobody assigned you and finished it | A time you took on something outside your responsibilities |
| **Invent and Simplify** | Find simpler ways | Before → after, and why simpler was better | A time you simplified a process or code |
| **Are Right, A Lot** | Good judgement; seek views that challenge yours | How you decided with incomplete data, and how you checked yourself | A decision with no clear right answer · a time you were wrong |
| **Learn and Be Curious** | Always learning | Something learned fast **and applied**, with a result | A time you learned a new technology quickly |
| **Hire and Develop the Best** | Raise the bar, help others grow | You mentored, taught or onboarded someone | A time you helped a teammate improve |
| **Insist on the Highest Standards** | Don't let defects pass | You refused "good enough" and quality measurably improved | A time you pushed back on quality |
| **Think Big** | A bold direction | You aimed past the obvious goal | Your most ambitious project |
| **Bias for Action** | Speed matters; many decisions are reversible | You acted without perfect information **and managed the risk** | A decision without all the data |
| **Frugality** | More with less | A resourceful choice under a constraint | A time you had very few resources |
| **Earn Trust** | Listen, be candid, admit mistakes | Taking feedback, owning a mistake | A time you got critical feedback |
| **Dive Deep** | Stay close to the details | A **root cause you found yourself**, with specifics | Your hardest bug · data that didn't match assumptions |
| **Have Backbone; Disagree and Commit** | Challenge respectfully, then commit fully | You disagreed **with data**, then committed even if you lost | A time you disagreed with a teammate or manager |
| **Deliver Results** | Deliver on time despite setbacks | A deadline, an obstacle, and how you still delivered | A tight deadline · a major blocker |
| **Strive to be Earth's Best Employer** | Make work better for people around you | Inclusion, helping others, team health | A time you improved the team environment |
| **Success and Scale Bring Broad Responsibility** | Think about wider impact | You protected users or their data beyond the minimum | A time you considered the wider impact of your work |

Most reported in recent intern rounds: **Ownership, Bias for Action, Have Backbone, Learn and Be Curious**, then Customer Obsession, Dive Deep, Deliver Results and Earn Trust.

## The behavioural questions candidates reported

48 behavioural questions reported in Amazon interviews from Sep to Nov 2026 (FastPrep), grouped by the LPs they're scored on, in order of how often each group came up. Prepare **one main story and one backup per group**.

**#1 · Ownership · Deliver Results · Bias for Action** (11 questions)
- Tell me about a time you delivered under a tight deadline. **(11×, the most asked)**
- Tell me about a technically complex project you worked on. What did you learn?
- A time you had to make a decision under tight time pressure.
- A time you had to gather information and respond immediately.
- A time you had to make a sacrifice.
- A time you acted on an unclear, one-line requirement.
- Something unexpected that happened and how you recovered.
- Your most important project.
- A time you had to overcome something to reach an important goal.
- A time you had to implement something critical, and how you approached it.
- Using GenAI on a business problem, with measurable results.

**#2 · Have Backbone; Disagree and Commit · Earn Trust** (11 questions)
- A technical disagreement with a coworker and how you resolved it.
- A time you disagreed with your manager.
- A conflict and how you resolved it.
- A time you disagreed with a peer about a goal and had to influence them.
- A time you felt strongly, but the team went in a different direction.
- A conflict with a PM or your team.
- A time you dealt with a difficult teammate or made a difficult decision.
- A time you had to convince your manager.
- A time you influenced a teammate.
- A time you received harsh or critical feedback.
- Feedback a stakeholder gave you on your work.

**#3 · Failure** (5 questions, asked almost every time)
- Your biggest failure or mistake. **(3×)**
- A time you missed a deadline.
- A time you caused a project to be delayed or to fail.
- Have you made any mistakes while working in a team in the past year?
- A goal you did not reach.

**#4 · Learn and Be Curious · Think Big · Are Right, A Lot** (7 questions, many about ambiguity)
- Partway through a project, you realise something is wrong with its goal.
- A high-impact decision with limited data.
- A time you took a risk in a project.
- A project you led and a key technical decision in it.
- A time you had to learn something new quickly to deliver.
- A challenge in one of your projects or internships.
- A time you got stuck during your internship.

**#5 · Dive Deep · Insist on the Highest Standards · Invent and Simplify** (4 questions)
- A time you dug deep to find the root cause of a problem. **(7×)**
- A problem that needed in-depth analysis: how did you know you were focusing on the right things?
- A time you solved an issue at scale by diving deep into the internals.
- A time you weighed a short-term gain against a long-term benefit.

**#6 · Customer Obsession · Success and Scale · Frugality** (3 questions)
- A difficult interaction with a customer, and the outcome.
- A time you took on work outside your area of responsibility.
- A time you took the initiative without informing your manager.

**#7 · Hire and Develop the Best · Earth's Best Employer** (rare for interns)
- How do you hand over a project you own to someone else?

**GenAI questions** (not an LP, but asked often)
- How do you use AI at work?
- How do you verify whether AI-generated work is correct?
- What do you do when AI gives you wrong output?
- How do you pick up a new AI technology and apply it to a real problem?
- How have you used AI to benefit a team?

**Trap question:** *"Why did you blindly trust your teammates?"* Don't accept the premise. You trust people by default but verify through process (reviews, tests, agreed acceptance criteria), and when something goes wrong you look at the process gap, not the person.

## How I prepared the stories

> **Workbook:** [Amazon_Leadership_Principles_Story_Bank.pdf](Amazon_Leadership_Principles_Story_Bank.pdf) has all 16 LPs, the 48 questions grouped as above, and a fill-in STAR placeholder (situation, task, actions, result, reflection, follow-ups) for a main and backup story in each group, plus a story × LP matrix. Print it or fill it in with your own stories.

1. **Read all 16 LPs** on [amazon.jobs](https://www.amazon.jobs/content/en/our-workplace/leadership-principles) and wrote one line per LP in my own words.
2. **Brain dump:** 15+ experiences, each tagged Work / University / Extra-curricular / Project. At least 5 should not be work.
3. **About 10 stories**, each flexible across several LPs, plus three must-haves: a **failure** story, a **disagreement** story and an **ambiguity** story.
4. A **story × LP matrix**: every LP needs at least 2 stories that fit. Use each story at most twice across both interviews.
5. **Two project deep-dive cards** (below), one work and one university or personal project.
6. **Daily drill:** 2 random LP questions answered out loud in 2 minutes each, recorded, then checked: did I say "I", give a number, and say what I learned?

**STAR, the Amazon way (about 2 minutes):**
- **S/T (20%):** the context in 2 sentences, and what *you* were responsible for.
- **A (60%):** 3–4 concrete actions, with "**I**", not "we", and why you chose each.
- **R (20%):** a **number** (time saved, % faster, defects down, users, rank) and who benefited.
- **Reflection:** "Looking back, I would have… because…". Recruiters specifically mention this.
- **Ambiguity:** say what was unclear, which assumption you made and why, and how you checked it.

**They dig 3–5 layers deep. Rehearse these for every story:** What exactly was *your* part? · How did you know, and what data did you look at? · What was the hardest moment? · Who disagreed, and how did you convince them? · What would you do differently? · What happened afterwards? · Why didn't you just do X?

**Common ways to fail:** a hypothetical answer ("I would…") instead of a real event · "we" all the way through · no number · a 5-minute monologue · a story that doesn't answer the question asked · inventing details you can't defend under follow-ups.

**In the hiring-manager round**, even without direct LP questions, show the LPs through what you did without naming them: "I went back to the actual failure logs" shows Dive Deep; "nobody owned the duplicated code, so I proposed…" shows Ownership.

### Project deep-dive card

| Part | What to have ready |
|---|---|
| One-line pitch | What it does and for whom |
| Why it existed | The user problem and the cost of not solving it |
| Architecture | Components, data flow, storage; sketchable in 60 seconds |
| Your part | Exactly what you built or decided |
| 3 decisions | For each: the options → what you picked → **why** (the trade-off) |
| Hardest problem | The bug or obstacle, how you found it, how you fixed it |
| Numbers | Before → after, and how you measured them |
| What you'd change | With more time, at 10× scale, or knowing what you know now |
| Testing | How you knew it worked |

Likely questions: "Walk me through the architecture." · "Why that database?" · "What happens at 10× load?" · "What breaks first?" · "What are you proudest of?"

## GenAI: what to be able to talk about

| Topic | What to be able to say |
|---|---|
| **RAG** | Chunk → embed → store in a vector index → embed the query → retrieve top-k → put in the prompt → generate with citations. Why: private or fresh data without retraining, fewer hallucinations. Hard parts: chunking, retrieval quality, evaluation. |
| **Embeddings and vector DBs** | Similar meaning → nearby vectors; approximate nearest-neighbour search. Libraries (FAISS) vs managed vector DBs. |
| **MCP (Model Context Protocol)** | An open standard for connecting LLM apps to tools and data through "servers". Write an integration once and any compatible assistant can use it. |
| **Agents** | An LLM in a loop: plan → call a tool → observe → repeat. Risks: loops, cost, wrong tool calls. |
| **Downsides** | **Hallucinations**, **context-window limits**, cost and latency, data privacy, non-determinism, code that looks right but is subtly wrong. |
| **Benefits** | Efficiency: boilerplate, tests, docs, learning new codebases faster. |
| **How you use AI** | Be specific: which tools, for what, and **how you verify** (read every line, run tests, check the docs, never paste sensitive data). |
| **Kiro and spec-driven development** | Kiro is AWS's agentic IDE. In spec-driven development a prompt first becomes **requirements → design → tasks** documents you review, then the agent implements task by task. Intent is written down, reviewable and testable. Try it for 30 minutes before the interview. |

Have 90-second answers ready: explain RAG to a non-engineer · how do you reduce hallucinations? · what is MCP? · pros and cons of AI coding assistants · when would you *not* use an LLM?

## Coding

**Topic frequency** across 77 intern and new-grad interview sightings (FastPrep, Aug–Nov 2026): arrays and hashing ≫ strings > graphs/BFS/DFS > DP ≈ sorting ≈ stack > greedy ≈ trees ≈ grids > heap ≈ sliding window ≈ design.

**Tier 1: most reported** ("I" = reported in an intern interview)

| Problem | Signal | Pattern |
|---|---|---|
| [56 Merge Intervals](https://leetcode.com/problems/merge-intervals/) | 12×, I | Sort + sweep |
| [994 Rotting Oranges](https://leetcode.com/problems/rotting-oranges/) | 8×, most frequent recently | Multi-source BFS |
| [767 Reorganize String](https://leetcode.com/problems/reorganize-string/) | 7×, I | Heap + greedy |
| [399 Evaluate Division](https://leetcode.com/problems/evaluate-division/) | 6×, I | Weighted graph BFS |
| [146 LRU Cache](https://leetcode.com/problems/lru-cache/) | 6× | HashMap + doubly linked list |
| [200 Number of Islands](https://leetcode.com/problems/number-of-islands/) | 5×, I | Grid DFS |
| [49 Group Anagrams](https://leetcode.com/problems/group-anagrams/) | 5× | Hashing |
| [103 Zigzag Level Order](https://leetcode.com/problems/binary-tree-zigzag-level-order-traversal/) | 4×, I | Tree BFS |
| [2406 Divide Intervals Into Minimum Groups](https://leetcode.com/problems/divide-intervals-into-minimum-number-of-groups/) (free "Meeting Rooms II") | 4×, I | Intervals + min-heap |
| [295 Find Median from Data Stream](https://leetcode.com/problems/find-median-from-data-stream/) | 4×, I | Two heaps |
| [79 Word Search](https://leetcode.com/problems/word-search/) | 2×, I | Grid backtracking |
| [236 LCA of a Binary Tree](https://leetcode.com/problems/lowest-common-ancestor-of-a-binary-tree/) (also iteratively, with a parent map) | 3×, I | Tree DFS |
| [739 Daily Temperatures](https://leetcode.com/problems/daily-temperatures/) | I | Monotonic stack |
| [1475 Final Prices With a Special Discount](https://leetcode.com/problems/final-prices-with-a-special-discount-in-a-shop/) | 2×, I | Monotonic stack |
| [3 Longest Substring Without Repeating Characters](https://leetcode.com/problems/longest-substring-without-repeating-characters/) | 2×, I | Sliding window |
| [347 Top K Frequent Elements](https://leetcode.com/problems/top-k-frequent-elements/) | 2× | Hashing + heap |

**Tier 2:** [1962 Remove Stones to Minimize the Total](https://leetcode.com/problems/remove-stones-to-minimize-the-total/) · [2134 Min Swaps to Group All 1's II](https://leetcode.com/problems/minimum-swaps-to-group-all-1s-together-ii/) · [2938 Separate Black and White Balls](https://leetcode.com/problems/separate-black-and-white-balls/) · [503 Next Greater Element II](https://leetcode.com/problems/next-greater-element-ii/) · [402 Remove K Digits](https://leetcode.com/problems/remove-k-digits/) · [139 Word Break](https://leetcode.com/problems/word-break/) · [210 Course Schedule II](https://leetcode.com/problems/course-schedule-ii/) · [23 Merge k Sorted Lists](https://leetcode.com/problems/merge-k-sorted-lists/) · [1376 Time Needed to Inform All Employees](https://leetcode.com/problems/time-needed-to-inform-all-employees/) · [904 Fruit Into Baskets](https://leetcode.com/problems/fruit-into-baskets/) · [875 Koko Eating Bananas](https://leetcode.com/problems/koko-eating-bananas/) · [18 4Sum](https://leetcode.com/problems/4sum/) · [153 Find Minimum in Rotated Sorted Array](https://leetcode.com/problems/find-minimum-in-rotated-sorted-array/) · [695 Max Area of Island](https://leetcode.com/problems/max-area-of-island/)

**Stretch (hard):** [76 Minimum Window Substring](https://leetcode.com/problems/minimum-window-substring/) · [472 Concatenated Words](https://leetcode.com/problems/concatenated-words/) · [42 Trapping Rain Water](https://leetcode.com/problems/trapping-rain-water/) · [239 Sliding Window Maximum](https://leetcode.com/problems/sliding-window-maximum/) · [1293 Shortest Path With Obstacle Elimination](https://leetcode.com/problems/shortest-path-in-a-grid-with-obstacles-elimination/) · [827 Making a Large Island](https://leetcode.com/problems/making-a-large-island/)

Plus the **Blind 75** for breadth, and easy warm-ups on interview morning ([1 Two Sum](https://leetcode.com/problems/two-sum/), [20 Valid Parentheses](https://leetcode.com/problems/valid-parentheses/), [242 Valid Anagram](https://leetcode.com/problems/valid-anagram/)).

**How to code in the interview:**
1. **Clarify** inputs, sizes, edge cases and the output format.
2. **Brute force first, out loud,** with its Big-O. Then the better approach, agreed with the interviewer **before** coding.
3. **Readable code:** good names, small methods, no clever tricks. Talk through it line by line as you write.
4. **Test it yourself:** one normal case and one edge case, line by line, without being asked.
5. **Final Big-O**, then be ready for the follow-up: "top 2?", "top k?", "a stream?", "doesn't fit in memory?".

**Backup topics (light):** one object-oriented design template (parking lot or vending machine: entities, classes, 3–4 key methods, one design choice), and Java fundamentals (how a `HashMap` works, `ArrayList` vs `LinkedList`, `==` vs `.equals`, the OOP pillars, interface vs abstract class, garbage collection, checked vs unchecked exceptions).

**Mocks:** in the last week, do full mocks in the real format (LP + coding in 60 minutes), with the final two **back to back with only a 30-minute break**, as on the day, using fresh questions. After interview 1 on the day, write down which stories you used so you don't repeat them in interview 2.

## Opening and closing

- **"Tell me about yourself" (60 s):** what you do now → your most relevant experience → one project that fits the role → why this internship.
- **"Why Amazon?" (60 s):** tie it to something real (a product, a scale problem, a customer you've built for), not the brand.
- **Questions to ask:** What does a successful intern project look like on your team? · How does your team use GenAI tools day to day? · How close are engineers to customer feedback? · What do you wish you'd known in your first month?

## Materials I used

- Amazon: [Leadership Principles](https://www.amazon.jobs/content/en/our-workplace/leadership-principles) · [Software development topics](https://amazon.jobs/software-development-topics) · [Recruiter tips for SDE interviews](https://aboutamazon.com/news/workplace/amazon-job-interview-software-development-engineer-recruiter-tips) · the Candidate Preparation Call and STAR video from the confirmation email
- [FastPrep: Amazon problems](https://www.fastprep.io/problems?company=Amazon) (filtered to intern and new-grad interview sightings) and its behavioural question list
- [NeetCode Blind 75](https://neetcode.io/practice) · [LeetCode](https://leetcode.com/)
- Candidate write-ups: [Glassdoor: Amazon Dublin](https://www.glassdoor.ie/Interview/Amazon-Dublin-Interview-Questions-EI_IE6036.0,6_IL.7,13_IM1052.htm) · [Glassdoor: SDE Intern](https://www.glassdoor.com/Interview/Amazon-SDE-intern-Interview-Questions-EI_IE6036.0,6_KO7,17.htm) · [LeetCode Discuss: Amazon SDE internship](https://leetcode.com/discuss/post/8379852/amazon-sde-internship-interview-experien-xu0m/) · [takeuforward: Amazon SDE intern 2026](https://takeuforward.org/community/interview-experiences/amazon-sde-intern-interview-experience-2026) · [Jointaro: London SDE intern](https://www.jointaro.com/interviews/companies/amazon/experiences/sde-intern-london-england-august-1-2025-accepted-offer-positive-0b6a5120/) · [Medium: Amazon Dublin](https://medium.com/@tanujchaniyari/from-tier-3-college-to-amazon-dublin-8489fce8adbb)
