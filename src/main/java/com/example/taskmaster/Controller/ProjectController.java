package com.example.taskmaster.Controller;

import com.example.taskmaster.Service.projectService;
import com.example.taskmaster.dto.AddMembersRequest;
import com.example.taskmaster.dto.ProjectRequest;
import com.example.taskmaster.dto.ProjectResponse;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class ProjectController {

    private final projectService ps;

    public ProjectController(projectService ps) {
        this.ps = ps;
    }

    @PostMapping({"/project", "/projects"})
    @PreAuthorize("hasAnyRole('USER')")
    public ProjectResponse project(@Valid @RequestBody ProjectRequest projectDto, Authentication authentication) {
        return ps.save1(projectDto, authentication.getName());
    }

    @GetMapping("/projects")
    @PreAuthorize("hasAnyRole('USER')")
    public List<ProjectResponse> listProjects(Authentication authentication) {
        return ps.listForUser(authentication.getName());
    }

    @GetMapping("/projects/{projectid}")
    @PreAuthorize("hasAnyRole('USER')")
    public ProjectResponse getProject(@PathVariable("projectid") Long projectid, Authentication authentication) {
        return ps.getProject(projectid, authentication.getName());
    }

    @PatchMapping("/projects/{projectid}")
    @PreAuthorize("hasAnyRole('USER')")
    public ProjectResponse updateProject(@PathVariable("projectid") Long projectid,
                                         @Valid @RequestBody ProjectRequest request,
                                         Authentication authentication) {
        return ps.updateProject(projectid, request, authentication.getName());
    }

    @PostMapping("/projects/{projectid}/members")
    @PreAuthorize("hasAnyRole('USER')")
    public ProjectResponse addMembers(@PathVariable("projectid") Long projectid,
                                      @Valid @RequestBody AddMembersRequest request,
                                      Authentication authentication) {
        return ps.addMembers(projectid, request.getUserIds(), authentication.getName());
    }

    @DeleteMapping("/projects/{projectid}/members/{userId}")
    @PreAuthorize("hasAnyRole('USER')")
    public ProjectResponse removeMember(@PathVariable("projectid") Long projectid,
                                        @PathVariable("userId") Long userId,
                                        Authentication authentication) {
        return ps.removeMember(projectid, userId, authentication.getName());
    }
}
