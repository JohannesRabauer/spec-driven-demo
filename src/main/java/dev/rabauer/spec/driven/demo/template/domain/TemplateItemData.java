package dev.rabauer.spec.driven.demo.template.domain;

import org.jspecify.annotations.Nullable;

public record TemplateItemData(String title, int timeLimitMinutes, @Nullable String expectedOutcome) {
}
