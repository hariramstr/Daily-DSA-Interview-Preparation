import java.util.*;

/*
Problem Title: Minimum Cost to Schedule Study Topics with Memory Decay

Problem Description:
You are preparing a study plan for an exam over n days. On day i, you must study exactly one topic from a catalog of m topics.
Studying topic j on day i has a base effort cost baseCost[i][j]. However, if you studied the same topic recently, your notes
are still fresh and the effective cost becomes smaller. Specifically, if the previous day on which you studied topic j was day p,
then the actual cost on day i is max(0, baseCost[i][j] - decay[i - p]), where decay[d] is a given nondecreasing array for
1 <= d <= n. If topic j has never been studied before, no discount applies.

You are also given a required array need of length m, where need[j] is the minimum number of times topic j must appear in the
full n-day plan. Your task is to compute the minimum possible total cost to build a valid schedule of exactly n days that
satisfies all topic frequency requirements. If no valid schedule exists, return -1.

Constraints:
- 1 <= n <= 60
- 1 <= m <= 8
- 0 <= need[j] <= n
- sum(need) <= n
- 0 <= baseCost[i][j] <= 10^6
- 0 <= decay[d] <= 10^6
- decay is nondecreasing

Important note about the examples:
Example 1's explanation itself corrects the initially stated output. The true minimum is 10, not 11.
This implementation follows the actual problem rules and therefore returns 10 for Example 1.
*/

public class Solution {

    /**
     * A very large value used as "infinity" for minimization DP.
     */
    private static final long INF = Long.MAX_VALUE / 4;

    /**
     * Computes the minimum total cost to build a valid n-day schedule.
     *
     * Core idea:
     * We process days from left to right. The challenge is that the cost of choosing a topic today
     * depends on the previous day when the same topic was chosen.
     *
     * Since m <= 8 is very small, we can afford a state that remembers, for each topic, how many days
     * ago it was last used. We call this the "age" of the topic:
     * - age = 0 means the topic was used yesterday
     * - age = 1 means it was used 2 days ago
     * - ...
     * - age = n means it has never been used so far, or its last use is farther back than we need to distinguish
     *
     * In addition, we must satisfy lower bounds need[j]. To keep the state compact, we do not store exact counts
     * beyond what is necessary. For each topic j, we store:
     *   cappedCount[j] = min(actualCount[j], need[j])
     * This is enough because once a topic has already been used need[j] times, extra uses do not change whether
     * the final lower-bound requirement is satisfied.
     *
     * Therefore the DP state is:
     *   (day processed so far, ages of all topics, capped counts of all topics)
     *
     * Transition:
     * On the next day, try every topic t:
     * - compute today's cost using the age of topic t
     * - update all ages:
     *     * chosen topic t gets age 0
     *     * every other topic age increases by 1, capped at n
     * - update cappedCount[t]
     *
     * We also prune impossible states:
     * If after processing some days, the remaining days are not enough to fulfill the remaining required counts,
     * that state is discarded.
     *
     * This is an exact dynamic programming / shortest-path-over-states solution.
     *
     * @param n number of days
     * @param m number of topics
     * @param baseCost baseCost[i][j] = base effort cost of studying topic j on day i (0-indexed day)
     * @param decay decay[d - 1] corresponds to discount for gap d, where d is in [1, n]
     * @param need minimum required number of appearances for each topic
     * @return minimum total cost if a valid schedule exists; otherwise -1
     * Time complexity note:
     * In the worst case this state space can be large because it depends on combinations of ages and capped counts.
     * However, with m <= 8 and n <= 60, plus strong pruning by remaining required counts, this exact DP is practical
     * for interview-style and moderate test scenarios.
     * Space complexity note:
     * Proportional to the number of reachable DP states for one layer of days.
     */
    public long minimumCost(int n, int m, int[][] baseCost, int[] decay, int[] need) {
        if (n <= 0 || m <= 0) {
            return -1;
        }

        long requiredSum = 0;
        for (int x : need) {
            requiredSum += x;
        }
        if (requiredSum > n) {
            return -1;
        }

        int[] countBase = new int[m];
        int countStateSize = 1;
        for (int j = 0; j < m; j++) {
            countBase[j] = need[j] + 1;
            countStateSize *= countBase[j];
        }

        Map<State, Long> current = new HashMap<>();

        int[] initialAges = new int[m];
        Arrays.fill(initialAges, n); // "never used yet"
        int initialCountCode = 0;    // all capped counts are 0
        current.put(new State(initialAges, initialCountCode), 0L);

        for (int day = 0; day < n; day++) {
            Map<State, Long> next = new HashMap<>();

            for (Map.Entry<State, Long> entry : current.entrySet()) {
                State state = entry.getKey();
                long costSoFar = entry.getValue();

                int[] cappedCounts = decodeCounts(state.countCode, need, countBase);

                // Strong feasibility pruning:
                // If even by using every remaining day optimally we cannot satisfy the remaining required counts,
                // then this state can never lead to a valid final answer.
                int remainingDaysIncludingToday = n - day;
                int remainingNeed = 0;
                for (int j = 0; j < m; j++) {
                    remainingNeed += (need[j] - cappedCounts[j]);
                }
                if (remainingNeed > remainingDaysIncludingToday) {
                    continue;
                }

                // Try choosing every possible topic for this day.
                for (int topic = 0; topic < m; topic++) {
                    long todayCost = computeStudyCost(day, topic, state.ages, baseCost, decay, n);

                    int[] nextAges = new int[m];

                    // Step 1: all topics become one day older, capped at n.
                    for (int j = 0; j < m; j++) {
                        nextAges[j] = Math.min(n, state.ages[j] + 1);
                    }

                    // Step 2: the chosen topic was just studied today, so its age becomes 0.
                    nextAges[topic] = 0;

                    // Step 3: update capped counts.
                    int[] nextCounts = Arrays.copyOf(cappedCounts, m);
                    if (nextCounts[topic] < need[topic]) {
                        nextCounts[topic]++;
                    }

                    // Additional pruning after taking this action:
                    // If the remaining days after today are insufficient to finish all unmet requirements,
                    // skip this transition immediately.
                    int remainingDaysAfterToday = n - (day + 1);
                    int unmetAfterToday = 0;
                    for (int j = 0; j < m; j++) {
                        unmetAfterToday += (need[j] - nextCounts[j]);
                    }
                    if (unmetAfterToday > remainingDaysAfterToday) {
                        continue;
                    }

                    int nextCountCode = encodeCounts(nextCounts, countBase);
                    State nextState = new State(nextAges, nextCountCode);
                    long newCost = costSoFar + todayCost;

                    Long old = next.get(nextState);
                    if (old == null || newCost < old) {
                        next.put(nextState, newCost);
                    }
                }
            }

            current = next;
            if (current.isEmpty()) {
                return -1;
            }
        }

        long answer = INF;

        for (Map.Entry<State, Long> entry : current.entrySet()) {
            int[] cappedCounts = decodeCounts(entry.getKey().countCode, need, countBase);
            boolean ok = true;
            for (int j = 0; j < m; j++) {
                if (cappedCounts[j] < need[j]) {
                    ok = false;
                    break;
                }
            }
            if (ok) {
                answer = Math.min(answer, entry.getValue());
            }
        }

        return answer >= INF ? -1 : answer;
    }

    /**
     * Computes the actual cost of studying a given topic on a given day, based on when it was last studied.
     *
     * The state stores "age":
     * - age = 0 means last studied yesterday => gap = 1 day
     * - age = 1 means last studied 2 days ago => gap = 2
     * - ...
     * - age = n means never studied before (in our DP representation), so no discount applies
     *
     * @param day current day index, 0-based
     * @param topic chosen topic
     * @param ages current ages of all topics before making today's choice
     * @param baseCost base effort costs
     * @param decay decay array where decay[d - 1] is the discount for gap d
     * @param n total number of days
     * @return actual cost paid today for this topic
     * Time complexity note: O(1)
     * Space complexity note: O(1)
     */
    public long computeStudyCost(int day, int topic, int[] ages, int[][] baseCost, int[] decay, int n) {
        int base = baseCost[day][topic];

        // If age == n, we interpret it as "never used before" in this DP.
        // Therefore no discount applies.
        if (ages[topic] == n) {
            return base;
        }

        // Otherwise, if age = a, then the previous occurrence was (a + 1) days ago.
        int gap = ages[topic] + 1;
        int discount = decay[gap - 1];
        return Math.max(0L, (long) base - discount);
    }

    /**
     * Encodes capped counts into a single mixed-radix integer.
     *
     * Example:
     * If need = [2,1], then each capped count ranges:
     * - topic 0: 0..2  => base 3
     * - topic 1: 0..1  => base 2
     *
     * We encode counts like digits in mixed radix.
     *
     * @param counts capped counts for each topic
     * @param countBase radix for each topic, equal to need[j] + 1
     * @return encoded integer
     * Time complexity note: O(m)
     * Space complexity note: O(1) excluding input/output arrays
     */
    public int encodeCounts(int[] counts, int[] countBase) {
        int code = 0;
        int mul = 1;
        for (int j = 0; j < counts.length; j++) {
            code += counts[j] * mul;
            mul *= countBase[j];
        }
        return code;
    }

    /**
     * Decodes a mixed-radix count code back into the capped counts array.
     *
     * @param code encoded counts
     * @param need need array, used only for array length
     * @param countBase radix for each topic, equal to need[j] + 1
     * @return decoded capped counts
     * Time complexity note: O(m)
     * Space complexity note: O(m)
     */
    public int[] decodeCounts(int code, int[] need, int[] countBase) {
        int[] counts = new int[need.length];
        for (int j = 0; j < need.length; j++) {
            counts[j] = code % countBase[j];
            code /= countBase[j];
        }
        return counts;
    }

    /**
     * Demonstrates the solution on the examples from the problem statement.
     *
     * Example 1:
     * The correct minimum is 10, because schedule [0,1,0,1] is valid and costs:
     * day1 topic0: 5
     * day2 topic1: 4
     * day3 topic0: max(0, 3 - decay[2-day gap = 2]) = max(0, 3 - 2) = 1
     * day4 topic1: max(0, 2 - 2) = 0
     * total = 10
     *
     * Example 2:
     * need sum is 4 but n = 3, so impossible => -1
     *
     * @param args command-line arguments, not used
     * @return nothing
     * Time complexity note: O(1) for the demo itself, excluding calls to the solver
     * Space complexity note: O(1) excluding input storage
     */
    public static void main(String[] args) {
        Solution sol = new Solution();

        int n1 = 4;
        int m1 = 2;
        int[][] baseCost1 = {
            {5, 8},
            {6, 4},
            {3, 7},
            {8, 2}
        };
        int[] decay1 = {0, 2, 5, 6};
        int[] need1 = {2, 1};
        System.out.println(sol.minimumCost(n1, m1, baseCost1, decay1, need1)); // Expected: 10

        int n2 = 3;
        int m2 = 3;
        int[][] baseCost2 = {
            {2, 9, 4},
            {7, 3, 8},
            {6, 5, 1}
        };
        int[] decay2 = {0, 1, 3};
        int[] need2 = {2, 2, 0};
        System.out.println(sol.minimumCost(n2, m2, baseCost2, decay2, need2)); // Expected: -1
    }

    /**
     * DP state:
     * - ages[j] = how many days have passed since topic j was last studied, encoded as:
     *     0 => studied yesterday
     *     1 => studied 2 days ago
     *     ...
     *     n => never studied yet
     * - countCode = mixed-radix encoding of capped counts min(actualCount[j], need[j])
     */
    static class State {
        final int[] ages;
        final int countCode;
        private final int hash;

        /**
         * Constructs an immutable state.
         *
         * @param ages ages array
         * @param countCode encoded capped counts
         */
        State(int[] ages, int countCode) {
            this.ages = ages;
            this.countCode = countCode;

            int h = 1;
            h = 31 * h + countCode;
            h = 31 * h + Arrays.hashCode(ages);
            this.hash = h;
        }

        @Override
        public boolean equals(Object obj) {
            if (this == obj) {
                return true;
            }
            if (!(obj instanceof State)) {
                return false;
            }
            State other = (State) obj;
            return this.countCode == other.countCode && Arrays.equals(this.ages, other.ages);
        }

        @Override
        public int hashCode() {
            return hash;
        }
    }
}