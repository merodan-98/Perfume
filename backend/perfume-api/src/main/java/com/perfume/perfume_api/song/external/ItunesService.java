package com.perfume.perfume_api.song.external;

import com.perfume.perfume_api.song.dto.ItunesSearchResponse;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class ItunesService {

    private final RestTemplate restTemplate;

    public ItunesService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public ItunesSearchResponse search(String keyword) {

        String url =
    "https://itunes.apple.com/search?term="
    + keyword
    + "&entity=song&limit=20&media=music";

        return restTemplate.getForObject(
                url,
                ItunesSearchResponse.class
        );
    }

}