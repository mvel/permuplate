package io.quarkiverse.permuplate.example.drools;

@FunctionalInterface
public interface Function1<A, R> {
    R apply(A a);
}
