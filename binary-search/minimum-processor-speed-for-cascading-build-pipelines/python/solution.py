"""
Title: Minimum Processor Speed for Cascading Build Pipelines

Problem Description:
A company runs a nightly build system with n software modules. Module i contains
buildUnits[i] units of work. All modules must be processed in the given order by
a single processor. The processor has an integer speed s, meaning it can complete
at most s units of work per minute.

The twist is that the build system is organized into at most k cascading pipeline
stages. Each stage must process a contiguous block of modules, and the time of a
stage is the sum over its modules of ceil(buildUnits[i] / s). The total nightly
build time is the maximum stage time among all chosen stages, because the company
provisions identical parallel workers for the stages and wants to balance the
slowest stage.

Your task is to find the minimum integer processor speed s such that it is possible
to partition the modules into at most k contiguous stages and guarantee that every
stage finishes within T minutes.

If no partition is needed, one stage containing all modules is allowed. A stage may
also contain a single module. You should return the smallest feasible speed.

Constraints:
- 1 <= n <= 200000
- 1 <= buildUnits[i] <= 10^12
- 1 <= k <= n
- 1 <= T <= 10^18
- The answer is guaranteed to exist

Example 1:
Input: buildUnits = [8, 5, 10, 7], k = 2, T = 7
Output: 3

Example 2:
The statement contains a correction note. For the corrected version:
Input: buildUnits = [15, 1, 1, 1, 15], k = 3, T = 4
Output: 4
"""

from typing import List


class Solution:
    def _stages_needed(self, build_units: List[int], speed: int, limit: int) -> int:
        """
        Compute how many contiguous stages are required if each stage is allowed
        to take at most `limit` minutes at the given processor `speed`.

        The method uses a greedy left-to-right scan:
        - Convert each module into its processing time at this speed:
          ceil(build_units[i] / speed)
        - Keep adding modules to the current stage while the total does not exceed
          `limit`
        - If adding the next module would exceed `limit`, start a new stage

        This greedy strategy is optimal for minimizing the number of stages because
        each stage is made as large as possible before opening the next one.

        Args:
            build_units: List of work units for each module.
            speed: Candidate processor speed being tested.
            limit: Maximum allowed time for any single stage.

        Returns:
            The minimum number of contiguous stages needed at this speed.
            If any single module alone exceeds `limit`, returns a value larger than
            any possible valid `k` by using float("inf") semantics via a large int.

        Time complexity:
            O(n), where n is the number of modules.

        Space complexity:
            O(1), excluding input storage.
        """
        stages: int = 1
        current_stage_time: int = 0

        for units in build_units:
            # Compute ceil(units / speed) using integer arithmetic.
            # This avoids floating-point operations and is exact even for large values.
            module_time: int = (units + speed - 1) // speed

            # If a single module already takes more than the allowed stage limit,
            # then this speed is immediately impossible, because every stage must
            # contain whole modules and cannot split one module across stages.
            if module_time > limit:
                return 10**30

            # If the current module still fits into the current stage, keep it there.
            # This is the greedy choice: pack as much as possible into the current
            # stage so that the total number of stages is minimized.
            if current_stage_time + module_time <= limit:
                current_stage_time += module_time
            else:
                # Otherwise, we must start a new stage beginning with this module.
                stages += 1
                current_stage_time = module_time

        return stages

    def _is_feasible(self, build_units: List[int], k: int, limit: int, speed: int) -> bool:
        """
        Check whether a given processor speed is feasible.

        A speed is feasible if we can partition the modules into at most `k`
        contiguous stages such that every stage finishes within `limit` minutes.

        Args:
            build_units: List of work units for each module.
            k: Maximum number of allowed contiguous stages.
            limit: Maximum allowed time per stage.
            speed: Candidate processor speed.

        Returns:
            True if the speed is feasible, otherwise False.

        Time complexity:
            O(n), where n is the number of modules.

        Space complexity:
            O(1), excluding input storage.
        """
        return self._stages_needed(build_units, speed, limit) <= k

    def minimum_processor_speed(self, build_units: List[int], k: int, t: int) -> int:
        """
        Find the minimum integer processor speed such that the modules can be split
        into at most `k` contiguous stages and every stage finishes within `t` minutes.

        The key observation is monotonicity:
        - If a speed `s` is feasible, then any larger speed is also feasible,
          because every module time ceil(build_units[i] / s) can only stay the same
          or decrease as `s` increases.
        - This monotonic property allows binary search on the answer.

        Binary search range:
        - Lower bound = 1
        - Upper bound = max(build_units)
          This upper bound is always sufficient because at speed max(build_units),
          every module takes at most 1 minute, so any stage time is simply the number
          of modules in that stage. Since the answer is guaranteed to exist and k <= n,
          a valid partition exists under the problem guarantee.

        Args:
            build_units: List of work units for each module.
            k: Maximum number of contiguous stages.
            t: Maximum allowed time for any stage.

        Returns:
            The smallest feasible integer speed.

        Time complexity:
            O(n log M), where:
            - n is the number of modules
            - M is max(build_units)

        Space complexity:
            O(1), excluding input storage.
        """
        # Binary search over processor speed.
        # We search for the smallest speed that passes the feasibility test.
        left: int = 1
        right: int = max(build_units)

        while left < right:
            # Standard midpoint calculation.
            mid: int = (left + right) // 2

            # If `mid` is feasible, then the answer is <= mid,
            # so we keep the left half including mid.
            if self._is_feasible(build_units, k, t, mid):
                right = mid
            else:
                # Otherwise, `mid` is too slow, so the answer must be > mid.
                left = mid + 1

        # At loop end, left == right and points to the minimum feasible speed.
        return left


if __name__ == "__main__":
    solution = Solution()

    # Example 1 from the statement.
    build_units_1: List[int] = [8, 5, 10, 7]
    k_1: int = 2
    t_1: int = 7
    result_1: int = solution.minimum_processor_speed(build_units_1, k_1, t_1)
    print(result_1)  # Expected: 3

    # Corrected Example 2 from the statement note.
    build_units_2: List[int] = [15, 1, 1, 1, 15]
    k_2: int = 3
    t_2: int = 4
    result_2: int = solution.minimum_processor_speed(build_units_2, k_2, t_2)
    print(result_2)  # Expected: 4