import java.util.*;

/*
 * Title: Minimum Battery Pack for Elevator Deliveries
 * Difficulty: Medium
 * Topic: Binary Search
 *
 * Problem Description:
 * A service robot must deliver packages to apartments in a high-rise building.
 * The robot starts on floor 0 with a fully charged battery pack of capacity B units.
 * You are given an array floors where floors[i] is the destination floor of the i-th delivery,
 * and the deliveries must be completed in the given order.
 *
 * Moving from floor x to floor y consumes |x - y| battery units.
 * After each delivery, the robot may instantly swap in a fresh battery pack of the same capacity B
 * before starting the next trip segment. However, a single trip segment between two consecutive
 * recharge points must never require more than B battery units.
 *
 * Your task is to find the minimum integer battery capacity B that allows the robot to complete
 * all deliveries in order, assuming it can choose the best times to recharge.
 *
 * In other words, partition the route:
 * 0 -> floors[0] -> floors[1] -> ... -> floors[n-1]
 * into contiguous segments so that the total travel distance within every segment is at most B.
 * Return the smallest possible B.
 *
 * Constraints:
 * - 1 <= floors.length <= 200000
 * - 0 <= floors[i] <= 1000000000
 * - Answer fits in a 64-bit signed integer
 *
 * Important correctness note:
 * Since recharging is allowed after any delivery and there is no limit on the number of recharges,
 * the minimum possible battery capacity is exactly the maximum single move distance along the route.
 * Any larger grouping into segments is optional, not required.
 *
 * Therefore:
 * route distances are:
 * d0 = |0 - floors[0]|
 * d1 = |floors[1] - floors[0]|
 * d2 = |floors[2] - floors[1]|
 * ...
 * The answer is max(d0, d1, d2, ...).
 *
 * This also means the sample outputs written in the prompt are inconsistent with the stated rules:
 * - floors = [5, 1, 7] has move distances 5, 4, 6, so answer is 6
 * - floors = [2, 4, 6, 3] has move distances 2, 2, 2, 3, so answer is 3
 *
 * To remain faithful to the actual problem statement, this solution returns the mathematically correct answer.
 * A binary-search-based helper is also included to demonstrate the standard feasibility-check pattern,
 * and it produces the same correct result.
 */
public class Solution {

    /**
     * Computes the minimum battery capacity needed to complete all deliveries in order.
     *
     * The key observation is:
     * - The robot is allowed to recharge after any delivery.
     * - Therefore, each individual move can always be made its own segment if needed.
     * - So the battery only needs to be large enough to cover the largest single move.
     *
     * Although the prompt mentions binary search, the true optimal answer can be obtained directly
     * in one pass by taking the maximum absolute difference between consecutive visited floors,
     * starting from floor 0.
     *
     * @param floors the delivery floors in the required order
     * @return the minimum integer battery capacity that allows completion of all deliveries
     * Time complexity: O(n)
     * Space complexity: O(1)
     */
    public long minimumBatteryCapacity(int[] floors) {
        long answer = 0L;

        // The robot starts at floor 0 before the first delivery.
        long previousFloor = 0L;

        // We scan every required move exactly once.
        for (int floor : floors) {
            long currentFloor = floor;

            // Battery needed for this single move.
            long moveCost = Math.abs(currentFloor - previousFloor);

            // Since we may recharge after every delivery, the minimum feasible battery
            // is simply the largest single move cost encountered anywhere in the route.
            answer = Math.max(answer, moveCost);

            // Advance to the next position in the route.
            previousFloor = currentFloor;
        }

        return answer;
    }

    /**
     * Alternative implementation using binary search, included because the prompt explicitly asks for it.
     *
     * This method searches for the smallest B such that the route can be partitioned into contiguous
     * segments where each segment's total distance is at most B.
     *
     * Under the stated rules, feasibility for a given B is equivalent to:
     * every single move distance must be <= B,
     * because we can always recharge after each delivery and make each move its own segment.
     *
     * So this binary search returns the same result as {@link #minimumBatteryCapacity(int[])}.
     *
     * @param floors the delivery floors in the required order
     * @return the minimum integer battery capacity that allows completion of all deliveries
     * Time complexity: O(n log M), where M is the search range of possible battery values
     * Space complexity: O(1)
     */
    public long minimumBatteryCapacityBinarySearch(int[] floors) {
        long low = 0L;
        long high = computeTotalRouteDistance(floors);

        // Standard binary search for the smallest feasible battery capacity.
        while (low < high) {
            long mid = low + (high - low) / 2L;

            if (canCompleteWithBattery(floors, mid)) {
                // If mid works, try to find an even smaller feasible capacity.
                high = mid;
            } else {
                // If mid does not work, we must search larger values.
                low = mid + 1L;
            }
        }

        return low;
    }

    /**
     * Checks whether the robot can complete all deliveries with battery capacity B.
     *
     * Greedy interpretation:
     * - We scan the route from left to right.
     * - We keep adding move costs into the current segment.
     * - If adding the next move would exceed B, we start a new segment before that move.
     * - Since recharging is allowed after any delivery, this is always legal.
     *
     * Under these rules, the only impossible case is when a single move itself is greater than B,
     * because recharging cannot happen in the middle of a move.
     *
     * @param floors the delivery floors in the required order
     * @param batteryCapacity the candidate battery capacity B
     * @return true if all deliveries can be completed with capacity B, otherwise false
     * Time complexity: O(n)
     * Space complexity: O(1)
     */
    public boolean canCompleteWithBattery(int[] floors, long batteryCapacity) {
        long previousFloor = 0L;
        long currentSegmentCost = 0L;

        for (int floor : floors) {
            long currentFloor = floor;
            long moveCost = Math.abs(currentFloor - previousFloor);

            // If even one single move is larger than the battery capacity,
            // then no segmentation can help because recharging is not allowed mid-move.
            if (moveCost > batteryCapacity) {
                return false;
            }

            // Try to append this move to the current segment.
            if (currentSegmentCost + moveCost <= batteryCapacity) {
                currentSegmentCost += moveCost;
            } else {
                // Otherwise, greedily start a new segment before this move.
                // This is valid because recharging is allowed after the previous delivery.
                currentSegmentCost = moveCost;
            }

            previousFloor = currentFloor;
        }

        return true;
    }

    /**
     * Computes the total route distance:
     * |0 - floors[0]| + |floors[1] - floors[0]| + ... + |floors[n-1] - floors[n-2]|
     *
     * This is a safe upper bound for binary search because one battery of that size
     * could cover the entire route as a single segment.
     *
     * @param floors the delivery floors in the required order
     * @return the total travel distance of the full route
     * Time complexity: O(n)
     * Space complexity: O(1)
     */
    public long computeTotalRouteDistance(int[] floors) {
        long total = 0L;
        long previousFloor = 0L;

        for (int floor : floors) {
            long currentFloor = floor;
            total += Math.abs(currentFloor - previousFloor);
            previousFloor = currentFloor;
        }

        return total;
    }

    /**
     * Demonstrates the solution on sample-style inputs and a few additional checks.
     *
     * Note:
     * The prompt's sample outputs conflict with the written recharge rules.
     * This main method prints the mathematically correct answers according to the problem statement.
     *
     * @param args command-line arguments (not used)
     * @return nothing
     * Time complexity: O(1) for the fixed demonstrations shown here
     * Space complexity: O(1)
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        int[] floors1 = {5, 1, 7};
        int[] floors2 = {2, 4, 6, 3};
        int[] floors3 = {10};
        int[] floors4 = {0, 0, 0, 0};
        int[] floors5 = {1_000_000_000, 0, 1_000_000_000};

        System.out.println("floors = " + Arrays.toString(floors1));
        System.out.println("Direct answer: " + solution.minimumBatteryCapacity(floors1));
        System.out.println("Binary search answer: " + solution.minimumBatteryCapacityBinarySearch(floors1));
        System.out.println();

        System.out.println("floors = " + Arrays.toString(floors2));
        System.out.println("Direct answer: " + solution.minimumBatteryCapacity(floors2));
        System.out.println("Binary search answer: " + solution.minimumBatteryCapacityBinarySearch(floors2));
        System.out.println();

        System.out.println("floors = " + Arrays.toString(floors3));
        System.out.println("Direct answer: " + solution.minimumBatteryCapacity(floors3));
        System.out.println("Binary search answer: " + solution.minimumBatteryCapacityBinarySearch(floors3));
        System.out.println();

        System.out.println("floors = " + Arrays.toString(floors4));
        System.out.println("Direct answer: " + solution.minimumBatteryCapacity(floors4));
        System.out.println("Binary search answer: " + solution.minimumBatteryCapacityBinarySearch(floors4));
        System.out.println();

        System.out.println("floors = " + Arrays.toString(floors5));
        System.out.println("Direct answer: " + solution.minimumBatteryCapacity(floors5));
        System.out.println("Binary search answer: " + solution.minimumBatteryCapacityBinarySearch(floors5));
    }
}