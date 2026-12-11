package management.dto.response;

import management.entity.Organization;

public class OrganizationResponse {

    private Long id;
    private String name;
    private String slug;

    public OrganizationResponse(Long id, String name, String slug) {
        this.id =id;
        this.name = name;
        this.slug = slug;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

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

    public static OrganizationResponse from(Organization organization) {
        return new OrganizationResponse(organization.getId(), organization.getName(), organization.getSlug());
    }
}
