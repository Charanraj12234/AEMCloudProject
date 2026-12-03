package com.adobe.aem.guides.demo.core.models;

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
public class EmployeeItem {

    @ValueMapValue
    private String employeeName;

    @ValueMapValue
    private String employeeImage;

    @ChildResource(name = "skills")
    private List<EmployeeSkill> skills;

    public String getEmployeeName() {
        return employeeName;
    }

    public String getEmployeeImage() {
        return employeeImage;
    }

    public List<EmployeeSkill> getSkills() {
        return skills;
    }
}