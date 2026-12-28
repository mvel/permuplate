---
title: Leave out a class or a method
section: how-to
order: 5
description: Skip one member of a family, drop a method at certain arities, or add something only at one end.
---

## Skip some classes

`@PermuteFilter` keeps only the values for which its expression is true. A common reason is that you wrote one member yourself:

<!-- sample:apt filter -->
```java
@Permute(varName = "i", from = "2", to = "6", className = "Handler${i}")
@PermuteFilter("${i} != 4")   // Handler4 is hand-written
public interface Handler1 {
    void handle(@PermuteParam(varName = "k", from = "1", to = "${i}",
                              type = "Object", name = "o${k}") Object o1);
}
```

Several filters may be added, and all must be true. With [two loops](functional-interfaces.md#grow-in-two-directions) the expression can use both, as in `"${l} + ${r} <= 4"`.

## Drop a method at some arities

`@PermuteOmit` removes a method or constructor when its condition is true:

<!-- sample:apt omit -->
```java
@Permute(varName = "i", from = "1", to = "3", className = "Page${i}")
public class Page0 {

    public int number() {
        return Integer.parseInt(getClass().getSimpleName().substring(4));
    }

    @PermuteOmit(when = "i == 3")
    @PermuteBody(body = "{ return new Page${i+1}(); }")
    @PermuteReturn(className = "Page${i+1}", alwaysEmit = true)
    public Object next() {
        return null;
    }
}
```

`Page3` has no `next()`, so calling it does not compile.

A `when` holds a bare expression, without `${…}`.

## Often you need neither

If a method returns the *next* class in the family, Permuplate already drops it from the last one. In the example above, removing both `@PermuteOmit` and `alwaysEmit` gives the same result. This is called boundary omission, and [the builder guide](builders.md) relies on it.

Use `@PermuteOmit` when the reason is something other than the return type, or to say plainly what is meant.

## Add something at one arity only

`@PermuteAnnotation` and `@PermuteThrows` take a condition as well:

<!-- sample:apt only -->
```java
@Permute(varName = "i", from = "2", to = "5", className = "Callback${i}")
@PermuteAnnotation(value = "@Deprecated", when = "${i == 5}")
public interface Callback1 {

    @PermuteThrows(value = "java.io.IOException", when = "${i > 3}")
    void call(@PermuteParam(varName = "k", from = "1", to = "${i}",
                            type = "Object", name = "o${k}") Object o1);
}
```

<!-- generated only Callback5 -->
```java
@Deprecated
public interface Callback5 {

    void call(Object o1, Object o2, Object o3, Object o4, Object o5) throws java.io.IOException;
}
```
