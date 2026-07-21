package com.matching.controller;

import com.matching.dto.response.MatchResult;
import com.matching.service.MatchingService;
import com.transport.shared.annotation.SuccessMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/matching")
@RequiredArgsConstructor
public class MatchingController {

    private final MatchingService matchingService;

    @GetMapping("/booking/{bookingId}")
    @SuccessMessage(entity = "Matches", action = "fetched")
    public List<MatchResult> findMatches(@PathVariable Long bookingId) {
        return matchingService.findMatchesForBooking(bookingId);
    }

    @PostMapping("/booking/{bookingId}/auto-assign")
    @SuccessMessage(entity = "Driver", action = "assigned")
    public MatchResult autoAssign(@PathVariable Long bookingId) {
        return matchingService.autoAssignBestDriver(bookingId);
    }
}
