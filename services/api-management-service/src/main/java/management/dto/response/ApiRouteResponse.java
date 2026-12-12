package management.dto.response;

import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import management.entity.ApiRoute;
import management.enums.HttpMethod;
import management.enums.RouteStatus;
import java.time.LocalDateTime;
import java.util.Set;

public class ApiRouteResponse {

    private Long id;
    private Long organizationId;
    private String name;
    private String path;
    private String upstreamUrl;
    private String rewritePath;
    private Set<HttpMethod> methods;
    private RouteStatus status = RouteStatus.ACTIVE;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public ApiRouteResponse() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getOrganizationId() {
        return organizationId;
    }

    public void setOrganizationId(Long organizationId) {
        this.organizationId = organizationId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public String getUpstreamUrl() {
        return upstreamUrl;
    }

    public void setUpstreamUrl(String upstreamUrl) {
        this.upstreamUrl = upstreamUrl;
    }

    public String getRewritePath() {
        return rewritePath;
    }

    public void setRewritePath(String rewritePath) {
        this.rewritePath = rewritePath;
    }

    public Set<HttpMethod> getMethods() {
        return methods;
    }

    public void setMethods(Set<HttpMethod> methods) {
        this.methods = methods;
    }

    public RouteStatus getStatus() {
        return status;
    }

    public void setStatus(RouteStatus status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public static ApiRouteResponse from(ApiRoute apiRoute) {

        ApiRouteResponse response = new ApiRouteResponse();

        response.setId(apiRoute.getId());
        response.setOrganizationId(apiRoute.getOrganization().getId());
        response.setName(apiRoute.getName());
        response.setPath(apiRoute.getPath());
        response.setUpstreamUrl(apiRoute.getUpstreamUrl());
        response.setRewritePath(apiRoute.getRewritePath());
        response.setMethods(apiRoute.getMethods());
        response.setStatus(apiRoute.getStatus());
        response.setCreatedAt(apiRoute.getCreatedAt());
        response.setUpdatedAt(apiRoute.getUpdatedAt());

        return response;
    }
}
