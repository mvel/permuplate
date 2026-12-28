---
title: Permuplate and Drools
section: in-use
order: 2
description: What exists today, what is planned for the join nodes, and why a rule engine is full of arities.
---

Work with Drools has started and is at an early stage. This page separates what exists from what is planned.

| | Status |
|---|---|
| Rule-builder classes and functional types on a development branch | exists, work in progress |
| A rule-builder example in the Permuplate repository | exists, as an example |
| Released Drools | does not use Permuplate |
| Join nodes and their logic, for every right input | planned |

## Why a rule engine needs this

A rule matches facts, often several at once: *a person, with an account, with a transaction over 500*. The engine joins facts one after another, so at each point it holds a group of one, two, three or more of them.

To keep the types, everything that touches that group exists once for each size: the tuple, the predicate that tests it, the action that receives it, the builder step that adds to it, and the join node that combines it with the next input.

## Today: the rule builder

The next-generation Drools work is on the [`droolsvol2` branch](https://github.com/mdproctor/drools/tree/droolsvol2/droolsvol2). There, Permuplate already generates the typed builder classes for writing rules in Java, the path steps, tuples, and the larger `Consumer`, `Predicate` and `Function` types.

The join nodes on that branch are still written by hand, for the first few sizes.

## Planned: every join node, for each right input

A join has two sides. The left brings the facts matched so far. The right brings what is being joined, which may itself be one fact or a group of two or three.

So a join varies in *two* directions. Two facts joined with one need a three-argument test, and two joined with three need a five-argument one:

| Left ↓ &nbsp; Right → | 1 | 2 | 3 |
|---|---|---|---|
| **1** | test 2 | test 3 | test 4 |
| **2** | test 3 | test 4 | test 5 |
| **3** | test 4 | test 5 | test 6 |

By hand, that means writing the same loop for every cell, or one class with a branch for each right-hand size. The plan is to generate all the nodes and their logic from templates, with one node for each combination.

The mechanism exists already: `extraVars` adds the second loop. This small example shows the shape of it. It is an illustration, **not Drools code**:

<!-- hidden:apt join-shape
@Permute(varName = "i", from = "2", to = "6", className = "Test${i}")
public interface Test1<@PermuteTypeParam(varName = "k", from = "1", to = "${i}", name = "T${k}") T1> {
    boolean test(@PermuteParam(varName = "k", from = "1", to = "${i}", type = "T${k}", name = "t${k}") T1 t1);
}
-->
<!-- sample:apt join-shape -->
```java
@Permute(varName = "l", from = "1", to = "3", className = "JoinNode${l}x${r}",
         extraVars = @PermuteVar(varName = "r", from = "1", to = "3"))
public class JoinNode0x0<
        @PermuteTypeParam(varName = "k", from = "1", to = "${l}", name = "L${k}") L1,
        @PermuteTypeParam(varName = "k", from = "1", to = "${r}", name = "R${k}") R1> {

    @PermuteDeclr(type = "Test${l+r}<${typeArgList(1, l, 'L')},${typeArgList(1, r, 'R')}>", name = "test")
    private final Test2<L1, R1> test;

    public JoinNode0x0(
            @PermuteDeclr(type = "Test${l+r}<${typeArgList(1, l, 'L')},${typeArgList(1, r, 'R')}>", name = "test")
            Test2<L1, R1> test) {
        this.test = test;
    }

    public boolean matches(
            @PermuteParam(varName = "k", from = "1", to = "${l}", type = "L${k}", name = "left${k}") L1 left1,
            @PermuteParam(varName = "k", from = "1", to = "${r}", type = "R${k}", name = "right${k}") R1 right1) {
        return test.test(left1, right1);
    }
}
```

That gives nine classes. The one for two facts on the left and three on the right:

<!-- generated join-shape JoinNode2x3 -->
```java
public class JoinNode2x3<L1, L2, R1, R2, R3> {

    private final Test5<L1, L2, R1, R2, R3> test;

    public JoinNode2x3(Test5<L1, L2, R1, R2, R3> test) {
        this.test = test;
    }

    public boolean matches(L1 left1, L2 left2, R1 right1, R2 right2, R3 right3) {
        return test.test(left1, left2, right1, right2, right3);
    }
}
```

A real node also has to store facts, handle updates and pass matches on. That is the work still to do.

## Through MVEL

Drools uses MVEL as its expression language. Released Drools is on MVEL 2, which has none of the generated types. As Drools moves to MVEL3, it will get [MVEL3's tuples, functions, predicates and OOPath support](mvel.md), and so will be using code made by Permuplate there too.

## The example in this repository

`permuplate-mvn-examples` contains a small rule builder with its own tests, used to try out ideas before they go near Drools:

```java
builder.from(ctx -> ctx.persons())
       .join(ctx -> ctx.accounts())
       .filter((Person a, Account b) -> a.age() >= 18 && b.balance() > 500.0)
       .fn((Person a, Account b) -> { });
```

After `join`, `filter` takes two arguments with the right types. One [template](https://github.com/mvel/permuplate/blob/main/permuplate-mvn-examples/src/main/permuplate/org/mvel/permuplate/example/drools/JoinBuilder.java) generates the builder for one to six facts. It is the largest template we have, and a good thing to read once the [how-to guides](../README.md#how-to-guides) feel familiar. It is not part of Drools and is not meant for use as a rule engine.
