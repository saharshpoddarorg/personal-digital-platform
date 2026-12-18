# Strategy pattern

Sample fixture — not canonical vault knowledge.

## Recap

Strategy groups interchangeable algorithms behind a common contract.
A caller delegates work to the chosen strategy.

## Related material

The [Java example](strategy-pattern-java.md) is a separate sample note.

## Question 1

What can the caller swap without changing how it delegates work?

## Answer 1

The caller can swap one algorithm implementation for another that accepts the same contract.

## Question 2

Where would you put a new pricing rule if checkout already uses a pricing strategy?

## Answer 2

Put the rule in a new strategy implementation and supply it to checkout.
Checkout can keep calling the same pricing operation.
