package com.perfume.perfume_api.place.controller;

import com.perfume.perfume_api.place.dto.PlaceSearchResponse;
import com.perfume.perfume_api.place.service.PlaceService;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/places")
public class PlaceController {

    private final PlaceService placeService;

    public PlaceController(
            PlaceService placeService
    ) {
        this.placeService = placeService;
    }

    // 장소 검색
    @GetMapping("/search")
    public PlaceSearchResponse searchPlaces(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "15") int size
    ) {

        return placeService.searchPlaces(
                keyword,
                page,
                size
        );
    }
}