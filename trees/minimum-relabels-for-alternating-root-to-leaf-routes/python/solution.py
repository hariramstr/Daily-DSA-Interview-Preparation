"""
Title: Minimum Relabels for Alternating Root-to-Leaf Routes

Problem Description:
You are given the root of a binary tree where each node stores a label, either 0 or 1.
A route is any path that starts at the root and ends at a leaf. The tree is considered
secure if every root-to-leaf route has alternating labels, meaning adjacent nodes on the
route must always have different labels.

In one operation, you may relabel any single node by flipping its value from 0 to 1 or
from 1 to 0. Your task is to compute the minimum number of relabel operations required
to make the entire tree secure.

A relabel affects all root-to-leaf routes passing through that node, so a locally optimal
choice may be globally suboptimal. You must choose flips so that every root-to-leaf path
alternates from the root downward. The final root value is not fixed in advance; your
algorithm may choose whether the root ends up as 0 or 1 if that leads to fewer operations.

Return the minimum number of relabels needed.

Constraints:
- The number of nodes in the tree is in the range [1, 2 * 10^5].
- Each node value is either 0 or 1.
- The tree is a binary tree; each node has at most two children.
- The solution must run in O(n) time.
- Recursive solutions must account for worst-case tree height.

Key Insight:
For any chosen final value of a node, every child is forced to have the opposite final value.
So for each node, we compute:
- cost0: minimum flips needed to make the entire subtree valid if this node ends as 0
- cost1: minimum flips needed to make the entire subtree valid if this node ends as 1

Then:
cost0 = flip_cost_to_make_node_0 + left.cost1 + right.cost1
cost1 = flip_cost_to_make_node_1 + left.cost0 + right.cost0

Because the tree can be very deep, we avoid recursion and use an iterative postorder traversal.
"""

from __future__ import annotations

from collections import deque
from typing import Deque, Dict, List, Optional, Tuple


class TreeNode:
    """Binary tree node."""

    def __init__(
        self,
        val: int = 0,
        left: Optional["TreeNode"] = None,
        right: Optional["TreeNode"] = None,
    ) -> None:
        """
        Initialize a binary tree node.

        Args:
            val: Node label, expected to be 0 or 1.
            left: Left child.
            right: Right child.

        Returns:
            None

        Time complexity:
            O(1)

        Space complexity:
            O(1)
        """
        self.val = val
        self.left = left
        self.right = right


class Solution:
    def minimumRelabels(self, root: Optional[TreeNode]) -> int:
        """
        Compute the minimum number of node flips needed so that every root-to-leaf
        path has alternating labels.

        The algorithm performs an iterative postorder traversal so that children are
        processed before their parent. For each node, we store two DP values:
        - dp[node][0]: minimum flips if this node must end as 0
        - dp[node][1]: minimum flips if this node must end as 1

        Since alternating labels are required, if a node ends as 0 then each child
        must end as 1, and if a node ends as 1 then each child must end as 0.

        Args:
            root: Root of the binary tree.

        Returns:
            Minimum number of relabel operations.

        Time complexity:
            O(n), where n is the number of nodes.

        Space complexity:
            O(n), for the traversal stack and DP storage.
        """
        if root is None:
            return 0

        # This dictionary will store, for each node object:
        #   dp[node] = (cost_if_node_becomes_0, cost_if_node_becomes_1)
        #
        # Why a dictionary?
        # - We need to process nodes bottom-up.
        # - Once a child is processed, its two costs are needed by its parent.
        # - Using the node object as the key is natural and efficient in Python.
        dp: Dict[TreeNode, Tuple[int, int]] = {}

        # We use an explicit stack to perform iterative postorder traversal.
        #
        # Each stack entry is:
        #   (node, visited_flag)
        #
        # Meaning:
        # - visited_flag == False:
        #     This is the first time we see the node.
        #     We will push it back as visited=True, then push its children.
        # - visited_flag == True:
        #     Both children have already been processed, so now we can compute
        #     this node's DP values.
        #
        # This avoids recursion depth issues on very tall trees.
        stack: List[Tuple[Optional[TreeNode], bool]] = [(root, False)]

        while stack:
            node, visited = stack.pop()

            # Ignore null children. They contribute zero cost because there is
            # no subtree to fix.
            if node is None:
                continue

            if not visited:
                # First encounter:
                # Push the current node back marked as visited, so that after
                # its children are processed we can compute its DP values.
                stack.append((node, True))

                # Push right and left children for processing.
                # The order does not matter for correctness because we only need
                # both children done before the parent.
                stack.append((node.right, False))
                stack.append((node.left, False))
            else:
                # At this point, both children (if they exist) have already had
                # their DP values computed and stored in the dictionary.

                # Retrieve child DP values.
                #
                # For a missing child, the subtree cost is 0 regardless of whether
                # that nonexistent child is "required" to be 0 or 1, because there
                # is nothing to flip.
                left_cost0, left_cost1 = dp.get(node.left, (0, 0))
                right_cost0, right_cost1 = dp.get(node.right, (0, 0))

                # Cost to make the current node end as 0:
                # - If node.val is already 0, no flip needed => cost 0
                # - If node.val is 1, one flip needed => cost 1
                #
                # Then, because labels must alternate, both children must end as 1.
                make_zero_cost = (0 if node.val == 0 else 1) + left_cost1 + right_cost1

                # Cost to make the current node end as 1:
                # - If node.val is already 1, no flip needed => cost 0
                # - If node.val is 0, one flip needed => cost 1
                #
                # Then both children must end as 0.
                make_one_cost = (0 if node.val == 1 else 1) + left_cost0 + right_cost0

                # Store the computed pair for this node.
                dp[node] = (make_zero_cost, make_one_cost)

        # The root is special only in one way:
        # its final value is not fixed in advance.
        #
        # Therefore, the answer is simply the cheaper of:
        # - making the root end as 0
        # - making the root end as 1
        root_cost0, root_cost1 = dp[root]
        return min(root_cost0, root_cost1)


def build_tree(level_order: List[Optional[int]]) -> Optional[TreeNode]:
    """
    Build a binary tree from a level-order list representation.

    Example:
        [1, 1, 0, 0, 1, None, 1]

    means:
              1
            /   \
           1     0
          / \     \
         0   1     1

    Args:
        level_order: List of node values in level-order, where None means no node.

    Returns:
        Root of the constructed binary tree.

    Time complexity:
        O(n)

    Space complexity:
        O(n)
    """
    if not level_order or level_order[0] is None:
        return None

    root = TreeNode(level_order[0])
    queue: Deque[TreeNode] = deque([root])
    index = 1

    while queue and index < len(level_order):
        current = queue.popleft()

        # Build left child if present.
        if index < len(level_order):
            left_value = level_order[index]
            index += 1
            if left_value is not None:
                current.left = TreeNode(left_value)
                queue.append(current.left)

        # Build right child if present.
        if index < len(level_order):
            right_value = level_order[index]
            index += 1
            if right_value is not None:
                current.right = TreeNode(right_value)
                queue.append(current.right)

    return root


if __name__ == "__main__":
    # Example 1
    #
    # Input: root = [1,1,0,0,1,null,1]
    # Expected output: 2
    #
    # Quick verification:
    # - If root ends as 1, children must be 0, grandchildren must be 1.
    # - Left child is 1 -> flip to 0 (1 flip)
    # - Left-left child is 0 -> flip to 1 (1 flip)
    # - Others already match
    # Total = 2
    example1 = [1, 1, 0, 0, 1, None, 1]
    root1 = build_tree(example1)
    result1 = Solution().minimumRelabels(root1)
    print(result1)  # 2

    # Example 2
    #
    # Input: root = [0,0,1,1,null,0,0]
    # Expected output: 1
    #
    # Quick verification:
    # - Choose root to remain 0
    # - Children must be 1
    # - Grandchildren must be 0
    # - Only left child is wrong (0 -> 1), so 1 flip is enough
    example2 = [0, 0, 1, 1, None, 0, 0]
    root2 = build_tree(example2)
    result2 = Solution().minimumRelabels(root2)
    print(result2)  # 1