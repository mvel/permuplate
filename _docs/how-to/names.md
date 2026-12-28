---
title: Generate by name instead of number
section: how-to
order: 6
description: One class per word, for primitive specialisations, formats, or sync and async pairs.
---

The loop does not have to count. Give `values` in place of `from` and `to`:

<!-- sample:apt formats -->
```java
@Permute(varName = "F", values = {"Json", "Xml", "Csv"}, className = "${F}Serializer")
public class FormatSerializer {

    @PermuteValue("${F}")
    public static final String FORMAT = "";

    public String label() {
        return FORMAT + " serializer";
    }
}
```

<!-- generated formats XmlSerializer -->
```java
public class XmlSerializer {

    public static final String FORMAT = "Xml";
    // ...
}
```

The variable is now text. Arithmetic on it will not work, but `capitalize` and `decapitalize` will.

## A method and type per value

This generates one interface for each primitive type:

<!-- sample:apt primitives -->
```java
@Permute(varName = "T", values = {"int", "long", "double"},
         className = "To${capitalize(T)}Function")
public interface ToFunction<A> {

    @PermuteDeclr(type = "${T}", name = "applyAs${capitalize(T)}")
    Object apply(A value);
}
```

<!-- generated primitives ToLongFunction -->
```java
public interface ToLongFunction<A> {

    long applyAsLong(A value);
}
```

## Words and numbers together

`@PermuteVar` accepts `values` too, so one loop can count while the other goes through names:

<!-- sample:apt both -->
```java
@Permute(varName = "i", from = "1", to = "2", className = "${capitalize(m)}Task${i}",
         extraVars = @PermuteVar(varName = "m", values = {"sync", "async"}))
public class Task0 {

    @PermuteValue("${m}")
    public static final String MODE = "";
}
```

<!-- generated both AsyncTask2 -->
```java
public class AsyncTask2 {

    public static final String MODE = "async";
}
```
