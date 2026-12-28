---
title: Build tuples
section: how-to
order: 2
description: As records in a few lines, or as a class chain where each tuple extends the one before.
---

## As records

A record needs only its type parameters and its components:

<!-- sample:apt records -->
```java
@Permute(varName = "i", from = "2", to = "8", className = "Tuple${i}")
public record Tuple1<
        @PermuteTypeParam(varName = "k", from = "1", to = "${i}", name = "${alpha(k)}") A>(
        @PermuteParam(varName = "k", from = "1", to = "${i}",
                      type = "${alpha(k)}", name = "${lower(k)}") A a) {
}
```

<!-- generated records Tuple4 -->
```java
public record Tuple4<A, B, C, D>(A a, B b, C c, D d) {
}
```

Unless you need one tuple to be a kind of another, stop here.

## As a class chain

Records cannot extend each other. If a method that accepts a `Tuple2` should also accept a `Tuple3`, use classes where each extends the one before. This needs the [Maven plugin](../start/setup.md#maven-plugin), and the template goes in `src/main/permuplate`:

<!-- sample:plugin chain -->
```java
package demo;

import org.mvel.permuplate.*;

public class Tuples {

    @Permute(varName = "i", from = "2", to = "8", className = "Tuple${i}",
             inline = true, keepTemplate = true)
    @PermuteExtendsChain
    public static class Tuple1<
            @PermuteTypeParam(varName = "k", from = "1", to = "${i}", name = "${alpha(k)}") A> {

        @PermuteDeclr(type = "${alpha(i)}", name = "${lower(i)}")
        protected final A a;

        public Tuple1(@PermuteParam(varName = "k", from = "1", to = "${i}",
                                    type = "${alpha(k)}", name = "${lower(k)}") A a) {
            this.a = a;
        }

        @PermuteDeclr(type = "${alpha(i)}", name = "${lower(i)}")
        public A a() {
            return a;
        }
    }
}
```

<!-- sample:statements chain -->
```java
Tuples.Tuple3<String, Integer, Boolean> t = new Tuples.Tuple3<>("Ada", 36, true);
Tuples.Tuple2<String, Integer> firstTwo = t;   // a Tuple3 is a Tuple2
String name = t.a();                           // inherited from Tuple1
```

The generated `Tuple3` holds only the third value and passes the others up:

<!-- generated chain Tuples -->
```java
    public static class Tuple3<A, B, C> extends Tuple2<A, B> {

        protected final C c;

        public Tuple3(A a, B b, C c) {
            super(a, b);
            this.c = c;
        }

        public C c() {
            return c;
        }
    }
```

What happened:

- `@PermuteExtendsChain` wrote `extends Tuple2<A, B>` and added the `super(a, b)` call.
- `@PermuteDeclr` on the field and the method moved them to the `i`th letter.
- `inline = true` put the results inside `Tuples`, next to the template.
- `keepTemplate = true` kept `Tuple1`, because `Tuple2` extends it.

MVEL's tuples are built this way. See [Permuplate in MVEL](../in-use/mvel.md).
