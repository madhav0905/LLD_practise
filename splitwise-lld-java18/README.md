# Splitwise LLD — Java 18

In-memory machine-coding project: users, groups, expenses, EQUAL/EXACT/PERCENTAGE splits, pairwise net balances, settlements, and optional greedy debt simplification.

Run tests with `mvn test`.

Design:
- SplitStrategy + SplitStrategyFactory: split validation and calculation.
- ExpenseService: validates group membership, creates expense and delegates balance update.
- BalanceService: one net balance per unordered user pair per group. Balance direction is retained in `fromUser`/`toUser`.
- SettlementService: reduces a real outstanding balance.
- DebtSimplificationService: returns a proposed plan without modifying stored balances.
- Greedy simplification is valid and efficient but does not guarantee globally minimum transaction count.
