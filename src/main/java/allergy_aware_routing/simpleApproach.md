## Simple Approach

The simple implementation is `ListAllergyAwareRouting`. It stores all tree records in a `List<TreeRecord>` and stores the user's avoided genera in a `Set<String>`.

To score an edge, the implementation scans every tree in the list. A tree affects the edge if it is in service, its genus is in the avoided set, and it is within the avoidance radius of either endpoint of the edge. For every matching tree, the edge receives an additional penalty equal to `baseWeight * penaltyMultiplier`.

This approach is simple and unambiguously correct because every tree is checked before the final penalty is computed. However, it is inefficient for large datasets because each edge scoring operation takes linear time in the number of trees.