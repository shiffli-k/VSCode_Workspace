package com.acs.sim.acssim.utils;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class ApiService {

    private final RestTemplate springRestTemplate;

    public ApiService(){
        this.springRestTemplate = new RestTemplate();
    }

    public String doPostReq(String URL, String BODY){
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<String> requestEntity = new HttpEntity<>(BODY, headers);

        ResponseEntity<String> response = springRestTemplate.postForEntity(URL, requestEntity, String.class);

        if (response.getStatusCode().is2xxSuccessful()) {
            System.out.println("Response: " + response.getBody());
            return response.getBody();
        } else {
            System.out.println("Error: " + response.getStatusCode());
            return response.getStatusCode()+"";
        }
    }

}
