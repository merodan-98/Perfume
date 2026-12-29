package com.perfume.perfume_api.place.service;

import com.perfume.perfume_api.place.dto.PlaceResponse;
import com.perfume.perfume_api.place.dto.PlaceSearchResponse;
import com.perfume.perfume_api.place.external.KakaoPlaceResponse;

import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;

import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.List;

@Slf4j
@Service
public class PlaceService {

    private static final String KAKAO_SEARCH_URL =
            "https://dapi.kakao.com/v2/local/search/keyword.json";

    private static final int MAX_KEYWORD_LENGTH = 100;

    private static final int MAX_PAGE = 45;

    private static final int MAX_SIZE = 15;

    private final RestTemplate restTemplate;

    private final String restApiKey;

    public PlaceService(
            RestTemplate restTemplate,
            @Value("${kakao.rest-api-key}") String restApiKey
    ) {

        this.restTemplate = restTemplate;
        this.restApiKey = restApiKey;
    }

    // 장소 검색
    public PlaceSearchResponse searchPlaces(
            String keyword,
            int page,
            int size
    ) {

        // 검색어 검증
        if (keyword == null || keyword.isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "장소 검색어는 필수입니다."
            );
        }

        String searchKeyword = keyword.strip();

        if (searchKeyword.length() > MAX_KEYWORD_LENGTH) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "검색어는 100자 이하여야 합니다."
            );
        }

        // 페이지 번호 검증
        if (page < 1 || page > MAX_PAGE) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "페이지 번호는 1 이상 45 이하여야 합니다."
            );
        }

        // 페이지당 조회 개수 검증
        if (size < 1 || size > MAX_SIZE) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "조회 개수는 1 이상 15 이하여야 합니다."
            );
        }

        // 카카오 API 요청 URL 생성
        URI uri = UriComponentsBuilder
                .fromUriString(KAKAO_SEARCH_URL)
                .queryParam("query", "{keyword}")
                .queryParam("page", page)
                .queryParam("size", size)
                .encode()
                .buildAndExpand(searchKeyword)
                .toUri();

        // 카카오 API 인증 헤더
        HttpHeaders headers = new HttpHeaders();

        headers.set(
                HttpHeaders.AUTHORIZATION,
                "KakaoAK " + restApiKey
        );

        headers.setAccept(
                List.of(MediaType.APPLICATION_JSON)
        );

        HttpEntity<Void> request =
                new HttpEntity<>(headers);

        KakaoPlaceResponse response;

        try {

            // 카카오 API 호출
            response = restTemplate.exchange(
                    uri,
                    HttpMethod.GET,
                    request,
                    KakaoPlaceResponse.class
            ).getBody();

        } catch (RestClientResponseException e) {

            log.error(
                    "카카오 장소 검색 실패. status={}",
                    e.getStatusCode()
            );

            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "장소 검색 서비스에 연결할 수 없습니다."
            );

        } catch (RestClientException e) {

            log.error(
                    "카카오 장소 검색 통신 실패. errorType={}",
                    e.getClass().getSimpleName()
            );

            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "장소 검색 서비스에 연결할 수 없습니다."
            );
        }

        // 카카오 응답 검증
        if (response == null
                || response.meta() == null
                || response.documents() == null
                || response.meta().totalCount() == null
                || response.meta().pageableCount() == null
                || response.meta().end() == null) {

            log.error("카카오 장소 검색 응답 형식 오류");

            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "장소 검색 결과를 처리할 수 없습니다."
            );
        }

        // 검색 결과 변환
        List<PlaceResponse> content =
                response.documents()
                        .stream()
                        .map(this::toResponse)
                        .toList();

        // 페이지 정보 반환
        return new PlaceSearchResponse(
                content,
                page,
                size,
                response.meta().totalCount(),
                response.meta().pageableCount(),
                !response.meta().end() && page < MAX_PAGE
        );
    }

    // 카카오 장소 정보 -> Perfume 응답 변환
    private PlaceResponse toResponse(
            KakaoPlaceResponse.Document document
    ) {

        if (document == null
                || document.x() == null
                || document.y() == null) {

            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "장소의 좌표 정보를 처리할 수 없습니다."
            );
        }

        double latitude;
        double longitude;

        try {

            latitude = Double.parseDouble(document.y());

            longitude = Double.parseDouble(document.x());

        } catch (NumberFormatException e) {

            log.error("카카오 장소 검색 좌표 형식 오류");

            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "장소의 좌표 정보를 처리할 수 없습니다."
            );
        }

        // 좌표 범위 검증
        if (!Double.isFinite(latitude)
                || !Double.isFinite(longitude)
                || latitude < -90.0
                || latitude > 90.0
                || longitude < -180.0
                || longitude > 180.0) {

            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "장소의 좌표 정보가 올바르지 않습니다."
            );
        }

        return new PlaceResponse(
                document.id(),
                document.placeName(),
                document.address(),
                document.roadAddress(),
                latitude,
                longitude
        );
    }
}