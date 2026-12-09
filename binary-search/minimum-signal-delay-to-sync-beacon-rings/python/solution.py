"""
Title: Minimum Signal Delay to Sync Beacon Rings

Problem Description:
You are given n circular beacon rings placed along a straight coastline. Ring i is
centered at position positions[i] and can broadcast a synchronization pulse after a
configurable signal delay. If the global delay is set to D, then ring i can directly
synchronize any ring whose center lies within distance powers[i] * D from it.

Synchronization is directional only through reachability: if ring A can reach ring B,
and ring B can reach ring C, then A can indirectly synchronize C. A network is
considered fully synchronized if there exists at least one starting ring from which
every other ring can be reached through a sequence of direct synchronizations.

Task:
Find the minimum non-negative integer delay D such that the beacon network becomes
fully synchronized.

Formally, for a chosen D, construct a directed graph where there is an edge i -> j if
|positions[i] - positions[j]| <= powers[i] * D and i != j. Return the smallest integer
D for which at least one node can reach all other nodes.

Constraints:
- 1 <= n <= 2 * 10^5
- 0 <= positions[i] <= 10^9
- positions is strictly increasing
- 1 <= powers[i] <= 10^9
- The answer fits in a 64-bit signed integer
"""

from bisect import bisect_left, bisect_right
from typing import List


class SegmentTreeMin:
    """Segment tree supporting range minimum queries.

    Args:
        values: Initial array of integers.

    Returns:
        None

    Time complexity:
        Build: O(n)
        Query: O(log n)

    Space complexity:
        O(n)
    """

    def __init__(self, values: List[int]) -> None:
        self.n: int = len(values)
        size: int = 1
        while size < self.n:
            size <<= 1
        self.size: int = size
        self.data: List[int] = [10**18] * (2 * size)

        for i, value in enumerate(values):
            self.data[size + i] = value

        for i in range(size - 1, 0, -1):
            self.data[i] = min(self.data[i << 1], self.data[i << 1 | 1])

    def query(self, left: int, right: int) -> int:
        """Return minimum value in inclusive range [left, right].

        Args:
            left: Left index.
            right: Right index.

        Returns:
            Minimum value in the range.

        Time complexity:
            O(log n)

        Space complexity:
            O(1) extra
        """
        if left > right:
            return 10**18

        left += self.size
        right += self.size
        result: int = 10**18

        while left <= right:
            if left & 1:
                result = min(result, self.data[left])
                left += 1
            if not (right & 1):
                result = min(result, self.data[right])
                right -= 1
            left >>= 1
            right >>= 1

        return result


class SegmentTreeMax:
    """Segment tree supporting range maximum queries.

    Args:
        values: Initial array of integers.

    Returns:
        None

    Time complexity:
        Build: O(n)
        Query: O(log n)

    Space complexity:
        O(n)
    """

    def __init__(self, values: List[int]) -> None:
        self.n: int = len(values)
        size: int = 1
        while size < self.n:
            size <<= 1
        self.size: int = size
        self.data: List[int] = [-1] * (2 * size)

        for i, value in enumerate(values):
            self.data[size + i] = value

        for i in range(size - 1, 0, -1):
            self.data[i] = max(self.data[i << 1], self.data[i << 1 | 1])

    def query(self, left: int, right: int) -> int:
        """Return maximum value in inclusive range [left, right].

        Args:
            left: Left index.
            right: Right index.

        Returns:
            Maximum value in the range.

        Time complexity:
            O(log n)

        Space complexity:
            O(1) extra
        """
        if left > right:
            return -1

        left += self.size
        right += self.size
        result: int = -1

        while left <= right:
            if left & 1:
                result = max(result, self.data[left])
                left += 1
            if not (right & 1):
                result = max(result, self.data[right])
                right -= 1
            left >>= 1
            right >>= 1

        return result


class Solution:
    def minimumSignalDelay(self, positions: List[int], powers: List[int]) -> int:
        """Find the minimum integer delay that makes the network fully synchronized.

        The key observation is monotonicity:
        - If a delay D works, then any larger delay also works.
        Therefore we can binary search on D.

        For a fixed D, each node i can directly reach a contiguous interval of indices
        because positions are sorted and reachability depends only on distance from
        positions[i]. Let that interval be [L[i], R[i]].

        Starting from any node, repeated propagation can only expand to a larger
        contiguous interval. We compute:
        - leftmost[i]: the farthest left index reachable from i by any number of steps
        - rightmost[i]: the farthest right index reachable from i by any number of steps

        Then node i can reach all nodes iff leftmost[i] == 0 and rightmost[i] == n - 1.

        Args:
            positions: Strictly increasing beacon positions.
            powers: Power multiplier for each beacon.

        Returns:
            Minimum non-negative integer delay.

        Time complexity:
            O(n log n log A), where A is the answer range

        Space complexity:
            O(n)
        """
        n: int = len(positions)

        if n <= 1:
            return 0

        def can_sync(delay: int) -> bool:
            """Check whether some beacon can reach all others with the given delay.

            Args:
                delay: Candidate global delay.

            Returns:
                True if the network can be fully synchronized from some start node,
                otherwise False.

            Time complexity:
                O(n log n)

            Space complexity:
                O(n)
            """
            # For each beacon i, compute the direct reach interval [left_reach[i], right_reach[i]].
            #
            # Because positions is sorted, all nodes within distance powers[i] * delay from
            # positions[i] form one contiguous block of indices.
            #
            # We use binary search over positions to find:
            # - the first index with position >= positions[i] - range
            # - the last index with position <= positions[i] + range
            left_reach: List[int] = [0] * n
            right_reach: List[int] = [0] * n

            for i in range(n):
                radius: int = powers[i] * delay
                left_pos: int = positions[i] - radius
                right_pos: int = positions[i] + radius

                left_reach[i] = bisect_left(positions, left_pos)
                right_reach[i] = bisect_right(positions, right_pos) - 1

            # We now compute transitive closure information in a compressed interval form.
            #
            # Important structural fact:
            # If from a currently reachable contiguous interval [a, b], we can use any node
            # inside that interval, then after one more wave of propagation the reachable set
            # is still contiguous:
            #   [ min(left_reach[k] for k in [a, b]),
            #     max(right_reach[k] for k in [a, b]) ]
            #
            # Repeating this process eventually stabilizes.
            #
            # To compute this efficiently for all i, we use two dynamic passes:
            #
            # 1) leftmost[i]:
            #    the smallest index reachable from i after unlimited propagation.
            #
            #    Recurrence idea:
            #    Since i can directly reach every node in [left_reach[i], i] on the left side,
            #    and each such node k can itself further expand left to leftmost[k],
            #    we have:
            #       leftmost[i] = min(leftmost[k] for k in [left_reach[i], i])
            #
            #    Because left_reach[i] <= i, this can be computed left-to-right if we have
            #    a segment tree over already computed leftmost values.
            leftmost: List[int] = [0] * n
            leftmost[0] = left_reach[0]

            # We build values incrementally, but segment tree is easiest if we prepare an array
            # and update it. Since our tree implementation is static, we instead exploit the fact
            # that leftmost[i] depends only on earlier indices and compute using a separate tree
            # built over the final array order by filling one by one in a simple iterative manner
            # with a custom static rebuild not possible. So we use a standard iterative DP with
            # a segment tree over the already known values by storing temporary values and querying
            # from a tree that we rebuild once? That would be too slow.
            #
            # Better approach:
            # We can compute leftmost using a segment tree initialized with +inf, and point updates.
            # To keep the code clean and beginner-friendly, we implement the point-update logic here
            # manually with a compact local structure.

            size_min: int = 1
            while size_min < n:
                size_min <<= 1
            seg_min: List[int] = [10**18] * (2 * size_min)

            def min_update(index: int, value: int) -> None:
                """Point update for the min segment tree."""
                pos: int = index + size_min
                seg_min[pos] = value
                pos >>= 1
                while pos:
                    seg_min[pos] = min(seg_min[pos << 1], seg_min[pos << 1 | 1])
                    pos >>= 1

            def min_query(left: int, right: int) -> int:
                """Range minimum query on inclusive interval [left, right]."""
                result: int = 10**18
                left += size_min
                right += size_min
                while left <= right:
                    if left & 1:
                        result = min(result, seg_min[left])
                        left += 1
                    if not (right & 1):
                        result = min(result, seg_min[right])
                        right -= 1
                    left >>= 1
                    right >>= 1
                return result

            for i in range(n):
                # Every node can at least directly reach left_reach[i].
                #
                # Additionally, any node k in [left_reach[i], i] is directly reachable from i,
                # so i can first go to k and then continue as far left as k can.
                #
                # Therefore the best left expansion is the minimum leftmost[k] over that range.
                if left_reach[i] == i:
                    leftmost[i] = i
                else:
                    leftmost[i] = min_query(left_reach[i], i)
                min_update(i, leftmost[i])

            # 2) rightmost[i]:
            #    the largest index reachable from i after unlimited propagation.
            #
            #    Symmetric recurrence:
            #       rightmost[i] = max(rightmost[k] for k in [i, right_reach[i]])
            #
            #    Since right_reach[i] >= i, we compute this from right to left.
            rightmost: List[int] = [0] * n

            size_max: int = 1
            while size_max < n:
                size_max <<= 1
            seg_max: List[int] = [-1] * (2 * size_max)

            def max_update(index: int, value: int) -> None:
                """Point update for the max segment tree."""
                pos: int = index + size_max
                seg_max[pos] = value
                pos >>= 1
                while pos:
                    seg_max[pos] = max(seg_max[pos << 1], seg_max[pos << 1 | 1])
                    pos >>= 1

            def max_query(left: int, right: int) -> int:
                """Range maximum query on inclusive interval [left, right]."""
                result: int = -1
                left += size_max
                right += size_max
                while left <= right:
                    if left & 1:
                        result = max(result, seg_max[left])
                        left += 1
                    if not (right & 1):
                        result = max(result, seg_max[right])
                        right -= 1
                    left >>= 1
                    right >>= 1
                return result

            for i in range(n - 1, -1, -1):
                # Symmetric logic to the leftmost computation.
                if right_reach[i] == i:
                    rightmost[i] = i
                else:
                    rightmost[i] = max_query(i, right_reach[i])
                max_update(i, rightmost[i])

            # Final check:
            # If there exists any node i whose transitive reach extends from index 0 to index n-1,
            # then starting from i we can reach every beacon.
            for i in range(n):
                if leftmost[i] == 0 and rightmost[i] == n - 1:
                    return True

            return False

        # Binary search for the minimum working delay.
        #
        # First, find an upper bound by doubling until it works.
        left: int = 0
        right: int = 1

        while not can_sync(right):
            right <<= 1

        # Standard lower-bound binary search on the monotone predicate can_sync(D).
        while left < right:
            mid: int = (left + right) // 2
            if can_sync(mid):
                right = mid
            else:
                left = mid + 1

        return left


if __name__ == "__main__":
    solution = Solution()

    positions1: List[int] = [0, 4, 9]
    powers1: List[int] = [2, 1, 3]
    result1: int = solution.minimumSignalDelay(positions1, powers1)
    print(result1)

    positions2: List[int] = [1, 3, 8, 14]
    powers2: List[int] = [1, 2, 1, 10]
    result2: int = solution.minimumSignalDelay(positions2, powers2)
    print(result2)