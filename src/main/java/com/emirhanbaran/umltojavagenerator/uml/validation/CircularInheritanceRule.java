package com.emirhanbaran.umltojavagenerator.uml.validation;

import com.emirhanbaran.umltojavagenerator.uml.model.UmlClass;
import com.emirhanbaran.umltojavagenerator.uml.model.UmlModel;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class CircularInheritanceRule implements ValidationRule {

    @Override
    public List<ValidationIssue> validate(UmlModel model) {
        Map<String, String> parents = new LinkedHashMap<>();
        for (UmlClass umlClass : model.classes()) {
            parents.putIfAbsent(umlClass.name(), umlClass.superClass());
        }

        List<ValidationIssue> issues = new ArrayList<>();
        Set<String> visited = new HashSet<>();

        for (String start : parents.keySet()) {
            List<String> path = new ArrayList<>();
            Map<String, Integer> positions = new HashMap<>();
            String current = start;

            // Walk iteratively so deep inheritance chains cannot overflow the stack.
            while (current != null && !current.isBlank()
                    && parents.containsKey(current) && !visited.contains(current)) {
                Integer cycleStart = positions.get(current);
                if (cycleStart != null) {
                    List<String> cycle = new ArrayList<>(path.subList(cycleStart, path.size()));
                    cycle.add(current);
                    issues.add(new ValidationIssue(
                            "VAL-002", current,
                            "Circular inheritance: " + String.join(" -> ", cycle)));
                    break;
                }
                positions.put(current, path.size());
                path.add(current);
                current = parents.get(current);
            }
            // Report each cycle once, including when multiple classes lead into it.
            visited.addAll(path);
        }
        return issues;
    }
}
