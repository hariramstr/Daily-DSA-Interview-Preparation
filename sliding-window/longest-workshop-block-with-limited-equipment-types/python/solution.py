"""
Title: Longest Workshop Block With Limited Equipment Types

Problem Description:
A training center records the type of equipment used in each minute of a workshop.
You are given an array `equipment`, where `equipment[i]` is a string representing
the equipment used during minute `i` (for example, "laptop", "tablet", "camera").

The instructor wants to find the longest continuous block of time that is easy to
supervise, meaning that the block uses at most `k` distinct equipment types.

Return the length of the longest contiguous subarray of `equipment` that contains
no more than `k` distinct strings.

This is a realistic streaming-style problem: you are not allowed to reorder the
minutes, and only continuous time blocks count. If `k` is 0, then no equipment
type is allowed, so the answer is 0. If the same equipment type appears many times,
it only counts once toward the distinct-type limit.

Constraints:
- 1 <= equipment.length <= 100000
- 0 <= k <= equipment.length
- 1 <= equipment[i].length <= 20
- equipment[i] consists of lowercase English letters

Example 1:
Input: equipment = ["camera","laptop","camera","tablet","camera","laptop"], k = 2
Output: 3
Explanation:
One valid longest block is ["camera","laptop","camera"].
Any longer block would contain 3 distinct types: camera, laptop, and tablet.

Example 2:
Input: equipment = ["drill","drill","saw","saw","saw","meter","drill"], k = 2
Output: 5
Explanation:
The longest valid block is ["drill","drill","saw","saw","saw"], which uses only
2 distinct equipment types.
"""

from typing import Dict, List


class Solution:
    def longest_workshop_block(self, equipment: List[str], k: int) -> int:
        """
        Find the length of the longest contiguous subarray containing at most
        k distinct equipment types.

        Args:
            equipment: A list of strings where each string is the equipment type
                used at a particular minute.
            k: The maximum number of distinct equipment types allowed in the block.

        Returns:
            The length of the longest valid contiguous block.

        Time complexity:
            O(n), where n is the length of equipment.
            Each element is added to the window once and removed from the window
            at most once.

        Space complexity:
            O(k) in the typical sliding-window sense for the frequency map of
            elements inside the current window. In the worst case, the map can
            temporarily hold up to the number of distinct items seen in the window,
            but it is always managed to maintain at most k distinct items after
            shrinking.
        """
        # Special case:
        # If k is 0, we are not allowed to include any equipment type at all.
        # That means no non-empty subarray can be valid, so the answer must be 0.
        if k == 0:
            return 0

        # This dictionary will store the frequency of each equipment type
        # currently inside our sliding window.
        #
        # Example:
        # If the current window is ["camera", "laptop", "camera"],
        # then counts would be:
        # {
        #     "camera": 2,
        #     "laptop": 1
        # }
        #
        # Why use a dictionary?
        # - We need to quickly increase/decrease counts as the window grows/shrinks.
        # - We also need to know how many distinct equipment types are in the window.
        counts: Dict[str, int] = {}

        # `left` is the left boundary of the sliding window.
        # The right boundary will be controlled by the loop variable `right`.
        left: int = 0

        # This will store the best (maximum) valid window length found so far.
        max_length: int = 0

        # We expand the window one step at a time by moving `right` from left to right.
        for right in range(len(equipment)):
            # The new equipment type entering the window from the right side.
            current_equipment: str = equipment[right]

            # Add this equipment type to the frequency map.
            # If it is not already present, start its count at 0, then add 1.
            counts[current_equipment] = counts.get(current_equipment, 0) + 1

            # At this point, the window is equipment[left:right+1].
            #
            # However, after adding the new item, the window may now contain
            # more than k distinct equipment types, which makes it invalid.
            #
            # So we must shrink the window from the left until it becomes valid again.
            while len(counts) > k:
                # Identify the equipment type that is leaving the window.
                left_equipment: str = equipment[left]

                # Decrease its frequency because it is no longer fully inside the window.
                counts[left_equipment] -= 1

                # If its count becomes 0, that means this equipment type is no longer
                # present anywhere in the current window.
                #
                # We remove it from the dictionary entirely so that:
                # - len(counts) correctly reflects the number of distinct types
                # - the window can eventually become valid again
                if counts[left_equipment] == 0:
                    del counts[left_equipment]

                # Move the left boundary one step to the right,
                # effectively shrinking the window.
                left += 1

            # After the while-loop finishes, the window is guaranteed to be valid:
            # it contains at most k distinct equipment types.
            #
            # Now compute the current window length.
            current_length: int = right - left + 1

            # If this valid window is longer than any previously seen valid window,
            # update our answer.
            if current_length > max_length:
                max_length = current_length

        # Once we have processed all positions as the right boundary,
        # max_length contains the answer.
        return max_length


if __name__ == "__main__":
    solution = Solution()

    # Example 1
    equipment_1: List[str] = ["camera", "laptop", "camera", "tablet", "camera", "laptop"]
    k_1: int = 2
    result_1: int = solution.longest_workshop_block(equipment_1, k_1)
    print("Example 1 Result:", result_1)  # Expected: 3

    # Example 2
    equipment_2: List[str] = ["drill", "drill", "saw", "saw", "saw", "meter", "drill"]
    k_2: int = 2
    result_2: int = solution.longest_workshop_block(equipment_2, k_2)
    print("Example 2 Result:", result_2)  # Expected: 5

    # Additional edge case: k = 0
    equipment_3: List[str] = ["camera", "camera", "tablet"]
    k_3: int = 0
    result_3: int = solution.longest_workshop_block(equipment_3, k_3)
    print("Edge Case Result:", result_3)  # Expected: 0