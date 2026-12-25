"""
Title: Minimum Warmup Speed for Sequential 3D Print Jobs

Problem Description:
A manufacturing lab runs a single 3D printer that must complete n print jobs in the given order.
Job i contains layers[i] layers and has a deadline deadline[i] measured in minutes from time 0.

The printer works at a constant integer speed s, meaning it can print s layers per minute.
However, each job also requires a warmup period before printing starts. If a job has w layers,
its warmup time is ceil(w / s) minutes, because larger jobs need more calibration at slower speeds.
After warmup, the actual printing time is also ceil(w / s) minutes. The next job cannot begin
warmup until the previous job has fully finished.

We must find the minimum integer speed s such that all jobs can be completed on or before their
respective deadlines when processed sequentially. If no speed can satisfy the deadlines even for
very large values, return -1.

Formally:
For each job i, if the cumulative elapsed time after finishing job i is T[i], then T[i] must be
<= deadline[i]. Each job contributes 2 * ceil(layers[i] / s) minutes to the cumulative time.

Constraints:
- 1 <= n <= 200000
- 1 <= layers[i] <= 10^12
- 1 <= deadline[i] <= 10^18
- Jobs must be processed in the given order
- Return the minimum integer s >= 1, or -1 if impossible

Key observation:
For a fixed speed s, the total time for each job is:
    2 * ceil(layers[i] / s)
As s increases, this value never increases. Therefore, feasibility is monotonic:
- If a speed s works, then any larger speed also works.
This makes binary search on the answer possible.
"""

from typing import List


class Solution:
    def _can_finish(self, layers: List[int], deadline: List[int], speed: int) -> bool:
        """
        Check whether all jobs can be completed by their deadlines at the given speed.

        Args:
            layers: List where layers[i] is the number of layers in job i.
            deadline: List where deadline[i] is the deadline for job i.
            speed: Candidate printer speed in layers per minute.

        Returns:
            True if all jobs finish on or before their deadlines, otherwise False.

        Time complexity:
            O(n), because we scan through the jobs once.

        Space complexity:
            O(1), because we use only a few variables regardless of input size.
        """
        # This variable stores the total elapsed time after processing jobs one by one.
        # We start at time 0 before any warmup or printing has happened.
        elapsed_time: int = 0

        # We process jobs strictly in the given order, because the problem states
        # that the printer must complete them sequentially and cannot reorder them.
        for i in range(len(layers)):
            # Compute ceil(layers[i] / speed) using integer arithmetic.
            #
            # Why use this formula?
            #   ceil(a / b) can be computed as (a + b - 1) // b for positive integers.
            #
            # This avoids floating-point arithmetic, which is both slower and can
            # introduce precision issues for very large values.
            one_phase_time: int = (layers[i] + speed - 1) // speed

            # Each job has:
            #   1) warmup time = ceil(layers[i] / speed)
            #   2) printing time = ceil(layers[i] / speed)
            #
            # So total time added by this job is exactly:
            #   2 * ceil(layers[i] / speed)
            elapsed_time += 2 * one_phase_time

            # As soon as the cumulative completion time exceeds the current job's deadline,
            # this speed is not feasible.
            #
            # Early stopping is important:
            # - It keeps the check efficient in practice.
            # - There is no need to simulate later jobs once one deadline is already missed.
            if elapsed_time > deadline[i]:
                return False

        # If we finish the loop without missing any deadline, then this speed works.
        return True

    def minimum_warmup_speed(self, layers: List[int], deadline: List[int]) -> int:
        """
        Find the minimum integer printer speed that allows all sequential jobs
        to finish by their deadlines.

        Args:
            layers: List where layers[i] is the number of layers in job i.
            deadline: List where deadline[i] is the deadline for job i.

        Returns:
            The minimum integer speed s >= 1 that satisfies all deadlines,
            or -1 if no speed can ever satisfy them.

        Time complexity:
            O(n log M), where M is the binary-search range for the speed.
            Here M is at most max(layers), so this is efficient for the constraints.

        Space complexity:
            O(1), excluding the input arrays.
        """
        # Basic input size check. The problem implies both lists correspond job-by-job,
        # so their lengths must match. If not, the input is invalid.
        if len(layers) != len(deadline):
            return -1

        n: int = len(layers)

        # If there are no jobs, speed 1 would trivially work.
        # The constraints say n >= 1, but handling this makes the method robust.
        if n == 0:
            return 1

        # Important impossibility check:
        #
        # Even with an arbitrarily large speed, for any job with positive layers:
        #   ceil(layers[i] / speed) >= 1
        # Therefore each job always needs at least:
        #   2 * 1 = 2 minutes
        #
        # So after finishing the first k jobs, the absolute best possible cumulative time
        # is at least 2 * k.
        #
        # If any deadline[i] < 2 * (i + 1), then even infinite speed cannot help,
        # because the first i+1 jobs cannot physically finish that early.
        for i in range(n):
            minimum_possible_completion: int = 2 * (i + 1)
            if deadline[i] < minimum_possible_completion:
                return -1

        # We now know the answer, if it exists, is finite.
        #
        # Why is max(layers) a valid upper bound?
        # If speed >= max(layers), then for every job:
        #   ceil(layers[i] / speed) = 1
        # so each job takes exactly 2 minutes, which is the minimum possible.
        #
        # Since we already checked that every deadline can accommodate these minimum
        # cumulative times, speed = max(layers) must be feasible.
        #
        # Therefore the answer lies in:
        #   [1, max(layers)]
        left: int = 1
        right: int = max(layers)

        # Standard binary search for the smallest feasible speed.
        #
        # Invariant:
        # - There exists at least one feasible speed in [left, right].
        # - We shrink the range until left == right, which will be the minimum feasible speed.
        while left < right:
            # Middle candidate speed.
            mid: int = (left + right) // 2

            # Check whether this speed is enough.
            if self._can_finish(layers, deadline, mid):
                # If mid works, try to find an even smaller working speed.
                right = mid
            else:
                # If mid does not work, all smaller speeds also fail
                # because lower speed means equal or larger job times.
                left = mid + 1

        # At loop end, left == right and points to the minimum feasible speed.
        return left


if __name__ == "__main__":
    solution = Solution()

    # Example 1
    # layers = [8, 5, 10], deadline = [6, 10, 18]
    # Expected output: 3
    #
    # Manual verification:
    # speed = 3
    # Job 0: 2 * ceil(8/3)  = 2 * 3 = 6, cumulative = 6  <= 6
    # Job 1: 2 * ceil(5/3)  = 2 * 2 = 4, cumulative = 10 <= 10
    # Job 2: 2 * ceil(10/3) = 2 * 4 = 8, cumulative = 18 <= 18
    #
    # speed = 2 fails:
    # Job 0: 2 * ceil(8/2)  = 8, cumulative = 8 > 6
    layers1: List[int] = [8, 5, 10]
    deadline1: List[int] = [6, 10, 18]
    result1: int = solution.minimum_warmup_speed(layers1, deadline1)
    print(result1)  # 3

    # Example 2
    # layers = [4, 4, 4], deadline = [1, 100, 100]
    # Expected output: -1
    #
    # Manual verification:
    # Even at extremely large speed, each job still needs:
    # warmup = 1 minute, printing = 1 minute, total = 2 minutes.
    # So the first job cannot finish by time 1.
    layers2: List[int] = [4, 4, 4]
    deadline2: List[int] = [1, 100, 100]
    result2: int = solution.minimum_warmup_speed(layers2, deadline2)
    print(result2)  # -1