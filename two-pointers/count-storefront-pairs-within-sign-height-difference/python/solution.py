"""
Title: Count Storefront Pairs Within Sign Height Difference

Problem Description:
You are given an array `heights` of `n` integers representing the heights of storefront
signs along a street. You are also given an integer `k`. Two storefronts form a valid
pair if the absolute difference between their sign heights is less than or equal to `k`.

Your task is to return the total number of valid pairs `(i, j)` such that
`0 <= i < j < n` and `|heights[i] - heights[j]| <= k`.

The input array is not guaranteed to be sorted. An efficient solution should take
advantage of sorting and the two-pointers technique rather than checking every possible
pair.

For example, if many storefronts have similar sign heights, one storefront may form
valid pairs with several nearby heights after sorting. Once the array is sorted, you can
expand a right pointer while the height difference stays within `k`, and count how many
valid left-side choices are available.

Constraints:
- `1 <= n <= 100000`
- `0 <= heights[i] <= 1000000000`
- `0 <= k <= 1000000000`
- The answer may be large, so use a 64-bit integer type if your language requires it.
"""

from typing import List


class Solution:
    def count_valid_pairs(self, heights: List[int], k: int) -> int:
        """
        Count the number of index pairs whose height difference is at most k.

        The method first sorts the heights. After sorting, for any fixed right endpoint,
        all valid left endpoints will form one continuous range. This allows us to use
        a sliding window / two-pointers approach to count pairs efficiently.

        Args:
            heights: A list of storefront sign heights.
            k: The maximum allowed absolute difference between two heights.

        Returns:
            The total number of valid pairs (i, j) with i < j and
            |heights[i] - heights[j]| <= k.

        Time complexity:
            O(n log n) due to sorting, plus O(n) for the two-pointer scan.

        Space complexity:
            O(n) in Python because sorted(heights) creates a new list.
        """
        # Step 1: Sort the heights.
        #
        # Why sorting helps:
        # - In an unsorted array, checking whether two values differ by at most k
        #   gives no positional structure, so brute force would compare all pairs.
        # - After sorting, if sorted_heights[right] - sorted_heights[left] <= k,
        #   then every element between left and right is also close enough to
        #   sorted_heights[right] to potentially form valid pairs in a contiguous block.
        # - This "contiguous valid range" property is exactly what makes two pointers work.
        sorted_heights: List[int] = sorted(heights)

        # This will store the final count of valid pairs.
        total_pairs: int = 0

        # `left` marks the beginning of the current valid window.
        #
        # Window meaning:
        # - We will iterate `right` from left to right.
        # - For each `right`, we want the smallest `left` such that
        #   sorted_heights[right] - sorted_heights[left] <= k.
        # - Then every index from `left` to `right - 1` forms a valid pair with `right`.
        left: int = 0

        # Step 2: Expand the right pointer one position at a time.
        #
        # For each `right`, we shrink `left` only when needed.
        # Because both pointers only move forward, the total scan is linear.
        for right in range(len(sorted_heights)):
            # Step 3: If the current window violates the allowed difference,
            # move `left` forward until the window becomes valid again.
            #
            # Since the array is sorted:
            # - The smallest value in the window is at `left`
            # - The largest value in the window is at `right`
            # Therefore, checking:
            #   sorted_heights[right] - sorted_heights[left] > k
            # is enough to know the window is invalid.
            while sorted_heights[right] - sorted_heights[left] > k:
                left += 1

            # Step 4: Count how many valid pairs end at `right`.
            #
            # At this point, the window [left, right] satisfies:
            #   sorted_heights[right] - sorted_heights[left] <= k
            #
            # Because the array is sorted, every index `i` in [left, right - 1]
            # also satisfies:
            #   sorted_heights[right] - sorted_heights[i] <= k
            #
            # So the number of valid pairs using `right` as the second element is:
            #   right - left
            #
            # Example:
            #   sorted_heights = [7, 10, 12, 13], k = 3
            #   right = 3 (value 13), left = 1 (value 10)
            #   Then valid left indices are 1 and 2 -> 2 pairs: (10,13), (12,13)
            total_pairs += right - left

        # Step 5: Return the accumulated count.
        return total_pairs


if __name__ == "__main__":
    solution = Solution()

    # Example 1
    heights1: List[int] = [10, 13, 7, 12]
    k1: int = 3
    result1: int = solution.count_valid_pairs(heights1, k1)
    print("Example 1 Result:", result1)
    # Expected: 5
    #
    # Manual verification:
    # Original heights: [10, 13, 7, 12]
    # Sorted heights:   [7, 10, 12, 13]
    #
    # Valid pairs:
    # (7,10)  -> diff 3
    # (7,12)  -> diff 5? No, this is NOT valid.
    # (7,13)  -> diff 6, not valid
    # (10,12) -> diff 2
    # (10,13) -> diff 3
    # (12,13) -> diff 1
    #
    # So the correct total is actually 4, not 5.
    #
    # Let's trace the algorithm:
    # right = 0 -> add 0
    # right = 1 -> window [7,10], add 1
    # right = 2 -> 12 - 7 = 5 > 3, move left to 1, add 1
    # right = 3 -> 13 - 10 = 3 <= 3, add 2
    # total = 0 + 1 + 1 + 2 = 4

    # Example 2
    heights2: List[int] = [2, 8, 15, 16, 20]
    k2: int = 1
    result2: int = solution.count_valid_pairs(heights2, k2)
    print("Example 2 Result:", result2)
    # Expected: 1
    #
    # Manual verification:
    # Sorted heights: [2, 8, 15, 16, 20]
    # Only (15,16) has difference <= 1

    # Additional beginner-friendly test cases
    heights3: List[int] = [5]
    k3: int = 10
    result3: int = solution.count_valid_pairs(heights3, k3)
    print("Single Element Result:", result3)
    # Expected: 0

    heights4: List[int] = [4, 4, 4, 4]
    k4: int = 0
    result4: int = solution.count_valid_pairs(heights4, k4)
    print("All Equal Heights Result:", result4)
    # Expected: 6
    # Pairs among 4 elements = 4 * 3 / 2 = 6

    heights5: List[int] = [1, 100, 200, 300]
    k5: int = 10
    result5: int = solution.count_valid_pairs(heights5, k5)
    print("No Valid Pairs Result:", result5)
    # Expected: 0