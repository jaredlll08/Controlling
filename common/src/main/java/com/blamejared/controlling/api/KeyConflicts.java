package com.blamejared.controlling.api;

import com.blamejared.controlling.platform.Services;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.BiPredicate;

public final class KeyConflicts {

    private KeyConflicts() {

    }

    public static boolean conflicts(KeyMapping first, KeyMapping second) {

        if(first == second || first.isUnbound() || second.isUnbound()) {
            return false;
        }
        return first.same(second) || Services.PLATFORM.hasConflictingModifier(first, second);
    }

    public static boolean hasConflict(KeyMapping key, KeyMapping[] mappings) {

        if(key.isUnbound()) {
            return false;
        }
        for(KeyMapping mapping : mappings) {
            if(conflicts(key, mapping)) {
                return true;
            }
        }
        return false;
    }

    public static List<KeyMapping> conflictsFor(KeyMapping key, KeyMapping[] mappings) {

        List<KeyMapping> conflicts = new ArrayList<>();
        if(key.isUnbound()) {
            return conflicts;
        }
        for(KeyMapping mapping : mappings) {
            if(conflicts(key, mapping)) {
                conflicts.add(mapping);
            }
        }
        return conflicts;
    }

    public static List<Group> groups(KeyMapping[] mappings) {

        List<KeyMapping> boundMappings = new ArrayList<>();
        for(KeyMapping mapping : mappings) {
            if(!mapping.isUnbound()) {
                boundMappings.add(mapping);
            }
        }
        return group(boundMappings, KeyConflicts::conflicts).stream()
                .map(members -> {
                    List<KeyMapping> sorted = new ArrayList<>(members);
                    sorted.sort(KeyMapping::compareTo);
                    Map<String, Component> keyNames = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
                    for(KeyMapping mapping : sorted) {
                        Component keyName = mapping.getTranslatedKeyMessage();
                        keyNames.putIfAbsent(keyName.getString(), keyName);
                    }
                    MutableComponent keyLabel = Component.empty();
                    boolean first = true;
                    for(Component keyName : keyNames.values()) {
                        if(!first) {
                            keyLabel.append(" / ");
                        }
                        keyLabel.append(keyName);
                        first = false;
                    }
                    return new Group(sorted, keyLabel);
                })
                .sorted(Comparator
                        .comparing((Group group) -> group.keyLabel().getString(), String.CASE_INSENSITIVE_ORDER)
                        .thenComparing(group -> group.mappings().getFirst().getName()))
                .toList();
    }

    static <T> List<List<T>> group(Collection<T> items, BiPredicate<T, T> conflicts) {

        List<T> remaining = new ArrayList<>(items);
        List<List<T>> groups = new ArrayList<>();
        while(!remaining.isEmpty()) {
            T seed = remaining.removeFirst();
            List<T> group = new ArrayList<>();
            group.add(seed);
            ArrayDeque<T> queue = new ArrayDeque<>();
            queue.add(seed);
            while(!queue.isEmpty()) {
                T current = queue.removeFirst();
                Iterator<T> iterator = remaining.iterator();
                while(iterator.hasNext()) {
                    T candidate = iterator.next();
                    if(conflicts.test(current, candidate)) {
                        iterator.remove();
                        group.add(candidate);
                        queue.addLast(candidate);
                    }
                }
            }
            if(group.size() > 1) {
                groups.add(group);
            }
        }
        return groups;
    }

    public record Group(List<KeyMapping> mappings, Component keyLabel) {

        public Group {

            mappings = List.copyOf(mappings);
        }
    }
}
