"""
Title: Longest Study Session With At Most K Topic Repeats

Problem Description:
You are given an array topics where topics[i] is the topic ID of the i-th problem
a student solved during a single study day. The student wants to extract one
contiguous study session that feels focused, meaning no single topic appears too
many times within that chosen block.

Given the array topics and an integer k, return the length of the longest
contiguous subarray such that every distinct topic appears at most k times inside
that subarray.

A contiguous subarray represents one uninterrupted study session. If a topic
appears more than k times in the current session, that session is considered
unfocused and is not valid. Your task is to find the maximum possible length of a
valid session.

This problem is designed for an efficient sliding window solution. A brute-force
approach that checks all subarrays will be too slow for the largest inputs.

Constraints:
- 1 <= topics.length <= 200000
- 1 <= topics[i] <= 1000000000
- 1 <= k <= topics.length

Example 1:
Input: topics = [4,1,4,2,4,1,2,2], k = 2
Output: 5

Example 2:
Input: topics = [7,7,7,3,3,2,2,2,2], k = 2
Output: 5
"""

from typing import Dict, List


class Solution:
    def longest_study_session(self, topics: List[int], k: int) -> int:
        """
        Find the length of the longest contiguous subarray where every distinct
        topic appears at most k times.

        Args:
            topics: A list of topic IDs representing the order of solved problems.
            k: The maximum allowed frequency for any single topic inside the window.

        Returns:
            The maximum length of a valid contiguous subarray.

        Time complexity:
            O(n), where n is the length of topics.
            Each element is added to the window once and removed at most once.

        Space complexity:
            O(m), where m is the number of distinct topic IDs currently tracked
            in the frequency dictionary. In the worst case this can be O(n).
        """
        # This dictionary stores how many times each topic appears
        # inside the current sliding window.
        #
        # Key   -> topic ID
        # Value -> frequency of that topic in the current window
        frequency: Dict[int, int] = {}

        # left marks the beginning of the current window.
        # We will expand the window by moving "right" forward,
        # and shrink the window by moving "left" forward when needed.
        left: int = 0

        # best_length stores the maximum valid window size found so far.
        best_length: int = 0

        # We iterate with "right" as the end of the sliding window.
        # At each step, we include topics[right] into the current window.
        for right, topic in enumerate(topics):
            # Add the current topic to the frequency map.
            # If it does not exist yet, start from 0.
            frequency[topic] = frequency.get(topic, 0) + 1

            # After adding the new topic, the window may become invalid.
            # The only topic that could have just broken the rule is the one
            # we just added, because all previous topics were already valid
            # before this step.
            #
            # If this topic now appears more than k times, we must shrink
            # the window from the left until its count becomes valid again.
            while frequency[topic] > k:
                # Identify the topic leaving the window.
                left_topic: int = topics[left]

                # Decrease its frequency because we are moving the left edge
                # one step to the right, effectively removing topics[left].
                frequency[left_topic] -= 1

                # Move the left boundary forward to make the window smaller.
                left += 1

            # At this point, the window [left, right] is guaranteed to be valid:
            # every topic appears at most k times.
            #
            # Compute the current valid window length.
            current_length: int = right - left + 1

            # Update the best answer if this valid window is larger.
            if current_length > best_length:
                best_length = current_length

        # Return the largest valid window length found.
        return best_length

    def maxSubarrayLength(self, topics: List[int], k: int) -> int:
        """
        Compatibility wrapper using a common interview-style method name.

        Args:
            topics: A list of topic IDs.
            k: Maximum allowed frequency of any topic in the chosen subarray.

        Returns:
            The length of the longest valid contiguous subarray.

        Time complexity:
            O(n), where n is the length of topics.

        Space complexity:
            O(m), where m is the number of distinct topics tracked.
        """
        return self.longest_study_session(topics, k)


if __name__ == "__main__":
    solution = Solution()

    # Example 1
    topics_1: List[int] = [4, 1, 4, 2, 4, 1, 2, 2]
    k_1: int = 2
    result_1: int = solution.longest_study_session(topics_1, k_1)
    print("Example 1 Result:", result_1)  # Expected: 5

    # Example 2
    topics_2: List[int] = [7, 7, 7, 3, 3, 2, 2, 2, 2]
    k_2: int = 2
    result_2: int = solution.longest_study_session(topics_2, k_2)
    print("Example 2 Result:", result_2)  # Expected: 5

    # Additional quick checks
    topics_3: List[int] = [1, 2, 3, 4]
    k_3: int = 1
    result_3: int = solution.longest_study_session(topics_3, k_3)
    print("Additional Check 1:", result_3)  # Expected: 4

    topics_4: List[int] = [5, 5, 5, 5]
    k_4: int = 2
    result_4: int = solution.longest_study_session(topics_4, k_4)
    print("Additional Check 2:", result_4)  # Expected: 2