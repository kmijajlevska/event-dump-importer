package com.example.eventdumpimporter.importer.service;


import org.bson.Document;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;

/**
 * @author Kristina
 */
@Component
public class TimestampExtractor {

	private final String DATE_FORMAT = "yyyy-MM-dd'T'HH:mm:ss.SSSZ";

	public LocalDateTime extract(Document document) {
		Document changelog = document.get("changelog", Document.class);

		if (changelog != null) {
			var histories = changelog.getList("histories", Document.class);

			if (histories != null && !histories.isEmpty()) {
				// TODO KM: double check if created refers to the Jira issue creation or the action timestamp
				String created = histories.get(0).getString("created");

				if (created != null) {
					return parse(created);
				}
			}
		}

		return null;
	}


	private LocalDateTime parse(String value) {
		return OffsetDateTime.parse(value, DateTimeFormatter.ofPattern(DATE_FORMAT)).toLocalDateTime();
	}
}