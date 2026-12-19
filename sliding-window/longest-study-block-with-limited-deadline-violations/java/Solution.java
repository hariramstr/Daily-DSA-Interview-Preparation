import java.util.*;

/*
 * Title: Longest Study Block With Limited Deadline Violations
 * Difficulty: Medium
 * Topic: Sliding Window
 *
 * Problem Description:
 * You are given an array tasks where tasks[i] represents the time, in minutes,
 * needed to finish the i-th study task in order. You are also given an integer
 * limit and an integer k. A contiguous block of tasks is considered feasible if
 * the total time of the block is at most limit, except that you are allowed to
 * ignore the time of at most k tasks inside that block. In other words, for any
 * chosen subarray, you may mark up to k elements as "deadline violations" and
 * exclude their values from the total sum. The remaining unmarked task times
 * must add up to at most limit.
 *
 * Return the maximum length of a feasible contiguous block.
 *
 * This models a realistic planning scenario where a student wants the longest
 * uninterrupted study block, while being allowed to skip or postpone a small
 * number of especially time-consuming tasks.
 *
 * A task still counts toward the block length even if it is marked as a
 * violation. The chosen tasks must remain contiguous, and you may ignore fewer
 * than k tasks if that gives a valid window.
 *
 * Constraints:
 * - 1 <= tasks.length <= 200000
 * - 1 <= tasks[i] <= 1000000000
 * - 0 <= k <= tasks.length
 * - 1 <= limit <= 100000000000000
 *
 * Example 1:
 * Input: tasks = [4, 2, 8, 1, 3], limit = 7, k = 1
 * Output: 4
 * Explanation: The block [4, 2, 8, 1] has length 4. Ignore the task with time 8,
 * so the remaining sum is 4 + 2 + 1 = 7, which is valid. No block of length 5
 * is feasible.
 *
 * Example 2:
 * Input: tasks = [6, 5, 4, 3, 2], limit = 9, k = 2
 * Output: 5
 * Explanation: Consider the full block [6, 5, 4, 3, 2]. Ignore the two largest
 * tasks, 6 and 5. The remaining sum is 4 + 3 + 2 = 9, so the entire array is feasible.
 */

public class Solution {

    /**
     * Computes the maximum length of a contiguous block such that after ignoring
     * at most k task times inside the block, the remaining sum is at most limit.
     *
     * Core idea:
     * For any fixed window, the best way to minimize the remaining sum is to ignore
     * the largest up to k values in that window. Therefore, for a current window:
     *
     * remainingSum = totalWindowSum - sumOfLargestKValuesInWindow
     *
     * The window is feasible if:
     *
     * totalWindowSum - sumOfLargestKValuesInWindow <= limit
     *
     * We maintain a sliding window [left, right]. To support dynamic updates,
     * we split the window's values into two multisets:
     *
     * 1) large:
     *    Contains the currently ignored values, i.e. the largest up to k values.
     * 2) small:
     *    Contains all other values, i.e. the values that still count toward the sum.
     *
     * Then:
     * - sumLarge = sum of values in "large"
     * - totalSum = sum of all values in the window
     * - countedSum = totalSum - sumLarge
     *
     * We rebalance after every insertion/removal so that:
     * - large contains exactly min(k, windowSize) largest elements
     * - every element in small <= every element in large
     *
     * This guarantees countedSum is the minimum possible remaining sum for the window.
     *
     * @param tasks the array of task times in order
     * @param limit the maximum allowed sum after ignoring up to k tasks
     * @param k the maximum number of tasks whose times may be ignored
     * @return the maximum feasible contiguous block length
     *
     * Time complexity: O(n log n), where n is tasks.length
     * Space complexity: O(n) in the worst case for the multisets
     */
    public int longestStudyBlock(int[] tasks, long limit, int k) {
        DualMultiset window = new DualMultiset(k);

        int left = 0;
        int best = 0;
        long totalSum = 0L;

        for (int right = 0; right < tasks.length; right++) {
            int valueToAdd = tasks[right];
            totalSum += valueToAdd;
            window.add(valueToAdd);

            /*
             * At this point, the window is [left, right].
             * We now check whether it is feasible.
             *
             * Feasibility condition:
             * totalSum - sumOfIgnoredLargestK <= limit
             *
             * If not feasible, we repeatedly move left forward and remove tasks[left]
             * until the window becomes feasible again.
             */
            while (left <= right && totalSum - window.getLargeSum() > limit) {
                int valueToRemove = tasks[left];
                totalSum -= valueToRemove;
                window.remove(valueToRemove);
                left++;
            }

            /*
             * Now the current window is feasible.
             * Its length is right - left + 1.
             * Update the best answer.
             */
            best = Math.max(best, right - left + 1);
        }

        return best;
    }

    /**
     * Convenience wrapper using the exact problem-style naming.
     *
     * @param tasks the array of task times in order
     * @param limit the maximum allowed sum after ignoring up to k tasks
     * @param k the maximum number of tasks whose times may be ignored
     * @return the maximum feasible contiguous block length
     *
     * Time complexity: O(n log n), where n is tasks.length
     * Space complexity: O(n)
     */
    public int solve(int[] tasks, long limit, int k) {
        return longestStudyBlock(tasks, limit, k);
    }

    /**
     * Demonstrates the algorithm on the sample inputs from the problem statement.
     *
     * @param args command-line arguments, not used
     * @return nothing
     *
     * Time complexity: O(n log n) across each demonstration call
     * Space complexity: O(n) for each demonstration call
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        int[] tasks1 = {4, 2, 8, 1, 3};
        long limit1 = 7L;
        int k1 = 1;
        int result1 = solution.longestStudyBlock(tasks1, limit1, k1);
        System.out.println("Example 1 Result: " + result1);
        System.out.println("Expected: 4");

        int[] tasks2 = {6, 5, 4, 3, 2};
        long limit2 = 9L;
        int k2 = 2;
        int result2 = solution.longestStudyBlock(tasks2, limit2, k2);
        System.out.println("Example 2 Result: " + result2);
        System.out.println("Expected: 5");

        int[] tasks3 = {5, 5, 5};
        long limit3 = 5L;
        int k3 = 0;
        int result3 = solution.longestStudyBlock(tasks3, limit3, k3);
        System.out.println("Additional Test 1 Result: " + result3);
        System.out.println("Expected: 1");

        int[] tasks4 = {10, 1, 10, 1, 10};
        long limit4 = 2L;
        int k4 = 2;
        int result4 = solution.longestStudyBlock(tasks4, limit4, k4);
        System.out.println("Additional Test 2 Result: " + result4);
        System.out.println("Expected: 4");
    }

    /**
     * Helper data structure that maintains the current window split into:
     *
     * - small: values that are counted toward the remaining sum
     * - large: values that are ignored (the largest up to k values)
     *
     * We use TreeMap as a multiset:
     * - key   = task value
     * - value = frequency of that value
     *
     * Why TreeMap?
     * - We need to quickly access:
     *   - the largest value in small
     *   - the smallest value in large
     * - TreeMap supports firstKey() and lastKey() in O(log n)
     *
     * Invariants after rebalancing:
     * 1) largeSize == min(k, totalWindowSize)
     * 2) every element in small <= every element in large
     *
     * Therefore, large always stores exactly the largest values that should be ignored.
     */
    private static class DualMultiset {
        private final int k;

        private final TreeMap<Integer, Integer> small;
        private final TreeMap<Integer, Integer> large;

        private int smallSize;
        private int largeSize;

        private long largeSum;

        /**
         * Creates the helper structure.
         *
         * @param k the maximum number of values to keep in the "ignored" set
         * @return nothing
         *
         * Time complexity: O(1)
         * Space complexity: O(1)
         */
        DualMultiset(int k) {
            this.k = k;
            this.small = new TreeMap<>();
            this.large = new TreeMap<>();
            this.smallSize = 0;
            this.largeSize = 0;
            this.largeSum = 0L;
        }

        /**
         * Adds one value into the current window structure.
         *
         * Detailed behavior:
         * - If k == 0, nothing can be ignored, so everything goes to small.
         * - Otherwise:
         *   1) If large currently has fewer than k elements, place the new value in large.
         *   2) If large already has k elements:
         *      - Compare the new value with the smallest ignored value in large.
         *      - If the new value is larger, it deserves to be ignored more than that
         *        smallest ignored value:
         *          * move the smallest from large to small
         *          * insert the new value into large
         *      - Otherwise, insert the new value into small.
         *
         * This keeps large close to being the set of largest k values.
         * We then call rebalance() to fully restore invariants.
         *
         * @param value the value to add
         * @return nothing
         *
         * Time complexity: O(log n)
         * Space complexity: O(1) auxiliary, excluding stored data
         */
        public void add(int value) {
            if (k == 0) {
                addToMap(small, value);
                smallSize++;
                return;
            }

            if (largeSize < k) {
                addToMap(large, value);
                largeSize++;
                largeSum += value;
            } else {
                int smallestInLarge = large.firstKey();

                if (value > smallestInLarge) {
                    removeFromMap(large, smallestInLarge);
                    largeSize--;
                    largeSum -= smallestInLarge;

                    addToMap(small, smallestInLarge);
                    smallSize++;

                    addToMap(large, value);
                    largeSize++;
                    largeSum += value;
                } else {
                    addToMap(small, value);
                    smallSize++;
                }
            }

            rebalance();
        }

        /**
         * Removes one occurrence of a value from the current window structure.
         *
         * Since duplicates may exist, we remove exactly one occurrence.
         *
         * Strategy:
         * - If the value exists in large, remove it from large and subtract from largeSum.
         * - Otherwise, remove it from small.
         * - Then rebalance to restore the invariants.
         *
         * @param value the value to remove
         * @return nothing
         *
         * Time complexity: O(log n)
         * Space complexity: O(1) auxiliary
         */
        public void remove(int value) {
            if (contains(large, value)) {
                removeFromMap(large, value);
                largeSize--;
                largeSum -= value;
            } else {
                removeFromMap(small, value);
                smallSize--;
            }

            rebalance();
        }

        /**
         * Returns the sum of the values currently stored in the "large" set,
         * which are exactly the values being ignored in the current window.
         *
         * @param none no parameters
         * @return the sum of ignored values
         *
         * Time complexity: O(1)
         * Space complexity: O(1)
         */
        public long getLargeSum() {
            return largeSum;
        }

        /**
         * Restores the two key invariants:
         *
         * Invariant 1:
         * large must contain exactly min(k, totalSize) elements.
         *
         * Invariant 2:
         * every element in small must be <= every element in large.
         *
         * Why this works:
         * - If large has too few elements, move the largest values from small into large.
         *   This ensures ignored values are as large as possible.
         * - If large has too many elements, move the smallest values from large into small.
         * - If ordering is violated (largest in small > smallest in large), swap them.
         *   Repeating this until no violation remains guarantees that large contains the
         *   largest values overall.
         *
         * @param none no parameters
         * @return nothing
         *
         * Time complexity: O(log n) amortized per external add/remove operation
         * Space complexity: O(1) auxiliary
         */
        private void rebalance() {
            int totalSize = smallSize + largeSize;
            int targetLargeSize = Math.min(k, totalSize);

            /*
             * Step 1:
             * If large has too many elements, move its smallest elements into small.
             * We move the smallest because large should keep only the largest values.
             */
            while (largeSize > targetLargeSize) {
                int moveValue = large.firstKey();
                removeFromMap(large, moveValue);
                largeSize--;
                largeSum -= moveValue;

                addToMap(small, moveValue);
                smallSize++;
            }

            /*
             * Step 2:
             * If large has too few elements, move the largest elements from small into large.
             * We move the largest from small because those are the best candidates to ignore.
             */
            while (largeSize < targetLargeSize && smallSize > 0) {
                int moveValue = small.lastKey();
                removeFromMap(small, moveValue);
                smallSize--;

                addToMap(large, moveValue);
                largeSize++;
                largeSum += moveValue;
            }

            /*
             * Step 3:
             * Fix any ordering violation.
             *
             * If the largest counted value in small is greater than the smallest ignored
             * value in large, then the partition is wrong: a larger value is being counted
             * while a smaller value is being ignored.
             *
             * We swap them. After enough swaps, all values in small will be <= all values
             * in large.
             */
            while (smallSize > 0 && largeSize > 0 && small.lastKey() > large.firstKey()) {
                int fromSmall = small.lastKey();
                int fromLarge = large.firstKey();

                removeFromMap(small, fromSmall);
                smallSize--;

                removeFromMap(large, fromLarge);
                largeSize--;
                largeSum -= fromLarge;

                addToMap(small, fromLarge);
                smallSize++;

                addToMap(large, fromSmall);
                largeSize++;
                largeSum += fromSmall;
            }
        }

        /**
         * Checks whether the multiset contains at least one occurrence of the given value.
         *
         * @param map the multiset represented by a TreeMap
         * @param value the value to check
         * @return true if present, false otherwise
         *
         * Time complexity: O(log n)
         * Space complexity: O(1)
         */
        private boolean contains(TreeMap<Integer, Integer> map, int value) {
            return map.containsKey(value);
        }

        /**
         * Adds one occurrence of a value to the given multiset.
         *
         * @param map the multiset represented by a TreeMap
         * @param value the value to add
         * @return nothing
         *
         * Time complexity: O(log n)
         * Space complexity: O(1)
         */
        private void addToMap(TreeMap<Integer, Integer> map, int value) {
            map.put(value, map.getOrDefault(value, 0) + 1);
        }

        /**
         * Removes one occurrence of a value from the given multiset.
         * Assumes the value is present.
         *
         * @param map the multiset represented by a TreeMap
         * @param value the value to remove
         * @return nothing
         *
         * Time complexity: O(log n)
         * Space complexity: O(1)
         */
        private void removeFromMap(TreeMap<Integer, Integer> map, int value) {
            int count = map.get(value);
            if (count == 1) {
                map.remove(value);
            } else {
                map.put(value, count - 1);
            }
        }
    }
}