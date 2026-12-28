---
title: Change the body
section: how-to
order: 7
description: Constants, whole bodies and switch cases that differ from one arity to the next.
---

Calls that pass an expanded parameter on are handled for you. This page is for everything else.

## A constant that follows the arity

<!-- sample:apt const -->
```java
@Permute(varName = "i", from = "2", to = "4", className = "Row${i}")
public class Row1 {

    @PermuteConst("${i}")
    public static final int SIZE = 1;
}
```

`Row3.SIZE` is `3`. `@PermuteValue` does the same, and can also change the right-hand side of one statement in a method: `@PermuteValue(index = 1, value = "${i}")` changes the second statement.

## Replace the whole body

When the logic really differs, write it as text with `@PermuteBody`, braces included:

<!-- sample:apt body -->
```java
@Permute(varName = "i", from = "2", to = "4", className = "Hash${i}")
public class Hash1 {

    @PermuteBody(body = "{ return java.util.Objects.hash(${i}, ${typeArgList(1, i, 'o')}); }")
    public int of(@PermuteParam(varName = "k", from = "1", to = "${i}",
                                type = "Object", name = "o${k}") Object o1) {
        return 0;
    }
}
```

<!-- generated body Hash3 -->
```java
    public int of(Object o1, Object o2, Object o3) {
        return java.util.Objects.hash(3, o1, o2, o3);
    }
```

The compiler does not see that text until it is part of a generated class. It must also be a single string literal: text blocks and strings joined with `+` are not read. Keep it short, and move real logic into an ordinary method that it calls.

You may repeat the annotation with conditions. The first match wins:

<!-- sample:apt body-when -->
```java
@Permute(varName = "i", from = "2", to = "4", className = "Stage${i}")
public class Stage1 {

    @PermuteBody(when = "i < 4", body = "{ return \"stage ${i} of 4\"; }")
    @PermuteBody(when = "i == 4", body = "{ return \"done\"; }")
    public String label() {
        return "";
    }
}
```

## Add cases to a switch

`@PermuteCase` adds one case for each step of its own loop, before `default`. It works with both `case 0:` and `case 0 ->` forms:

<!-- sample:apt cases -->
```java
@Permute(varName = "i", from = "2", to = "4", className = "Columns${i}")
public class Columns1 {

    @PermuteCase(varName = "k", from = "1", to = "${i-1}", index = "${k}", body = "yield \"${alpha(k+1)}\";")
    public String name(int column) {
        return switch (column) {
            case 0 -> "A";
            default -> throw new IndexOutOfBoundsException(column);
        };
    }
}
```

<!-- generated cases Columns3 -->
```java
    public String name(int column) {
        return switch(column) {
            case 0 ->
                "A";
            case 1 ->
                {
                    yield "B";
                }
            case 2 ->
                {
                    yield "C";
                }
            default ->
                throw new IndexOutOfBoundsException(column);
        };
    }
```

For type patterns such as `case Circle c ->`, use [`@PermuteSwitchArm`](../reference/annotations.md#permuteswitcharm). The generated code then needs Java 21.

## Add enum constants

<!-- sample:apt enum -->
```java
@Permute(varName = "i", from = "2", to = "4", className = "Level${i}")
public enum Level1 {
    NONE,
    @PermuteEnumConst(varName = "k", from = "1", to = "${i}", name = "L${k}")
    PLACEHOLDER
}
```

<!-- generated enum Level3 -->
```java
public enum Level3 {

    NONE, L1, L2, L3
}
```
