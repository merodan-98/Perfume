package com.perfume.perfume_api.config;

import java.util.ArrayList;
import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.web.client.RestTemplate;

@Configuration
public class RestTemplateConfig {

    @Bean
    public RestTemplate restTemplate() {

        // 외부 API 호출 시간 제한
        SimpleClientHttpRequestFactory factory =
                new SimpleClientHttpRequestFactory();

        factory.setConnectTimeout(5000);
        factory.setReadTimeout(15000);

        RestTemplate restTemplate = new RestTemplate(factory);

        // iTunes API 응답 처리를 위한 메시지 변환기
        MappingJackson2HttpMessageConverter converter =
                new MappingJackson2HttpMessageConverter();

        List<MediaType> mediaTypes =
                new ArrayList<>(converter.getSupportedMediaTypes());

        mediaTypes.add(MediaType.valueOf("text/javascript"));

        mediaTypes.add(MediaType.valueOf("text/javascript;charset=UTF-8"));

        converter.setSupportedMediaTypes(mediaTypes);

        restTemplate.getMessageConverters().add(0, converter);

        return restTemplate;
    }
}