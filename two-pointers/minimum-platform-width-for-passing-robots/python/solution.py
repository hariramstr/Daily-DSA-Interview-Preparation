"""
Title: Minimum Platform Width for Passing Robots

Problem Description:
A warehouse has robots moving along a straight corridor. The positions of the robots
are given in a sorted integer array positions, where positions[i] is the location
of the i-th robot. You want to place a temporary maintenance platform somewhere on
the corridor so that at least k robots can stand on it at the same time.

The platform is a continuous segment, and a robot can stand on it if its position
lies inside the segment, including the endpoints.

Return the minimum possible width of such a platform so that there exists some
segment covering at least k robots. The width of a segment from x to y is y - x.
If k is 1, the answer is 0 because a platform of zero width can cover a single robot.

This problem should be solved efficiently for large inputs. A common interview
approach is to use two pointers or a sliding window over the sorted positions.
For every possible right endpoint, adjust the left endpoint to maintain a window
containing exactly or at least k robots, then minimize the covered distance.

Constraints:
- 1 <= positions.length <= 200000
- -10^9 <= positions[i] <= 10^9
- positions is sorted in nondecreasing order
- 1 <= k <= positions.length

Example 1:
Input: positions = [1, 3, 4, 9, 10], k = 3
Output: 3

Example 2:
Input: positions = [-5, -2, 0, 7, 8, 12], k = 2
Output: 1
"""

from typing import List


class Solution:
    def minimum_platform_width(self, positions: List[int], k: int) -> int:
        """
        Compute the minimum width of a continuous segment that covers at least k robots.

        Because positions is already sorted, the best segment covering any chosen group
        of robots is simply from the leftmost robot in that group to the rightmost robot
        in that group. Therefore, for every consecutive block of k robots, we can compute
        the width as positions[i + k - 1] - positions[i] and take the minimum.

        Args:
            positions: Sorted list of robot positions on the corridor.
            k: Minimum number of robots the platform must cover.

        Returns:
            The minimum possible platform width.

        Time complexity:
            O(n), where n is the number of positions.

        Space complexity:
            O(1), ignoring input storage.
        """
        # If we only need to cover one robot, a zero-width platform placed exactly
        # at that robot's position is enough.
        if k == 1:
            return 0

        n: int = len(positions)

        # Initialize the answer with a very large value so that any real candidate
        # width we compute will be smaller.
        best_width: int = float("inf")

        # We use a sliding-window / two-pointer idea, but because the array is sorted
        # and we only care about windows containing exactly k robots, the left pointer
        # is determined directly by the right pointer (or vice versa).
        #
        # For each possible starting index `left`, the corresponding ending index
        # for a window of exactly k robots is `right = left + k - 1`.
        #
        # Why is checking exactly k robots enough when the problem says "at least k"?
        # Because if a segment covers more than k robots, then inside that larger set
        # there exists some consecutive subset of exactly k covered robots. The width
        # of that subset cannot be larger than the full segment. So the optimal answer
        # will always be achieved by some window of exactly k robots.
        for left in range(0, n - k + 1):
            # Determine the right boundary of the current window of exactly k robots.
            right: int = left + k - 1

            # Since positions is sorted, the smallest segment covering all robots
            # from index `left` to index `right` is simply:
            #   [positions[left], positions[right]]
            # and its width is:
            current_width: int = positions[right] - positions[left]

            # Keep the smallest width seen so far.
            if current_width < best_width:
                best_width = current_width

        return best_width

    def minPlatformWidth(self, positions: List[int], k: int) -> int:
        """
        Wrapper method using camelCase naming, often seen in interview platforms.

        Args:
            positions: Sorted list of robot positions.
            k: Minimum number of robots to cover.

        Returns:
            The minimum possible platform width.

        Time complexity:
            O(n), where n is the number of positions.

        Space complexity:
            O(1), ignoring input storage.
        """
        return self.minimum_platform_width(positions, k)


if __name__ == "__main__":
    solution = Solution()

    # Example 1:
    # positions = [1, 3, 4, 9, 10], k = 3
    # Windows of size 3:
    # [1, 3, 4]  -> width = 4 - 1 = 3
    # [3, 4, 9]  -> width = 9 - 3 = 6
    # [4, 9, 10] -> width = 10 - 4 = 6
    # Minimum = 3
    positions1: List[int] = [1, 3, 4, 9, 10]
    k1: int = 3
    result1: int = solution.minimum_platform_width(positions1, k1)
    print(f"Example 1 result: {result1}")  # Expected: 3

    # Example 2:
    # positions = [-5, -2, 0, 7, 8, 12], k = 2
    # Windows of size 2:
    # [-5, -2] -> width = 3
    # [-2, 0]  -> width = 2
    # [0, 7]   -> width = 7
    # [7, 8]   -> width = 1
    # [8, 12]  -> width = 4
    # Minimum = 1
    positions2: List[int] = [-5, -2, 0, 7, 8, 12]
    k2: int = 2
    result2: int = solution.minimum_platform_width(positions2, k2)
    print(f"Example 2 result: {result2}")  # Expected: 1

    # Additional simple check:
    # If k = 1, answer must be 0.
    positions3: List[int] = [5, 10, 15]
    k3: int = 1
    result3: int = solution.minimum_platform_width(positions3, k3)
    print(f"Additional example result: {result3}")  # Expected: 0