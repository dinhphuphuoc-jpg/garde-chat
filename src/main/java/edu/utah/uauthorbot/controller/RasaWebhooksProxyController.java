package edu.utah.uauthorbot.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import javax.servlet.http.HttpServletRequest;
import java.net.URI;
import java.net.URISyntaxException;

@RestController
@CrossOrigin(origins = {"http://localhost:4200", "http://localhost:4201", "http://155.101.208.160:4201", "http://155.101.208.160:4200", "http://emersonu.xgubo.com:8080", "http://emersonu.xgubo.com:4201", "http://emersonu.xgubo.com:4200" })
@RequestMapping("/proxy")
public class RasaWebhooksProxyController {
    @Autowired
    private RestTemplate restTemplate;

    @PostMapping("/webhooks/rest/webhook")
    @ResponseBody
    public Object mirrorRest(@RequestBody String body, HttpMethod method, HttpServletRequest request) throws URISyntaxException
    {
        String rasaServer = "localhost";
        int rasaPort = 5005;
        URI uri = new URI("http", null, rasaServer, rasaPort, "/webhooks/rest/webhook"/*request.getRequestURI()*/, request.getQueryString(), null);

        ResponseEntity<Object>  responseEntity =
                restTemplate.exchange(uri, method, new HttpEntity<>(body), Object.class);

        return responseEntity.getBody();
    }

}
