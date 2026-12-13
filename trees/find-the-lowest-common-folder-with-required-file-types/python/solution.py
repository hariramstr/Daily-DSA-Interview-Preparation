"""
Title: Find the Lowest Common Folder With Required File Types

Problem Description:
You are given the root of a file-system tree. Each node represents a folder and stores
a list of file types that appear directly inside that folder, such as ["pdf", "img", "txt"].
Child nodes represent subfolders. You are also given a list of required file types.

A folder is called complete if, within its entire subtree (the folder itself plus all
descendants), every required file type appears at least once. Your task is to return the
value of the deepest folder that is complete. If multiple complete folders exist at the
same deepest depth, return the one that appears first in a standard left-to-right DFS
traversal. If no folder is complete, return -1.

Implement a function that determines this folder efficiently.

A node has the structure:
- id: unique integer folder ID
- files: list of strings representing file types directly in that folder
- children: list of child folder nodes

Constraints:
- The number of folders is in the range [1, 10^5]
- The total number of file type entries across all folders is at most 2 * 10^5
- 1 <= requiredFileTypes.length <= 20
- Each file type string has length between 1 and 10
- Folder IDs are unique
- The tree is rooted and acyclic

Key idea:
Because the number of required file types is small (at most 20), we can map each required
file type to one bit in an integer bitmask.

For each folder:
- Build a bitmask for the required file types found directly in that folder.
- Recursively combine the masks from all children using bitwise OR.
- If the resulting subtree mask contains all required bits, then that folder is complete.

To satisfy the tie-breaking rule:
- We perform a standard left-to-right DFS.
- We only replace the current answer when we find a complete folder at a strictly deeper depth.
- If another complete folder is found at the same depth later, we do NOT replace it.
  This preserves the first folder encountered in DFS order.
"""

from __future__ import annotations

from dataclasses import dataclass, field
from typing import Dict, List, Optional, Tuple


@dataclass
class FolderNode:
    id: int
    files: List[str]
    children: List["FolderNode"] = field(default_factory=list)


class Solution:
    def find_lowest_common_folder(
        self, root: Optional[FolderNode], required_file_types: List[str]
    ) -> int:
        """
        Find the deepest folder whose subtree contains all required file types.

        The algorithm compresses the required file types into a bitmask.
        Each subtree returns a mask describing which required file types appear
        anywhere inside that subtree. A folder is complete if its subtree mask
        equals the full required mask.

        Tie-breaking:
        - Prefer greater depth.
        - If depths are equal, keep the first folder encountered in left-to-right DFS.

        Args:
            root: The root folder of the tree.
            required_file_types: List of required file type strings.

        Returns:
            The ID of the deepest complete folder, or -1 if no folder is complete.

        Time complexity:
            O(N + F), where:
            - N is the number of folders
            - F is the total number of file entries across all folders

        Space complexity:
            O(H + R), where:
            - H is the tree height due to recursion stack
            - R is the number of required file types
        """
        if root is None:
            return -1

        # Map each required file type to a unique bit position.
        # Example:
        # required_file_types = ["pdf", "img", "txt"]
        # bit_index = {"pdf": 0, "img": 1, "txt": 2}
        #
        # Then:
        # "pdf" -> 001
        # "img" -> 010
        # "txt" -> 100
        #
        # This lets us represent a set of present required file types using one integer.
        bit_index: Dict[str, int] = {
            file_type: index for index, file_type in enumerate(required_file_types)
        }

        # This mask has all required bits set to 1.
        # If there are k required file types, then:
        # full_mask = (1 << k) - 1
        #
        # Example:
        # k = 3 -> full_mask = 111 (binary) = 7
        full_mask: int = (1 << len(required_file_types)) - 1

        # These variables track the best answer found so far.
        # best_depth starts at -1 so any valid complete folder at depth >= 0 can replace it.
        best_depth: int = -1
        best_id: int = -1

        def dfs(node: FolderNode, depth: int) -> int:
            """
            Perform a post-order DFS and return the subtree bitmask for this node.

            The returned mask indicates which required file types appear in the
            subtree rooted at the current node.

            Args:
                node: Current folder node.
                depth: Depth of the current node from the root.

            Returns:
                Bitmask of required file types present in this subtree.

            Time complexity:
                O(size of subtree + total file entries in subtree)

            Space complexity:
                O(H) recursion stack, where H is the subtree height
            """
            nonlocal best_depth, best_id

            # Start with the file types that appear directly in this folder.
            # We only care about file types that are in the required set.
            subtree_mask: int = 0

            # Process files directly inside the current folder.
            # For each file type:
            # - If it is required, set its corresponding bit in subtree_mask.
            #
            # Example:
            # required = ["pdf", "img"]
            # current files = ["log", "pdf"]
            # subtree_mask becomes 01
            for file_type in node.files:
                if file_type in bit_index:
                    subtree_mask |= 1 << bit_index[file_type]

            # Visit children from left to right.
            # This order is important because the problem says that if multiple
            # complete folders exist at the same deepest depth, we must return
            # the one that appears first in standard left-to-right DFS traversal.
            #
            # By traversing children in their given order and only updating the
            # answer when we find a STRICTLY deeper complete folder, the first
            # complete folder at any depth is preserved automatically.
            for child in node.children:
                child_mask: int = dfs(child, depth + 1)

                # Merge the child's subtree information into the current subtree.
                # Bitwise OR means:
                # if a required file type appears in either the current folder's
                # accumulated mask or the child's subtree, it appears in the result.
                subtree_mask |= child_mask

            # After processing the current folder and all descendants,
            # subtree_mask now represents all required file types present anywhere
            # in this folder's subtree.
            #
            # If subtree_mask == full_mask, then every required file type appears
            # at least once in this subtree, so this folder is complete.
            if subtree_mask == full_mask:
                # Update the answer only if this folder is deeper than the best
                # complete folder seen so far.
                #
                # We intentionally do NOT update when depth == best_depth.
                # That preserves the first folder encountered in DFS order,
                # which exactly matches the tie-breaking rule.
                if depth > best_depth:
                    best_depth = depth
                    best_id = node.id

            return subtree_mask

        dfs(root, 0)
        return best_id


def build_example_1() -> Tuple[FolderNode, List[str]]:
    """
    Build the first sample tree from the problem statement.

    Tree:
        1 ["log"]
       / \
      2   3
    ["pdf"] ["txt"]
      |
      4
    ["img"]

    Required:
    ["pdf", "img"]

    Folder 2 subtree contains both "pdf" and "img", so answer is 2.

    Args:
        None

    Returns:
        A tuple of (root, required_file_types)

    Time complexity:
        O(1)

    Space complexity:
        O(1)
    """
    node4 = FolderNode(id=4, files=["img"], children=[])
    node2 = FolderNode(id=2, files=["pdf"], children=[node4])
    node3 = FolderNode(id=3, files=["txt"], children=[])
    root = FolderNode(id=1, files=["log"], children=[node2, node3])
    required = ["pdf", "img"]
    return root, required


def build_example_2() -> Tuple[FolderNode, List[str]]:
    """
    Build the second sample tree from the problem statement.

    Tree:
         10 []
        /    \
      11      12
    ["csv"] ["json"]
               |
              13
            ["csv"]

    Required:
    ["csv", "json"]

    Folder 12 subtree contains both "csv" and "json", so answer is 12.

    Args:
        None

    Returns:
        A tuple of (root, required_file_types)

    Time complexity:
        O(1)

    Space complexity:
        O(1)
    """
    node13 = FolderNode(id=13, files=["csv"], children=[])
    node11 = FolderNode(id=11, files=["csv"], children=[])
    node12 = FolderNode(id=12, files=["json"], children=[node13])
    root = FolderNode(id=10, files=[], children=[node11, node12])
    required = ["csv", "json"]
    return root, required


def build_tie_break_example() -> Tuple[FolderNode, List[str]]:
    """
    Build an additional example to demonstrate DFS tie-breaking.

    Tree:
          100 []
         /      \
      101       102
    ["a","b"] ["a","b"]

    Required:
    ["a", "b"]

    Both 101 and 102 are complete at the same depth.
    Standard left-to-right DFS sees 101 first, so answer should be 101.

    Args:
        None

    Returns:
        A tuple of (root, required_file_types)

    Time complexity:
        O(1)

    Space complexity:
        O(1)
    """
    node101 = FolderNode(id=101, files=["a", "b"], children=[])
    node102 = FolderNode(id=102, files=["a", "b"], children=[])
    root = FolderNode(id=100, files=[], children=[node101, node102])
    required = ["a", "b"]
    return root, required


if __name__ == "__main__":
    solution = Solution()

    # Example 1
    root1, required1 = build_example_1()
    result1 = solution.find_lowest_common_folder(root1, required1)
    print(result1)  # Expected: 2

    # Example 2
    root2, required2 = build_example_2()
    result2 = solution.find_lowest_common_folder(root2, required2)
    print(result2)  # Expected: 12

    # Additional tie-break example
    root3, required3 = build_tie_break_example()
    result3 = solution.find_lowest_common_folder(root3, required3)
    print(result3)  # Expected: 101