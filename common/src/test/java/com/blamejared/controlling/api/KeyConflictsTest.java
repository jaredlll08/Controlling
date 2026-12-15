package com.blamejared.controlling.api;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;
import java.util.function.BiPredicate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class KeyConflictsTest {

    @Test
    void groupsThreeBindingsOnTheSameKey() {

        Set<Set<String>> pairs = Set.of(Set.of("jump", "sneak"), Set.of("jump", "sprint"), Set.of("sneak", "sprint"));
        BiPredicate<String, String> conflicts = (first, second) -> pairs.contains(Set.of(first, second));

        List<List<String>> groups = KeyConflicts.group(List.of("jump", "sneak", "sprint", "inventory"), conflicts);

        assertEquals(1, groups.size());
        assertEquals(List.of("jump", "sneak", "sprint"), groups.getFirst());
    }

    @Test
    void mergesTransitiveModifierConflictsIntoSeparateGroups() {

        Set<Set<String>> pairs = Set.of(Set.of("a", "b"), Set.of("b", "c"), Set.of("d", "e"));
        BiPredicate<String, String> conflicts = (first, second) -> pairs.contains(Set.of(first, second));

        List<List<String>> groups = KeyConflicts.group(List.of("a", "b", "c", "d", "e", "f"), conflicts);

        assertEquals(List.of(List.of("a", "b", "c"), List.of("d", "e")), groups);
    }

    @Test
    void returnsNoGroupsWhenThereAreNoConflicts() {

        assertTrue(KeyConflicts.group(List.of("jump", "sneak", "sprint"), (first, second) -> false).isEmpty());
        assertTrue(KeyConflicts.group(List.of(), (first, second) -> true).isEmpty());
    }
}
