"""
Title: Minimum Cooldown Gap for Factory Machine Repairs

Problem Description:
A factory has n machines placed along a straight production line. The position of the
i-th machine is given by positions[i], where positions is sorted in strictly increasing
order. Some machines must be taken offline for emergency repair. You need to choose
exactly k machines to repair.

For safety reasons, any two repaired machines must be at least d units apart, where d
is the same for every chosen pair. Your task is to compute the largest possible integer
value of d such that it is still possible to choose exactly k machines satisfying this
spacing rule.

In other words, among all subsets of size k, maximize the minimum distance between any
two selected machine positions.

This is a decision-and-optimization problem: for a candidate distance d, determine
whether selecting k machines is feasible, then use that monotonicity to find the best
answer.

Return the maximum feasible integer d.

Constraints:
- 2 <= n <= 200000
- 2 <= k <= n
- 0 <= positions[i] <= 10^18
- positions is sorted in strictly increasing order
- The answer fits in a 64-bit signed integer

Example 1:
Input: positions = [1, 2, 8, 12, 17], k = 3
Output: 7

Example 2:
Input: positions = [0, 4, 7, 10, 14, 20], k = 4
Output: 4
"""

from typing import List


class Solution:
    def can_place_with_gap(self, positions: List[int], k: int, gap: int) -> bool:
        """
        Check whether it is possible to choose exactly k machine positions such that
        every chosen machine is at least 'gap' units away from the previously chosen one.

        Because positions is sorted, a greedy strategy is optimal:
        - Always choose the earliest possible machine first.
        - Then keep choosing the next earliest machine that is at least 'gap' away
          from the last chosen machine.

        Why this works:
        Choosing earlier machines leaves as much room as possible for future choices,
        so if this greedy process cannot place k machines, no other strategy can.

        Args:
            positions: Sorted list of machine positions.
            k: Number of machines that must be selected.
            gap: Candidate minimum required distance between selected machines.

        Returns:
            True if selecting k machines is feasible with this minimum gap, else False.

        Time complexity:
            O(n), where n is the number of positions.

        Space complexity:
            O(1), ignoring input storage.
        """
        # We always select the first machine because:
        # 1. It is the earliest available position.
        # 2. Picking it cannot hurt feasibility for a minimum-gap problem on sorted data.
        # 3. It maximizes the remaining space to the right for future selections.
        count_selected: int = 1
        last_selected_position: int = positions[0]

        # Scan through the remaining machines from left to right.
        # For each machine, decide whether it can be selected while respecting the gap.
        for current_position in positions[1:]:
            # If the current machine is far enough from the last selected one,
            # we can safely include it.
            if current_position - last_selected_position >= gap:
                count_selected += 1
                last_selected_position = current_position

                # Early exit:
                # As soon as we have selected k machines, the candidate gap is feasible.
                if count_selected >= k:
                    return True

        # If we finish scanning and still have fewer than k selections,
        # then this gap is too large to be feasible.
        return False

    def maximum_cooldown_gap(self, positions: List[int], k: int) -> int:
        """
        Compute the largest possible integer minimum distance between any two selected
        machine positions when choosing exactly k machines.

        This uses binary search on the answer:
        - If a gap 'd' is feasible, then every smaller gap is also feasible.
        - If a gap 'd' is not feasible, then every larger gap is also not feasible.
        This monotonic behavior makes binary search the correct tool.

        Search range:
        - Minimum possible answer: 0
        - Maximum possible answer: positions[-1] - positions[0]

        Args:
            positions: Sorted list of strictly increasing machine positions.
            k: Number of machines to select.

        Returns:
            The maximum feasible integer minimum gap.

        Time complexity:
            O(n log R), where:
            - n is the number of positions
            - R is positions[-1] - positions[0]

        Space complexity:
            O(1), ignoring input storage.
        """
        # The smallest possible minimum gap is 0.
        left: int = 0

        # The largest possible minimum gap cannot exceed the distance between
        # the leftmost and rightmost machine.
        right: int = positions[-1] - positions[0]

        # This variable stores the best feasible answer found so far.
        best_gap: int = 0

        # Standard binary search over the answer space.
        while left <= right:
            # Midpoint candidate gap.
            mid: int = left + (right - left) // 2

            # Decision step:
            # Check whether it is possible to pick k machines with at least 'mid' spacing.
            if self.can_place_with_gap(positions, k, mid):
                # If feasible, record it as a valid answer.
                best_gap = mid

                # Try to do even better by searching larger gaps.
                left = mid + 1
            else:
                # If not feasible, this gap is too large.
                # Search smaller gaps.
                right = mid - 1

        return best_gap

    def solve(self, positions: List[int], k: int) -> int:
        """
        Public wrapper method that returns the maximum feasible cooldown gap.

        Args:
            positions: Sorted list of strictly increasing machine positions.
            k: Number of machines to choose.

        Returns:
            The largest integer d such that exactly k machines can be chosen with
            pairwise spacing at least d.

        Time complexity:
            O(n log R), where R is the distance range.

        Space complexity:
            O(1), ignoring input storage.
        """
        return self.maximum_cooldown_gap(positions, k)


if __name__ == "__main__":
    solution = Solution()

    # Example 1
    positions_1: List[int] = [1, 2, 8, 12, 17]
    k_1: int = 3
    result_1: int = solution.solve(positions_1, k_1)
    print("Example 1 Result:", result_1)  # Expected: 7

    # Example 2
    positions_2: List[int] = [0, 4, 7, 10, 14, 20]
    k_2: int = 4
    result_2: int = solution.solve(positions_2, k_2)
    print("Example 2 Result:", result_2)  # Expected: 4

    # Additional quick sanity checks
    positions_3: List[int] = [0, 5]
    k_3: int = 2
    result_3: int = solution.solve(positions_3, k_3)
    print("Sanity Check 1 Result:", result_3)  # Expected: 5

    positions_4: List[int] = [1, 3, 6, 10, 15]
    k_4: int = 3
    result_4: int = solution.solve(positions_4, k_4)
    print("Sanity Check 2 Result:", result_4)  # One optimal answer: 5 (1, 6, 15) or 4 depending on set; actual max is 5