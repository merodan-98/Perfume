package com.perfume.perfume_api.storage;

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

import java.util.Map;

@Slf4j
@Service
public class SupabaseStorageService {

    private static final int SIGNED_URL_EXPIRES_IN = 600;

    private final RestTemplate restTemplate;

    @Value("${supabase.url}")
    private String supabaseUrl;

    @Value("${supabase.secret-key}")
    private String secretKey;

    @Value("${supabase.storage.bucket}")
    private String bucket;

    public SupabaseStorageService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    // 사진 업로드
    public void upload(
            String objectPath,
            byte[] fileBytes,
            String contentType
    ) {

        String url = supabaseUrl
                + "/storage/v1/object/"
                + bucket
                + "/"
                + objectPath;

        HttpHeaders headers = createHeaders();

        headers.setContentType(
                MediaType.parseMediaType(contentType)
        );

        headers.set("x-upsert", "false");

        HttpEntity<byte[]> request =
                new HttpEntity<>(fileBytes, headers);

        try {

            restTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    request,
                    Void.class
            );

        } catch (RestClientResponseException e) {

            log.error(
                    "Supabase 사진 업로드 실패. status={}, body={}",
                    e.getStatusCode(),
                    e.getResponseBodyAsString()
            );

            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "사진 업로드에 실패했습니다."
            );

        } catch (RestClientException e) {

            log.error(
                    "Supabase Storage 통신 실패. type={}, message={}",
                    e.getClass().getSimpleName(),
                    e.getMessage()
            );

            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "사진 업로드에 실패했습니다."
            );
        }
    }

    // 사진 조회용 임시 URL 생성
    public String createSignedUrl(String objectPath) {

        String url = supabaseUrl
                + "/storage/v1/object/sign/"
                + bucket
                + "/"
                + objectPath;

        HttpHeaders headers = createHeaders();

        headers.setContentType(
                MediaType.APPLICATION_JSON
        );

        Map<String, Integer> body = Map.of(
                "expiresIn",
                SIGNED_URL_EXPIRES_IN
        );

        HttpEntity<Map<String, Integer>> request =
                new HttpEntity<>(body, headers);

        try {

            Map<?, ?> response = restTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    request,
                    Map.class
            ).getBody();

            if (response == null ||
                    !(response.get("signedURL")
                            instanceof String signedUrl) ||
                    !signedUrl.startsWith("/object/sign/")) {

                throw new ResponseStatusException(
                        HttpStatus.SERVICE_UNAVAILABLE,
                        "사진 조회 URL을 생성할 수 없습니다."
                );
            }

            return supabaseUrl
                    + "/storage/v1"
                    + signedUrl;

        } catch (RestClientResponseException e) {

            log.error(
                    "Supabase 사진 URL 생성 실패. status={}",
                    e.getStatusCode()
            );

            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "사진 조회 URL 생성에 실패했습니다."
            );

        } catch (RestClientException e) {

            log.error(
                    "Supabase 사진 URL 생성 통신 실패. type={}",
                    e.getClass().getSimpleName()
            );

            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "사진 조회 URL 생성에 실패했습니다."
            );
        }
    }

    // 사진 삭제
    public void delete(String objectPath) {

        String url = supabaseUrl
                + "/storage/v1/object/"
                + bucket
                + "/"
                + objectPath;

        HttpEntity<Void> request =
                new HttpEntity<>(createHeaders());

        try {

            restTemplate.exchange(
                    url,
                    HttpMethod.DELETE,
                    request,
                    Void.class
            );

        } catch (RestClientResponseException e) {

            // 이미 삭제된 사진은 성공으로 처리
            if (isObjectNotFound(e)) {

                log.info(
                        "이미 삭제된 Storage 사진. path={}",
                        objectPath
                );

                return;
            }

            log.error(
                    "Supabase 사진 삭제 실패. status={}, body={}",
                    e.getStatusCode(),
                    e.getResponseBodyAsString()
            );

            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "사진 삭제에 실패했습니다."
            );

        } catch (RestClientException e) {

            log.error(
                    "Supabase Storage 삭제 통신 실패. type={}, message={}",
                    e.getClass().getSimpleName(),
                    e.getMessage()
            );

            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "사진 삭제에 실패했습니다."
            );
        }
    }

    // Storage 파일이 존재하지 않는 오류인지 확인
    private boolean isObjectNotFound(
            RestClientResponseException e
    ) {

        int status = e.getStatusCode().value();

        // Supabase는 파일 미존재 오류를
        // HTTP 400 또는 404로 반환할 수 있음
        if (status != 400 && status != 404) {

            return false;
        }

        try {

            Map<?, ?> response =
                    e.getResponseBodyAs(Map.class);

            if (response == null) {

                return false;
            }

            // 실제 객체가 존재하지 않는 경우만 성공 처리
            return "NoSuchKey".equals(response.get("code"))
                    || "NoSuchKey".equals(response.get("error"));

        } catch (RuntimeException parsingException) {

            return false;
        }
    }

    // Supabase 인증 헤더
    private HttpHeaders createHeaders() {

        HttpHeaders headers = new HttpHeaders();

        headers.set("apikey", secretKey);

        return headers;
    }
}