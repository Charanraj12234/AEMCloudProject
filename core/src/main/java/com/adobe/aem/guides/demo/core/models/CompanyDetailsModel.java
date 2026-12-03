
package com.adobe.aem.guides.demo.core.models;

import java.util.Calendar;
import java.util.List;

import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.DefaultInjectionStrategy;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.injectorspecific.ChildResource;
import org.apache.sling.models.annotations.injectorspecific.ValueMapValue;

@Model(
    adaptables = Resource.class,
    defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL
)
public class CompanyDetailsModel {

    @ValueMapValue
    private String companyName;

    @ValueMapValue
    private Long employeeCount;

    @ValueMapValue
    private Boolean softwareCompany;

    @ValueMapValue
    private String yearEstablished;

    @ValueMapValue
    private String companyPath;

    @ValueMapValue
    private String companyColor;

    @ValueMapValue
    private Calendar validThrough;

    @ValueMapValue
    private String text;

    @ChildResource(name = "employees")
    private List<EmployeeModel> employees;

    public String getCompanyName() {
        return companyName;
    }

    public Long getEmployeeCount() {
        return employeeCount;
    }

    public Boolean getSoftwareCompany() {
        return softwareCompany;
    }

    public String getYearEstablished() {
        return yearEstablished;
    }

    public String getCompanyPath() {
        return companyPath;
    }

    public String getCompanyColor() {
        return companyColor;
    }

    public Calendar getValidThrough() {
        return validThrough;
    }

    public String getText() {
        return text;
    }

    public List<EmployeeModel> getEmployees() {
        return employees;
    }
}
