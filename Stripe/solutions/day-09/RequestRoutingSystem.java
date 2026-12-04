import java.util.*;

/*
 * Running example used in every comment below (official example 3):
 *
 *   commands = "REGISTER node-A 0 0 1", "REGISTER node-B 0 0 1", "REGISTER node-C 10 10 100",
 *              "SET_HEALTHY node-C false", "ROUTE 0 0", "ROUTE 0 0", "ROUTE 0 0"
 *   output = ["OK", "OK", "OK", "OK",
 *             "node-A 0 node-A,node-B", "node-B 0 node-A,node-B", "None node-A,node-B"]
 */
public class RequestRoutingSystem {

    public static String[] routeRequests(String[] commands) {
        // name -> String[] {lat, lon, capacity, healthy, load}
        //   e.g. "node-A" -> [0, 0, 1, true, 0]
        // Why: REGISTER, SET_HEALTHY and ROUTE all look datacenters up by name;
        //      health ([3]) and load ([4]) change, so they're stored in the array and updated in place.
        HashMap<String, String[]> centers = new HashMap<>();
        List<String> output = new ArrayList<>();

        // ---------- Step 1: one entry = one command ----------
        // Input : "REGISTER node-A 0 0 1"
        // Output: [REGISTER] [node-A] [0] [0] [1]
        // Why: fields are separated by one or more spaces, and spaces at the ends don't count.
        for (String rawLine : commands) {
            String line = rawLine.trim();
            if (line.isEmpty()) {
                continue;                                   // blank command: no output at all
            }
            String[] f = line.split("\\s+");

            // ---------- Step 2: send the command to its own small method ----------
            // Why: each command has its own rules, so one method each keeps them easy to test.
            //      The name must match EXACTLY: "register" or "PING" -> ERROR.
            String command = f[0];
            if (command.equals("REGISTER")) {
                output.add(register(f, centers));
            } else if (command.equals("SET_HEALTHY")) {
                output.add(setHealthy(f, centers));
            } else if (command.equals("DISTANCE")) {
                output.add(distance(f));
            } else if (command.equals("ROUTE")) {
                output.add(route(f, centers));
            } else {
                output.add("ERROR");
            }
        }
        return output.toArray(new String[0]);
    }

    // REGISTER name lat lon capacity
    //   [REGISTER] [node-A] [0] [0] [1]  -> "OK"
    //   [REGISTER] [x] [91] [0] [5]      -> "ERROR" (latitude out of range)
    // Why: check EVERYTHING first, and only then add it, so an ERROR changes nothing.
    private static String register(String[] f, HashMap<String, String[]> centers) {
        if (f.length != 5) {
            return "ERROR";                                 // too many or too few fields
        }
        String name = f[1];
        if (centers.containsKey(name)) {
            return "ERROR";                                 // name already taken
        }
        if (!isLatitude(f[2]) || !isLongitude(f[3]) || !isCapacity(f[4])) {
            return "ERROR";
        }
        centers.put(name, new String[]{f[2], f[3], f[4], "true", "0"});   // new: healthy, load 0
        return "OK";
    }

    // SET_HEALTHY name true|false   (case-insensitive value)
    //   [SET_HEALTHY] [node-C] [false] -> "OK"  (node-C is now skipped by ROUTE)
    private static String setHealthy(String[] f, HashMap<String, String[]> centers) {
        if (f.length != 3 || !centers.containsKey(f[1])) {
            return "ERROR";
        }
        String value = f[2].toLowerCase();                  // TRUE, True, true -> true
        if (value.equals("true")) {
            centers.get(f[1])[3] = "true";
        } else if (value.equals("false")) {
            centers.get(f[1])[3] = "false";
        } else {
            return "ERROR";
        }
        return "OK";
    }

    // DISTANCE lat1 lon1 lat2 lon2
    //   [DISTANCE] [38] [-122] [41] [-74] -> "4080"
    private static String distance(String[] f) {
        if (f.length != 5 || !isLatitude(f[1]) || !isLongitude(f[2]) || !isLatitude(f[3]) || !isLongitude(f[4])) {
            return "ERROR";
        }
        double km = haversine(Double.parseDouble(f[1]), Double.parseDouble(f[2]),
                              Double.parseDouble(f[3]), Double.parseDouble(f[4]));
        return String.valueOf(Math.round(km));              // round only for display
    }

    // ROUTE lat lon
    //   1st ROUTE 0 0 -> healthy sorted: node-A (0 km), node-B (0 km; tie -> by name)
    //                 -> node-A has space (load 0 < 1) -> load 1 -> "node-A 0 node-A,node-B"
    //   2nd ROUTE 0 0 -> node-A full, node-B has space   -> "node-B 0 node-A,node-B"
    //   3rd ROUTE 0 0 -> both full                       -> "None node-A,node-B"
    private static String route(String[] f, HashMap<String, String[]> centers) {
        if (f.length != 3 || !isLatitude(f[1]) || !isLongitude(f[2])) {
            return "ERROR";
        }
        double lat = Double.parseDouble(f[1]);
        double lon = Double.parseDouble(f[2]);

        // Sort the healthy datacenters by EXACT distance, then by name for an exact tie.
        // Why insert one at a time: it's a plain loop, and a small list (the input is
        // at most 20,000 characters) makes it fast enough.
        List<String> sorted = new ArrayList<>();            // datacenter names, nearest first
        List<Double> distances = new ArrayList<>();         // distances.get(k) belongs to sorted.get(k)
        for (String name : centers.keySet()) {
            String[] dc = centers.get(name);
            if (dc[3].equals("false")) {
                continue;                                   // unhealthy: not a candidate at all
            }
            double d = haversine(lat, lon, Double.parseDouble(dc[0]), Double.parseDouble(dc[1]));
            int pos = 0;
            while (pos < sorted.size() && comesBefore(sorted.get(pos), distances.get(pos), name, d)) {
                pos++;                                      // walk past everything that should come first
            }
            sorted.add(pos, name);
            distances.add(pos, d);
        }

        if (sorted.isEmpty()) {
            return "None";                                  // no healthy candidates: exactly "None"
        }

        // "node-A,node-B": every healthy name, in sorted order
        StringBuilder candidates = new StringBuilder();
        for (int k = 0; k < sorted.size(); k++) {
            if (k > 0) {
                candidates.append(",");
            }
            candidates.append(sorted.get(k));
        }

        // The first candidate that still has space takes the request.
        for (int k = 0; k < sorted.size(); k++) {
            String name = sorted.get(k);
            String[] dc = centers.get(name);
            long load = Long.parseLong(dc[4]);
            if (load < Long.parseLong(dc[2])) {
                dc[4] = String.valueOf(load + 1);           // this datacenter takes the request
                return name + " " + Math.round(distances.get(k)) + " " + candidates;
            }
        }
        return "None " + candidates;                        // healthy ones exist, but all are full
    }

    // Should (a, da) come before (b, db)?  Smaller distance first; an exact tie -> smaller name.
    // String.compareTo compares character codes, so "Z" comes before "a", as the question says.
    private static boolean comesBefore(String a, double da, String b, double db) {
        if (da != db) {
            return da < db;
        }
        return a.compareTo(b) < 0;
    }

    // Great-circle distance in km (Haversine formula, Earth radius 6371 km).
    //   haversine(38, -122, 41, -74) -> 4079.6...  (shown as 4080)
    private static double haversine(double lat1, double lon1, double lat2, double lon2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                 + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                 * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return 6371 * c;
    }

    // ---------- Input checks ----------

    // A plain decimal: optional '-', digits, then optionally '.' and more digits.
    //   "38" "-74.0" "007" -> true        "abc" "+5" ".5" "5." "1e2" "NaN" "-" -> false
    // Why a character loop: Double.parseDouble would accept "+5", "1e2" and "NaN".
    private static boolean isPlainNumber(String s) {
        int i = 0;
        if (s.charAt(0) == '-') {
            i = 1;
        }
        int digitsStart = i;
        while (i < s.length() && Character.isDigit(s.charAt(i))) {
            i++;
        }
        if (i == digitsStart) {
            return false;                                   // no digits before the dot
        }
        if (i == s.length()) {
            return true;                                    // whole number, e.g. 38
        }
        if (s.charAt(i) != '.') {
            return false;                                   // e.g. 1e2
        }
        i++;
        int fractionStart = i;
        while (i < s.length() && Character.isDigit(s.charAt(i))) {
            i++;
        }
        return i > fractionStart && i == s.length();        // digits after the dot, then the end
    }

    private static boolean isLatitude(String s) {
        if (!isPlainNumber(s)) {
            return false;
        }
        double v = Double.parseDouble(s);
        return v >= -90 && v <= 90;
    }

    private static boolean isLongitude(String s) {
        if (!isPlainNumber(s)) {
            return false;
        }
        double v = Double.parseDouble(s);
        return v >= -180 && v <= 180;
    }

    // Digits only, from 1 to 1,000,000,000.   "100" -> true   "1.0" "+5" "0" "1000000001" -> false
    private static boolean isCapacity(String s) {
        for (int i = 0; i < s.length(); i++) {
            if (!Character.isDigit(s.charAt(i))) {
                return false;
            }
        }
        long v = Long.parseLong(s);                         // safe: a field has at most 15 characters
        return v >= 1 && v <= 1_000_000_000L;
    }

    // ===== Tests (not part of the solution) =====
    static int passed = 0, failed = 0;
    static void check(String name, String[] got, String[] want) {
        if (Arrays.equals(got, want)) { passed++; System.out.println("[PASS] " + name); }
        else { failed++; System.out.println("[FAIL] " + name + "\n   got:  " + Arrays.toString(got) + "\n   want: " + Arrays.toString(want)); }
    }

    // test helper: one command per line
    static String[] routeLines(String text) { return routeRequests(text.split("\n", -1)); }

    public static void main(String[] args) {
        check("official 1", routeLines("REGISTER us-west 38 -122 100\nREGISTER us-east 41 -74 150\nREGISTER us-west 50 -100 50\nREGISTER invalid-node 91 0 100\nREGISTER invalid-cap 0 0 0\nSET_HEALTHY us-east false\nSET_HEALTHY fake-node true"),
                new String[]{"OK","OK","ERROR","ERROR","ERROR","OK","ERROR"});
        check("official 2", routeLines("DISTANCE 38 -122 41 -74\nDISTANCE 0 0 0 0\nDISTANCE 91 0 0 0"), new String[]{"4080","0","ERROR"});
        check("official 3", routeLines("REGISTER node-A 0 0 1\nREGISTER node-B 0 0 1\nREGISTER node-C 10 10 100\nSET_HEALTHY node-C false\nROUTE 0 0\nROUTE 0 0\nROUTE 0 0"),
                new String[]{"OK","OK","OK","OK","node-A 0 node-A,node-B","node-B 0 node-A,node-B","None node-A,node-B"});
        check("official 4", routeLines("register a 0 0 1\nREGISTER a abc 0 1\nREGISTER a 0 0 1.5\nREGISTER a 0 0\n\nREGISTER a 1.5 -2 1\nROUTE 91 0\nDISTANCE 0 0 0\nPING\nROUTE 1.5 -2"),
                new String[]{"ERROR","ERROR","ERROR","ERROR","OK","ERROR","ERROR","ERROR","a 0 a"});
        check("official 5", routeLines("REGISTER us-west 38 -122 100\nREGISTER us-east 41 -74 150\nREGISTER eu-west 52 0 200\nSET_HEALTHY us-east false\nREGISTER us-west 50 -100 50\nREGISTER invalid 91 0 100\nREGISTER invalid2 0 0 0"),
                new String[]{"OK","OK","OK","OK","ERROR","ERROR","ERROR"});
        // extra
        check("no healthy -> exactly None", routeLines("ROUTE 0 0\nREGISTER a 0 0 1\nSET_HEALTHY a FALSE\nROUTE 0 0"), new String[]{"None","OK","OK","None"});
        check("nearest wins over name", routeLines("REGISTER a 10 10 5\nREGISTER z 0 1 5\nROUTE 0 0"), new String[]{"OK","OK","z 111 z,a"});
        check("official act tie: Z before a (character codes)", routeLines("REGISTER a 0 0 5\nREGISTER Z 0 0 5\nROUTE 0 0"), new String[]{"OK","OK","Z 0 Z,a"});
        check("SET_HEALTHY accepts TrUe, rejects yes", routeLines("REGISTER a 0 0 1\nSET_HEALTHY a TrUe\nSET_HEALTHY a yes"), new String[]{"OK","OK","ERROR"});
        check("number formats", routeLines("DISTANCE 007 -0.0 7 0\nDISTANCE +5 0 0 0\nDISTANCE .5 0 0 0\nDISTANCE 5. 0 0 0\nDISTANCE 1e2 0 0 0\nDISTANCE NaN 0 0 0\nDISTANCE - 0 0 0"),
                new String[]{"0","ERROR","ERROR","ERROR","ERROR","ERROR","ERROR"});
        check("range edges", routeLines("DISTANCE 90 180 -90 -180\nDISTANCE 90.0001 0 0 0\nDISTANCE 0 -180.5 0 0"), new String[]{"20015","ERROR","ERROR"});
        check("capacity edges", routeLines("REGISTER a 0 0 1000000000\nREGISTER b 0 0 1000000001\nREGISTER c 0 0 +5\nREGISTER d 0 0 1.0"), new String[]{"OK","ERROR","ERROR","ERROR"});
        check("official tra field and spaces", routeLines("   REGISTER   a   0   0   1   \nREGISTER b 0 0 1 x\n   \n"), new String[]{"OK","ERROR"});
        check("failed REGISTER doesn't take the name", routeLines("REGISTER a 99 0 1\nREGISTER a 0 0 1"), new String[]{"ERROR","OK"});
        check("full nearest -> next one, unhealthy skipped", routeLines("REGISTER n 0 0 1\nREGISTER m 0 2 1\nREGISTER k 0 1 9\nSET_HEALTHY k false\nROUTE 0 0\nROUTE 0 0\nSET_HEALTHY k true\nROUTE 0 0"),
                new String[]{"OK","OK","OK","OK","n 0 n,m","m 222 n,m","OK","k 111 n,k,m"});
        System.out.println(passed + " passed, " + failed + " failed");
    }
}
