package edu.utah.uauthorbot.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.info.BuildProperties;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/system")
public class SystemController {
    private final BuildProperties buildProperties;

    public SystemController(BuildProperties buildProperties){
        this.buildProperties = buildProperties;
    }

    @Value("${uauthorbot.environment}")
    private String environment;

    @GetMapping("/info")
    public ResponseEntity<Map<String,String>> getEnvironment() {
        Map<String, String> map = new HashMap<>();
        map.put("environment", environment);
        map.put("buildTime", buildProperties.getTime().toString());
        map.put("name", buildProperties.getName());
        map.put("version", buildProperties.getVersion());
        map.put("artifact", buildProperties.getArtifact());
        return new ResponseEntity<>(map, HttpStatus.OK);
    }
}