"""
Title: Maximum Backup Window Before Battery Drain

Problem Description:
A storage appliance performs a sequence of backup tasks in a fixed order. The i-th task
takes time[i] minutes and consumes power[i] battery units per minute while it is running.

The appliance starts each backup session with a fully charged battery of capacity B units.
During one session, you must choose a contiguous block of tasks and run all of them
completely, one after another, without recharging in between.

The total battery consumed by a chosen block from index l to r is:

    sum(time[k] * power[k]) for all l <= k <= r

Your goal is to determine the maximum number of consecutive tasks that can be completed
in a single session without exceeding the battery capacity B.

Return the largest integer L such that there exists at least one contiguous subarray of
length L whose total energy consumption is at most B.

Constraints:
- 1 <= n == time.length == power.length <= 200000
- 1 <= time[i], power[i] <= 100000
- 1 <= B <= 10^18
- The answer always fits in a 32-bit signed integer

Expected approach:
- Binary search on the answer L
- For each candidate length L, check whether any contiguous window of length L has
  total energy <= B
- Use prefix sums or a sliding window for an efficient feasibility check
"""


from typing import List


class Solution:
    def max_backup_window(self, time: List[int], power: List[int], battery: int) -> int:
        """
        Compute the maximum feasible number of consecutive tasks.

        This method first converts each task into its total energy cost:
        energy[i] = time[i] * power[i]

        Then it uses binary search on the answer:
        - If some window of length L fits within the battery, then every smaller length
          is also feasible.
        - If length L is not feasible, then every larger length is also not feasible.

        That monotonic property makes binary search valid.

        Args:
            time: List of task durations.
            power: List of per-minute battery consumption values.
            battery: Total battery capacity available for one session.

        Returns:
            The largest integer L such that at least one contiguous subarray of length L
            has total energy cost <= battery.

        Time complexity:
            O(n log n), where n is the number of tasks.

        Space complexity:
            O(n), due to the energy list and prefix sums.
        """
        n: int = len(time)

        # Build a direct energy array so the rest of the logic becomes simpler and clearer.
        # Each task contributes:
        #   time[i] * power[i]
        # battery units in total.
        energy: List[int] = [time[i] * power[i] for i in range(n)]

        # Prefix sums allow us to compute any window sum in O(1).
        #
        # prefix[i] will store the sum of energy[0:i], meaning:
        # - prefix[0] = 0
        # - prefix[1] = energy[0]
        # - prefix[2] = energy[0] + energy[1]
        # and so on.
        #
        # Then the sum of a window [left, right] inclusive is:
        #   prefix[right + 1] - prefix[left]
        prefix: List[int] = [0] * (n + 1)
        for i in range(n):
            prefix[i + 1] = prefix[i] + energy[i]

        # Binary search boundaries:
        # - length 0 is always feasible
        # - length n may or may not be feasible
        #
        # We search for the maximum feasible length.
        left: int = 0
        right: int = n

        while left < right:
            # We bias the midpoint upward so that when left and right are adjacent,
            # the search still makes progress toward the maximum feasible value.
            mid: int = (left + right + 1) // 2

            # Check whether there exists at least one window of size mid
            # whose total energy is <= battery.
            if self._can_run_window_of_length(mid, prefix, battery):
                # mid is feasible, so try to find a larger feasible length.
                left = mid
            else:
                # mid is not feasible, so the answer must be smaller.
                right = mid - 1

        return left

    def _can_run_window_of_length(self, length: int, prefix: List[int], battery: int) -> bool:
        """
        Check whether any contiguous subarray of the given length fits within the battery.

        This uses prefix sums so each window sum is computed in O(1).

        Args:
            length: Candidate window length to test.
            prefix: Prefix sum array of task energies.
            battery: Maximum allowed total energy.

        Returns:
            True if at least one window of size `length` has sum <= battery, else False.

        Time complexity:
            O(n), where n is the number of tasks.

        Space complexity:
            O(1) auxiliary space, excluding the provided prefix array.
        """
        # Length 0 is trivially feasible: choosing no tasks costs 0 energy.
        if length == 0:
            return True

        n: int = len(prefix) - 1

        # Slide over all windows of the requested size.
        #
        # For a window starting at index start and ending at start + length - 1,
        # the sum is:
        #   prefix[start + length] - prefix[start]
        #
        # If any such sum is <= battery, then this length is feasible.
        for start in range(0, n - length + 1):
            window_sum: int = prefix[start + length] - prefix[start]
            if window_sum <= battery:
                return True

        return False


if __name__ == "__main__":
    solution = Solution()

    # Example 1
    # time = [3,2,4,1]
    # power = [5,2,3,4]
    # energy = [15,4,12,4]
    # Windows of length 3:
    #   [15,4,12] = 31
    #   [4,12,4] = 20
    # Since 20 <= 23, length 3 is feasible.
    # Length 4 is 35, not feasible.
    # Therefore answer = 3.
    time1: List[int] = [3, 2, 4, 1]
    power1: List[int] = [5, 2, 3, 4]
    battery1: int = 23
    print(solution.max_backup_window(time1, power1, battery1))  # Expected: 3

    # Example 2
    # time = [7,1,2,6,3]
    # power = [1,8,2,1,3]
    # energy = [7,8,4,6,9]
    # Windows of length 3:
    #   7+8+4 = 19
    #   8+4+6 = 18
    #   4+6+9 = 19
    # None fit within 16.
    # Windows of length 2:
    #   7+8 = 15
    #   8+4 = 12
    #   4+6 = 10
    #   6+9 = 15
    # So answer = 2.
    time2: List[int] = [7, 1, 2, 6, 3]
    power2: List[int] = [1, 8, 2, 1, 3]
    battery2: int = 16
    print(solution.max_backup_window(time2, power2, battery2))  # Expected: 2