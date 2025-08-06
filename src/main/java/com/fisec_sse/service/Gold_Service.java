// package com.fisec_sse.service;

// import com.fisec_sse.entity.GoldLayer1;
// import com.fisec_sse.entity.Gold_Layer;
// import com.fisec_sse.repository.GoldLayer1Repo;
// import com.fisec_sse.repository.Gold_Repository;
// import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.http.ResponseEntity;
// import org.springframework.stereotype.Service;

// import java.time.LocalDate;
// import java.time.LocalDateTime;
// import java.time.LocalTime;
// import java.util.List;
// import java.util.Random;

// @Service
// public class Gold_Service {

//     @Autowired
//     private Gold_Repository goldRepository;

//     @Autowired
//     private GoldLayer1Repo goldLayer1Repo;

//     public ResponseEntity<?> getAll() {
//         return ResponseEntity.ok(goldRepository.findAll());
//     }

//     public ResponseEntity<?> saveRecord(GoldLayer1 goldLayer1){
//         return ResponseEntity.ok(goldLayer1Repo.save(goldLayer1));
//     }

//     public ResponseEntity<?> getGold1(){
//         return ResponseEntity.ok(goldLayer1Repo.findAll());
//     }

//     public String updateCredtmForAllToday() {
//         List<Gold_Layer> records = goldRepository.findAll();
//         Random random = new Random();

//         for (Gold_Layer record : records) {
//             int randomHour = 6 + random.nextInt(17); // 6 to 22
//             int randomMinute = random.nextInt(60);
//             int randomSecond = random.nextInt(60);

//             LocalDateTime newCredtm = LocalDateTime.of(
//                     LocalDate.now(),
//                     LocalTime.of(randomHour, randomMinute, randomSecond)
//             );

//             record.setCredtm(newCredtm);
//         }

//         goldRepository.saveAll(records);
//         return "All records updated with today's date and random time.";
//     }

//     //    set date ro yesterday date
//     public String updateCredtmForAll() {
//         List<Gold_Layer> records = goldRepository.findAll();
//         Random random = new Random();

//         LocalDate yesterday = LocalDate.now().minusDays(1);

//         for (Gold_Layer record : records) {
//             int randomHour = 6 + random.nextInt(17); // 6 to 22 inclusive
//             int randomMinute = random.nextInt(60);
//             int randomSecond = random.nextInt(60);

//             LocalDateTime newCredtm = LocalDateTime.of(
//                     yesterday,
//                     LocalTime.of(randomHour, randomMinute, randomSecond)
//             );

//             record.setCredtm(newCredtm);
//         }

//         goldRepository.saveAll(records);
//         return "All records updated with yesterday's date and random time.";
//     }

// }
