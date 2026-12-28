---
title: Annotations
section: reference
order: 1
description: All 29 annotations, what each does, its attributes, and which of the two modes supports it.
---

Every annotation is in the package `org.mvel.permuplate`. The Javadoc on each has further detail. For tasks rather than facts, start from the [how-to guides](../README.md#how-to-guides).

In attribute lists, *required* means there is no default.

## Which mode?

"Processor" is the annotation processor. "Plugin" is the Maven plugin.

| Annotation | Purpose | Processor | Plugin |
|---|---|---|---|
| [`@Permute`](#permute) | Mark a template and define the loop | yes, except `inline` | yes |
| [`@PermuteVar`](#permutevar) | Add another loop | yes | yes |
| [`@PermuteFilter`](#permutefilter) | Skip some values | yes | yes |
| [`@PermuteMacros`](#permutemacros) | Share macros between nested templates | no | nested results |
| [`@PermuteTypeParam`](#permutetypeparam) | Grow type parameters | yes | yes |
| [`@PermuteParam`](#permuteparam) | Grow parameters | yes | yes |
| [`@PermuteDeclr`](#permutedeclr) | Rename or retype one declaration | yes | yes |
| [`@PermuteReturn`](#permutereturn) | Set a return type | yes, except `typeParam` | yes |
| [`@PermuteSelf`](#permuteself) | Return the current class | yes | yes |
| [`@PermuteDefaultReturn`](#permutedefaultreturn) | One return type for many methods | yes | yes |
| [`@PermuteMethod`](#permutemethod) | Several versions of one method | yes | yes |
| [`@PermuteOmit`](#permuteomit) | Drop a method or constructor | yes | yes |
| [`@PermuteBody`](#permutebody) | Replace a body | yes | yes |
| [`@PermuteBodyFragment`](#permutebodyfragment) | Reusable body text | no | yes |
| [`@PermuteValue`](#permutevalue) | Replace one value | yes | yes |
| [`@PermuteConst`](#permuteconst) | Replace a field's value | yes | yes |
| [`@PermuteStatements`](#permutestatements) | Insert statements | yes | yes |
| [`@PermuteCase`](#permutecase) | Add switch cases | yes | yes |
| [`@PermuteSwitchArm`](#permuteswitcharm) | Add type-pattern cases | yes | yes |
| [`@PermuteEnumConst`](#permuteenumconst) | Add enum constants | yes | yes |
| [`@PermuteAnnotation`](#permuteannotation) | Add a Java annotation | yes | yes |
| [`@PermuteThrows`](#permutethrows) | Add a `throws` type | yes | yes |
| [`@PermuteImport`](#permuteimport) | Add an import | yes | yes |
| [`@PermuteExtends`](#permuteextends) | Set the superclass or an interface | no | yes |
| [`@PermuteExtendsChain`](#permuteextendschain) | Extend the previous member | no | yes |
| [`@PermuteSealedFamily`](#permutesealedfamily) | Create a sealed interface for the family | no | nested results |
| [`@PermuteSource`](#permutesource) | Derive from another family | no | nested results |
| [`@PermuteDelegate`](#permutedelegate) | Forward to a field | no | nested results |
| [`@PermuteMixin`](#permutemixin) | Add methods from another class | no | nested results, and ordinary classes |

"Nested results" means `inline = true` is needed.

The annotation processor reports an error for `inline = true` and `@PermuteSource`. It ignores the others marked "no" without a message.

---

## Templates and loops

### `@Permute`

On a class, interface, record or enum: generate one copy for each value. On a static method: generate one new class with a version of the method for each value.

| Attribute | Default | Meaning |
|---|---|---|
| `varName` | *required* | Name of the loop variable |
| `className` | *required* | Name of each result |
| `from`, `to` | | First and last number, both included. Expressions are allowed |
| `values` | | Words to loop over, instead of `from` and `to` |
| `extraVars` | none | More loops, as `@PermuteVar` |
| `strings` | none | Constants, as `"key=value"` |
| `macros` | none | Named expressions, as `"name=expression"` |
| `inline` | `false` | Put results inside the outer class. Plugin only |
| `keepTemplate` | `false` | With the plugin, also write the template itself |

The fixed text of `className` must occur in the template's own name. See [Core concepts](../start/concepts.md#the-template).

### `@PermuteVar`

Another loop, given in `extraVars`. Every combination is generated.

Attributes: `varName` (*required*), and either `from` and `to`, or `values`. All loop variables must occur in `className`.

See [Grow in two directions](../how-to/functional-interfaces.md#grow-in-two-directions).

### `@PermuteFilter`

Keeps only the values or combinations for which the expression is true. Repeatable; all must be true. On a type or a `@Permute` method.

```java
@PermuteFilter("${i} != 4")
```

### `@PermuteMacros`

On an *outer* class: macros for every nested template in it. The nearest definition of a name wins.

<!-- sample:plugin ref-macros -->
```java
package demo;

import org.mvel.permuplate.*;

@PermuteMacros({"types=typeArgList(1, i, 'alpha')"})
public class Holders {

    @Permute(varName = "i", from = "2", to = "4", className = "Holder${i}", inline = true)
    public static class Holder1<
            @PermuteTypeParam(varName = "k", from = "1", to = "${i}", name = "${alpha(k)}") A> {

        @PermuteReturn(className = "Holder${i}", typeArgs = "types")
        public Object self() {
            return this;
        }
    }
}
```

---

## Signatures

### `@PermuteTypeParam`

On a type parameter: replaces it with one for each step of an inner loop. Bounds are carried over and renamed.

On a method: renames the method's first type parameter. With `from` equal to `to`, uses in the parameters and return type are renamed too.

Attributes, all *required*: `varName`, `from`, `to`, `name`.

### `@PermuteParam`

On a parameter: replaces it with one for each step of an inner loop, and expands every call that passes it on. Works on methods, constructors, record components and typed lambda parameters.

Attributes, all *required*: `varName`, `from`, `to`, `type`, `name`.

Other parameters before and after it stay in place:

<!-- sample:apt ref-param -->
```java
@Permute(varName = "i", from = "2", to = "3", className = "Log${i}")
public class Log1 {

    public String line(String level,
            @PermuteParam(varName = "k", from = "1", to = "${i}", type = "Object", name = "o${k}") Object o1,
            boolean urgent) {
        return level + List.of(o1) + urgent;
    }
}
```

<!-- generated ref-param Log2 -->
```java
    public String line(String level, Object o1, Object o2, boolean urgent) {
        return level + List.of(o1, o2) + urgent;
    }
```

### `@PermuteDeclr`

Changes one declaration without multiplying it.

| Attribute | Default | Meaning |
|---|---|---|
| `type` | *required* | The new type. On a method, `""` keeps the return type |
| `name` | `""` | The new name. Empty keeps the old one |

It can go on a field, a parameter, a local or for-each variable, a method, or the type in `new @PermuteDeclr(type = "…") Name()`. Renaming a field, parameter or variable also renames its uses. Renaming a method changes the declaration only.

Fixed text in the strings must occur in what you wrote in the template, for fields, constructor parameters and for-each variables. `type = "Callable${i}"` is right for a `Callable1`, and an error for a `Runnable`. On a constructor parameter, always give `name`.

### `@PermuteReturn`

Sets the return type. If `className` is not in the generated family, the method is left out.

| Attribute | Default | Meaning |
|---|---|---|
| `className` | | Name of the class to return |
| `typeArgs` | `""` | Type arguments, as one bare expression |
| `typeArgVarName`, `typeArgFrom`, `typeArgTo`, `typeArgName` | | Type arguments, as a loop |
| `replaceLastTypeArgWith` | `""` | Use the class's own type parameters with the last one replaced |
| `typeParam` | `""` | Return a type parameter of the class instead. Plugin only |
| `when` | `""` | Apply only when true |
| `alwaysEmit` | `false` | Keep the method even if the class is outside the family |

Repeatable: the first one whose `when` is true is used.

It is often unnecessary. The return type is worked out when the body is `return new X<>(…)` with `X` in the family, or when type parameters are named `T1`, `T2`, ….

### `@PermuteSelf`

The method returns the class it is in, with its current type parameters. For fluent methods that `return this`. With the plugin you can leave it out when the declared return type is `Object`.

<!-- sample:apt ref-self -->
```java
@Permute(varName = "i", from = "2", to = "3", className = "Options${i}")
public class Options1<
        @PermuteTypeParam(varName = "k", from = "1", to = "${i}", name = "${alpha(k)}") A> {

    @PermuteSelf
    public Object verbose() {
        return this;
    }
}
```

<!-- generated ref-self Options3 -->
```java
    public Options3<A, B, C> verbose() {
        return this;
    }
```

### `@PermuteDefaultReturn`

On a type: sets the return type of every method declared to return `Object` that has no `@PermuteReturn` of its own.

Attributes: `className` (*required*; `"self"` means the current class with its type parameters), `typeArgs` (here with the angle brackets, as in `"'<' + typeArgList(1, i, 'alpha') + '>'"`), and `alwaysEmit` (default `true`).

### `@PermuteThrows`

Adds an exception type to `throws`. Attributes: `value` (*required*) and `when`. Repeatable.

### `@PermuteAnnotation`

Adds a Java annotation to the generated type, method or field. Attributes: `value` (*required*), the annotation as you would write it, and `when`. Repeatable.

```java
@PermuteAnnotation(value = "@Deprecated", when = "${i == 5}")
```

### `@PermuteImport`

Adds an import to the generated file. Repeatable. Needed when a generated type comes from a package that the template does not import.

```java
@PermuteImport("com.example.fn.Function${i}")
```

---

## Methods

### `@PermuteMethod`

Makes several versions of a method in each generated class.

| Attribute | Default | Meaning |
|---|---|---|
| `varName` | *required* | Name of the inner loop variable |
| `from` | `"1"` | First value |
| `to` | `@Permute.to` minus the current value | Last value |
| `values` | | Words, instead of a range |
| `name` | `""` | Name of each version. Empty makes overloads |
| `macros` | none | Named expressions that may use the inner variable |

An empty range leaves the method out. Other annotations on the method can use both variables.

See [Generate overloads](../how-to/overloads.md).

### `@PermuteOmit`

Removes the method or constructor when `when` (*required*) is true.

---

## Bodies and values

### `@PermuteBody`

Replaces the whole body. Attributes: `body` (*required*), with its braces, and `when`. Repeatable; the first match wins. Works on methods and constructors.

### `@PermuteBodyFragment`

Names a piece of text that `@PermuteBody` can include as `${name}`. Put it on the template or an outer class. Attributes: `name` and `value`, both *required*. Repeatable.

### `@PermuteValue`

Replaces the initial value of a field or variable. On a method or constructor, replaces the right-hand side of the statement at `index`, counting from 0. Attributes: `value` and `index`.

### `@PermuteConst`

Replaces the initial value of a field. The same as `@PermuteValue` on a field.

### `@PermuteStatements`

Inserts statements at the start or end of a body. Attributes: `position` (`"first"` or `"last"`), `body`, and optionally `varName`, `from` and `to` to repeat them.

This annotation is under review and may be removed. Prefer `@PermuteBody` where it will do.

### `@PermuteCase`

Adds cases to the `switch` in a method, before `default`. Attributes: `varName`, `from`, `to`, `index` (the case label) and `body`. See [Add cases to a switch](../how-to/bodies.md#add-cases-to-a-switch).

### `@PermuteSwitchArm`

Adds type-pattern cases. The generated code needs Java 21.

Attributes: `varName`, `from`, `to`, `pattern`, `body`, and `when` for a guard, given as Java.

<!-- sample:apt ref-arm -->
```java
public sealed interface Shape {
    record Shape1(double r) implements Shape { }
    record Shape2(double w, double h) implements Shape { }
}
```

<!-- sample:apt ref-arm -->
```java
@Permute(varName = "i", from = "2", to = "2", className = "Describe${i}")
public class Describe1 {

    @PermuteSwitchArm(varName = "k", from = "1", to = "${i}",
                      pattern = "Shape.Shape${k} s${k}", body = "yield \"shape ${k}: \" + s${k};")
    public String of(Object o) {
        return switch (o) {
            default -> "unknown";
        };
    }
}
```

### `@PermuteEnumConst`

On an enum constant: replaces it with one for each step of a loop. Attributes: `varName`, `from`, `to`, `name`, and `args` for constructor arguments.

---

## Inheritance

### `@PermuteExtends`

Sets the superclass, or an interface.

| Attribute | Default | Meaning |
|---|---|---|
| `className` | *required* | The type to extend |
| `typeArgs`, or `typeArgVarName`, `typeArgFrom`, `typeArgTo`, `typeArgName` | | Its type arguments |
| `interfaceIndex` | `0` | `0` is the superclass; `1` is the first interface, and so on |

### `@PermuteExtendsChain`

Makes each member extend the one before it. It also adds the `super(…)` call to constructors with two or more parameters, passing all but the last, unless you write one. See [As a class chain](../how-to/tuples.md#as-a-class-chain).

### `@PermuteSealedFamily`

Creates a sealed interface that every member implements. Attributes: `interfaceName` (*required*) and `typeParams`.

<!-- sample:plugin ref-sealed -->
```java
package demo;

import org.mvel.permuplate.*;

public class Results {

    @Permute(varName = "i", from = "1", to = "3", className = "Result${i}", inline = true)
    @PermuteSealedFamily(interfaceName = "Result")
    public static final class Result0 {
    }
}
```

<!-- generated ref-sealed Results -->
```java
    public sealed interface Result permits Result1, Result2, Result3 {
    }
```

---

## Between families

### `@PermuteSource`

Names the family this template is built from. That family is generated first, and its type parameters are copied. If the source is a record and the template body is empty, a builder is written. Repeatable. See [Build one family from another](../how-to/derive.md).

### `@PermuteDelegate`

On a field: writes a forwarding method for each method of the field's interface that the template does not define. Attribute: `modifier`, for example `"synchronized"`. Needs `@PermuteSource`.

### `@PermuteMixin`

Copies the annotated methods of another class into the template before it is processed. The other class is found by its simple name in the same source folder. Only methods with a Permuplate annotation are copied.

It also works on an ordinary class in `src/main/permuplate` that has no `@Permute`. The class is written once, with the added methods.
