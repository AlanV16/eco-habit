package com.ecohabit.controller;

import com.ecohabit.dto.LeaderboardEntryDto;
import com.ecohabit.service.LeaderboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class LeaderboardController {

    @Autowired
    private LeaderboardService leaderboardService;

    /**
     * Muestra el ranking global (RF-058)
     */
    @GetMapping("/leaderboard")
    public String showGlobalLeaderboard(Model model) {
        List<LeaderboardEntryDto> leaderboard = leaderboardService.getGlobalLeaderboard();
        model.addAttribute("leaderboard", leaderboard);
        return "leaderboard"; // -> templates/leaderboard.html
    }
}