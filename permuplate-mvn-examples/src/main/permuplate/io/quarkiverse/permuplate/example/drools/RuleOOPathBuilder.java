package io.quarkiverse.permuplate.example.drools;

import java.util.Arrays;
import java.util.List;

import io.quarkiverse.permuplate.Permute;
import io.quarkiverse.permuplate.PermuteBody;
import io.quarkiverse.permuplate.PermuteBodyFragment;
import io.quarkiverse.permuplate.PermuteDeclr;
import io.quarkiverse.permuplate.PermuteReturn;
import io.quarkiverse.permuplate.PermuteTypeParam;

/**
 * Contains the Path2..Path6 builder classes for OOPath traversal chains.
 * Each PathN.path(fn, flt) adds one traversal step and returns the next lower
 * PathN builder. Path2.path() is terminal — registers the complete pipeline on
 * RuleDefinition and returns the JoinFirst END type.
 *
 * <p>
 * All classes Path2..Path6 are generated from the single Path1 template
 * ({@code keepTemplate=false}). Path2 is the i=2 case (terminal: returns END via
 * {@code @PermuteReturn(typeParam="END")}). Path3..6 are non-terminal and chain
 * back to the next lower class via {@code @PermuteReturn(className="Path${i-1}")}.
 */
public class RuleOOPathBuilder {

    @PermuteBodyFragment(
            name = "addStep",
            value = "steps.add(new OOPathStep((ctx, fact) -> (Iterable<?>) fn2.apply((PathContext<T>) ctx, (A) fact), (ctx, child) -> flt2.test((PathContext<T>) ctx, (B) child)));")
    @Permute(varName = "i", from = "2", to = "6", className = "Path${i}",
             inline = true, keepTemplate = false)
    public static class Path1<END, T extends BaseTuple, A, B,
            @PermuteTypeParam(varName = "k", from = "3", to = "${i}", name = "${alpha(k)}") C> {
        private final END end;
        private final RuleDefinition<?> rd;
        private final List<OOPathStep> steps;
        private final int rootIndex;

        public Path1(END end, RuleDefinition<?> rd, List<OOPathStep> steps, int rootIndex) {
            this.end = end;
            this.rd = rd;
            this.steps = steps;
            this.rootIndex = rootIndex;
        }

        @SuppressWarnings("unchecked")
        @PermuteReturn(when = "i == 2", typeParam = "END")
        @PermuteReturn(when = "i > 2", className = "RuleOOPathBuilder.Path${i-1}",
                       typeArgs = "'END, T, ' + typeArgList(2, i, 'alpha')",
                       alwaysEmit = true)
        @PermuteBody(when = "i == 2",
                     body = "{ ${addStep} rd.addOOPathPipeline(rootIndex, steps); return end; }")
        @PermuteBody(when = "i > 2",
                     body = "{ ${addStep} return new RuleOOPathBuilder.Path${i-1}<>(end, rd, steps, rootIndex); }")
        private Object path(Function2<PathContext<T>, A, Iterable<B>> fn2,
                Predicate2<PathContext<T>, B> flt2) {
            return null; // replaced by @PermuteBody
        }

        /** No-ctx traversal, no predicate. Method references supported: e.g. {@code Library::rooms}. */
        @SuppressWarnings("unchecked")
        @PermuteReturn(when = "i == 2", typeParam = "END")
        @PermuteReturn(when = "i > 2", className = "RuleOOPathBuilder.Path${i-1}",
                       typeArgs = "'END, T, ' + typeArgList(2, i, 'alpha')",
                       alwaysEmit = true)
        @PermuteBody(body = "{ return path((Function2<PathContext<T>, A, Iterable<B>>) (ctx, a) -> (Iterable<B>) fn.apply((A) a), (Predicate2<PathContext<T>, B>) (ctx, b) -> true); }")
        public Object path(Function1<A, Iterable<B>> fn) {
            return null;
        }

        /** No-ctx traversal with no-ctx predicate. Method references supported for traversal. */
        @SuppressWarnings("unchecked")
        @PermuteReturn(when = "i == 2", typeParam = "END")
        @PermuteReturn(when = "i > 2", className = "RuleOOPathBuilder.Path${i-1}",
                       typeArgs = "'END, T, ' + typeArgList(2, i, 'alpha')",
                       alwaysEmit = true)
        @PermuteBody(body = "{ return path((Function2<PathContext<T>, A, Iterable<B>>) (ctx, a) -> (Iterable<B>) fn.apply((A) a), (Predicate2<PathContext<T>, B>) (ctx, b) -> flt.test((B) b)); }")
        public Object path(Function1<A, Iterable<B>> fn, NCtxPredicate1<B> flt) {
            return null;
        }

        /** Ctx-at-end traversal, no predicate — accepts all children. */
        @SuppressWarnings("unchecked")
        @PermuteReturn(when = "i == 2", typeParam = "END")
        @PermuteReturn(when = "i > 2", className = "RuleOOPathBuilder.Path${i-1}",
                       typeArgs = "'END, T, ' + typeArgList(2, i, 'alpha')",
                       alwaysEmit = true)
        @PermuteBody(body = "{ return path((Function2<PathContext<T>, A, Iterable<B>>) (ctx, a) -> (Iterable<B>) fn.apply((A) a, (PathContext<T>) ctx), (Predicate2<PathContext<T>, B>) (ctx, b) -> true); }")
        public Object path(Function2<A, PathContext<T>, Iterable<B>> fn) {
            return null;
        }

        /** Ctx-at-end traversal with ctx-at-end predicate. If traversal needs ctx, predicate must too. */
        @SuppressWarnings("unchecked")
        @PermuteReturn(when = "i == 2", typeParam = "END")
        @PermuteReturn(when = "i > 2", className = "RuleOOPathBuilder.Path${i-1}",
                       typeArgs = "'END, T, ' + typeArgList(2, i, 'alpha')",
                       alwaysEmit = true)
        @PermuteBody(body = "{ return path((Function2<PathContext<T>, A, Iterable<B>>) (ctx, a) -> (Iterable<B>) fn.apply((A) a, (PathContext<T>) ctx), (Predicate2<PathContext<T>, B>) (ctx, b) -> flt.test((B) b, (PathContext<T>) ctx)); }")
        public Object path(Function2<A, PathContext<T>, Iterable<B>> fn, CtxLastPredicate1<B, PathContext<T>> flt) {
            return null;
        }

        // ---- Array traversal (B[]) ----

        /** No-ctx array traversal, no predicate. Method references to array-returning methods supported. */
        @SuppressWarnings("unchecked")
        @PermuteReturn(when = "i == 2", typeParam = "END")
        @PermuteReturn(when = "i > 2", className = "RuleOOPathBuilder.Path${i-1}",
                       typeArgs = "'END, T, ' + typeArgList(2, i, 'alpha')",
                       alwaysEmit = true)
        @PermuteBody(body = "{ return path((Function2<PathContext<T>, A, Iterable<B>>) (ctx, a) -> java.util.Arrays.asList(fn.apply((A) a)), (Predicate2<PathContext<T>, B>) (ctx, b) -> true); }")
        public Object pathArray(Function1<A, B[]> fn) {
            return null;
        }

        /** No-ctx array traversal with no-ctx predicate. */
        @SuppressWarnings("unchecked")
        @PermuteReturn(when = "i == 2", typeParam = "END")
        @PermuteReturn(when = "i > 2", className = "RuleOOPathBuilder.Path${i-1}",
                       typeArgs = "'END, T, ' + typeArgList(2, i, 'alpha')",
                       alwaysEmit = true)
        @PermuteBody(body = "{ return path((Function2<PathContext<T>, A, Iterable<B>>) (ctx, a) -> java.util.Arrays.asList(fn.apply((A) a)), (Predicate2<PathContext<T>, B>) (ctx, b) -> flt.test((B) b)); }")
        public Object pathArray(Function1<A, B[]> fn, NCtxPredicate1<B> flt) {
            return null;
        }

        /** Ctx-at-end array traversal, no predicate. */
        @SuppressWarnings("unchecked")
        @PermuteReturn(when = "i == 2", typeParam = "END")
        @PermuteReturn(when = "i > 2", className = "RuleOOPathBuilder.Path${i-1}",
                       typeArgs = "'END, T, ' + typeArgList(2, i, 'alpha')",
                       alwaysEmit = true)
        @PermuteBody(body = "{ return path((Function2<PathContext<T>, A, Iterable<B>>) (ctx, a) -> java.util.Arrays.asList(fn.apply((A) a, (PathContext<T>) ctx)), (Predicate2<PathContext<T>, B>) (ctx, b) -> true); }")
        public Object pathArray(Function2<A, PathContext<T>, B[]> fn) {
            return null;
        }

        /** Ctx-at-end array traversal with ctx-at-end predicate. */
        @SuppressWarnings("unchecked")
        @PermuteReturn(when = "i == 2", typeParam = "END")
        @PermuteReturn(when = "i > 2", className = "RuleOOPathBuilder.Path${i-1}",
                       typeArgs = "'END, T, ' + typeArgList(2, i, 'alpha')",
                       alwaysEmit = true)
        @PermuteBody(body = "{ return path((Function2<PathContext<T>, A, Iterable<B>>) (ctx, a) -> java.util.Arrays.asList(fn.apply((A) a, (PathContext<T>) ctx)), (Predicate2<PathContext<T>, B>) (ctx, b) -> flt.test((B) b, (PathContext<T>) ctx)); }")
        public Object pathArray(Function2<A, PathContext<T>, B[]> fn, CtxLastPredicate1<B, PathContext<T>> flt) {
            return null;
        }

        // ---- Single-object traversal (B, null-safe) ----

        /** No-ctx single-object traversal, no predicate. Null return is treated as no child. */
        @SuppressWarnings("unchecked")
        @PermuteReturn(when = "i == 2", typeParam = "END")
        @PermuteReturn(when = "i > 2", className = "RuleOOPathBuilder.Path${i-1}",
                       typeArgs = "'END, T, ' + typeArgList(2, i, 'alpha')",
                       alwaysEmit = true)
        @PermuteBody(body = "{ return path((Function2<PathContext<T>, A, Iterable<B>>) (ctx, a) -> { B __v = (B) fn.apply((A) a); return __v != null ? java.util.List.of(__v) : java.util.List.of(); }, (Predicate2<PathContext<T>, B>) (ctx, b) -> true); }")
        public Object pathSingle(Function1<A, B> fn) {
            return null;
        }

        /** No-ctx single-object traversal with no-ctx predicate. */
        @SuppressWarnings("unchecked")
        @PermuteReturn(when = "i == 2", typeParam = "END")
        @PermuteReturn(when = "i > 2", className = "RuleOOPathBuilder.Path${i-1}",
                       typeArgs = "'END, T, ' + typeArgList(2, i, 'alpha')",
                       alwaysEmit = true)
        @PermuteBody(body = "{ return path((Function2<PathContext<T>, A, Iterable<B>>) (ctx, a) -> { B __v = (B) fn.apply((A) a); return __v != null ? java.util.List.of(__v) : java.util.List.of(); }, (Predicate2<PathContext<T>, B>) (ctx, b) -> flt.test((B) b)); }")
        public Object pathSingle(Function1<A, B> fn, NCtxPredicate1<B> flt) {
            return null;
        }

        /** Ctx-at-end single-object traversal, no predicate. */
        @SuppressWarnings("unchecked")
        @PermuteReturn(when = "i == 2", typeParam = "END")
        @PermuteReturn(when = "i > 2", className = "RuleOOPathBuilder.Path${i-1}",
                       typeArgs = "'END, T, ' + typeArgList(2, i, 'alpha')",
                       alwaysEmit = true)
        @PermuteBody(body = "{ return path((Function2<PathContext<T>, A, Iterable<B>>) (ctx, a) -> { B __v = (B) fn.apply((A) a, (PathContext<T>) ctx); return __v != null ? java.util.List.of(__v) : java.util.List.of(); }, (Predicate2<PathContext<T>, B>) (ctx, b) -> true); }")
        public Object pathSingle(Function2<A, PathContext<T>, B> fn) {
            return null;
        }

        /** Ctx-at-end single-object traversal with ctx-at-end predicate. */
        @SuppressWarnings("unchecked")
        @PermuteReturn(when = "i == 2", typeParam = "END")
        @PermuteReturn(when = "i > 2", className = "RuleOOPathBuilder.Path${i-1}",
                       typeArgs = "'END, T, ' + typeArgList(2, i, 'alpha')",
                       alwaysEmit = true)
        @PermuteBody(body = "{ return path((Function2<PathContext<T>, A, Iterable<B>>) (ctx, a) -> { B __v = (B) fn.apply((A) a, (PathContext<T>) ctx); return __v != null ? java.util.List.of(__v) : java.util.List.of(); }, (Predicate2<PathContext<T>, B>) (ctx, b) -> flt.test((B) b, (PathContext<T>) ctx)); }")
        public Object pathSingle(Function2<A, PathContext<T>, B> fn, CtxLastPredicate1<B, PathContext<T>> flt) {
            return null;
        }
    }
}
