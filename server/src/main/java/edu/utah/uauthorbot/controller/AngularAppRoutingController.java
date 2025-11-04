package edu.utah.uauthorbot.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.ModelAndView;


@RestController
public class AngularAppRoutingController {
    // Authoring app routes
//    @GetMapping(value = {"/", "/{path:[^\\.]*}"})
//    public String redirectAuthoring() {
//        return "forward:/index.html";
//    }

    @GetMapping(value = {"/"})
    public ModelAndView redirectIndex() {
        return new ModelAndView("redirect:/index.html");
    }

    @GetMapping(value = {"/chatapp"})
    public ModelAndView redirectChatappIndex() {
        return new ModelAndView("redirect:/chatapp/index.html");
    }


}
