package com.example.eventdumpimporter.importer.service;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * @author Kristina
 */
@Service
public class MongoReader {

	private final MongoTemplate mongoTemplate;

	public MongoReader(MongoTemplate mongoTemplate) {
		this.mongoTemplate = mongoTemplate;
	}

	public List<String> getCollectionNames() {
		List<String> collections = new ArrayList<>();
		MongoDatabase database = mongoTemplate.getDb();
		database.listCollectionNames().into(collections);
		return collections;
	}

	public void readCollection(String collectionName, Consumer<Document> consumer) {

		MongoCollection<Document> collection = mongoTemplate.getDb().getCollection(collectionName);
		for (Document document : collection.find()) {
			consumer.accept(document);
		}
//		testing purposes: only the first document
//		Document document = collection.find().first();
//		consumer.accept(document);
	}
}