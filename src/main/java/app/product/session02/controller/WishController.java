package app.product.session02.controller;

import app.product.session02.model.dto.WishRequest;
import app.product.session02.model.dto.WishResponse;
import app.product.session02.service.WishService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/wishes")
@RequiredArgsConstructor
@Slf4j
public class WishController {

    private final WishService wishService;

    /**
     * Wish 1: Make a tech career wish
     * POST /api/wishes/tech-help
     */
    @PostMapping("/tech-help")
    public ResponseEntity<WishResponse> makeTechWish(@RequestBody WishRequest request) {
        log.info("Received tech wish request");
        WishResponse response = wishService.makeTechWish(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Wish 2: Make a finance wish
     * POST /api/wishes/finance
     */
    @PostMapping("/finance")
    public ResponseEntity<WishResponse> makeFinanceWish(@RequestBody WishRequest request) {
        log.info("Received finance wish request");
        WishResponse response = wishService.makeFinanceWish(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Wish 3: Make a health wish
     * POST /api/wishes/health
     */
    @PostMapping("/health")
    public ResponseEntity<WishResponse> makeHealthWish(@RequestBody WishRequest request) {
        log.info("Received health wish request");
        WishResponse response = wishService.makeHealthWish(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Get all wish history
     * GET /api/wishes/history
     */
    @GetMapping("/history")
    public ResponseEntity<List<WishResponse>> getWishHistory() {
        log.info("Fetching wish history");
        List<WishResponse> history = wishService.getWishHistory();
        return ResponseEntity.ok(history);
    }

    /**
     * Get remaining wishes count
     * GET /api/wishes/remaining
     */
    @GetMapping("/remaining")
    public ResponseEntity<Map<String, Object>> getRemainingWishes() {
        log.info("Fetching remaining wishes count");
        Map<String, Object> response = new HashMap<>();
        response.put("wishesRemaining", wishService.getRemainingWishes());
        response.put("message", "Bạn còn " + wishService.getRemainingWishes() + " điều ước nữa.");
        return ResponseEntity.ok(response);
    }

    /**
     * Reset wishes (for testing only)
     * POST /api/wishes/reset
     */
    @PostMapping("/reset")
    public ResponseEntity<Map<String, String>> resetWishes() {
        log.info("Resetting wishes");
        wishService.resetWishes();
        Map<String, String> response = new HashMap<>();
        response.put("message", "Tất cả điều ước đã được đặt lại. Bạn có thể bắt đầu với 3 điều ước mới!");
        return ResponseEntity.ok(response);
    }
}

