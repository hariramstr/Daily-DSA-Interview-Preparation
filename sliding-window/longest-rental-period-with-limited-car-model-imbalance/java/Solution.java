import java.util.*;

/*
 * Title: Longest Rental Period With Limited Car Model Imbalance
 * Difficulty: Hard
 * Topic: Sliding Window
 *
 * Problem Description:
 * A car-sharing company records the model ID of every vehicle rented each hour in a busy city.
 * You are given an integer array models where models[i] is the model ID rented during the i-th hour,
 * and an integer limit. A contiguous time period is called balanced if, within that period, the
 * difference between the highest rental frequency of any model and the lowest rental frequency among
 * models that appear at least once in the period is at most limit.
 *
 * Your task is to return the length of the longest balanced contiguous period.
 *
 * Important details:
 * - Only model IDs that appear inside the current period are considered when computing the minimum frequency.
 * - If a period contains only one distinct model, its imbalance is 0.
 * - The answer is based on a contiguous subarray of the original array.
 *
 * This problem is harder than a standard sliding window because both the maximum and minimum positive
 * frequencies inside the window change dynamically as the window expands and shrinks. Efficient solutions
 * typically maintain model counts together with a structure that can track how many models currently have
 * each frequency.
 *
 * Constraints:
 * - 1 <= models.length <= 200000
 * - 1 <= models[i] <= 1000000000
 * - 0 <= limit <= models.length
 *
 * Example 1:
 * Input: models = [5,7,5,7,5,8,8], limit = 1
 * Output: 6
 * Explanation:
 * The subarray [5,7,5,7,5,8] has frequencies {5:3, 7:2, 8:1}, so max frequency = 3 and
 * min positive frequency = 1, imbalance = 2, which is too large.
 * But [7,5,7,5,8,8] has frequencies {7:2, 5:2, 8:2}, imbalance = 0, so length 6 is valid.
 *
 * Example 2:
 * Input: models = [3,3,1,2,1,2,2,1,3], limit = 1
 * Output: 8
 * Explanation:
 * The subarray [3,1,2,1,2,2,1,3] has frequencies {3:2, 1:3, 2:3}. The imbalance is 3 - 2 = 1,
 * so it is balanced. No longer valid subarray exists.
 */

public class Solution {

    /**
     * Returns the length of the longest contiguous subarray whose model-frequency imbalance
     * (maximum positive frequency minus minimum positive frequency) is at most {@code limit}.
     *
     * Core idea:
     * 1. Use a sliding window [left, right].
     * 2. Maintain:
     *    - countByModel: current frequency of each model inside the window.
     *    - freqCount[f]: how many distinct models currently appear exactly f times.
     * 3. To quickly know the current minimum positive frequency and maximum frequency:
     *    - minFreq is adjusted upward/downward as frequencies change.
     *    - maxFreq is adjusted upward/downward as frequencies change.
     * 4. Expand the window by moving right.
     * 5. If the window becomes invalid, shrink from the left until it becomes valid again.
     *
     * Why this works:
     * - Every element enters the window once and leaves the window once.
     * - Frequency transitions are local:
     *   a model's count changes only by +1 when added or -1 when removed.
     * - Because of that, minFreq and maxFreq can be repaired incrementally.
     *
     * @param models the array where models[i] is the rented car model ID at hour i
     * @param limit the maximum allowed difference between highest and lowest positive frequencies
     * @return the maximum length of a balanced contiguous period
     *
     * Time complexity: O(n), where n = models.length, because each pointer moves at most n times
     * and min/max frequency adjustments are amortized linear overall.
     * Space complexity: O(n), for model counts and frequency bookkeeping.
     */
    public int longestBalancedPeriod(int[] models, int limit) {
        int n = models.length;

        // Maps each model ID to its current frequency inside the sliding window.
        Map<Integer, Integer> countByModel = new HashMap<>();

        // freqCount[f] = how many distinct models currently have frequency exactly f.
        // Maximum possible frequency of any model in a window is at most n.
        int[] freqCount = new int[n + 1];

        int left = 0;
        int answer = 0;

        // minFreq = smallest positive frequency currently present in the window.
        // maxFreq = largest frequency currently present in the window.
        //
        // When the window is empty, both are 0.
        int minFreq = 0;
        int maxFreq = 0;

        for (int right = 0; right < n; right++) {
            int model = models[right];

            // -----------------------------
            // STEP 1: Add models[right] into the window.
            // -----------------------------
            int oldCount = countByModel.getOrDefault(model, 0);
            int newCount = oldCount + 1;
            countByModel.put(model, newCount);

            // If this model previously had a positive frequency, remove one model from that old bucket.
            if (oldCount > 0) {
                freqCount[oldCount]--;
            }

            // Add one model into the new frequency bucket.
            freqCount[newCount]++;

            // Update maxFreq:
            // Since we only increased one model's frequency by 1, maxFreq can only stay the same or increase.
            if (newCount > maxFreq) {
                maxFreq = newCount;
            }

            // Update minFreq carefully.
            //
            // Cases:
            // 1) If the window previously had no positive frequencies (it was empty), minFreq becomes 1.
            // 2) If we inserted a brand-new model (oldCount == 0), then frequency 1 now exists,
            //    so the minimum positive frequency must be 1.
            // 3) Otherwise, if the model moved from oldCount to newCount and oldCount was the current minFreq,
            //    and that old bucket became empty, then minFreq may need to move upward.
            if (minFreq == 0) {
                minFreq = 1;
            } else if (oldCount == 0) {
                minFreq = 1;
            } else if (oldCount == minFreq && freqCount[oldCount] == 0) {
                while (minFreq <= n && freqCount[minFreq] == 0) {
                    minFreq++;
                }
            }

            // -----------------------------
            // STEP 2: Shrink from the left while the window is invalid.
            // A window is invalid if maxFreq - minFreq > limit.
            // -----------------------------
            while (left <= right && maxFreq > 0 && minFreq > 0 && maxFreq - minFreq > limit) {
                int leftModel = models[left];
                int leftOldCount = countByModel.get(leftModel);
                int leftNewCount = leftOldCount - 1;

                // Remove this model from its old frequency bucket.
                freqCount[leftOldCount]--;

                if (leftNewCount == 0) {
                    // The model disappears completely from the window.
                    countByModel.remove(leftModel);
                } else {
                    // The model remains in the window with one less occurrence.
                    countByModel.put(leftModel, leftNewCount);
                    freqCount[leftNewCount]++;
                }

                left++;

                // Repair maxFreq:
                // If the previous max bucket became empty, move maxFreq downward until a non-empty bucket is found.
                while (maxFreq > 0 && freqCount[maxFreq] == 0) {
                    maxFreq--;
                }

                // Repair minFreq:
                //
                // There are several possibilities after removal:
                // - The window may become empty -> minFreq should become 0.
                // - A smaller positive frequency may have been created (leftNewCount > 0), so minFreq might decrease.
                // - The current min bucket may have become empty, so minFreq might need to increase.
                if (maxFreq == 0) {
                    // Empty window: no positive frequencies exist.
                    minFreq = 0;
                } else {
                    if (leftNewCount > 0 && (minFreq == 0 || leftNewCount < minFreq)) {
                        minFreq = leftNewCount;
                    }
                    while (minFreq <= n && freqCount[minFreq] == 0) {
                        minFreq++;
                    }
                }
            }

            // -----------------------------
            // STEP 3: The current window [left, right] is valid.
            // Update the best answer.
            // -----------------------------
            answer = Math.max(answer, right - left + 1);
        }

        return answer;
    }

    /**
     * A helper method that computes the imbalance of a given subarray [start, end].
     * This is used only for demonstration and verification in main, not by the main algorithm.
     *
     * @param models the full input array
     * @param start the inclusive start index of the subarray
     * @param end the inclusive end index of the subarray
     * @return the imbalance = max positive frequency - min positive frequency in that subarray
     *
     * Time complexity: O(length of subarray)
     * Space complexity: O(number of distinct models in the subarray)
     */
    public int computeImbalance(int[] models, int start, int end) {
        Map<Integer, Integer> map = new HashMap<>();
        for (int i = start; i <= end; i++) {
            map.put(models[i], map.getOrDefault(models[i], 0) + 1);
        }

        int min = Integer.MAX_VALUE;
        int max = 0;

        for (int count : map.values()) {
            min = Math.min(min, count);
            max = Math.max(max, count);
        }

        return max - min;
    }

    /**
     * Demonstrates the solution on the sample inputs from the problem statement.
     *
     * @param args command-line arguments (not used)
     * @return nothing
     *
     * Time complexity: O(n) for each demonstrated test case using the main algorithm
     * Space complexity: O(n) in the worst case
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        int[] models1 = {5, 7, 5, 7, 5, 8, 8};
        int limit1 = 1;
        int result1 = solution.longestBalancedPeriod(models1, limit1);
        System.out.println("Example 1 result: " + result1);
        System.out.println("Expected: 6");

        // Verify the explanation subarray [7,5,7,5,8,8] => indices [1..6]
        int imbalance1 = solution.computeImbalance(models1, 1, 6);
        System.out.println("Example 1 explanation subarray imbalance [1..6]: " + imbalance1);

        int[] models2 = {3, 3, 1, 2, 1, 2, 2, 1, 3};
        int limit2 = 1;
        int result2 = solution.longestBalancedPeriod(models2, limit2);
        System.out.println("Example 2 result: " + result2);
        System.out.println("Expected: 8");

        // Verify the explanation subarray [3,1,2,1,2,2,1,3] => indices [1..8]
        int imbalance2 = solution.computeImbalance(models2, 1, 8);
        System.out.println("Example 2 explanation subarray imbalance [1..8]: " + imbalance2);

        // Additional quick sanity checks.
        int[] models3 = {1};
        int limit3 = 0;
        System.out.println("Single element result: " + solution.longestBalancedPeriod(models3, limit3));

        int[] models4 = {4, 4, 4, 4};
        int limit4 = 0;
        System.out.println("All same model result: " + solution.longestBalancedPeriod(models4, limit4));

        int[] models5 = {1, 2, 3, 4};
        int limit5 = 0;
        System.out.println("All distinct models result: " + solution.longestBalancedPeriod(models5, limit5));
    }
}