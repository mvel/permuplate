package org.mvel.permuplate.core;

import com.github.javaparser.ast.body.ConstructorDeclaration;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.body.TypeDeclaration;
import com.github.javaparser.ast.expr.AnnotationExpr;
import com.github.javaparser.ast.expr.MemberValuePair;
import com.github.javaparser.ast.expr.NormalAnnotationExpr;

import java.util.ArrayList;
import java.util.List;

/**
 * Handles {@code @PermuteOmit} on method and constructor declarations.
 *
 * <p>
 * When the {@code when} condition evaluates to {@code true}, the annotated method
 * or constructor is removed from the generated class entirely. The annotation is
 * stripped from surviving members.
 *
 * <p>
 * Runs FIRST in the method-level transform pipeline — before {@code @PermuteMethod},
 * {@code @PermuteDeclr}, {@code @PermuteParam}, {@code @PermuteReturn}, and
 * {@code @PermuteBody}. Methods removed here never reach downstream transforms.
 */
public class PermuteOmitTransformer {

    private static final String SIMPLE = "PermuteOmit";
    private static final String FQ = "org.mvel.permuplate.PermuteOmit";

    public static void transform(TypeDeclaration<?> classDecl, EvaluationContext ctx) {
        List<MethodDeclaration> methodsToRemove = new ArrayList<>();
        List<ConstructorDeclaration> ctorsToRemove = new ArrayList<>();

        classDecl.findAll(MethodDeclaration.class).forEach(method -> {
            if (shouldOmit(method.getAnnotations(), ctx)) {
                methodsToRemove.add(method);
            } else {
                method.getAnnotations().removeIf(PermuteOmitTransformer::isPermuteOmit);
            }
        });

        classDecl.findAll(ConstructorDeclaration.class).forEach(ctor -> {
            if (shouldOmit(ctor.getAnnotations(), ctx)) {
                ctorsToRemove.add(ctor);
            } else {
                ctor.getAnnotations().removeIf(PermuteOmitTransformer::isPermuteOmit);
            }
        });

        methodsToRemove.forEach(m -> classDecl.getMembers().removeIf(member -> member == m));
        ctorsToRemove.forEach(c -> classDecl.getMembers().removeIf(member -> member == c));
    }

    private static boolean shouldOmit(
            com.github.javaparser.ast.NodeList<AnnotationExpr> annotations,
            EvaluationContext ctx) {
        for (AnnotationExpr ann : annotations) {
            if (!isPermuteOmit(ann))
                continue;
            if (!(ann instanceof NormalAnnotationExpr normal))
                continue;
            for (MemberValuePair pair : normal.getPairs()) {
                if (!pair.getNameAsString().equals("when"))
                    continue;
                String when = PermuteDeclrTransformer.stripQuotes(pair.getValue().toString());
                if (when.isEmpty())
                    return false;
                try {
                    return Boolean.parseBoolean(ctx.evaluate("${" + when + "}"));
                } catch (Exception ignored) {
                    return false;
                }
            }
        }
        return false;
    }

    private static boolean isPermuteOmit(AnnotationExpr ann) {
        String name = ann.getNameAsString();
        return name.equals(SIMPLE) || name.equals(FQ);
    }
}
