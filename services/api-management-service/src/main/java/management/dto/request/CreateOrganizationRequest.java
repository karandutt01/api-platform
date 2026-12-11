package management.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class CreateOrganizationRequest {

    @NotBlank(message = "Organization is required")
    @Size(max = 100, message = "Max 100 characters allowed")
    private String name;

    @NotBlank(message = "slug is required")
    @Size(max=100, message = "slug cannot exceed 100 characters")
    private String slug;

    public CreateOrganizationRequest(){}

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSlug() {
        return slug;
    }

    public void setSlug(String slug) {
        this.slug = slug;
    }
}
