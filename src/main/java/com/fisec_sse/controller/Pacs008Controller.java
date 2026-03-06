package com.fisec_sse.controller;

import com.fisec_sse.service.Pacs008Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/iso")
public class Pacs008Controller {

    @Autowired
    private Pacs008Service service;

    @GetMapping("/pacs008/{msgId}")
    public ResponseEntity<String> generateByMsgId(@PathVariable String msgId) {

        String xml = service.generateByMsgId(msgId);

        return ResponseEntity.ok()
                .header("Content-Type", "application/xml")
                .body(xml);
    }
}
