package com.fisec_sse.controller;

import com.fisec_sse.entity.GoldLayer1;
import com.fisec_sse.repository.GoldLayer1Repo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.*;

import jakarta.persistence.Table;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/meta")
public class SchemaMetaController {

    @Autowired
    private GoldLayer1Repo goldLayer1Repo;

    @GetMapping("/unified-transactions")
    public Map<String, Object> getSchemaAndFirstRow() {

        Map<String, Object> response = new HashMap<>();

        // 1️⃣ Get schema & table from annotation
        Table tableAnnotation = GoldLayer1.class.getAnnotation(Table.class);

        response.put("schema", tableAnnotation.schema());
        response.put("table", tableAnnotation.name());

        // 2️⃣ Get first row (if exists)
        var page = goldLayer1Repo.findAll(PageRequest.of(0, 1));

        if (!page.isEmpty()) {
            response.put("firstRow", page.getContent().get(0));
        } else {
            response.put("firstRow", "No data found");
        }

        return response;
    }
}