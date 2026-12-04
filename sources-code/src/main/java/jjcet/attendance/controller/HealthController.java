package jjcet.attendance.controller;

import java.util.HashMap;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HealthController {
    @GetMapping(value={"/health", "/api/health"})
    public ResponseEntity<Map<String, String>> health() {
        HashMap<String, String> response = new HashMap<String, String>();
        response.put("status", "UP");
        return ResponseEntity.ok(response);
    }
}
