package com.changeradar.notification;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api/notification")
public class NotificationController {
 private static final String SERVICE = "notification-service";
 private static final String DESCRIPTION = "Email and SMS notification simulation";
 @GetMapping("/health")
 public Map<String,Object> health() {
  return Map.of("service",SERVICE,"status","UP","description",DESCRIPTION,"timestamp",Instant.now().toString());
 }
 @GetMapping("/info")
 public Map<String,Object> info() { return Map.of("name",SERVICE,"description",DESCRIPTION,"port",8090); }
 @PostMapping("/simulate")
 public Map<String,Object> simulate(@RequestBody(required=false) Map<String,Object> payload) {
  return Map.of("service",SERVICE,"simulationId",UUID.randomUUID().toString(),"accepted",true,
   "input",payload == null ? Map.of() : payload,"timestamp",Instant.now().toString());
 }
 @GetMapping("/failure")
 public Map<String,Object> failure() { throw new IllegalStateException("Intentional ChangeRadar test failure from " + SERVICE); }
 @ExceptionHandler(IllegalStateException.class)
 @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
 public Map<String,Object> handleFailure(IllegalStateException ex) {
  return Map.of("service",SERVICE,"error",ex.getMessage(),"timestamp",Instant.now().toString());
 }
}
