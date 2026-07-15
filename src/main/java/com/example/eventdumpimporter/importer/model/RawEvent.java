package com.example.eventdumpimporter.importer.model;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author Kristina
 */
@Data
public class RawEvent {

	private String source;
	private String externalId;
	private LocalDateTime actionTimestamp;
	private String payload;

}