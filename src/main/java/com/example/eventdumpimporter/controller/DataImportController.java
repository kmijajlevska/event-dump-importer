package com.example.eventdumpimporter.controller;

import com.example.eventdumpimporter.importer.service.ImportService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author Kristina
 */
@RestController
@RequestMapping("/api/import")
public class DataImportController {

	private final ImportService importService;

	public DataImportController(ImportService importService) {
		this.importService = importService;
	}

	@PostMapping
	public ResponseEntity<String> importData() {
		importService.importAll();
		return ResponseEntity.ok("Import finished successfully.");
	}

}