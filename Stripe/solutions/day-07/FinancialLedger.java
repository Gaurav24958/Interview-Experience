import java.util.*;

public class FinancialLedger {

    public String processLedger(String[] commands) {
        // account -> starting balance (also tells us which accounts exist)
        HashMap<String, Long> startingBalance = new HashMap<>();
        // account -> every accepted fund, each stored as {settleDay, amount}
        HashMap<String, List<long[]>> funds = new HashMap<>();
        // ACH totals already accepted: "account|effectiveDay" and "account|weekNumber"
        HashMap<String, Long> achPerDay = new HashMap<>();
        HashMap<String, Long> achPerWeek = new HashMap<>();
        // one entry per BALANCE command
        List<String> results = new ArrayList<>();

        for (int i = 0; i < commands.length; i++) {
            String[] operations = commands[i].trim().split("\\s+");
            String operation = operations[0];

            if (operation.equals("INIT")) {
                String accountId = operations[1];
                if (!startingBalance.containsKey(accountId)) {       // only the first INIT counts
                    startingBalance.put(accountId, Long.parseLong(operations[2]));
                    funds.put(accountId, new ArrayList<>());
                }

            } else if (operation.equals("FUND")) {
                int day = parseDay(operations[1]);
                int hour = parseHour(operations[1]);
                String accountId = operations[2];
                String type = operations[3];
                long amount = Long.parseLong(operations[4]);

                if (!startingBalance.containsKey(accountId)) {
                    continue;                                        // unknown account: ignore
                }

                int settleDay;
                if (type.equals("STABLECOIN")) {
                    settleDay = day;                                 // no cutoff, weekends included
                } else if (type.equals("WIRE")) {
                    settleDay = effectiveSubmissionDay(day, hour, 17);   // settles on the effective day
                } else {                                             // ACH
                    int effective = effectiveSubmissionDay(day, hour, 20);
                    int week = (effective - 1) / 7 + 1;              // days 1-7 -> week 1, 8-14 -> week 2

                    String dayKey = accountId + "|" + effective;
                    String weekKey = accountId + "|" + week;
                    long dayTotal = 0;
                    if (achPerDay.containsKey(dayKey)) {
                        dayTotal = achPerDay.get(dayKey);
                    }
                    long weekTotal = 0;
                    if (achPerWeek.containsKey(weekKey)) {
                        weekTotal = achPerWeek.get(weekKey);
                    }

                    // Would this request push either limit OVER? Then reject the whole request.
                    if (dayTotal + amount > 5_000_000 || weekTotal + amount > 10_000_000) {
                        continue;                                    // rejected: no fund, no limit used
                    }
                    achPerDay.put(dayKey, dayTotal + amount);
                    achPerWeek.put(weekKey, weekTotal + amount);

                    settleDay = nextBusinessDay(effective);          // one business day after effective
                }

                funds.get(accountId).add(new long[]{settleDay, amount});

            } else if (operation.equals("BALANCE")) {
                int queryDay = parseDay(operations[1]);              // the hour doesn't matter here
                String accountId = operations[2];

                if (!startingBalance.containsKey(accountId)) {
                    results.add("FAILURE");
                } else {
                    long total = startingBalance.get(accountId);
                    for (long[] fund : funds.get(accountId)) {
                        long settleDay = fund[0];
                        long amount = fund[1];
                        if (settleDay <= queryDay) {                 // only money that has arrived
                            total = total + amount;
                        }
                    }
                    results.add(String.valueOf(total));
                }
            }
        }
        return String.join(",", results);                          // "" when there was no BALANCE
    }

    // "8,16" -> 8      "8" -> 8
    private static int parseDay(String time) {
        String[] parts = time.split(",");
        return Integer.parseInt(parts[0]);
    }

    // "8,16" -> 16     "8" -> 0 (a day-only timestamp means hour 0)
    private static int parseHour(String time) {
        String[] parts = time.split(",");
        if (parts.length == 2) {
            return Integer.parseInt(parts[1]);
        }
        return 0;
    }

    // The spec's three rules, checked in this order.
    private static int effectiveSubmissionDay(int day, int hour, int cutoff) {
        if (isWeekend(day)) {
            return nextBusinessDay(day);     // Saturday or Sunday -> the following Monday
        }
        if (hour >= cutoff) {
            return nextBusinessDay(day);     // at or after the cutoff -> next business day
        }
        return day;                          // before the cutoff -> same day
    }

    // The first day after `day` that isn't Saturday or Sunday.
    private static int nextBusinessDay(int day) {
        int next = day + 1;
        while (isWeekend(next)) {
            next++;
        }
        return next;
    }

    // Day 1 is Monday, so day % 7 == 6 is Saturday and day % 7 == 0 is Sunday.
    private static boolean isWeekend(int day) {
        return day % 7 == 6 || day % 7 == 0;
    }

    // ===== Tests (not part of the solution) =====
    static int passed = 0, failed = 0;
    static void check(String name, String got, String want) {
        if (got.equals(want)) { passed++; System.out.println("[PASS] " + name); }
        else { failed++; System.out.println("[FAIL] " + name + "  got '" + got + "', want '" + want + "'"); }
    }

    public static void main(String[] args) {
        FinancialLedger l = new FinancialLedger();
        check("ex1", l.processLedger(new String[]{"INIT acct_1 10000","FUND 1 acct_1 WIRE 5000","FUND 1 acct_1 ACH 3000","BALANCE 1 acct_1","BALANCE 2 acct_1"}), "15000,18000");
        check("ex2", l.processLedger(new String[]{"INIT acct_1 0","FUND 5 acct_1 WIRE 5000","BALANCE 5 acct_1","FUND 6 acct_1 STABLECOIN 1000","BALANCE 6 acct_1","FUND 6 acct_1 ACH 2000","BALANCE 8 acct_1","BALANCE 9 acct_1"}), "5000,6000,6000,8000");
        check("ex3", l.processLedger(new String[]{"INIT acct_1 0","FUND 1,16 acct_1 WIRE 5000","FUND 1,17 acct_1 WIRE 3000","BALANCE 1,18 acct_1","BALANCE 2,0 acct_1"}), "5000,8000");
        check("ex4", l.processLedger(new String[]{"INIT acct_1 0","FUND 1,10 acct_1 ACH 5000000","FUND 1,11 acct_1 ACH 1000","FUND 2,11 acct_1 ACH 4000000","BALANCE 2,12 acct_1","BALANCE 3,0 acct_1","FUND 3,10 acct_1 ACH 2000000","BALANCE 4,0 acct_1"}), "5000000,9000000,9000000");
        check("no BALANCE -> empty", l.processLedger(new String[]{"INIT a 5"}), "");
        check("unknown account: FUND ignored, BALANCE FAILURE", l.processLedger(new String[]{"INIT a 5","FUND 1 b WIRE 9","BALANCE 1 b","BALANCE 1 a"}), "FAILURE,5");
        check("second INIT ignored", l.processLedger(new String[]{"INIT a 5","INIT a 100","BALANCE 1 a"}), "5");
        check("Fri 20:00 wire -> Mon(8); ACH at 20:00 -> Tue(9)", l.processLedger(new String[]{"INIT a 0","FUND 5,20 a WIRE 100","FUND 5,20 a ACH 10","BALANCE 7 a","BALANCE 8 a","BALANCE 9 a"}), "0,100,110");
        check("ACH 19:00 Fri before cutoff -> settles Mon(8)", l.processLedger(new String[]{"INIT a 0","FUND 5,19 a ACH 10","BALANCE 7 a","BALANCE 8 a"}), "0,10");
        check("Sunday ACH counts in week 2 (effective day 8)", l.processLedger(new String[]{"INIT a 0","FUND 1 a ACH 5000000","FUND 2 a ACH 5000000","FUND 7 a ACH 5000000","BALANCE 20 a"}), "15000000");
        check("week limit exactly 10,000,000 allowed; one more rejected", l.processLedger(new String[]{"INIT a 0","FUND 1 a ACH 5000000","FUND 2 a ACH 5000000","FUND 3 a ACH 1","BALANCE 20 a"}), "10000000");
        check("limits are per account", l.processLedger(new String[]{"INIT a 0","INIT b 0","FUND 1 a ACH 5000000","FUND 1 b ACH 5000000","BALANCE 5 a","BALANCE 5 b"}), "5000000,5000000");
        check("wire is unlimited", l.processLedger(new String[]{"INIT a 0","FUND 1 a WIRE 99000000","BALANCE 1 a"}), "99000000");
        check("a later fund never changes an earlier BALANCE", l.processLedger(new String[]{"INIT a 0","BALANCE 3 a","FUND 1 a WIRE 7","BALANCE 3 a"}), "0,7");
        System.out.println(passed + " passed, " + failed + " failed");
    }
}
