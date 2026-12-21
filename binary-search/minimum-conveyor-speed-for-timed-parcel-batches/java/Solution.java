import java.util.*;

/*
Problem Title: Minimum Conveyor Speed for Timed Parcel Batches

Problem Description:
A warehouse uses a single conveyor to process parcel batches in a fixed order. The i-th batch contains parcels[i] items and must be fully processed no later than deadlines[i] minutes from the start of the shift. The conveyor runs at a constant integer speed s, meaning it can process s items per minute. A batch cannot be split across multiple conveyors, and batches must be handled one after another in the given order. If a batch has x items, it takes ceil(x / s) whole minutes to finish that batch.

Your task is to return the minimum integer conveyor speed s such that every batch finishes by its own deadline. If no speed can satisfy all deadlines, return -1.

This is a decision-search problem: for a candidate speed, you can simulate the total elapsed time and check whether each batch completes on time. The feasibility of a speed is monotonic: if a speed works, any larger speed also works.

Constraints:
- 1 <= parcels.length == deadlines.length <= 100000
- 1 <= parcels[i] <= 1000000000
- 1 <= deadlines[i] <= 1000000000
- deadlines are not guaranteed to be sorted, but they apply to the batches in the given order
- Use 64-bit arithmetic for accumulated time

Example 1:
Input: parcels = [8, 5, 10], deadlines = [3, 5, 8]
Output: 4
Explanation: At speed 4, times are ceil(8/4)=2, ceil(5/4)=2, ceil(10/4)=3, so completion times are 2, 4, and 7. All are within deadlines. Speed 3 fails because completion times become 3, 5, and 9, and the last batch misses its deadline.

Example 2:
Input: parcels = [7, 7, 7], deadlines = [1, 2, 2]
Output: -1
Explanation: The first batch must finish in 1 minute, so speed must be at least 7. Even then, the second batch finishes at time 2, but the third batch finishes at time 3, which exceeds its deadline of 2. Therefore no valid speed exists.
*/

public class Solution {

    /**
     * Finds the minimum integer conveyor speed that allows every batch to finish
     * no later than its corresponding deadline.
     *
     * The method uses binary search on the answer:
     * - If a speed works, then every larger speed also works.
     * - If a speed does not work, then every smaller speed also does not work.
     *
     * This monotonic behavior makes binary search the correct and efficient approach.
     *
     * @param parcels the number of items in each batch, processed in the given order
     * @param deadlines the deadline for each batch, measured from the start time
     * @return the minimum feasible integer speed, or -1 if no speed can satisfy all deadlines
     * Time complexity: O(n log M), where n is the number of batches and M is the search range of speeds
     * Space complexity: O(1), excluding input storage
     */
    public int minimumConveyorSpeed(int[] parcels, int[] deadlines) {
        // Basic defensive validation.
        // The problem guarantees valid input, but this makes the method safer and beginner-friendly.
        if (parcels == null || deadlines == null || parcels.length != deadlines.length || parcels.length == 0) {
            return -1;
        }

        int n = parcels.length;

        // Before binary search, we need an upper bound that is guaranteed to work if any speed can work.
        // A very safe upper bound is the maximum parcel count among all batches.
        //
        // Why is this enough?
        // At speed = max(parcels), every batch takes at most 1 minute because:
        // ceil(parcels[i] / maxParcels) <= 1
        //
        // Therefore, the completion times become 1, 2, 3, ..., n.
        // If even this fastest "1 minute per batch" scenario misses some deadline,
        // then no larger speed can help, because each batch already cannot take less than 1 whole minute.
        int maxParcels = 0;
        for (int value : parcels) {
            maxParcels = Math.max(maxParcels, value);
        }

        // Quick impossibility check:
        // If even the upper bound speed is not feasible, then no solution exists.
        if (!canFinishAll(parcels, deadlines, maxParcels)) {
            return -1;
        }

        // Binary search for the minimum feasible speed.
        int left = 1;
        int right = maxParcels;
        int answer = maxParcels;

        while (left <= right) {
            // Standard midpoint calculation that avoids overflow.
            int mid = left + (right - left) / 2;

            // Step-by-step logic:
            // 1. Test whether speed = mid is enough.
            // 2. If yes, record it as a candidate answer and try smaller speeds.
            // 3. If no, we must try larger speeds.
            if (canFinishAll(parcels, deadlines, mid)) {
                answer = mid;
                right = mid - 1;
            } else {
                left = mid + 1;
            }
        }

        return answer;
    }

    /**
     * Checks whether a given conveyor speed allows all batches to finish by their deadlines.
     *
     * The simulation processes batches in order, accumulating elapsed time.
     * For each batch:
     * - processing time = ceil(parcels[i] / speed)
     * - completion time = previous elapsed time + processing time
     * - if completion time > deadlines[i], the speed is not feasible
     *
     * 64-bit arithmetic is used for accumulated time to avoid overflow.
     *
     * @param parcels the number of items in each batch
     * @param deadlines the deadline for each batch
     * @param speed the candidate conveyor speed to test
     * @return true if all batches finish on time at this speed; false otherwise
     * Time complexity: O(n), where n is the number of batches
     * Space complexity: O(1)
     */
    public boolean canFinishAll(int[] parcels, int[] deadlines, int speed) {
        // Elapsed time must be long because the sum of many batch durations can exceed int range.
        long elapsedTime = 0L;

        for (int i = 0; i < parcels.length; i++) {
            // Compute ceil(parcels[i] / speed) using integer arithmetic:
            // ceil(a / b) = (a + b - 1) / b
            //
            // We cast to long before addition to keep the arithmetic safe and explicit.
            long timeForCurrentBatch = ((long) parcels[i] + speed - 1L) / speed;

            // Add the current batch's processing time to the total elapsed time.
            elapsedTime += timeForCurrentBatch;

            // The i-th batch must be fully completed by deadlines[i].
            // If we exceed that deadline, this speed fails immediately.
            if (elapsedTime > deadlines[i]) {
                return false;
            }
        }

        // If we never violated any deadline, the speed is feasible.
        return true;
    }

    /**
     * Demonstrates the solution using the sample inputs from the problem statement.
     *
     * @param args command-line arguments (not used)
     * @return nothing
     * Time complexity: O(n log M) across the demonstrated test cases
     * Space complexity: O(1), excluding input arrays
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        // Example 1
        int[] parcels1 = {8, 5, 10};
        int[] deadlines1 = {3, 5, 8};
        int result1 = solution.minimumConveyorSpeed(parcels1, deadlines1);
        System.out.println("Example 1 Result: " + result1); // Expected: 4

        // Example 2
        int[] parcels2 = {7, 7, 7};
        int[] deadlines2 = {1, 2, 2};
        int result2 = solution.minimumConveyorSpeed(parcels2, deadlines2);
        System.out.println("Example 2 Result: " + result2); // Expected: -1

        // Additional small sanity checks

        // Single batch: speed must be enough to finish by deadline.
        int[] parcels3 = {10};
        int[] deadlines3 = {2};
        int result3 = solution.minimumConveyorSpeed(parcels3, deadlines3);
        System.out.println("Single Batch Result: " + result3); // Expected: 5

        // Every batch can take exactly 1 minute at speed = max parcel size.
        int[] parcels4 = {3, 9, 2, 8};
        int[] deadlines4 = {1, 2, 3, 4};
        int result4 = solution.minimumConveyorSpeed(parcels4, deadlines4);
        System.out.println("Tight Deadlines Result: " + result4); // Expected: 9
    }
}