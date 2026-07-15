package com.example.eventdumpimporter.importer.service;

import com.example.eventdumpimporter.importer.model.RawEvent;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author Kristina
 */
@Service
public class MysqlWriter {

	private static final String SQL = "INSERT IGNORE INTO raw_events(source, external_id, action_timestamp, payload) VALUES (?, ?, ?, ?)";
	private static final int BATCH_SIZE = 1000;
	private final JdbcTemplate jdbcTemplate;

	public MysqlWriter(JdbcTemplate jdbcTemplate) {
		this.jdbcTemplate = jdbcTemplate;
	}


	public void saveBatch(List<RawEvent> events) {

		jdbcTemplate.batchUpdate(SQL, events, BATCH_SIZE,
			(ps, event) -> {
				ps.setString(1, event.getSource());
				ps.setString(2, event.getExternalId());
				ps.setObject(3, event.getActionTimestamp());
				ps.setString(4, event.getPayload());
			}
		);
	}


	public void save(RawEvent event) {
		jdbcTemplate.update(SQL,
			event.getSource(),
			event.getExternalId(),
			event.getActionTimestamp(),
			event.getPayload()
		);
	}
}