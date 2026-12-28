---
title: Build one family from another
section: how-to
order: 8
description: Wrappers for generated interfaces and builders for generated records, without repeating their shape.
---

Everything here needs the [Maven plugin](../start/setup.md#maven-plugin). Both templates must be nested in the same outer class, with `inline = true`, in a file under `src/main/permuplate`.

`@PermuteSource` names the family to copy from. Permuplate generates that one first and takes the type parameters from it.

## A builder for each record

Leave the body empty, and a complete builder is written for you:

<!-- sample:plugin builders -->
```java
package demo;

import org.mvel.permuplate.*;

public class Events {

    @Permute(varName = "i", from = "3", to = "5", className = "Event${i}", inline = true)
    public static record Event2<
            @PermuteTypeParam(varName = "k", from = "1", to = "${i}", name = "${alpha(k)}") A>(
            @PermuteParam(varName = "k", from = "1", to = "${i}",
                          type = "${alpha(k)}", name = "${lower(k)}") A a) {
    }

    @Permute(varName = "i", from = "3", to = "5", className = "Event${i}Builder", inline = true)
    @PermuteSource("Event${i}")
    public static class Event3Builder {
    }
}
```

<!-- sample:statements builders -->
```java
Events.Event3<String, Integer, Boolean> e =
        new Events.Event3Builder<String, Integer, Boolean>().a("login").b(3).c(true).build();
```

## A wrapper for each interface

`@PermuteDelegate` on a field writes a forwarding method for everything the field's interface declares. Here each method is also `synchronized`:

<!-- sample:plugin wrappers -->
```java
package demo;

import org.mvel.permuplate.*;

public class Jobs {

    @Permute(varName = "i", from = "2", to = "4", className = "Job${i}", inline = true)
    public interface Job1<
            @PermuteTypeParam(varName = "k", from = "1", to = "${i}", name = "${alpha(k)}") A> {
        Object run(@PermuteParam(varName = "k", from = "1", to = "${i}",
                                 type = "${alpha(k)}", name = "${lower(k)}") Object a) throws Exception;
    }

    @Permute(varName = "i", from = "2", to = "4", className = "SafeJob${i}", inline = true)
    @PermuteSource("Job${i}")
    public static class SafeJob2 implements Job2<Object> {

        @PermuteDelegate(modifier = "synchronized")
        private final Job2<Object> target;

        public SafeJob2(Job2<Object> target) {
            this.target = target;
        }
    }
}
```

<!-- generated wrappers Jobs -->
```java
    public static class SafeJob3<A, B, C> implements Job3<A, B, C> {

        private final Job3<A, B, C> target;

        public SafeJob3(Job3<A, B, C> target) {
            this.target = target;
        }

        @Override()
        public synchronized Object run(A a, B b, C c) throws Exception {
            return target.run(a, b, c);
        }
    }
```

`Job2<Object>` in the template stands for whichever member is being wrapped. To add behaviour to a method, write that method in the template yourself. Only the ones you leave out are forwarded.

## What this does not do

Families can be linked by the same `${i}`. There is no built-in way yet to express relations such as "partially applying a `Function3` gives a `Function2`". You can write them with `@PermuteReturn` and `@PermuteBody`. First-class support is tracked in [issue 143](https://github.com/mvel/permuplate/issues/143).
