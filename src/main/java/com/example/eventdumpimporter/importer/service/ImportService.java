package com.example.eventdumpimporter.importer.service;

import com.example.eventdumpimporter.importer.model.RawEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.bson.Document;

import java.util.ArrayList;
import java.util.List;

/**
 * @author Kristina
 */
@Service
public class ImportService {

	private static final Logger logger = LoggerFactory.getLogger(ImportService.class);

	private final MongoReader mongoReader;
	private final MysqlWriter mysqlWriter;
	private final TimestampExtractor timestampExtractor;


	public ImportService(MongoReader mongoReader,
	                     MysqlWriter mysqlWriter,
	                     TimestampExtractor timestampExtractor) {
		this.mongoReader = mongoReader;
		this.mysqlWriter = mysqlWriter;
		this.timestampExtractor = timestampExtractor;
	}


//	public void importAll() {
//		for (String collection : mongoReader.getCollectionNames()) {
//			logger.info("Importing collection {} ...", collection);
//
//			mongoReader.readCollection(collection, document ->
//				importDocument(collection, document));
//		}
//	}


	public void importAll() {
		List<RawEvent> batch = new ArrayList<>();

		for (String collection : mongoReader.getCollectionNames()) {
			long start = System.currentTimeMillis();
			logger.info("Importing collection {} ...", collection);

			mongoReader.readCollection(collection, document -> {
				RawEvent rawEvent = toRawEvent(collection, document);
				batch.add(rawEvent);
					if (batch.size() >= 1000) {
						mysqlWriter.saveBatch(batch);
						logger.info("Imported batch for collection {} with {} events", collection, batch.size());
						batch.clear();
					}
				});
			logger.info("Finished importing collection {} in {}ms", collection, System.currentTimeMillis() - start);
//			break; // testing purposes: only one collection
		}

		// insert remaining records
		if (!batch.isEmpty()) {
			mysqlWriter.saveBatch(batch);
		}
	}

	private RawEvent toRawEvent(String source, Document document) {
		RawEvent rawEvent = new RawEvent();
		String externalId = document.getString("id");
		rawEvent.setExternalId(externalId);
		rawEvent.setSource(source);
		rawEvent.setActionTimestamp(timestampExtractor.extract(document));
		rawEvent.setPayload(document.toJson());
		return rawEvent;
	}
}

