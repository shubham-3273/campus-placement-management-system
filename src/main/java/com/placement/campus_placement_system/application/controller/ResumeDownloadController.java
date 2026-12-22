package com.placement.campus_placement_system.application.controller;

import com.placement.campus_placement_system.application.service.ApplicationService;
import com.placement.campus_placement_system.config.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/applications")
@RequiredArgsConstructor
public class ResumeDownloadController {

    private final ApplicationService applicationService;

    @GetMapping("/{applicationId}/resume")
    public ResponseEntity<Resource> downloadResume(@PathVariable Long applicationId, Authentication auth) {
        ApplicationService.ResumeDownload download =
                applicationService.downloadResume(SecurityUtils.getCurrentUser(auth), applicationId);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + download.originalFilename().replace("\"", "") + "\"")
                .body(download.resource());
    }
}
