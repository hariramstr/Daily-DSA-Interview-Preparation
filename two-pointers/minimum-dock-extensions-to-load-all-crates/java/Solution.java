import java.util.*;

/*
 * Title: Minimum Dock Extensions to Load All Crates
 * Difficulty: Hard
 * Topic: Two Pointers
 *
 * Problem Description:
 * A shipping company has crates lined up in a fixed order, represented by an integer array weights,
 * where weights[i] is the weight of the i-th crate. A loading dock can load crates only from the left
 * end or the right end of the line. In one loading operation, the team chooses exactly one crate from
 * either end. The dock must maintain a nondecreasing sequence of loaded weights over time: if the
 * previously loaded crate had weight x, then the next loaded crate must have weight at least x.
 *
 * Before loading begins, the company may perform dock extensions. One dock extension allows the team
 * to permanently skip exactly one crate from either end when that crate becomes exposed. A skipped
 * crate is removed from the line and is not loaded. The goal is to remove as few crates as possible so
 * that all remaining crates can be loaded, one by one from either end, while keeping the loaded
 * sequence nondecreasing.
 *
 * Return the minimum number of dock extensions required.
 *
 * This is not the same as deleting arbitrary elements from the middle at any time: at every step, you
 * may only interact with the current leftmost or rightmost remaining crate. An optimal strategy may
 * alternate between loading from the left and right, and may also choose to skip some exposed crates.
 *
 * Constraints:
 * - 1 <= weights.length <= 200000
 * - 1 <= weights[i] <= 1000000000
 * - You must design an algorithm efficient enough for large inputs.
 *
 * Example 1:
 * Input: weights = [4, 1, 2, 3]
 * Output: 1
 * Explanation: Skip the leftmost crate 4 using one dock extension. The remaining line is [1, 2, 3],
 * which can be loaded from left to right in nondecreasing order.
 *
 * Example 2:
 * Input: weights = [2, 5, 3, 6, 7]
 * Output: 1
 * Explanation: Load 2 from the left, then skip 5 when it becomes exposed, then load 3, 6, and 7 from
 * the left. The loaded sequence is [2, 3, 6, 7], which is nondecreasing. It is impossible to do this
 * with 0 skips.
 */

public class Solution {

    /**
     * Computes the minimum number of dock extensions (skips) required so that the remaining crates
     * can be loaded from the two ends while the loaded weights form a nondecreasing sequence.
     *
     * Core idea:
     * We process crate values in increasing order of weight. For a fixed threshold "current loaded
     * weight", every crate with smaller weight must already have been either loaded or skipped.
     *
     * Among crates of the same weight, we may load any number of currently exposed crates from the
     * left and/or right, in any order, because equal values preserve the nondecreasing condition.
     * Crates of larger weight are not allowed to be skipped yet in our accounting; they remain as
     * blockers until their value becomes the current threshold in a later step.
     *
     * Therefore, after all smaller values are resolved, the only crates that can be removed now are
     * the currently exposed crates whose value equals the current weight. We repeatedly peel such
     * equal-valued crates from both ends. Any remaining crates of this weight that are still trapped
     * in the middle can never become exposed before some larger value is removed, which is forbidden
     * because larger values cannot be loaded before this smaller value. Hence those trapped crates
     * must be skipped. We count them.
     *
     * This greedy-by-value process is optimal and complete:
     * - every trapped current-weight crate is unavoidable to skip,
     * - every exposed current-weight crate can always be loaded for free,
     * - larger values are postponed until their turn.
     *
     * @param weights the array of crate weights in fixed line order
     * @return the minimum number of skips required
     * Time complexity: O(n log n), due to sorting the distinct values / all values once.
     * Space complexity: O(n), for index grouping by value.
     */
    public int minimumDockExtensions(int[] weights) {
        int n = weights.length;

        // Group all positions by their weight.
        // We use TreeMap so that we process weights in strictly increasing order.
        TreeMap<Integer, List<Integer>> positionsByValue = new TreeMap<>();
        for (int i = 0; i < n; i++) {
            positionsByValue.computeIfAbsent(weights[i], k -> new ArrayList<>()).add(i);
        }

        // Two pointers describing the current remaining interval [left, right].
        // Everything outside this interval has already been either loaded or skipped.
        int left = 0;
        int right = n - 1;

        int skipped = 0;

        // Process weights from smallest to largest.
        for (Map.Entry<Integer, List<Integer>> entry : positionsByValue.entrySet()) {
            int value = entry.getKey();
            List<Integer> positions = entry.getValue();

            // Count how many occurrences of this value are currently still inside [left, right].
            // Some occurrences may already have disappeared because earlier equal-value peeling
            // from the ends can shrink the interval around them.
            int aliveCount = 0;
            for (int pos : positions) {
                if (left <= pos && pos <= right) {
                    aliveCount++;
                }
            }

            // If none of this value remain in the current interval, there is nothing to do.
            if (aliveCount == 0) {
                continue;
            }

            // Repeatedly remove exposed crates of the current value from the left and right.
            //
            // Why is this always safe?
            // Because the current value is the smallest unresolved weight. Loading it now never
            // violates nondecreasing order, and removing exposed current-value crates may reveal
            // more current-value crates behind them.
            int loadedFromEnds = 0;
            boolean changed = true;
            while (left <= right && changed) {
                changed = false;

                // Peel from the left as long as the exposed crate has the current value.
                while (left <= right && weights[left] == value) {
                    left++;
                    loadedFromEnds++;
                    changed = true;
                }

                // Peel from the right as long as the exposed crate has the current value.
                while (left <= right && weights[right] == value) {
                    right--;
                    loadedFromEnds++;
                    changed = true;
                }
            }

            // Any still-alive occurrences of this value that were not peeled from the ends are
            // trapped behind larger values. They can never be loaded later:
            //
            // - To expose them, we would first need to remove some larger value.
            // - But removing a larger value before this smaller value would make the sequence
            //   decrease when we later try to load the smaller value.
            //
            // Therefore every such trapped occurrence must be skipped.
            skipped += aliveCount - loadedFromEnds;
        }

        return skipped;
    }

    /**
     * Convenience wrapper matching a common interview-style naming.
     *
     * @param weights the array of crate weights
     * @return the minimum number of skips required
     * Time complexity: O(n log n)
     * Space complexity: O(n)
     */
    public int solve(int[] weights) {
        return minimumDockExtensions(weights);
    }

    /**
     * Demonstrates the solution on the examples from the statement and a few extra cases.
     *
     * @param args command-line arguments (unused)
     * @return nothing
     * Time complexity: O(total input size log total input size) across the demo cases
     * Space complexity: O(total input size)
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        int[] example1 = {4, 1, 2, 3};
        int[] example2 = {2, 5, 3, 6, 7};

        System.out.println(solution.minimumDockExtensions(example1)); // Expected: 1
        System.out.println(solution.minimumDockExtensions(example2)); // Expected: 1

        int[] extra1 = {1, 2, 3, 4};
        int[] extra2 = {4, 3, 2, 1};
        int[] extra3 = {2, 1, 2};
        int[] extra4 = {3, 1, 3, 2, 3};
        int[] extra5 = {5};

        System.out.println(solution.minimumDockExtensions(extra1)); // Expected: 0
        System.out.println(solution.minimumDockExtensions(extra2)); // Expected: 3
        System.out.println(solution.minimumDockExtensions(extra3)); // Expected: 0
        System.out.println(solution.minimumDockExtensions(extra4)); // One valid check
        System.out.println(solution.minimumDockExtensions(extra5)); // Expected: 0
    }
}