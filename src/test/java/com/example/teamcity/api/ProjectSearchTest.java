package com.example.teamcity.api;

import com.example.teamcity.api.enums.Endpoint;
import com.example.teamcity.api.generators.RandomData;
import com.example.teamcity.api.models.Project;
import com.example.teamcity.api.models.Projects;
import com.example.teamcity.api.requests.unchecked.UncheckedBase;
import com.example.teamcity.api.spec.RequestSpecs;
import com.example.teamcity.api.spec.ResponseSpecs;
import com.example.teamcity.api.steps.AdminSteps;
import org.apache.http.HttpStatus;
import org.testng.annotations.Test;

import java.util.Optional;

import static com.example.teamcity.api.enums.Endpoint.BUILD_TYPES;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

@Test(groups = {"Regression"})
public class ProjectSearchTest extends BaseApiTest {
    private static Project requireSingleProjectById(Projects projects, String expectedId) {
        if (projects.getProject() == null) {
            throw new AssertionError("Projects list is null");
        }
        return projects.getProject().stream()
                .filter(p -> expectedId.equals(p.getId()))
                .findFirst()
                .orElseThrow(() -> new AssertionError("No project with id=" + expectedId));
    }
    @Test(description = "User should be able to find a project by a name", groups = {"Positive", "Search"})
    public void userFindsProjectByName() {
        Project createdProject = steps.superUserCreatesProject();

        Projects foundProjects = superUserCheckedRequests.<Projects>getRequest(Endpoint.PROJECTS)
                .search("name:" + createdProject.getName());

        assertThat(foundProjects.getCount(), is(1));

        Project foundProject = requireSingleProjectById(foundProjects, createdProject.getId());

        assertThat(foundProject.getName(), is(createdProject.getName()));
    }
    @Test(description = "User should be able to find a project by a name substring", groups = {"Positive", "Search"})
    public void userFindsProjectByNameSubstring() {
        Project project1 = Project.builder()
                .name(RandomData.getString()+"_name")
                .id(RandomData.getString(8))
                .build();

        Project project2 = Project.builder()
                .name(RandomData.getString()+"_name")
                .id(RandomData.getString(8))
                .build();

        superUserCheckedRequests.<Project>getRequest(Endpoint.PROJECT)
                .create(project1);
        superUserCheckedRequests.<Project>getRequest(Endpoint.PROJECT)
                .create(project2);

        Projects allProjects = superUserCheckedRequests.<Projects>getRequest(Endpoint.PROJECTS)
                .search("start:0,count:200");

        var list = java.util.Optional.ofNullable(allProjects.getProject()).orElseGet(java.util.List::of);

        var filteredProjects = list. stream()
                        .filter(x->x.getName() != null && x.getName().contains("_name"))
                                .toList();

        assertThat(filteredProjects.stream()
                .anyMatch((x->project1.getId().equals(x.getId()))), is(true));
        assertThat(filteredProjects.stream()
                .anyMatch((x->project2.getId().equals(x.getId()))), is(true));

    }

    @Test(description = "User should NOT be able to find a project by a non-existing name", groups = {"Negative", "Search"})
    public void userFindsProjectByNonExistingName() {
        steps.superUserCreatesProject();
        var nonExistingLocator = "name:" + RandomData.getString();

        new UncheckedBase(RequestSpecs.superUserAuth(), BUILD_TYPES)
                .search(nonExistingLocator)
                .then()
                .spec(ResponseSpecs.projectNotFound());
    }


    }


