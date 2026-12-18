package dev.projecteclipse.core.quest;

public record QuestDefinition(
        String id,
        String name,
        String description,
        int requiredLevel,
        String category
) {}
