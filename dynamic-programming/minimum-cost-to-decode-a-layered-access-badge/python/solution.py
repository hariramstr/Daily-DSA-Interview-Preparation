"""
Title: Minimum Cost to Decode a Layered Access Badge

Problem Description:
A security team stores an access badge as a string `s` of length `n`, where each
character is an uppercase letter. The badge was generated in multiple encoding
layers. To recover the original badge, you must remove the entire string using a
sequence of decoding operations.

In one operation, you may choose any contiguous substring `s[l..r]` that is a
palindrome and remove it. The cost of removing that substring is equal to the
number of distinct characters inside that palindrome. After removal, the remaining
parts of the string are concatenated, and you may continue decoding the shorter
string.

Return the minimum total cost required to remove the entire string.

Important observations:
- We are not minimizing the number of operations.
- Removing some middle part can make two equal letters become adjacent later.
- That means the best strategy can depend on future merges created by earlier deletions.

Constraints:
- 1 <= n <= 300
- s[i] is an uppercase English letter
- Expected complexity is around O(n^3) or O(n^3 * alphabet)

Examples:
1) s = "ABCA"
   Output: 3
   One optimal strategy:
   - Remove "B" with cost 1 -> "ACA"
   - Remove "ACA" with cost 2
   Total = 3

2) s = "AABBA"
   Output: 2
   One optimal strategy:
   - Remove "BB" with cost 1 -> "AAA"
   - Remove "AAA" with cost 1
   Total = 2
"""

from typing import List


class Solution:
    def minimum_cost(self, s: str) -> int:
        """
        Compute the minimum total cost to remove the entire string.

        The key dynamic programming idea is to track not only a substring [l..r],
        but also how many copies of s[l] are already "attached" to its left due to
        previous deletions. This is a classic interval-DP pattern used when equal
        characters can be merged after deleting the middle.

        We define:
            dp(l, r, k) = minimum cost to remove substring s[l..r],
                          assuming there are already k extra copies of s[l]
                          immediately to the left that can be merged with s[l].

        Why this state works:
        - If we remove s[l] together with its k attached copies right now, the cost
          is simply the number of distinct letters in that palindrome block.
        - Since all attached copies are the same letter as s[l], that block contains
          only one distinct letter if we remove just those equal letters together.
          So removing that group costs 1.
        - More importantly, we may delay removing s[l] and first delete the middle
          between s[l] and some later equal character s[m]. Then s[l] can merge with
          s[m], increasing the attached-count and potentially reducing future cost.

        Args:
            s: The uppercase input string.

        Returns:
            The minimum total cost to remove all characters.

        Time complexity:
            O(n^3 * n) in the worst theoretical form due to state count and transitions,
            but with n <= 300 and strong memoization/compression of equal-prefix states,
            this interval DP is suitable for interview-scale inputs.

        Space complexity:
            O(n^3) in the worst case for memoization.
        """
        n: int = len(s)

        # Memoization table:
        # memo[l][r][k] is awkward to prebuild densely in Python because many states
        # are never visited. Instead, we use a dictionary-based cache through a nested
        # function and a manual dict for clarity and efficiency.
        memo: dict[tuple[int, int, int], int] = {}

        def dp(l: int, r: int, k: int) -> int:
            """
            Interval DP with carry count.

            Args:
                l: Left index of current substring.
                r: Right index of current substring.
                k: Number of extra copies of s[l] already merged to the left.

            Returns:
                Minimum cost to remove s[l..r] under this carry condition.

            Time complexity:
                Each state may scan m from l+1 to r, so O(n) transition work per state.

            Space complexity:
                Memoized recursion depth O(n), cache polynomial in number of states.
            """
            # Base case: empty substring costs nothing.
            if l > r:
                return 0

            key = (l, r, k)
            if key in memo:
                return memo[key]

            # Compression step:
            # If the substring starts with repeated equal letters, we can absorb them
            # into the carry count immediately.
            #
            # Example:
            #   s = "AAABC...", state dp(l, r, k)
            # We can rewrite it as dp(l+2, r, k+2) after skipping the first two extra A's,
            # because those A's are already adjacent to s[l] and can always be treated as
            # part of the same future merged group.
            #
            # This is a standard optimization that reduces the number of distinct states.
            original_l: int = l
            original_k: int = k
            while l + 1 <= r and s[l + 1] == s[l]:
                l += 1
                k += 1

            # If compression changed the state, we should use the compressed version
            # as the real state key for memoization.
            compressed_key = (l, r, k)
            if compressed_key in memo:
                memo[key] = memo[compressed_key]
                return memo[key]

            # Option 1:
            # Remove the current group consisting of:
            #   - s[l]
            #   - plus k attached equal letters
            #
            # Since all of them are the same character, this removal is a palindrome
            # with exactly 1 distinct character, so its cost is 1.
            #
            # Then we solve the remaining suffix [l+1..r].
            best: int = 1 + dp(l + 1, r, 0)

            # Option 2:
            # Try to merge s[l] with a later equal character s[m].
            #
            # If s[m] == s[l], then we can:
            #   1) Remove everything between them: s[l+1..m-1]
            #   2) This makes s[l] adjacent to s[m]
            #   3) Now s[m] effectively has one more equal character attached to its left
            #      (actually k+1 total including the carried group)
            #
            # So the total cost becomes:
            #   dp(l+1, m-1, 0) + dp(m, r, k+1)
            #
            # Notice we do NOT pay a separate cost for s[l] immediately, because we are
            # postponing its removal so it can be merged with s[m].
            for m in range(l + 1, r + 1):
                if s[m] == s[l]:
                    candidate: int = dp(l + 1, m - 1, 0) + dp(m, r, k + 1)
                    if candidate < best:
                        best = candidate

            memo[compressed_key] = best
            memo[key] = best
            return best

        return dp(0, n - 1, 0)


if __name__ == "__main__":
    solution = Solution()

    samples: List[str] = [
        "ABCA",
        "AABBA",
        "A",
        "AAAA",
        "ABCBA",
        "ABCCBA",
        "ABC",
    ]

    for sample in samples:
        result = solution.minimum_cost(sample)
        print(f"s = {sample!r}, minimum_cost = {result}")

    # Expected checks from the prompt:
    # "ABCA"  -> 3
    # "AABBA" -> 2