"""
Title: Longest Delivery Streak With At Most K Wrong Zones

Problem Description:
A courier company records the zone label for each package delivered during a day.
The array zones represents the delivery zones in chronological order, and each value
is a capital letter such as 'A', 'B', or 'C'.

The operations team wants to measure how long a courier can appear to be consistently
serving one zone if they are allowed to excuse up to k mistakes inside a contiguous
time span. A mistake is any delivery in the chosen span whose zone label does not
match the dominant zone you decide to treat as the intended zone for that span.

Your task is to return the length of the longest contiguous subarray that can be
turned into a segment of identical zone labels by changing at most k elements.

In other words, choose a contiguous window and a single target zone label for that
window. If the number of elements in the window that are different from the target
label is at most k, then the window is valid. Find the maximum possible window length.

Constraints:
- 1 <= zones.length <= 100000
- 0 <= k <= zones.length
- zones[i] is an uppercase English letter

Example 1:
Input: zones = ["A","B","A","A","C","A","A"], k = 1
Output: 5

Example 2:
Input: zones = ["D","D","E","D","F","D","D","D"], k = 2
Output: 8
"""

from typing import Dict, List


class Solution:
    def longest_delivery_streak(self, zones: List[str], k: int) -> int:
        """
        Find the length of the longest contiguous subarray that can be converted
        into all the same zone label by changing at most k elements.

        Args:
            zones: A list of uppercase zone labels in chronological order.
            k: Maximum number of allowed changes inside the chosen window.

        Returns:
            The maximum valid window length.

        Time Complexity:
            O(n), where n is the length of zones.
            Each element is added to the sliding window once and removed at most once.

        Space Complexity:
            O(1) in practice, because there are at most 26 uppercase English letters.
            More generally, O(m), where m is the number of distinct labels in the window.
        """
        # This dictionary stores how many times each zone label appears
        # inside the current sliding window [left, right].
        #
        # Example:
        # If the current window is ["A", "B", "A", "A"],
        # then counts might be {"A": 3, "B": 1}.
        counts: Dict[str, int] = {}

        # left is the starting index of the current window.
        left: int = 0

        # max_freq stores the highest frequency of any single zone label
        # we have seen in the current window expansion process.
        #
        # Why do we track this?
        # Suppose the current window length is window_size.
        # If the most common label appears max_freq times,
        # then the number of elements we would need to change to make
        # the whole window identical is:
        #
        #     window_size - max_freq
        #
        # If that value is <= k, then the window is valid.
        max_freq: int = 0

        # best stores the maximum valid window length found so far.
        best: int = 0

        # We expand the window by moving right from 0 to len(zones) - 1.
        for right, zone in enumerate(zones):
            # Add the new zone at index right into the frequency map.
            counts[zone] = counts.get(zone, 0) + 1

            # Update max_freq if this zone now becomes the most frequent
            # label in the current window.
            #
            # Important note:
            # We do NOT decrease max_freq when shrinking the window.
            # This is a standard optimization for this problem.
            #
            # Why is that still correct?
            # Because max_freq being slightly "stale" can only make the window
            # appear more valid than it really is, but it never causes us to miss
            # the correct maximum answer. The sliding window logic still guarantees
            # the final best length is correct in O(n) time.
            max_freq = max(max_freq, counts[zone])

            # Current window size is from left to right inclusive.
            window_size: int = right - left + 1

            # If the number of non-dominant elements is greater than k,
            # then this window cannot be made uniform with at most k changes.
            #
            # Required changes = window_size - max_freq
            #
            # So while the window is invalid, shrink it from the left.
            while window_size - max_freq > k:
                # Remove the leftmost element from the window count,
                # because we are about to move left forward.
                left_zone: str = zones[left]
                counts[left_zone] -= 1

                # Move the left boundary rightward to shrink the window.
                left += 1

                # Recompute the current window size after shrinking.
                window_size = right - left + 1

            # At this point, the window is valid under the sliding window rule,
            # so update the best answer if this window is larger.
            best = max(best, window_size)

        return best


if __name__ == "__main__":
    solution = Solution()

    # Example 1
    # zones = ["A","B","A","A","C","A","A"], k = 1
    #
    # A valid best window is ["A","A","C","A","A"] with target 'A':
    # only "C" needs to change, so 1 change is enough.
    # Length = 5
    zones1: List[str] = ["A", "B", "A", "A", "C", "A", "A"]
    k1: int = 1
    result1: int = solution.longest_delivery_streak(zones1, k1)
    print("Example 1 Result:", result1)  # Expected: 5

    # Example 2
    # zones = ["D","D","E","D","F","D","D","D"], k = 2
    #
    # Change 'E' and 'F' to 'D', and the whole array becomes all 'D'.
    # Length = 8
    zones2: List[str] = ["D", "D", "E", "D", "F", "D", "D", "D"]
    k2: int = 2
    result2: int = solution.longest_delivery_streak(zones2, k2)
    print("Example 2 Result:", result2)  # Expected: 8

    # Additional beginner-friendly checks
    zones3: List[str] = ["A"]
    k3: int = 0
    result3: int = solution.longest_delivery_streak(zones3, k3)
    print("Single Element Result:", result3)  # Expected: 1

    zones4: List[str] = ["A", "B", "C", "D"]
    k4: int = 2
    result4: int = solution.longest_delivery_streak(zones4, k4)
    print("All Different With Two Changes Result:", result4)  # Expected: 3