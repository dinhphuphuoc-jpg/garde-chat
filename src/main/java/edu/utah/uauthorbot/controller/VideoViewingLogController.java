package edu.utah.uauthorbot.controller;

import edu.utah.uauthorbot.model.descriptors.VideoViewingEventLogDescriptor;
import edu.utah.uauthorbot.model.enums.VideoViewingEventType;
import edu.utah.uauthorbot.services.VideoViewingEventLogService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/videoViewingLog")
public class VideoViewingLogController {
    private final VideoViewingEventLogService videoViewingEventLogService;

    public VideoViewingLogController(VideoViewingEventLogService videoViewingEventLogService) {
        this.videoViewingEventLogService = videoViewingEventLogService;
    }

    @PostMapping("/event")
    public ResponseEntity<Map<String, Object>> registerChatbotSession(@RequestBody Map<String, String> input) {
        VideoViewingEventLogDescriptor descriptor = new VideoViewingEventLogDescriptor();
        descriptor.setId(input.get("id"));
        descriptor.setChatbotSessionId(input.get("chatbotSessionId") );
        descriptor.setVideoTimeInSecondsAtEvent(Integer.parseInt( input.get("videoTimeInSecondsAtEvent").split("\\.")[0]));
        descriptor.setVideoId(input.get("videoId"));

        String eventType = input.get("eventType");

        switch (eventType) {
            case "paused":
                descriptor.setEventType(VideoViewingEventType.PAUSED);
                break;
            case "playing":
                descriptor.setEventType(VideoViewingEventType.PLAYING);
                break;
            case "cued":
                descriptor.setEventType(VideoViewingEventType.CUED);
                break;
            case "ended":
                descriptor.setEventType(VideoViewingEventType.ENDED);
                break;
            case "unstarted":
                descriptor.setEventType(VideoViewingEventType.UNSTARTED);
                break;
            case "buffering":
                descriptor.setEventType(VideoViewingEventType.BUFFERING);
                break;

        }


        videoViewingEventLogService.create(descriptor);
        Map<String, Object> returnMap=new HashMap<>();
        returnMap.put("success", true);
        return new ResponseEntity<>(returnMap, HttpStatus.OK);
    }
}
