"""
Title: Longest Whiteboard Session With At Most One Marker Color Change

Problem Description:
A classroom app records the marker color used during each minute of a teacher’s
whiteboard session. The log is represented by a string `colors`, where each
character is either 'B' for black marker or 'R' for red marker.

The teacher wants to find the longest continuous time interval that can be made
entirely one color if they are allowed to change the marker color in at most
one recorded minute.

Your task is to return the length of the longest contiguous substring that can
become all 'B' or all 'R' after changing at most one character.

A substring must be contiguous. If the string is empty, the answer is 0.

Constraints:
- 0 <= colors.length <= 100000
- colors[i] is either 'B' or 'R'

Examples:
1. colors = "BBRBBB"
   Output: 6
   Explanation: By changing the single 'R' to 'B', the entire string becomes
   all black, so the longest valid interval has length 6.

2. colors = "RBRRBR"
   Output: 4
   Explanation: One valid choice is the substring "RBRR". Changing the second
   character from 'B' to 'R' makes it uniform, so the answer is 4.
"""

from typing import List


class Solution:
    def longest_with_one_change_for_target(self, colors: str, target: str) -> int:
        """
        Find the longest substring that can be turned into one chosen target color
        by changing at most one character.

        Args:
            colors: A string containing only 'B' and 'R'.
            target: The color we want the whole window to become ('B' or 'R').

        Returns:
            The maximum length of a contiguous substring that can become all
            `target` after changing at most one character.

        Time complexity:
            O(n), where n is the length of colors.

        Space complexity:
            O(1), because only a few integer variables are used.
        """
        # `left` is the starting index of our current sliding window.
        # The window will always represent a substring that is currently valid:
        # it contains at most one character that is NOT equal to `target`.
        left: int = 0

        # `non_target_count` stores how many characters inside the current window
        # are different from `target`.
        #
        # Why do we track this?
        # Because if we want the whole window to become `target`, then every
        # character already equal to `target` is fine, and every different
        # character would need to be changed.
        #
        # Since we are allowed to change at most one character, the window is
        # valid only when `non_target_count <= 1`.
        non_target_count: int = 0

        # `best` stores the maximum valid window length seen so far.
        best: int = 0

        # We expand the window one character at a time using `right`.
        for right in range(len(colors)):
            # If the new character is not the target color, then this is one
            # mismatch that would need to be changed.
            if colors[right] != target:
                non_target_count += 1

            # If the window now contains more than one mismatch, it is invalid.
            # We must shrink it from the left until it becomes valid again.
            #
            # This is the core sliding window idea:
            # - Expand right to include more characters.
            # - If the rule is broken, move left forward until the rule is fixed.
            while non_target_count > 1:
                # Before moving `left`, check whether the character leaving the
                # window was a mismatch. If yes, we reduce the mismatch count.
                if colors[left] != target:
                    non_target_count -= 1

                # Move the left boundary rightward to shrink the window.
                left += 1

            # At this point, the window [left, right] is valid:
            # it contains at most one non-target character.
            current_length: int = right - left + 1

            # Update the best answer if this valid window is larger.
            if current_length > best:
                best = current_length

        return best

    def longest_uniform_session(self, colors: str) -> int:
        """
        Return the longest contiguous substring that can become all 'B' or all 'R'
        after changing at most one character.

        Args:
            colors: A string containing only 'B' and 'R'.

        Returns:
            The maximum valid substring length. Returns 0 for an empty string.

        Time complexity:
            O(n), where n is the length of colors.
            We run two linear sliding-window passes: one targeting 'B' and one
            targeting 'R'. O(2n) simplifies to O(n).

        Space complexity:
            O(1), because only a constant amount of extra space is used.
        """
        # Handle the empty string explicitly for clarity and beginner-friendliness.
        if not colors:
            return 0

        # Compute the best window if we want everything to become 'B'.
        # In that case, the window may contain at most one 'R'.
        best_all_black: int = self.longest_with_one_change_for_target(colors, 'B')

        # Compute the best window if we want everything to become 'R'.
        # In that case, the window may contain at most one 'B'.
        best_all_red: int = self.longest_with_one_change_for_target(colors, 'R')

        # The final answer is the better of the two possibilities.
        return max(best_all_black, best_all_red)


if __name__ == "__main__":
    solution = Solution()

    sample_inputs: List[str] = [
        "BBRBBB",   # Expected: 6
        "RBRRBR",   # Expected: 4
        "",         # Expected: 0
        "B",        # Expected: 1
        "R",        # Expected: 1
        "BR",       # Expected: 2
        "BRBRB",    # Additional test
    ]

    for colors in sample_inputs:
        result = solution.longest_uniform_session(colors)
        print(f"colors = {colors!r} -> longest valid interval = {result}")