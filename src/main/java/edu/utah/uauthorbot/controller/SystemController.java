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
import java.util.Optional;

@RestController
@RequestMapping("/system")
public class SystemController {

    private final Optional<BuildProperties> optionalBuildProperties;

    public SystemController(Optional<BuildProperties> optionalBuildProperties){
        this.optionalBuildProperties = optionalBuildProperties;
    }

    @Value("${uauthorbot.environment}")
    private String environment;

    @GetMapping("/info")
    public ResponseEntity<Map<String,String>> getEnvironment() {
        String buildTime = "Local development built time";
        String name = "Local development name";
        String version = "Local development version";
        String artifact = "Local development artifact";
        if (optionalBuildProperties.isPresent()) {

            BuildProperties buildProperties = optionalBuildProperties.get();
            buildTime = buildProperties.getTime().toString();
            name = buildProperties.getName();
            version = buildProperties.getVersion();
            artifact = buildProperties.getArtifact();
        }

        Map<String, String> map = new HashMap<>();
        map.put("environment", environment);
        map.put("buildTime", buildTime);
        map.put("name", name);
        map.put("version", version);
        map.put("artifact", artifact);
        return new ResponseEntity<>(map, HttpStatus.OK);
    }
}