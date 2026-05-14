package dev.rabauer.spec.driven.demo.template.domain;

import org.jspecify.annotations.Nullable;

import java.time.OffsetDateTime;

public record MeetingTemplateRow(Long id, String title, @Nullable String description, Integer itemCount,
		OffsetDateTime createdAt) {
}
