package com.acs.sim.acssim;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.ModelAndView;

@ControllerAdvice
public class BaseExceptionHandler {

    Logger log = LoggerFactory.getLogger("ControllerAdviceHandler");

    @ExceptionHandler(value = Exception.class)
    public ModelAndView baseHandlerForAllExceptions(Exception e){

        log.error(e.getMessage(), e);

        ModelAndView mav = new ModelAndView();
        mav.addObject("errorMessageData", e.getMessage());
        mav.setViewName("ErrorPage");
        return mav;
    }
}
