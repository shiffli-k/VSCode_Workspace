package com.acs.sim.acssim.home;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.ModelAndView;

import com.acs.sim.acssim.brw.AreqBrwTriggerService;

import java.util.Base64;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;



@RestController
public class HomeRequestController {

    private final Logger log = LoggerFactory.getLogger("HomeRestController");

    private final AreqBrwTriggerService areqBrwServ;

    public HomeRequestController(AreqBrwTriggerService areqBrwServ) {
        this.areqBrwServ = areqBrwServ;
    }

    @GetMapping(path = "/")
    public ModelAndView prehomePagView() {
        return new ModelAndView("PreHome");
    }
    
    @GetMapping(path = "/home")
    public ModelAndView brwAreqController() {
        ModelAndView mav = new ModelAndView("brwareq");
        mav.addObject("AreqDomainPH", AreqBrwTriggerService.DEFAULT_URL_AREQ);
        mav.addObject("AreqJsonPH", AreqBrwTriggerService.DEFAULT_JSON_AREQ);
        return mav;
    }
    
    @PostMapping(path = "/doAreq_old")
    @Deprecated
    public ModelAndView doAreqOld(@RequestParam String AreqUrl, @RequestParam String AreqJson) {
        return areqBrwServ.triggerAreq(AreqUrl, AreqJson, Map.of());
    }

    @PostMapping(path = "/doAreq")
    public ModelAndView doAreq(@RequestParam Map<String,String> params){
        return areqBrwServ.triggerAreq(params.get("AreqUrl"), params.get("AreqJson"), params);
    }
    
    @PostMapping(path = "/doCres")
    public String processCresFromAcs(@RequestParam String cres) {
        return new String(Base64.getUrlDecoder().decode(cres));
    }
    
    
}
