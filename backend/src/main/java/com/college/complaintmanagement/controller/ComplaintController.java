package com.college.complaintmanagement.controller;

import com.college.complaintmanagement.entity.ComplaintAttachment;
import com.college.complaintmanagement.entity.User;
import com.college.complaintmanagement.security.CustomUserDetails;
import com.college.complaintmanagement.service.ComplaintService;
import com.college.complaintmanagement.service.FileStorageService;
import com.college.complaintmanagement.service.UserService;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/complaints")
public class ComplaintController {

    private final ComplaintService complaintService;
    private final FileStorageService fileStorageService;
    private final UserService userService;

    public ComplaintController(ComplaintService complaintService,
                               FileStorageService fileStorageService,
                               UserService userService) {
        this.complaintService = complaintService;
        this.fileStorageService = fileStorageService;
        this.userService = userService;
    }

    @GetMapping("/{complaintId}/attachments/{attachmentId}")
    public ResponseEntity<Resource> serveAttachment(@PathVariable Long complaintId,
                                                    @PathVariable Long attachmentId,
                                                    @RequestParam(defaultValue = "false") boolean download,
                                                    @AuthenticationPrincipal CustomUserDetails principal) {
        User currentUser = userService.getById(principal.getId());
        ComplaintAttachment att = complaintService.getAuthorizedAttachment(complaintId, attachmentId, currentUser);
        Resource resource = fileStorageService.loadAsResource(att.getStoredFilename(), "complaints");

        MediaType mediaType = MediaType.parseMediaType(att.getContentType());
        String disposition = download
            ? "attachment; filename=\"" + att.getOriginalFilename().replace("\"", "") + "\""
            : "inline; filename=\"" + att.getOriginalFilename().replace("\"", "") + "\"";

        return ResponseEntity.ok()
            .contentType(mediaType)
            .header(HttpHeaders.CONTENT_DISPOSITION, disposition)
            .body(resource);
    }
}
