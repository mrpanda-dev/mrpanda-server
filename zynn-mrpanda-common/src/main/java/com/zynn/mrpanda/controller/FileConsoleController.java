package com.zynn.mrpanda.controller;

import com.zynn.mrpanda.service.FileConsoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author dingpengkai
 * @since 2024-06-11
 */
@ConditionalOnExpression(
        "#{@environment.getProperty('biz.segment').contains('file')}"
)
@RestController
@RequestMapping("/file-console")
public class FileConsoleController {

    @Autowired
    private FileConsoleService fileConsoleService;

}

