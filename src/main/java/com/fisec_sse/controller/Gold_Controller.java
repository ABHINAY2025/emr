// package com.fisec_sse.controller;

// import com.fisec_sse.entity.GoldLayer1;
// import com.fisec_sse.service.Gold_Service;
// import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.http.ResponseEntity;
// import org.springframework.web.bind.annotation.*;

// @RestController
// @RequestMapping("/api")
// public class Gold_Controller {

//     @Autowired
//     private Gold_Service goldService;

//     @GetMapping("/getAll")
//     public ResponseEntity<?> getAllRecords(){
//         return ResponseEntity.ok(goldService.getAll());
//     }

//     @GetMapping("/getGold1")
//     public ResponseEntity<?> getGold1AllRecords(){
//         return ResponseEntity.ok(goldService.getGold1());
//     }

//     @PostMapping("/Gold1")
//     public ResponseEntity<?> saveGold1AllRecords(@RequestBody GoldLayer1 goldLayer1){
//         return ResponseEntity.ok(goldService.saveRecord(goldLayer1));
//     }

//     @PutMapping("/updateAllCredtmToday")
//     public ResponseEntity<?> updateAllCredtmToday() {
//         String response = goldService.updateCredtmForAllToday();
//         return ResponseEntity.ok(response);
//     }

//     @PutMapping("/updateAllCredtm")
//     public ResponseEntity<?> updateAllCredtm() {
//         String response = goldService.updateCredtmForAll();
//         return ResponseEntity.ok(response);
//     }

// }
