package management.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import management.enums.HttpMethod;

import java.util.Set;

public class CreateApiRouteRequest {

    @NotBlank(message = "Name is required")
    @Size(max = 100, message = "Max 100 characters allowed")
    private  String name;

    @NotBlank(message = "Path is required")
    @Size(max = 255, message = "Max 255 characters allowed")
    @Pattern(regexp = "^/.*",message = "Route path must start with /")
    private String path;

    @NotBlank(message = "Upstream URL is required")
    @Size(max = 500, message = "Upstream URL cannot exceed 500 characters")
    private String upstreamUrl;

    @Size(max = 255, message = "Max 255 characters are allowed")
    private String rewritePath;

    @NotEmpty(message = "At least one HTTP method is required")
    private Set<HttpMethod> methods;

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
}
