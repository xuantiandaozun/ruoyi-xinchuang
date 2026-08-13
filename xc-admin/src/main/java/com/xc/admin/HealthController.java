package com.xc.admin;

import com.xc.framework.web.AjaxResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HealthController {

    @GetMapping("/health")
    public AjaxResult health() {
        return AjaxResult.ok("XCRuoYi 骨架已启动", "ok");
    }
}
