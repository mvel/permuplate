---
title: Generate overloads
section: how-to
order: 4
description: Many versions of one method, in a class of their own or inside a class you are generating.
---

## A utility class of overloads

Put `@Permute` on a static *method*. All the versions go into one new class:

<!-- sample:apt rows -->
```java
public class RowsTemplate {

    @Permute(varName = "i", from = "1", to = "4", className = "Rows")
    public static List<Object> row(
            @PermuteParam(varName = "k", from = "1", to = "${i}",
                          type = "Object", name = "o${k}") Object o1) {
        return List.of(o1);
    }
}
```

<!-- generated rows Rows -->
```java
public class Rows {

    public static List<Object> row(Object o1) {
        return List.of(o1);
    }

    public static List<Object> row(Object o1, Object o2) {
        return List.of(o1, o2);
    }

    public static List<Object> row(Object o1, Object o2, Object o3) {
        return List.of(o1, o2, o3);
    }
    // ...
}
```

Here `className` is a plain name, because there is only one result.

## Several versions inside each generated class

`@PermuteMethod` adds a loop for one method of a class that is itself a template. This `Batch` family gets a `send` for every size up to its own:

<!-- sample:apt batch -->
```java
@Permute(varName = "i", from = "2", to = "3", className = "Batch${i}")
public class Batch1 {

    private final Consumer<List<String>> target;

    public Batch1(Consumer<List<String>> target) {
        this.target = target;
    }

    @PermuteMethod(varName = "n", from = "1", to = "${i}")
    public void send(
            @PermuteParam(varName = "k", from = "1", to = "${n}",
                          type = "String", name = "s${k}") String s1) {
        target.accept(List.of(s1));
    }
}
```

<!-- generated batch Batch3 -->
```java
    public void send(String s1) {
        target.accept(List.of(s1));
    }

    public void send(String s1, String s2) {
        target.accept(List.of(s1, s2));
    }

    public void send(String s1, String s2, String s3) {
        target.accept(List.of(s1, s2, s3));
    }
```

If the inner range is empty for some `i`, that class simply does not get the method.

Leave out `to` and it is taken to be *the largest arity minus this one*. That suits a method that combines two members of a family: a class with 2 inputs in a family of 6 can still take 1 to 4 more.

## Give each version its own name

Add `name`, and list words with `values` instead of a range:

<!-- sample:apt named -->
```java
@Permute(varName = "i", from = "2", to = "3", className = "Task${i}")
public class Task1 {

    @PermuteMethod(varName = "mode", values = {"sync", "async"}, name = "${mode}Run")
    @PermuteBody(body = "{ return \"${mode}-${i}\"; }")
    public String run() {
        return "";
    }
}
```

<!-- generated named Task3 -->
```java
    public String syncRun() {
        return "sync-3";
    }

    public String asyncRun() {
        return "async-3";
    }
```
