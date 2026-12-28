import java.util.*;

/*
 * Maximum Training Points with Topic Cooldown
 *
 * Problem Description:
 * A learning platform offers n days of optional training. On day i, you may study exactly one
 * topic from a catalog of m topics, or skip the day entirely. If you study topic j on day i,
 * you earn points[i][j]. However, the platform applies a cooldown rule: once you study a topic,
 * you cannot study that same topic again for the next k days. In other words, if you choose
 * topic j on day i, then topic j cannot be chosen on days i+1 through i+k. Skipping a day earns
 * 0 points and does not create any cooldown.
 *
 * Your task is to compute the maximum total points you can earn over all n days while respecting
 * the cooldown rule.
 *
 * Constraints:
 * - 1 <= n <= 200
 * - 1 <= m <= 8
 * - 0 <= k <= 7
 * - 0 <= points[i][j] <= 10^4
 * - points is an n x m integer matrix
 *
 * Example 1:
 * Input: points = [[8,5,6],[7,9,4],[6,3,10],[5,8,7]], k = 1
 * Output: 35
 *
 * Example 2:
 * Input: points = [[10,1],[9,8],[7,6],[12,2]], k = 2
 * Output: 30
 */

public class Solution {

    /**
     * Computes the maximum total training points that can be earned while respecting
     * the per-topic cooldown rule.
     *
     * Core idea:
     * We process days from left to right using dynamic programming.
     *
     * A DP state must remember, for every topic, how many more days of cooldown remain
     * before that topic can be chosen again. Since:
     * - m <= 8
     * - k <= 7
     * each topic's cooldown can be stored in a small digit from 0..k.
     *
     * We encode the vector of cooldowns into a single integer using base (k + 1).
     * Example:
     *   cooldowns = [1, 0, 2], base = 3
     * becomes an integer state id.
     *
     * Transition for each day:
     * 1. Skip the day:
     *    - all positive cooldowns decrease by 1
     *    - gain 0 points
     *
     * 2. Study topic j if its cooldown is 0:
     *    - all positive cooldowns decrease by 1 first because one day passes
     *    - then chosen topic j is set to cooldown k
     *    - gain points[day][j]
     *
     * We keep only the current day's DP map and build the next day's DP map,
     * which is memory efficient.
     *
     * @param points points[i][j] is the score earned by studying topic j on day i
     * @param k number of future days during which the same topic cannot be repeated
     * @return the maximum total score achievable over all days
     *
     * Time complexity:
     * O(n * S * m), where S = (k + 1)^m is the number of encoded cooldown states.
     * Given constraints m <= 8 and k <= 7, this state space is manageable in practice
     * because only reachable states are stored in hash maps.
     *
     * Space complexity:
     * O(R), where R is the number of reachable states stored for one day.
     */
    public long maxTrainingPoints(int[][] points, int k) {
        validateInput(points, k);

        int n = points.length;
        int m = points[0].length;

        // Special easy case:
        // If k == 0, there is no restriction at all.
        // We can independently choose the best topic each day.
        if (k == 0) {
            long total = 0;
            for (int day = 0; day < n; day++) {
                int best = 0;
                for (int topic = 0; topic < m; topic++) {
                    best = Math.max(best, points[day][topic]);
                }
                total += best;
            }
            return total;
        }

        int base = k + 1;

        // Precompute powers of base for fast state encoding/decoding.
        int[] pow = new int[m];
        pow[0] = 1;
        for (int i = 1; i < m; i++) {
            pow[i] = pow[i - 1] * base;
        }

        // DP map:
        // key   = encoded cooldown state
        // value = best score achievable after processing current number of days
        Map<Integer, Long> current = new HashMap<>();
        current.put(0, 0L); // Initially, before day 0, no topic is on cooldown.

        // Process each day one by one.
        for (int day = 0; day < n; day++) {
            Map<Integer, Long> next = new HashMap<>();

            // For every reachable cooldown configuration from previous day...
            for (Map.Entry<Integer, Long> entry : current.entrySet()) {
                int state = entry.getKey();
                long scoreSoFar = entry.getValue();

                // Decode current state's cooldown values into an array.
                int[] cooldowns = decodeState(state, m, base);

                // Step 1: simulate the passing of one day.
                // Every topic with positive cooldown decreases by 1.
                int[] cooledDown = new int[m];
                for (int topic = 0; topic < m; topic++) {
                    if (cooldowns[topic] > 0) {
                        cooledDown[topic] = cooldowns[topic] - 1;
                    } else {
                        cooledDown[topic] = 0;
                    }
                }

                // Option A: skip this day.
                // Skipping gives 0 points and does not add any new cooldown.
                int skipState = encodeState(cooledDown, pow);
                updateBest(next, skipState, scoreSoFar);

                // Option B: study one available topic.
                // A topic is available if its cooldown BEFORE today's choice is 0.
                // Equivalently, in the original state for this day, cooldowns[topic] == 0.
                for (int topic = 0; topic < m; topic++) {
                    if (cooldowns[topic] == 0) {
                        // Create the next cooldown vector after choosing this topic today.
                        int[] afterStudy = cooledDown.clone();

                        // Since we studied this topic today, it becomes unavailable
                        // for the next k days, so set its cooldown to k.
                        afterStudy[topic] = k;

                        int nextState = encodeState(afterStudy, pow);
                        long nextScore = scoreSoFar + points[day][topic];

                        updateBest(next, nextState, nextScore);
                    }
                }
            }

            // Move to the next day.
            current = next;
        }

        // The answer is the maximum score among all states after all days are processed.
        long answer = 0;
        for (long value : current.values()) {
            answer = Math.max(answer, value);
        }
        return answer;
    }

    /**
     * Encodes an array of cooldown values into a single integer using mixed radix
     * with uniform base = k + 1.
     *
     * Example:
     * cooldowns = [c0, c1, c2]
     * state = c0 * base^0 + c1 * base^1 + c2 * base^2
     *
     * @param cooldowns cooldown values for all topics
     * @param pow precomputed powers of the base
     * @return encoded integer state
     *
     * Time complexity:
     * O(m)
     *
     * Space complexity:
     * O(1) extra space
     */
    public int encodeState(int[] cooldowns, int[] pow) {
        int state = 0;
        for (int i = 0; i < cooldowns.length; i++) {
            state += cooldowns[i] * pow[i];
        }
        return state;
    }

    /**
     * Decodes an integer state back into the cooldown array.
     *
     * @param state encoded cooldown state
     * @param m number of topics
     * @param base encoding base, equal to k + 1
     * @return decoded cooldown array of length m
     *
     * Time complexity:
     * O(m)
     *
     * Space complexity:
     * O(m)
     */
    public int[] decodeState(int state, int m, int base) {
        int[] cooldowns = new int[m];
        for (int i = 0; i < m; i++) {
            cooldowns[i] = state % base;
            state /= base;
        }
        return cooldowns;
    }

    /**
     * Updates a DP map with the best score for a given state.
     *
     * If the state is not present, it is inserted.
     * If the state is present, we keep the larger score.
     *
     * @param map DP map from encoded state to best score
     * @param state encoded cooldown state
     * @param value candidate score for that state
     * @return nothing
     *
     * Time complexity:
     * O(1) average
     *
     * Space complexity:
     * O(1) extra space
     */
    public void updateBest(Map<Integer, Long> map, int state, long value) {
        Long existing = map.get(state);
        if (existing == null || value > existing) {
            map.put(state, value);
        }
    }

    /**
     * Validates the input according to the problem constraints.
     *
     * @param points score matrix
     * @param k cooldown length
     * @return nothing
     *
     * Time complexity:
     * O(n * m)
     *
     * Space complexity:
     * O(1) extra space
     */
    public void validateInput(int[][] points, int k) {
        if (points == null || points.length == 0) {
            throw new IllegalArgumentException("points must be a non-empty matrix");
        }
        if (k < 0 || k > 7) {
            throw new IllegalArgumentException("k must be between 0 and 7");
        }

        int m = -1;
        for (int i = 0; i < points.length; i++) {
            if (points[i] == null || points[i].length == 0) {
                throw new IllegalArgumentException("each row in points must be non-empty");
            }
            if (m == -1) {
                m = points[i].length;
            } else if (points[i].length != m) {
                throw new IllegalArgumentException("points must be a rectangular matrix");
            }

            for (int j = 0; j < points[i].length; j++) {
                if (points[i][j] < 0) {
                    throw new IllegalArgumentException("points values must be non-negative");
                }
            }
        }
    }

    /**
     * Demonstrates the solution on the sample inputs from the problem statement.
     *
     * Expected outputs:
     * Example 1 -> 35
     * Example 2 -> 30
     *
     * @param args command-line arguments (not used)
     * @return nothing
     *
     * Time complexity:
     * Depends on the sample sizes passed to maxTrainingPoints
     *
     * Space complexity:
     * Depends on the sample sizes passed to maxTrainingPoints
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        int[][] points1 = {
            {8, 5, 6},
            {7, 9, 4},
            {6, 3, 10},
            {5, 8, 7}
        };
        int k1 = 1;
        long result1 = solution.maxTrainingPoints(points1, k1);
        System.out.println(result1); // Expected: 35

        int[][] points2 = {
            {10, 1},
            {9, 8},
            {7, 6},
            {12, 2}
        };
        int k2 = 2;
        long result2 = solution.maxTrainingPoints(points2, k2);
        System.out.println(result2); // Expected: 30
    }
}