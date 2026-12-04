import java.util.*;

/*
 * Running examples used in the comments below:
 *
 *   Part 1:  "540,600,allowed", "570,585,freeze"              -> [[540,570],[585,600]]
 *   Part 2:  "1020,0,10,5"   (utc_now, lead, min length, k)
 *            "540,600,allowed,-480", "550,565,freeze,-480"     -> [[1020,1030],[1045,1080]]
 *
 * A week has only 10080 minutes, so we simply mark every minute.
 */
public class DeploymentWindowScheduler {

    private static final int WEEK = 10080;

    public int[][] scheduleDeploymentWindows(String part, String[] inputCsv) {

        // allowed[m] = some allowed window covers minute m;  frozen[m] = some freeze window covers it
        boolean[] allowed = new boolean[WEEK];
        boolean[] frozen = new boolean[WEEK];

        long earliestStart = 0;          // Part 2: utc_now + lead_time
        long minLength = 1;              // Part 2: min_continuous_minutes (any window counts in Part 1)
        int k = Integer.MAX_VALUE;       // Part 2: return at most k windows

        int firstWindowRow = 0;
        if (part.equals("part2")) {
            // Input:  "1020,0,10,5"   Output: earliest 1020, min length 10, k 5
            String[] settings = inputCsv[0].split(",");
            earliestStart = Long.parseLong(settings[0]) + Long.parseLong(settings[1]);
            minLength = Long.parseLong(settings[2]);
            k = Integer.parseInt(settings[3]);
            firstWindowRow = 1;
        }

        // Step 1: mark every minute of every window (converted to UTC in Part 2)
        // Input:  "540,600,allowed,-480"   (local = UTC + offset, so UTC = local - offset)
        // Output: allowed[1020..1079] = true
        // Why:    "% WEEK" wraps a minute that falls off either end of the week back inside it,
        //         which is exactly the "split it at the weekly boundary" rule
        for (int r = firstWindowRow; r < inputCsv.length; r++) {
            String[] row = inputCsv[r].split(",");
            int start = Integer.parseInt(row[0]);
            int end = Integer.parseInt(row[1]);
            String type = row[2];
            int offset = 0;
            if (part.equals("part2")) {
                offset = Integer.parseInt(row[3]);
            }

            for (int local = start; local < end; local++) {          // half-open: end not included
                int utc = ((local - offset) % WEEK + WEEK) % WEEK;
                if (type.equals("allowed")) {
                    allowed[utc] = true;
                } else {
                    frozen[utc] = true;
                }
            }
        }

        // Step 2: walk the week and cut it into runs of deployable minutes
        // Input:  deployable minutes 1020..1029 and 1045..1079
        // Output: runs [1020,1030) and [1045,1080)
        List<int[]> result = new ArrayList<>();
        int runStart = -1;                                   // -1 = not inside a run
        for (int m = 0; m <= WEEK; m++) {
            boolean deployable = m < WEEK && allowed[m] && !frozen[m];
            if (deployable && runStart == -1) {
                runStart = m;                                // a run begins
            } else if (!deployable && runStart != -1) {
                // a run [runStart, m) ends: clip it to the earliest start, keep it if long enough
                long from = Math.max(runStart, earliestStart);
                if (m - from >= minLength && result.size() < k) {
                    result.add(new int[]{(int) from, m});
                }
                runStart = -1;
            }
        }

        return result.toArray(new int[0][]);
    }

    // ===== Tests (not part of the solution) =====
    static int passed = 0, failed = 0;

    static void check(String name, int[][] got, int[][] want) {
        if (Arrays.deepEquals(got, want)) {
            passed++;
            System.out.println("[PASS] " + name);
        } else {
            failed++;
            System.out.println("[FAIL] " + name + "\n   got:  " + Arrays.deepToString(got) + "\n   want: " + Arrays.deepToString(want));
        }
    }

    public static void main(String[] args) {
        DeploymentWindowScheduler d = new DeploymentWindowScheduler();
        check("official 1 (part 1)", d.scheduleDeploymentWindows("part1", new String[]{"540,600,allowed", "570,585,freeze"}),
                new int[][]{{540, 570}, {585, 600}});
        check("official 2 (part 2)", d.scheduleDeploymentWindows("part2", new String[]{"1020,0,10,5", "540,600,allowed,-480",
                "550,565,freeze,-480"}), new int[][]{{1020, 1030}, {1045, 1080}});

        // Extra edge cases
        check("p1: touching allowed windows merge", d.scheduleDeploymentWindows("part1", new String[]{"0,10,allowed", "10,20,allowed"}),
                new int[][]{{0, 20}});
        check("p1: overlapping allowed windows merge", d.scheduleDeploymentWindows("part1", new String[]{"0,15,allowed", "5,20,allowed"}),
                new int[][]{{0, 20}});
        check("p1: freeze covers everything", d.scheduleDeploymentWindows("part1", new String[]{"0,10,allowed", "0,20,freeze"}),
                new int[][]{});
        check("p1: freeze only, no allowed", d.scheduleDeploymentWindows("part1", new String[]{"0,20,freeze"}), new int[][]{});
        check("p1: window up to the end of the week", d.scheduleDeploymentWindows("part1", new String[]{"10000,10080,allowed"}),
                new int[][]{{10000, 10080}});
        check("p2: crossing the week boundary is split", d.scheduleDeploymentWindows("part2", new String[]{"0,0,1,10",
                "30,90,allowed,60"}), new int[][]{{0, 30}, {10050, 10080}});
        check("p2: clipped to utc_now + lead", d.scheduleDeploymentWindows("part2", new String[]{"100,20,1,10", "100,200,allowed,0"}),
                new int[][]{{120, 200}});
        check("p2: too short after clipping is dropped", d.scheduleDeploymentWindows("part2", new String[]{"100,90,20,10",
                "100,200,allowed,0"}), new int[][]{});
        check("p2: only the first k", d.scheduleDeploymentWindows("part2", new String[]{"0,0,1,2", "0,10,allowed,0",
                "20,30,allowed,0", "40,50,allowed,0"}), new int[][]{{0, 10}, {20, 30}});
        check("p2: freeze in another time zone", d.scheduleDeploymentWindows("part2", new String[]{"0,0,1,5", "0,100,allowed,0",
                "110,120,freeze,60"}), new int[][]{{0, 50}, {60, 100}});
        System.out.println(passed + " passed, " + failed + " failed");
    }
}
