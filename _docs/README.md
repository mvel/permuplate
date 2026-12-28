---
title: Documentation
permalink: /docs/
description: A ten-minute start, how-to guides for common tasks, and a full reference.
---

# Documentation

**New here?** Do [Getting started](start/getting-started.md), then read [Core concepts](start/concepts.md). That is enough to write your own templates.

**Have something to build?** Pick a how-to guide. **Need an exact answer?** Use the reference.

## Start here

- [Getting started](start/getting-started.md): From an empty Maven project to a generated family of predicates, in about ten minutes.
- [Core concepts](start/concepts.md): Templates, loops, placeholders and call expansion. Enough to read any Permuplate template.
- [Set up your build](start/setup.md): Published packages, the annotation processor, the Maven plugin, and how to choose.

## How-to guides

- [Build functional interfaces](how-to/functional-interfaces.md): Function3, Predicate5 and the like, with combinators, and families that grow in two directions.
- [Build tuples](how-to/tuples.md): As records in a few lines, or as a class chain where each tuple extends the one before.
- [Build a fluent builder whose type grows](how-to/builders.md): Each call adds a type parameter, and the last step stops by itself.
- [Generate overloads](how-to/overloads.md): Many versions of one method, in a class of their own or inside a class you are generating.
- [Leave out a class or a method](how-to/leave-out.md): Skip one member of a family, drop a method at certain arities, or add something only at one end.
- [Generate by name instead of number](how-to/names.md): One class per word, for primitive specialisations, formats, or sync and async pairs.
- [Change the body](how-to/bodies.md): Constants, whole bodies and switch cases that differ from one arity to the next.
- [Build one family from another](how-to/derive.md): Wrappers for generated interfaces and builders for generated records, without repeating their shape.
- [Configure ranges and shorten templates](how-to/configure.md): Give names to long expressions, and set the largest arity from the build.
- [Fix a problem](how-to/troubleshooting.md): Common errors and surprises, what causes them, and what to change.

## In use: MVEL and Drools

- [Permuplate in MVEL](in-use/mvel.md): How MVEL3 generates its tuples, functional interfaces and OOPath builders, with numbers from its source.
- [Permuplate and Drools](in-use/drools.md): What exists today, what is planned for the join nodes, and why a rule engine is full of arities.

## Reference

- [Annotations](reference/annotations.md): All 29 annotations, what each does, its attributes, and which of the two modes supports it.
- [Expressions](reference/expressions.md): What may go inside ${…}, the names available there, and the built-in functions.
- [Maven plugin configuration](reference/maven-plugin.md): The generate goal, its folders, and what nested generation does.
- [IDE support](reference/ide.md): What works in any IDE, and what the IntelliJ plugin adds.
- [Status and limits](reference/status.md): What state the project is in, what it does not do, and when not to use it.

## Contributing

- [Contributing](contributing/index.md): Build the project, run the tests, and find your way around the code.
- [Architecture](../ARCHITECTURE.md): How a template becomes a class: parsing, the order of transformations, and the modules.
