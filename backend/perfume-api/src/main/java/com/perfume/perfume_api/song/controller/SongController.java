package com.perfume.perfume_api.song.controller;

import com.perfume.perfume_api.song.dto.SongSearchResponse;
import com.perfume.perfume_api.song.service.SongService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/songs")
@Tag(name = "Song", description = "노래 검색 API")
public class SongController {

    private final SongService songService;

    public SongController(SongService songService) {
        this.songService = songService;
    }

    @GetMapping("/search")
    @Operation(summary = "노래 검색")
    public List<SongSearchResponse> search(
            @RequestParam String keyword
    ) {
        return songService.search(keyword);
    }

}