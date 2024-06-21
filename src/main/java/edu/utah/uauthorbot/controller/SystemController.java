package edu.utah.uauthorbot.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.info.BuildProperties;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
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

    @Value("${uauthorbot.readmefile}")
    private String readmeFile;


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

    @GetMapping("/readme")
    public ResponseEntity<Map<String,String>> showReadme() throws IOException {

        String readmeContent = new String(Files.readAllBytes(Paths.get(readmeFile)));



//        Resource readmeResource = new ClassPathResource("README.md");
//        Path readmePath = readmeResource.getFile().toPath();
//        String readmeContent = Files.readString(readmePath);
        Map<String, String> map = new HashMap<>();
        map.put("readme", readmeContent);
        return ResponseEntity.ok(map);
    }
}