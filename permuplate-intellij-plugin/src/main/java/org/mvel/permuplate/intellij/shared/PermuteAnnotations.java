package org.mvel.permuplate.intellij.shared;

import java.util.Set;
import java.util.stream.Collectors;

/**
 * Shared registry of all Permuplate annotation FQNs and JEXL-bearing attribute names.
 * Used by both the rename pipeline (AnnotationStringRenameProcessor) and the JEXL
 * language injection feature (JexlLanguageInjector).
 */
public final class PermuteAnnotations {
    private PermuteAnnotations() {}

    /** FQNs of all Permuplate annotations — used by both rename and JEXL injection. */
    public static final Set<String> ALL_ANNOTATION_FQNS = Set.of(
            "org.mvel.permuplate.Permute",
            "org.mvel.permuplate.PermuteVar",
            "org.mvel.permuplate.PermuteDeclr",
            "org.mvel.permuplate.PermuteParam",
            "org.mvel.permuplate.PermuteTypeParam",
            "org.mvel.permuplate.PermuteMethod",
            "org.mvel.permuplate.PermuteValue",
            "org.mvel.permuplate.PermuteStatements",
            "org.mvel.permuplate.PermuteCase",
            "org.mvel.permuplate.PermuteSwitchArm",
            "org.mvel.permuplate.PermuteImport",
            "org.mvel.permuplate.PermuteReturn",
            "org.mvel.permuplate.PermuteReturns",
            "org.mvel.permuplate.PermuteSelf",
            "org.mvel.permuplate.PermuteExtends",
            "org.mvel.permuplate.PermuteExtendsChain",
            "org.mvel.permuplate.PermuteFilter",
            "org.mvel.permuplate.PermuteMacros",
            "org.mvel.permuplate.PermuteAnnotation",
            "org.mvel.permuplate.PermuteThrows",
            "org.mvel.permuplate.PermuteSource",
            "org.mvel.permuplate.PermuteDelegate",
            "org.mvel.permuplate.PermuteEnumConst",
            "org.mvel.permuplate.PermuteDefaultReturn",
            "org.mvel.permuplate.PermuteBody",
            "org.mvel.permuplate.PermuteBodies",
            "org.mvel.permuplate.PermuteBodyFragment",
            "org.mvel.permuplate.PermuteMixin",
            "org.mvel.permuplate.PermuteSealedFamily",
            "org.mvel.permuplate.PermuteOmit"
    );

    /**
     * Annotation attribute names that may carry JEXL ${...} expressions.
     * The "value" attribute is included for @PermuteAnnotation and @PermuteThrows
     * which use it as their primary JEXL-evaluated string.
     */
    public static final Set<String> JEXL_BEARING_ATTRIBUTES = Set.of(
            "from", "to", "className", "name", "type", "when",
            "pattern", "body", "macros", "typeArgs", "value"
    );

    // Pre-computed simple names for O(1) lookup in isPermuteAnnotation()
    private static final Set<String> SIMPLE_NAMES = ALL_ANNOTATION_FQNS.stream()
            .map(f -> f.substring(f.lastIndexOf('.') + 1))
            .collect(Collectors.toUnmodifiableSet());

    /** Returns true if {@code fqn} is a Permuplate annotation FQN or simple name. */
    public static boolean isPermuteAnnotation(String fqn) {
        if (fqn == null) return false;
        return ALL_ANNOTATION_FQNS.contains(fqn) || SIMPLE_NAMES.contains(fqn);
    }
}
