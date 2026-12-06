"""
Title: Find the Deepest Locked Folder With All Keys Present

Problem Description:
You are given the root of a file-system tree. Each node represents a folder and has a
unique integer id, a boolean value locked, and zero or more child folders. Some folder
ids also appear in a list keys, meaning you currently possess the key for that folder.

A folder is considered accessible if every locked folder on the path from the root to
that folder, including the folder itself if it is locked, has its id present in keys.
Unlocked folders do not require keys.

Your task is to return the id of the deepest accessible locked folder such that every
locked folder in its entire subtree is also accessible using the same set of keys.
In other words, once you enter that folder, there must be no locked descendant anywhere
below it that is missing a key. If multiple folders satisfy the condition at the same
maximum depth, return the one with the smallest id. If no locked folder satisfies the
condition, return -1.

Constraints:
- The number of nodes in the tree is between 1 and 100000.
- Each folder id is unique and is in the range [1, 10^9].
- The tree is rooted and acyclic.
- Each node has fields: id, locked, and children.
- 0 <= keys.length <= 100000.
- keys may be given in any order.
- Your solution should run in O(n) or O(n log n) time.
"""

from __future__ import annotations

from dataclasses import dataclass, field
from typing import List, Optional, Set, Tuple


@dataclass
class FolderNode:
    """
    Represents one folder in the file-system tree.

    Attributes:
        id: Unique folder identifier.
        locked: Whether this folder is locked.
        children: Child folders.
    """

    id: int
    locked: bool
    children: List["FolderNode"] = field(default_factory=list)


class Solution:
    def deepest_locked_folder_with_all_keys(
        self, root: Optional[FolderNode], keys: List[int]
    ) -> int:
        """
        Find the deepest locked folder that is accessible and whose entire subtree
        contains no locked folder missing a key.

        A locked folder qualifies if:
        1. It is accessible from the root:
           every locked folder on the root-to-folder path has its key.
        2. Every locked folder anywhere in its subtree also has a key.

        If multiple qualifying folders are at the same maximum depth, return the
        smallest folder id. If none qualify, return -1.

        Args:
            root: Root of the folder tree.
            keys: List of folder ids for which keys are available.

        Returns:
            The id of the deepest qualifying locked folder, or -1 if none exists.

        Time complexity:
            O(n), where n is the number of nodes in the tree.

        Space complexity:
            O(n), due to traversal stacks and per-node computed state.
        """
        if root is None:
            return -1

        # Convert the list of keys into a set so membership checks are O(1) on average.
        # This is important because we may need to check "does this folder's key exist?"
        # for every node in the tree, and using a set keeps the whole algorithm efficient.
        key_set: Set[int] = set(keys)

        # We will do the work in two iterative DFS passes:
        #
        # PASS 1: Top-down traversal
        # --------------------------------
        # For each node, compute:
        # - depth: how far it is from the root
        # - path_accessible: whether every locked node on the path from root to this node
        #   has a key
        #
        # PASS 2: Bottom-up traversal
        # --------------------------------
        # For each node, compute:
        # - subtree_all_locked_have_keys: whether every locked node in this node's entire
        #   subtree has a key
        #
        # Then a node qualifies if:
        # - node.locked is True
        # - path_accessible[node] is True
        # - subtree_all_locked_have_keys[node] is True
        #
        # We use iterative DFS instead of recursion because the tree can contain up to
        # 100000 nodes, and Python recursion depth would be unsafe for very deep trees.

        # These arrays are not practical because node ids are large and sparse, so we
        # store computed information directly in dictionaries keyed by the node object id.
        # Since dataclass instances are mutable and not hashable by default, we use the
        # built-in id(node) as the dictionary key.
        depth_map: dict[int, int] = {}
        path_accessible_map: dict[int, bool] = {}

        # We also need a postorder list so that in the second pass we can process children
        # before parents. A standard trick is:
        # - do a normal DFS
        # - append nodes to a list in visitation order
        # - later process that list in reverse
        traversal_order: List[FolderNode] = []

        # Stack entries contain:
        # (current_node, depth, parent_path_accessible)
        #
        # For the root, the path before it is trivially accessible, so we start with True.
        stack: List[Tuple[FolderNode, int, bool]] = [(root, 0, True)]

        while stack:
            node, depth, parent_path_accessible = stack.pop()

            # Determine whether the current node itself has a key if it is locked.
            # Unlocked folders never require a key.
            current_has_required_key = (not node.locked) or (node.id in key_set)

            # The current node is accessible if:
            # - the path to its parent was accessible
            # - and this node itself does not break accessibility
            current_path_accessible = parent_path_accessible and current_has_required_key

            node_key = id(node)
            depth_map[node_key] = depth
            path_accessible_map[node_key] = current_path_accessible
            traversal_order.append(node)

            # Push children for DFS.
            # We pass along the accessibility status of the current path because every
            # descendant depends on whether all locked ancestors were openable.
            #
            # Reversed order is not required for correctness here, but it can make the
            # traversal deterministic relative to the input ordering if desired.
            for child in reversed(node.children):
                stack.append((child, depth + 1, current_path_accessible))

        # Bottom-up map:
        # subtree_ok_map[node] = True if every locked folder in node's subtree has a key.
        subtree_ok_map: dict[int, bool] = {}

        # Best answer tracking:
        # We want the deepest qualifying node.
        # If depths tie, choose the smaller id.
        best_depth = -1
        best_id = -1

        # Process nodes in reverse traversal order so children are handled before parents.
        for node in reversed(traversal_order):
            node_key = id(node)

            # Start by checking the current node itself.
            # If it is locked and we do not have its key, then this subtree is immediately bad.
            current_subtree_ok = (not node.locked) or (node.id in key_set)

            # Combine with all children:
            # the subtree is valid only if every child's subtree is also valid.
            for child in node.children:
                child_key = id(child)
                if not subtree_ok_map[child_key]:
                    current_subtree_ok = False
                    # We can stop early because one failing child is enough to make the
                    # whole subtree invalid.
                    break

            subtree_ok_map[node_key] = current_subtree_ok

            # Now decide whether this node itself is a valid answer candidate.
            #
            # A node qualifies if:
            # 1. It is locked.
            # 2. It is accessible from the root.
            # 3. Every locked node in its subtree has a key.
            #
            # Note:
            # If condition (3) is true, then this node itself also has a key if locked.
            # But we still keep the conditions conceptually separate because they reflect
            # the problem statement clearly.
            if node.locked and path_accessible_map[node_key] and current_subtree_ok:
                node_depth = depth_map[node_key]

                # Update the best answer using the required tie-breaking rules.
                if node_depth > best_depth:
                    best_depth = node_depth
                    best_id = node.id
                elif node_depth == best_depth and (best_id == -1 or node.id < best_id):
                    best_id = node.id

        return best_id


def build_example_1() -> Tuple[FolderNode, List[int]]:
    """
    Build the first sample tree from the problem statement.

    Returns:
        A tuple of (root, keys).

    Time complexity:
        O(1)

    Space complexity:
        O(1)
    """
    node_8 = FolderNode(id=8, locked=False, children=[])
    node_9 = FolderNode(id=9, locked=True, children=[])
    node_4 = FolderNode(id=4, locked=True, children=[node_8, node_9])
    node_6 = FolderNode(id=6, locked=True, children=[])
    root = FolderNode(id=10, locked=False, children=[node_4, node_6])
    keys = [4, 6, 9]
    return root, keys


def build_example_2() -> Tuple[FolderNode, List[int]]:
    """
    Build the second sample tree from the problem statement.

    Returns:
        A tuple of (root, keys).

    Time complexity:
        O(1)

    Space complexity:
        O(1)
    """
    node_5 = FolderNode(id=5, locked=True, children=[])
    node_2 = FolderNode(id=2, locked=True, children=[node_5])
    node_7 = FolderNode(id=7, locked=False, children=[])
    node_3 = FolderNode(id=3, locked=True, children=[node_7])
    root = FolderNode(id=1, locked=False, children=[node_2, node_3])
    keys = [2]
    return root, keys


if __name__ == "__main__":
    solution = Solution()

    # Example 1:
    # Qualifying locked folders:
    # - 4 is accessible and all locked nodes in its subtree (4 and 9) have keys.
    # - 6 is accessible and qualifies.
    # - 9 is accessible and qualifies.
    # Deepest is 9.
    root1, keys1 = build_example_1()
    result1 = solution.deepest_locked_folder_with_all_keys(root1, keys1)
    print(result1)  # Expected: 9

    # Example 2:
    # - 2 is accessible, but its subtree contains locked node 5 without a key.
    # - 3 is locked but inaccessible because key 3 is missing.
    # Therefore no locked folder qualifies.
    root2, keys2 = build_example_2()
    result2 = solution.deepest_locked_folder_with_all_keys(root2, keys2)
    print(result2)  # Expected: -1